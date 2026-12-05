package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.ui.Levers.DialCard;
import ham.citybuildersim.ui.Pieces.Effect;
import ham.citybuildersim.ui.Pieces.Look;
import ham.citybuildersim.ui.Pieces.Press;
import ham.citybuildersim.ui.Pieces.Rule;
import ham.citybuildersim.ui.Pieces.Run;
import ham.citybuildersim.ui.Pieces.ScaleRow;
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
        policyStaged.clear();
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
    static final String TAXES = "Taxes", WAGES = "Wages", CREDIT = "Credit", PROMISES = "Promises", RESEARCH = "Research",
            MONEY = "Money", ZONING = "Zoning";

    /** Policy ends with these five areas, in this order: the hub's tiles and the head's chips. */
    static final String[] AREAS = {TAXES, WAGES, CREDIT, PROMISES, RESEARCH};

    /** ...and each one's icon: the coin, the staff, the safe, the people, the flask. */
    static final String[] AREA_ICONS = {Icons.COIN, Icons.STAFF, Icons.SAFE, Icons.POPULATION, Icons.FLASK};

    /** The areas that stay reachable only by their old doors, open(MONEY, page) and open(ZONING, page), drawing today's pages until the batches that take them land (UX22 for Money, UX21 for Zoning). */
    static final String[] OLD_DOORS = {MONEY, ZONING};

    /**
     * Where a thing that has moved now lives: the area and page an old door's names stand for (UX23's moves, docs/studies/ux19/d/moves.md).
     * open() asks it first, and so does the draw of a door that sets policyArea and policyPage itself, so every door with today's names
     * lands where the thing is: Money's Bank rules page is Credit's, and Taxes' seven pages are its one page and its sub-pages (a tax's
     * own page is Who pays on that tax: the array has the tax as a third word). A later slice adds its move here. An area and page that
     * have not moved come back as they were.
     */
    static String[] homeOf(String area, String page) {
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
    /**
     * Wages' two pages (UX23): the floor, redrawn for the panel, and the qualification ladder, which sets nothing but says whether a course is
     * worth taking and goes to Education (UX20): until it lands the ladder is an OLD-DOOR PAGE, drawn wide as it was and reached only by
     * open(WAGES, LADDER_PAGE) - the floor's page offers it in a line.
     */
    static final String FLOOR_PAGE = "The floor", LADDER_PAGE = "The ladder";

    /** Whether the page open is drawn in the panel (UX23): Taxes, Wages' floor, Credit and Promises are; Money, Zoning and the ladder are old doors, and Research waits for its slice. */
    boolean redrawn() {
        return TAXES.equals(policyArea) || CREDIT.equals(policyArea) || PROMISES.equals(policyArea) || RESEARCH.equals(policyArea) || WAGES.equals(policyArea) && !oldDoorPage();
    }

    /** Whether the page open is an old door's (UX23), drawn in the wide sheet: Money's and Zoning's pages and Wages' ladder. Frame.policyPanel() asks it. */
    boolean oldDoorPage() { return oldDoorPage(policyArea, policyPage); }

    /** ...and any area and page, by the name they are reached by (homeOf's answer). */
    static boolean oldDoorPage(String area, String page) {
        String[] home = homeOf(area, page);
        return java.util.Arrays.asList(OLD_DOORS).contains(home[0]) || WAGES.equals(home[0]) && LADDER_PAGE.equals(home[1]);
    }

    static final String[] POLICY_WAGE_PAGES    = {"The floor", "The ladder"};
    private AdultStage schoolingStage = AdultStage.YOUNG;
    /** Money's middle page (XR2): how the D$ is held - its regime, the peg or the band, who pays at the strong edge, what the dial aims at. */
    static final String CURRENCY_PAGE = "The currency";
    static final String[] POLICY_MONEY_PAGES   = {"The policy rate", CURRENCY_PAGE, "Currency reform"};
    /** Credit's page (UX23): the bank's rules, the central bank's rules for its holdings and the rules for lending to households, moved from Money's Bank rules page; a later slice redraws it. */
    static final String BANK_RULES_PAGE = "Bank rules";
    static final String[] POLICY_CREDIT_PAGES  = {BANK_RULES_PAGE};
    /** Promises (UX23): the one page, Policy > Promises, a list by whom and the flow of its money; the six sub-pages are today's six pages, each opened from a row (or a node of the flow). */
    static final String PROMISES_HOME = "Promises";
    static final String[] POLICY_PROMISE_PAGES = {PROMISES_HOME, "Pensions", "Out of work", "Food", "Health", "Schools", "Subsidies"};

    /** Each page's icon on its tab, in the pages' order (the crane for the port dues, FR4). */
    static final String[] TAX_ICONS = {Icons.COIN, Icons.POPULATION, Icons.ofTax("fuel"), Icons.ofTax("port"), Icons.ofTax("gains")};
    /** ...Wages' floor and qualification ladder. */
    static final String[] WAGE_ICONS = {Icons.STAFF, Icons.EDUCATION};
    /** ...Money's: the bank for the policy rate, the two arrows for the currency (XR2), the banknote for the currency reform. */
    static final String[] MONEY_ICONS = {Icons.BANK, Icons.EXCHANGE, Icons.BANKNOTE};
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

    /**
     * The tab's entry point: the hub, or the area and page open. Named for
     * the shell, which calls it from the rail, and for every screen whose
     * door sets policyArea and policyPage first.
     */
    void showPolicyMenu() {
        // Kept (KP6): the page is drawn over last time's nodes when the same screen is redrawn; the rail's own tab arrives afresh.
        ui.keepMenu("showPolicyMenu", () -> showPolicyMenu(), pool, this::drawPage);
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
            // ...and a zone's own page, "zone:<sector>" (0.7.109).
            if (ZONING.equals(policyArea)) page = zoning.knows(policyPage);
            if (!page) policyPage = pages[0];
        }

        // Kept (KP6): the whole page - its frame, its scroller, its page and its tray - is a scope keyed by the area and the page,
        // so another page or area shares no node with the last, and opens at its top; a month's redraw of the same page keeps
        // every node and the scroll.
        Kept.scope(policyArea == null ? "hub" : policyArea + "/" + policyPage, () -> {
            // ...the page itself in a scope of its own, so what its sections make shifts none of the frame's nodes.
            VBox page = Kept.scope("page", () -> {
                VBox p = widePage();
                if (policyArea == null) {
                    hubPage(p);
                } else {
                    switch (policyArea) {
                        case WAGES -> {
                            if (LADDER_PAGE.equals(policyPage)) schoolingPage(p);
                            else wagesPage(p);
                        }
                        case MONEY -> {
                            if ("Currency reform".equals(policyPage)) reformPage(p);
                            else if (CURRENCY_PAGE.equals(policyPage)) currencyPage(p);
                            else                                      ratePage(p);
                        }
                        case CREDIT -> creditPage(p);
                        case ZONING -> zoning.page(p);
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
            // A strip of one tab does nothing; Zoning adds a tab per zone.
            if (ZONING.equals(policyArea)) {
                frame.getChildren().add(Kept.scope("tabs", () -> zoning.tabs()));
            } else if (pages.length > 1 && !redrawn()) {
                frame.getChildren().add(Kept.scope("tabs",
                        () -> chipStrip(pages, iconsOf(policyArea), policyPage, Palette.SIZE_LABEL, this::openPage)));
            }
            // The hub has no strip of four (UX23): its tiles are the way in; the pages below it keep theirs until their own slices.
            if (policyArea != null && !redrawn()) {
                frame.getChildren().add(Kept.scope("vitals", () -> ZONING.equals(policyArea) ? zoning.vitals() : vitals()));
            }
            // ...the tray last, after the page, since it names the dials the page registered.
            Region tray = Kept.scope("tray", () -> ZONING.equals(policyArea) ? zoning.tray() : tray());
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
        // A name that has moved lands where the thing is now (homeOf): Money's Bank rules open Credit.
        String[] home = homeOf(area, page);
        policyArea = home[0];
        policyPage = home[1] == null ? pagesOf(home[0])[0] : home[1];
        if (home.length > 2) whoTax = home[2];
        dropProposal();
        ui.innerScrollAt.remove("showPolicyMenu:body");
        toTop();
        showPolicyMenu();
    }

    /** An area's first page: a chip in the head. */
    void openArea(String area) { open(area, null); }

    /** A page of the open area: a tab. A proposal is about the page it was made on, so it goes. */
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
                    () -> Math.max(220, ui.menuScroller.getHeight()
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
    static final String LEAD_INFO = "Every number the city sets for itself, and what each one is doing this month. "
            + "Every dial is a proposal until it is applied: moving one stages a change, the page draws what it "
            + "would do against last month's books, and nothing reaches the model until Apply. It opens on what needs a "
            + "decision - the crises a dial here can answer, each with the dial - then the five areas, Taxes, Wages, "
            + "Credit, Promises and Research, as tiles with the figure each one moves, and the latest decisions.";

    /** Each area's (i): what it holds (the landing's row blurbs until 0.7.36). */
    static String areaInfo(String area) {
        return switch (area) {
            case WAGES -> "The least any job in the city may pay, the city's own included. The ladder rests on the going "
                    + "rate and the floor lifts only the wages under it - and it is why unemployment exists in this "
                    + "game at all: a surplus paid the floor cannot be priced away, so it leaves.";
            case CREDIT -> "The laws on the bank and on lending: how much capital the bank must hold against what it lends, the "
                    + "reserves it keeps, the window it borrows at, the central bank's rules for its holdings, and the rules "
                    + "for lending to households and to business.";
            case MONEY -> "The price of money, and the units it is counted in: the policy rate under every other "
                    + "rate in the city, the rule beside it, what people expect prices to do and how far they trust "
                    + "the bank, the central bank's holdings and its ceiling, how the currency is held - floating, leaning, in a "
                    + "band or at a peg - and what the dial aims at, and the currency reform.";
            case PROMISES -> "Pensions, EI, food assistance, the clinic's price, school fees, and the sectors the city "
                    + "will not let fail: what the city has promised, what it collects for it and what it costs.";
            case ZONING -> ZoningScreen.AREA_INFO;
            case RESEARCH -> ResearchScreen.AREA_INFO;
            default -> "Each tax's own rate, and the moves off it by band and by sector. Profit, sales and wage tax "
                    + "each move off a base of their own; property is charged on what things are worth rather "
                    + "than on anything anybody earned.";
        };
    }

    /**
     * The head: "Policy" with the money blue's swatch and nothing at its right on the hub - the tiles are the way in (UX23) - or the breadcrumb
     * "Policy › Taxes" with "Policy" a way back to the hub and the five areas as chips at its right, the open one lit (the spec's D14: the
     * breadcrumb and the chips replace "All of policy"). An old door's area (Money, Zoning) lights no chip.
     */
    HBox head() {
        if (policyArea == null) return pageHead("Policy", Palette.MONEY, null, null, LEAD_INFO);
        FlowPane areas = chipStrip(AREAS, AREA_ICONS, policyArea, Palette.SIZE_LABEL, this::openArea);
        HBox head = pageHead("Policy", Palette.MONEY, this::openHub, policyArea, areaInfo(policyArea), areas);
        // ..."Policy › Zoning › Agriculture" on a zone's page (0.7.109).
        return ZONING.equals(policyArea) ? zoning.head(head) : head;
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
        out.add(new Cell("THE FLOOR", moneyFull(floor), "a month · " + (unskilled <= floor * (1 + LabourMarket.PINNED_TOLERANCE)
                        ? "the unskilled job is paid it" : "the unskilled job is paid " + moneyFull(unskilled)),
                levelTone(needLevel(needs, CityNeeds.Kind.WAGES)), "Wages: the ladder against the floor"));
        String savers = "savers " + ratePct(ui.game.getBank().depositRate());
        out.add(new Cell("THE POLICY RATE", pct2(market.getPolicyRate()), px.hasRate()
                        ? "the rule says " + pct2(market.advisedPolicyRate(px.ruleInflation())) + " · " + savers : savers,
                Palette.TEXT_HEAD, "Money: the rate line, the rule and the central bank"));
        PolicyPreview.Promises p = PolicyPreview.promises(ui.game);
        out.add(new Cell("PROMISES", money(p.total()), p.pensionGap() > 0
                        ? money(p.pensionGap()) + " of it the pension gap" : "a month, out of the treasury",
                levelTone(needLevel(needs, CityNeeds.Kind.PENSIONS)), "Promises: pensions, EI, care, schools, subsidies"));
        return out;
    }

    /** The strip: the four as limit cells, each a door. */
    HBox vitals() {
        List<Cell> four = vitalCells();
        Runnable[] go = {() -> open(TAXES, POLICY_HOME), () -> open(WAGES, null),
                () -> open(MONEY, "The policy rate"), () -> open(PROMISES, "Pensions")};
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
       to another page is one nobody can see.
       ===================================================================== */
    final java.util.LinkedHashMap<String, Double> policyStaged =
            new java.util.LinkedHashMap<>();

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
    record Lever(String key, String name, double current,
                         double min, double max, double step,
                         java.util.function.DoubleFunction<String> read,
                         java.util.function.DoubleConsumer apply) { }

    boolean isStaged(String key) { return policyStaged.containsKey(key); }

    double staged(String key, double current) {
        Double value = policyStaged.get(key);
        return value == null ? current : value;
    }

    void stage(String key, double value) { policyStaged.put(key, value); }

    void unstage(String key) { policyStaged.remove(key); }

    void dropProposal() { policyStaged.clear(); }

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
        return Ladder.of(lever.min(), lever.max(), lever.step(), lever.read())
                .current(lever.current())
                .showing(bounded(staged(lever.key(), lever.current()), lever))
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

    /** What a lever reads today, in words: its current value, or "three rates" and "a price per school" for the every-tax and every-school levers once they have parted. */
    String nowReads(Lever lever) {
        if (!changesAtCurrent(lever)) return lever.read().apply(lever.current());
        return EVERY_SCHOOL.equals(lever.key()) ? "a price per school" : "three rates";
    }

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
        Pieces.ActionButton apply = actionButton(Icons.TICK, Palette.MONEY, ACTION_INLINE,
                new Press(Look.GO, count == 1 ? "Apply it" : "Apply all " + count, null),
                () -> { applyStaged(); showPolicyMenu(); });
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

    /** One staged change as the tray lists it: its key, and "The wage rate 15.00% → 16.00%". */
    record TrayItem(String key, String words) { }

    /** Each staged change the tray lists, in the order moved (pure: the probe reads them). */
    List<TrayItem> trayItems() {
        List<TrayItem> out = new ArrayList<>();
        for (Map.Entry<String, Double> e : policyStaged.entrySet()) {
            Lever lever = policyLevers.get(e.getKey());
            if (lever == null) continue;   // not on this page; cannot be described
            out.add(new TrayItem(e.getKey(), lever.name() + " " + nowReads(lever) + " → " + lever.read().apply(e.getValue())));
        }
        return out;
    }

    /** Each staged value through its own dial's setter, then the set is empty. */
    void applyStaged() {
        for (Map.Entry<String, Double> entry : new ArrayList<>(policyStaged.entrySet())) {
            Lever lever = policyLevers.get(entry.getKey());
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
    Ladder ownLadder(String key, double current, double min, double max,
                     double step, java.util.function.DoubleFunction<String> label) {
        return Ladder.of(min, max, step, label)
                .current(current)
                .showing(staged(key, current))
                .stages(v -> {
                    if (moved(v, current, step)) stage(key, v); else unstage(key);
                    ui.redraw();   // whichever screen the dial is on - the fare dial lives on Infrastructure
                });
    }

    /**
     * Apply, or put it back (0.7.34's action button since 0.7.36: a GO in
     * the money blue that says what it sets, and "Leave it as it is" beside it). The
     * fare on Infrastructure and the fund's withdrawal on Finances have it too.
     */
    HBox applyBar(String label, Runnable apply) {
        Pieces.ActionButton go = actionButton(Icons.TICK, Palette.MONEY, ACTION_INLINE,
                new Press(Look.GO, label, null), () -> {
                    apply.run();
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

    /** ...every digit, for one household's or one person's money: "+$173", "−$41", "$0" under half a dollar. */
    static String moneyMoveFull(double d) {
        if (Math.abs(d) * 1000 < .5) return Money.write("0");
        return (d < 0 ? "\u2212" : "+") + moneyFull(Math.abs(d));
    }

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
            out.add(new Need(food.level() >= 2 ? Palette.BAD : Palette.WARN, Icons.FOOD, smallShare(hunger.rate()), "ate less than a basket",
                    smallShare(hunger.pricedOut()) + " cannot afford one · " + smallShare(hunger.shortOfStock()) + " met empty shelves"
                            + (unmeasured.isEmpty() ? "" : " · " + unmeasured),
                    PROMISES, "Food help " + pct0(policy.getFoodAssistance()), new Door(PROMISES, "Food"), null, food.level() >= 2));
        }

        /* ------------------------------- pensions: seniors a pension does not feed ------------------------------- */
        if (ui.game.getHouseholds().getRowHouseholds(HouseholdAccounts.RETIRED) >= .5) {
            Month month = pensionerMonth();
            if (!Palette.GOOD.equals(month.tone())) {
                boolean none = !(policy.pensionPerSenior() > 0);
                boolean crisis = pensionLevel() >= 2;
                out.add(new Need(crisis ? Palette.BAD : Palette.WARN, Icons.CANE, people(em.getSeniors()),
                        none ? "seniors, no pension" : "seniors, a pension under a basket", month.says(), PROMISES,
                        "Pensions " + pct0(policy.getPensionReplacement()), new Door(PROMISES, "Pensions"), null, crisis));
            }
        }

        /* ------------------------------- research: nobody at it ------------------------------- */
        ResearchView.Overview ov = ResearchView.overview(ui.game);
        if (ov.working() < .5) {
            boolean reach = ov.inReach() > 0;
            out.add(new Need(reach ? Palette.BAD : Palette.WARN, Icons.FLASK, people(ov.working()), "researchers, in any field",
                    ResearchView.reachByFieldWords(ov.fields()) + (ov.researchBill() > 0 ? "" : " · nothing spent on research"),
                    RESEARCH, "Research", new Door(RESEARCH, null),
                    new Link("A school", Icons.SCHOOLHOUSE, new Door(BUILD, BuildAdvice.EDUCATION)), reach));
        }

        /* ------------------------------- the wage floor ------------------------------- */
        for (WageBand band : WageBand.values()) {
            double surplus = people.surplusInBand(band);
            if (labour.isPinned(band) && surplus > 0) {
                out.add(new Need(Palette.WARN, Icons.STAFF, String.format("%,.0f", surplus), band.label() + ": more of them than there is work",
                        "their wage is already " + (labour.isPaidTheFloor(band) ? "at the floor" : "as low as the market goes")
                                + "; they leave the city instead of taking less",
                        WAGES, "The floor", new Door(WAGES, "The floor"), null, false));
            }
        }

        /* ------------------------------- who is shut out: ONE row ------------------------------- */
        BusinessDebtManager credit = em.getBusinessDebtManager();
        List<String> shut = new ArrayList<>();
        for (String sector : Sectors.KEYS) {
            if (credit.isBorrowingBlocked(sector)) {
                String months = String.valueOf(credit.getBlockedMonths(sector));
                shut.add(sector + " for " + months + (shut.isEmpty() ? " more month" + ("1".equals(months) ? "" : "s") : ""));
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
                    unaffordable == 1 ? "course costs more than anybody can carry" : "courses cost more than anybody can carry",
                    (unaffordable == 1 ? worst + ": " : "") + "at " + pct0(Education.MAX_BURDEN) + " of a month's wage nobody enrols · the city pays "
                            + pct0(schools.getTuitionSubsidy()) + " of tuition",
                    PROMISES, "Tuition help " + pct0(schools.getTuitionSubsidy()), new Door(PROMISES, "Schools"), null, true));
        }

        /* ------------------------------- the pension is mostly general revenue ------------------------------- */
        double coverage = em.getPensionCoverage();
        if (coverage < .5 && em.getPensionsPaid() > 0) {
            out.add(new Need(Palette.WARN, Icons.CANE, pct0(coverage), "of the pension is paid in by workers",
                    money(em.getPensionShortfall()) + " a month comes out of general revenue", PROMISES,
                    "Pensions", new Door(PROMISES, "Pensions"), null, false));
        }

        /* ------------------------------- subsidies ------------------------------- */
        int kept = 0;
        for (Sector sector : ui.game.getSectors().all()) {
            if (ui.game.isAutoSubsidised(sector)) kept++;
        }
        if (kept > 0 && ui.game.getTotalSubsidyPaid() > 0) {
            out.add(new Need(Palette.WARN, Icons.SECTOR, String.valueOf(kept), kept == 1 ? "sector kept alive by a subsidy" : "sectors kept alive by subsidies",
                    money(ui.game.getTotalSubsidyPaid()) + " last month", PROMISES, "Subsidies", new Door(PROMISES, "Subsidies"), null, false));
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
            String falling = trust.level() > 0 ? " · trust " + trust(ui.game.getCredibility()) + " and falling, " + trust.reading().replace("trust falling: ", "") : "";
            out.add(new Need(tone, Icons.BANK,
                    disagrees ? pct2(rule).replace('-', '−') : trust(ui.game.getCredibility()),
                    disagrees ? "the rule wants" + (Math.abs(rule - advised) > 1e-9 ? "; the dial stops at " + pct2(advised) : "") : "trust in the bank, and falling",
                    "the dial holds " + pct2(market.getPolicyRate()) + falling, MONEY, DIALS_WORDS, new Door(BANK, CentralBankScreen.DIALS), null, true));
        }

        /* ------------------------------- the peg and the gold (XR2, the study's alerts) ------------------------------- */
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (fx.brokeThisMonth()) {
            boolean gold = fx.lastBreakWasGold();
            double jump = Math.expm1(fx.getLastBreakJump());
            out.add(new Need(Palette.BAD, Icons.EXCHANGE, (jump >= 0 ? "+" : "−") + share1(Math.abs(jump)),
                    "in the month: " + (gold ? "the " + sym() + " came off gold" : "the peg broke"),
                    "by " + fx.getLastBreakCause().words + " · the " + sym() + " floats now, and the bank is believed less for it",
                    MONEY, "The currency", new Door(MONEY, CURRENCY_PAGE), null, true));
        } else if (fx.getRegime() == ForeignAccounts.Regime.GOLD && ui.game.getGoldCover() < DebtManager.GOLD_DEFENCE_FROM) {
            double cover = ui.game.getGoldCover();
            boolean under = cover < ForeignAccounts.COVER_RATIO;
            out.add(new Need(under ? Palette.BAD : Palette.WARN, Icons.EXCHANGE, share1(cover),
                    "of M0 is covered by the gold; the law asks " + pct0(ForeignAccounts.COVER_RATIO),
                    "at this pace: " + coverPace(ui.game.getMonthsToFloor()), MONEY, "The currency", new Door(MONEY, CURRENCY_PAGE), null, under));
        } else if (fx.getRegime() == ForeignAccounts.Regime.PEG && fx.monthlyImports() > 0 && fx.importCover() < ForeignAccounts.THIN_COVER) {
            out.add(new Need(Palette.WARN, Icons.EXCHANGE, String.format("%.1f", fx.importCover()),
                    "months of imports in the vault; the peg breaks under " + plain(ForeignAccounts.VAULT_FLOOR)
                            + (ForeignAccounts.VAULT_FLOOR == 1 ? " month" : " months"),
                    floorWords(ui.game.getMonthsToFloor()), MONEY, "The currency", new Door(MONEY, CURRENCY_PAGE), null, false));
        }

        /* ------------------------------- the money itself ------------------------------- */
        if (ui.game.canReformCurrency()) {
            out.add(new Need(Palette.ACCENT, Icons.BANKNOTE, String.format("%.1f", ui.game.getPriceIndex().getIndex()),
                    "times what prices were at founding: the money could be reformed",
                    "a reform restates every number in the city at once and changes nothing else", MONEY, "Currency reform",
                    new Door(MONEY, "Currency reform"), null, false));
        }

        /* ------------------------------- at the stops ------------------------------- */
        List<String> atStop = new ArrayList<>();
        if (policy.getProfitTaxRate() >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("profit");
        if (policy.getSalesTaxRate()  >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("sales");
        if (policy.getWageTaxRate()   >= TaxPolicy.MAX_INCOME_TAX - 1e-9) atStop.add("wage");
        if (!atStop.isEmpty()) {
            String which = atStop.size() == 3 ? "every income tax is"
                    : atStop.size() == 2 ? atStop.get(0) + " and " + atStop.get(1) + " tax are" : atStop.get(0) + " tax is";
            out.add(new Need(Palette.WARN, Icons.ofTax(atStop.size() == 1 ? atStop.get(0) : null), pct0(TaxPolicy.MAX_INCOME_TAX),
                    which + " at " + (atStop.size() == 1 ? "its" : "their") + " legal maximum",
                    "there is no more revenue to be had from " + (atStop.size() == 1 ? "this lever" : "these levers") + ", whatever the budget says",
                    TAXES, atStop.size() == 1 ? capitalised(atStop.get(0)) + " tax" : "Taxes",
                    new Door(TAXES, atStop.size() == 1 ? capitalised(atStop.get(0)) : POLICY_HOME), null, false));
        }

        /* ------------------------------- zoning (FW8) ------------------------------- */
        ZoningView.Shortfall shortZones = ZoningView.shortfall(ui.game);
        if (shortZones != null) {
            String alone = shortZones.rows().size() == 1 ? shortZones.rows().get(0).sector() : null;
            out.add(new Need(Palette.WARN, Icons.ZONING, String.valueOf(shortZones.rows().size()),
                    alone != null ? "zone short of the ground it wants" : "zones short of the ground they want", shortZones.heading(), ZONING,
                    alone != null ? ZoningScreen.possessive(zoning.nameOf(alone)) + " zone" : ZoningScreen.THE_GROUND,
                    new Door(ZONING, alone != null ? ZoningScreen.zonePage(alone) : ZoningScreen.THE_GROUND), null, false));
        }

        // The crises first, bad before amber before the rest, each in the order they were found.
        out.sort((a, b) -> a.row() != b.row() ? (a.row() ? -1 : 1) : Integer.compare(rank(a.tone()), rank(b.tone())));
        return out;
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
        return new Tile(TAXES, Icons.COIN, TAXES, money(taxRaised()), "a month", ratesWords(policy()), null,
                new Gauge(parts, 0, List.of(), "profit", "sales · wage", "property"), 0, null);
    }

    /** WAGES: the floor, how far it stands from what unskilled work goes for, and the three zones on that bar with the floor's tick. */
    Tile wagesTile() {
        LabourMarket labour = ui.game.getLabourMarket();
        double floor = labour.cashMinimumWage();
        FloorView view = FloorView.of(ui.game, floor);
        int pinned = pinnedBands();
        FloorView.Zone zone = view.floorZone();
        String binds = zone == null ? "" : switch (zone) {
            case NEVER -> " · never binds here";
            case GLUT -> " · binds only in a glut";
            case ALWAYS -> " · binds even when hands are short";
        };
        List<Segment> zones = List.of(
                new Segment(FloorView.NEVER_UNDER, Palette.CONTROL, false, null, null, ZONE_NEVER_WORDS, null),
                new Segment(FloorView.ALWAYS_OVER - FloorView.NEVER_UNDER, Palette.HOVER, false, null, null, ZONE_GLUT_WORDS, null),
                new Segment(FloorView.GAUGE_TOP - FloorView.ALWAYS_OVER, Palette.WARN + "33", false, null, null, ZONE_ALWAYS_WORDS, null));
        List<Tick> ticks = new ArrayList<>();
        ticks.add(new Tick(view.floorOverGoing(), Palette.TEXT_HEAD, 3, "the floor " + pct0(view.floorOverGoing()),
                "The floor: " + moneyFull(view.floor()) + " a month, " + pct0(view.floorOverGoing()) + " of the going rate"));
        ticks.add(new Tick(FloorView.NEVER_UNDER, Palette.TEXT_MUTED, 1, null, ZONE_NEVER_WORDS));
        ticks.add(new Tick(FloorView.ALWAYS_OVER, Palette.TEXT_MUTED, 1, null, ZONE_ALWAYS_WORDS));
        return new Tile(WAGES, Icons.STAFF, WAGES, moneyFull(floor), "the floor, a month",
                pct0(view.floorOverGoing()) + " of what unskilled work goes for, " + moneyFull(view.goingRate()) + binds,
                pinned == 0 ? "no band is pinned to the floor" : pinned + (pinned == 1 ? " band is" : " bands are") + " pinned to it",
                // The three ends are the shortest words that name their zone: at the panel's width a half-column tile holds about 37 letters of them, and the zones' own words are on the track's tooltips.
                new Gauge(zones, FloorView.GAUGE_TOP, apartNames(ticks, FloorView.GAUGE_TOP), "<" + pct0(FloorView.NEVER_UNDER) + ": never",
                        pct0(FloorView.NEVER_UNDER) + "–" + pct0(FloorView.ALWAYS_OVER) + ": glut", ">" + pct0(FloorView.ALWAYS_OVER) + ": always"), 0, null);
    }

    /** CREDIT: the minimum the rule that binds the bank asks, where the bank stands against it, and the rule's own range with the floor and the bank marked. */
    Tile creditTile() {
        Bank bank = ui.game.getBank();
        boolean leverage = bank.leverageBinds();
        boolean lent = leverage || bank.getWeightedBook() > 0;
        BankRules.Dial dial = leverage ? BankRules.Dial.LEVERAGE_MINIMUM : BankRules.Dial.CAPITAL_MINIMUM;
        String line;
        if (bank.isInsolvent()) {
            line = "the bank has failed";
        } else if (!lent) {
            line = "the bank has lent nothing yet";
        } else {
            String other = leverage
                    ? (bank.getWeightedBook() > 0 ? "capital " + share1(bank.capitalRatio()) + " against " + share1(bank.capitalMinimum()) : "nothing weighed for risk")
                    : (bank.exposure() > 0 ? "leverage " + share1(bank.leverageRatio()) + " against " + share1(bank.leverageMinimum()) : "nothing lent");
            line = "the bank holds " + share1(bank.bindingRatio()) + " on " + money(leverage ? bank.exposure() : bank.getWeightedBook()) + " · " + other;
        }
        List<Tick> ticks = new ArrayList<>();
        ticks.add(new Tick(bank.bindingMinimum() - dial.min, Palette.TEXT_HEAD, 3, "floor " + share1(bank.bindingMinimum()),
                "The least the city lets the bank hold, on the measure that binds: " + share1(bank.bindingMinimum())));
        if (lent && !bank.isInsolvent()) {
            ticks.add(new Tick(bank.bindingRatio() - dial.min, Palette.GOOD, 3, "bank " + share1(bank.bindingRatio()),
                    "What the bank holds, on the same measure: " + share1(bank.bindingRatio())));
        }
        List<Segment> track = List.of(new Segment(Math.max(0, bank.bindingMinimum() - dial.min), Palette.CONTROL, false, null, null,
                "Under the floor: the bank may not hold this little", null));
        return new Tile(CREDIT, Icons.SAFE, CREDIT, pct2(bank.bindingMinimum()), leverage ? "the leverage floor binds" : "the capital minimum binds", line,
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
        String[] names = {"Pensions", "EI", "Food", "Care", "Schools", "Subsidies"};
        String[] colours = {Palette.MONEY_DARK, Palette.MONEY, Palette.MONEY_LIGHT, Palette.PEOPLE, Palette.PEOPLE_LIGHT, Palette.RAMP_REST};
        List<Segment> parts = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            PromisesFlow.Promise promise = flow.promise(keys[i]);
            double amount = promise == null ? 0 : promise.amount();
            parts.add(new Segment(Math.max(0, amount), colours[i], false, null, null, names[i] + "\n" + money(amount), null));
        }
        return new Tile(PROMISES, Icons.POPULATION, PROMISES, money(p.total()), "a month, out of the treasury",
                em.getPensionsPaid() > 0 ? "contributions cover " + pct0(em.getPensionCoverage()) + " of pensions" : "no pension is being paid",
                protectedCount == 0 ? "no sector protected" : protectedCount + (protectedCount == 1 ? " sector" : " sectors") + " protected",
                new Gauge(parts, 0, List.of(), "pension", "EI · food · care · school", "subsidy"), 0, null);
    }

    /** RESEARCH: the researchers at work, what was found, what is in reach, and the researchers by field as a bar. */
    Tile researchTile() {
        ResearchView.Overview ov = ResearchView.overview(ui.game);
        List<Segment> parts = new ArrayList<>();
        for (ResearchView.FieldReach r : ov.fields()) {
            parts.add(new Segment(Math.max(0, r.total()), ResearchScreen.fieldColour(r.field()), false, null, null,
                    ResearchScreen.fieldName(r.field()) + "\n" + ResearchScreen.researchersWords(r.total()), null));
        }
        return new Tile(RESEARCH, Icons.FLASK, RESEARCH, people(ov.working()), "at work",
                ov.foundHere() + " found here · " + ov.fromAbroad() + " from abroad · " + ResearchView.reachByFieldWords(ov.fields()), null,
                new Gauge(parts, 0, List.of(), ov.researchBill() > 0 ? money(ov.researchBill()) + " a month" : "nothing spent",
                        null, ov.fields().size() + " fields"), 0, null);
    }

    /** Where a hub button lands: another tab's door (the central bank's dials, a category of Build), or a Policy area and page. */
    void go(Door d) {
        if (BANK.equals(d.area())) ui.bankScreen.openCentral(d.page(), CentralDials.RATE);
        else if (BUILD.equals(d.area())) ui.buildScreen.openCategory(d.page());
        else open(d.area(), d.page());
    }

    /** The hub's two links to Money's and Zoning's old doors, for the line that says where they went: a later slice points each at the new home (The dials on Bank, the Land office's Zoning). */
    static final Door MOVED_RATE = new Door(MONEY, POLICY_MONEY_PAGES[0]), MOVED_ZONING = new Door(ZONING, ZoningScreen.PAGES[0]);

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
        box.getChildren().add(Kept.scope("head", () -> sectionHead("NEEDS A DECISION", null, quiet("what Policy can answer · " + crises.size()))));
        if (needs.isEmpty()) {
            box.getChildren().add(Kept.scope("nothing", () -> ringCard(null, 1, Palette.GOOD, "Nothing is binding", NOTHING_BINDING_INFO,
                    firstWords(NOTHING_BINDING_INFO), null, Palette.TEXT_MUTED, 56, false, null, null, null)));
            return box;
        }
        if (crises.isEmpty()) box.getChildren().add(Kept.scope("none", () -> muted("Nothing here is past the line: no crisis is one of Policy's to answer.")));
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
        String said = first.figure() + " " + first.sentence() + (first.line().isEmpty() ? "" : " - " + first.line())
                + (rest.size() > 1 ? " · and " + (rest.size() - 1) + " more" : "");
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
        box.getChildren().add(Kept.scope("head", () -> sectionHead("THE LAWS", null, quiet("five areas · the figure each one moves"))));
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

    /** The sixth card: the latest three decisions of the policy kinds, each opening History at its month, and the door to every one. */
    VBox decisionsCard() {
        List<DecisionLog.Entry> recent = recentDecisions(RECENT_DECISIONS);
        VBox c = Kept.column(6, cardHead(Icons.REPORTS, Palette.MONEY, "Recent decisions", null, null));
        if (recent.isEmpty()) {
            c.getChildren().add(Kept.scope("none", () -> muted("No tax, promise, central bank, currency or zoning decision yet: every dial is as the city was founded.")));
        }
        for (int i = 0; i < recent.size(); i++) {
            DecisionLog.Entry e = recent.get(i);
            c.getChildren().add(Kept.scope("decision:" + i, () -> {
                Label month = quiet(String.format("m%,d", e.month()));
                month.setMinWidth(46);
                Label what = words(e.label(), Palette.SIZE_LABEL + 1, Palette.TEXT_BODY);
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
            Label every = Kept.label("every decision, on History ›");
            every.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.ACCENT));
            Kept.give(every.cursorProperty(), javafx.scene.Cursor.HAND);
            Kept.give(every.onMouseClickedProperty(), ev -> ui.historyScreen.openOn("revenue", "surplus"));
            return every;
        }));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(cardStyle(Palette.EDGE));
        return c;
    }

    /** The line that says where Money and Zoning went: the rate, the currency and reform to the central bank's dials, the ground and the forest law to the Land office - both links open the old doors until the batches that draw them there land (MOVED_RATE, MOVED_ZONING). */
    FlowPane movedLine() {
        FlowPane line = flowOf(4, 2, muted("Moved: the rate, the currency and reform are the central bank's"), hubLink("The dials ›", MOVED_RATE),
                muted("· zoning and the forest law the Land office's"), hubLink("Zoning ›", MOVED_ZONING));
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
        p.getChildren().add(Kept.scope("head:bank", () -> sectionHead("ON THE BANK", quiet("set at once · green is where the bank stands"))));
        for (BankRules.Dial d : ON_THE_BANK) p.getChildren().add(Kept.scope("rule:" + d.name(), () -> ruleRow(bank, d)));
        p.getChildren().add(Kept.scope("head:window", () -> sectionHead("THE WINDOW", quiet("overnight borrowing from the central bank, on collateral"))));
        for (BankRules.Dial d : THE_WINDOW) p.getChildren().add(Kept.scope("rule:" + d.name(), () -> ruleRow(bank, d)));
        p.getChildren().add(Kept.scope("head:borrowers", () -> sectionHead("ON BORROWERS", quiet("households' cards and mortgages, and business credit"))));
        for (BankRules.Dial d : ON_BORROWERS) p.getChildren().add(Kept.scope("rule:" + d.name(), () -> ruleRow(bank, d)));
        CreditRules credit = bank.credit();
        for (CreditRules.Dial d : CreditRules.Dial.values()) {
            p.getChildren().add(Kept.scope("lending:" + d.name(), () -> lendingRow(credit, d)));
            if (d == CreditRules.Dial.CARD_MINIMUM) p.getChildren().add(Kept.scope("cardLine", () -> muted(CreditRulesPane.cardLine(ui.game))));
            if (d == CreditRules.Dial.AMORTIZATION) p.getChildren().add(Kept.scope("homeLine", () -> muted(CreditRulesPane.homeLine(ui.game))));
        }
    }

    /** WHERE THE BANK STANDS: its book and equity, its capital on the risk-weighted book against its minimum, and its leverage (Bank's getters). */
    HBox bankStands(Bank bank) {
        return statRow(
                Kept.scope("book", () -> stat("THE BANK'S BOOK", money(bank.exposure()), Palette.TEXT_HEAD, "its equity " + money(bank.equity()))),
                Kept.scope("capital", () -> stat("CAPITAL, RISK-WEIGHTED", ratioWords(bank.capitalRatio()), Palette.TEXT_HEAD,
                        "against the " + pct2(bank.capitalMinimum()) + " minimum")),
                Kept.scope("leverage", () -> stat("LEVERAGE", ratioWords(bank.leverageRatio()), bank.leverageBinds() ? Palette.WARN : Palette.TEXT_HEAD,
                        bank.leverageBinds() ? "binds: its own target " + pct2(bank.leverageTarget()) : "against the " + pct2(bank.leverageMinimum()) + " floor")));
    }

    /** A ratio the bank reports, as words: a dash while it has nothing on its books (Bank answers an unbounded one). */
    static String ratioWords(double ratio) { return ratio < 1e6 ? pct2(ratio) : "–"; }

    /** THE RULE THAT BINDS: the ratio on the measure that binds (Bank.bindingRatio()), its minimum and its target, in words. */
    HBox bindingAlarm(Bank bank) {
        boolean lev = bank.leverageBinds();
        Label big = figure(ratioWords(bank.bindingRatio()), Palette.SIZE_LEAD, Palette.WARN);
        Label what = words((lev ? "leverage" : "capital") + " is what holds lending back", Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(Palette.GAP, big, what);
        said.setAlignment(Pos.BASELINE_LEFT);
        Label how = muted("equity " + money(bank.equity()) + " on " + (lev ? money(bank.exposure()) + ", whatever it weighs: the floor is " : money(bank.getWeightedBook())
                + " of risk-weighted book: the minimum is ") + pct2(bank.bindingMinimum()) + ", the bank keeps " + pct2(bank.bindingTarget()) + " (its own target).");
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
        rows.add(ladder.build());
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
        VBox c = cardBody(ruleHead(lendingIcon(d), d.label, d.explanation, null), CreditRulesPane.ladder(rules, d, this::showPolicyMenu, PANEL_DIAL).build());
        c.setStyle(cardStyle(Palette.EDGE));
        return c;
    }

    /** The borrowers' rules' icons: the card's, then the home loan's. */
    static String lendingIcon(CreditRules.Dial d) {
        return d == CreditRules.Dial.CARD_RATE_CAP || d == CreditRules.Dial.CARD_MINIMUM ? Icons.BANKNOTE : Icons.HOMES;
    }

    /** A rule's head: its icon, its name, a chip when it binds, and what it does in a line under. */
    private Node ruleHead(String icon, String name, String says, String chip) {
        Label n = words(name, Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
        HBox top = Kept.row(Palette.GAP, Kept.scope("icon", () -> iconSquare(icon, chip == null ? Palette.MONEY : Palette.WARN, 24, 13)), n);
        if (chip != null) top.getChildren().add(Kept.scope("chip", () -> chip(chip, Palette.WARN)));
        top.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(2, top, muted(says));
    }

    /** P2: what the hub says when nothing is binding. */
    static final String NOTHING_BINDING_INFO = "Nothing is binding. Every lever has room to move, no sector is shut "
            + "out of credit, and no wage has run out of room to fall.";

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

    /** The four taxes last month, profit · sales · wage · property, as NationalAccounts booked them. */
    double[] taxesBooked() {
        NationalAccounts na = ui.game.getEconomyManager().getNationalAccounts();
        return new double[] {na.getTaxBusiness() + na.getTaxIndustrial(), na.getTaxSales(), na.getTaxWage(), na.getPropertyTax()};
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
    static final String CAVEAT_LINE = "Struck on this month's books; behaviour is not projected.";

    /** The policy a card previews at a thumb's value: everything staged, with the card's key at `v` - or exactly what is staged while the thumb rests where nothing of its own is staged (a parted every-tax dial at its current would otherwise preview setting the three to one). */
    TaxPolicy previewFor(String key, double v, double current, double step) {
        if (!isStaged(key) && !moved(v, current, step)) return stagedPolicy();
        return stagedPolicyWith(key, v);
    }

    /* ------------------------------ THE PAGE: Policy › Taxes (UX23) ------------------------------ */

    /** The Taxes area's sub-pages, each a door from the page: who pays, the fuel duty and the capital gains (the port dues' is PORT_DUES_PAGE). */
    static final String WHO_PAYS_PAGE = "Who pays", FUEL_PAGE = "Fuel duty", GAINS_PAGE = "Capital gains";

    /** What is kept open on Taxes while the game runs (openLines): the three income rates unlinked into a dial each. */
    static final String UNLINKED = "taxes:unlinked";

    /** The smallest share of its scale a bar is drawn at: a part under it would be a stub the eye takes for a fault, so it is not drawn and its figure says what it is. */
    static final double MIN_BAR_SHARE = .02;

    /** How wide a dial is drawn in the panel, its effects stacked under it (the panel is Frame.PANEL_WIDTH wide, less the frame's room and a card's). */
    static final double PANEL_DIAL = 400;

    /** The four taxes' icons, profit to property (Icons.ofTax). */
    static final String[] WHO_ICONS = {Icons.ofTax("profit"), Icons.ofTax("sales"), Icons.ofTax("wage"), Icons.ofTax("property")};

    /** A dial card laid for the room the page has: in the panel the effects stack under the dial, in the wide sheet they stand beside it. */
    VBox dialIn(DialCard card) { return ui.narrowNow() ? dialCard(card, PANEL_DIAL, true) : dialCard(card, 520, false); }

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

    /** The one page of Taxes: the take, the budget and the payslip; the refund, if any sector is in one; the take by tax; the rates; the other duties. */
    void taxesPage(VBox page) {
        TaxPolicy live = policy();
        page.getChildren().add(Kept.scope("head", () -> takeHead(live)));
        HBox alarm = Kept.scope("refund", this::refundAlarm);
        if (alarm != null) page.getChildren().add(alarm);
        HBox none = Kept.scope("nothing", this::nothingToTax);
        if (none != null) page.getChildren().add(none);
        page.getChildren().add(Kept.scope("take", this::takeByTax));
        page.getChildren().add(Kept.scope("rates", () -> ratesSection(live)));
        page.getChildren().add(Kept.scope("duties", () -> dutiesSection(live)));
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
        String slip = premiums.isEmpty() ? "the wage tax; no premium is set" : "the wage tax and " + String.join(", ", premiums);
        return statRow(
                Kept.scope("take", () -> stat("THE TAKE", money(all), Palette.TEXT_HEAD, "a month · " + share)),
                Kept.scope("budget", () -> stat("THE BUDGET", signedTight(budget.before(), false), budget.before() < 0 ? Palette.BAD : Palette.GOOD, "a month, after every promise")),
                Kept.scope("payslip", () -> stat("OFF A PAYSLIP", pct2(live.payslipShare(null)), Palette.TEXT_HEAD, slip)));
    }

    /** The sectors in refund on the sales tax, the deepest first. */
    List<Sector> inRefund() {
        SalesTaxLedger vat = ui.game.getEconomyManager().getSalesTaxLedger();
        List<Sector> out = new ArrayList<>();
        for (Sector s : ui.game.getSectors().all()) if (vat.isInRefund(s.key())) out.add(s);
        out.sort((a, b) -> Double.compare(vat.getNet(a.key()), vat.getNet(b.key())));
        return out;
    }

    /** The alarm: what the city refunded on the sales tax, who it went to, and the way to Who pays on Sales. Null when no sector is in refund. */
    HBox refundAlarm() {
        SalesTaxLedger vat = ui.game.getEconomyManager().getSalesTaxLedger();
        List<Sector> owed = inRefund();
        if (owed.isEmpty()) return null;
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < Math.min(2, owed.size()); i++) {
            names.append(i == 0 ? "" : ", ").append(owed.get(i).label()).append(" ").append(money(vat.getNet(owed.get(i).key())));
        }
        if (owed.size() > 2) names.append(" and ").append(owed.size() - 2).append(" more");
        Label big = figure(money(vat.totalRefunded()), Palette.SIZE_LEAD, Palette.WARN);
        Label what = words("refunded on sales tax", Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(Palette.GAP, big, what);
        said.setAlignment(Pos.BASELINE_LEFT);
        VBox text = Kept.column(2, said, muted(owed.size() == 1 ? "1 sector's credit beat what it owes: " + names
                : owed.size() + " sectors' credit beat what they owe: " + names));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        Node door = Kept.scope("door", () -> doorPill("Who pays ›", Icons.ofTax("sales"), Palette.MONEY, () -> openWhoPays("Sales")));
        HBox row = Kept.row(10, Kept.scope("icon", () -> iconSquare(Icons.ofTax("sales"), Palette.WARN, 30, 16)), text, door);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-padding: 8 12 8 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + " " + Palette.EDGE + " "
                + Palette.EDGE + " " + Palette.WARN + "; -fx-border-width: 1 1 1 3;");
        return row;
    }

    /** The sectors with nothing to tax, as one muted line and a door to Profit's rows (the books Who pays on Profit reads). Null when every sector paid. */
    HBox nothingToTax() {
        int n = 0;
        boolean noIncome = true;
        for (Sector s : ui.game.getSectors().all()) {
            SectorBooks.SectorMonth m = ui.game.getSectorBooks().get(s);
            if (Math.abs(m.tax()) >= .0005) continue;
            n++;
            noIncome &= m.preTaxIncome() <= 0;
        }
        if (n == 0) return null;
        Label said = words(n + (n == 1 ? " sector paid no profit tax: " : " sectors paid no profit tax: ")
                + (noIncome ? "none made a pre-tax income this month" : "they had nothing to be taxed on"), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox line = Kept.row(8, Kept.scope("icon", () -> iconSquare(Icons.ofTax("profit"), Palette.TEXT_MUTED, 20, 11)), said,
                Kept.scope("door", () -> link("Profit ›", () -> openWhoPays("Profit"))));
        line.setAlignment(Pos.CENTER_LEFT);
        line.setStyle("-fx-padding: 0 4 0 4;");
        return line;
    }

    /** The take's (i). */
    static final String TAKE_INFO = "Last month, by tax. Each has a rate of its own, and three of the four a "
            + "move off it by sector or by band; the fourth is charged on what things "
            + "are worth rather than on anything anybody earned. A part opens who pays that tax.";

    /** THE TAKE, LAST MONTH: the four taxes as one bar, each part with its figure and share under it, each a door to Who pays on that tax. */
    VBox takeByTax() {
        double[] booked = taxesBooked();
        double all = 0;
        for (double v : booked) all += Math.max(0, v);
        VBox box = Kept.column(6);
        box.getChildren().add(Kept.scope("head", () -> sectionHead("THE TAKE, LAST MONTH", TAKE_INFO, quiet("each part opens who pays that tax"))));
        final double total = all;
        String[] names = {"profit", "sales, net", "wage", "property"};
        List<Segment> parts = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            final String tax = TAX_NAMES[i];
            // A part under the smallest share is not drawn, whatever it raised: its words are in the legend.
            double shown = total > 0 && Math.max(0, booked[i]) / total >= MIN_BAR_SHARE ? Math.max(0, booked[i]) : 0;
            parts.add(new Segment(shown, TAX_RAMP[i], false, null, null, tax + " tax " + money(booked[i]) + " · opens who pays it", () -> openWhoPays(tax)));
        }
        Node[] cells = new Node[4];
        for (int i = 0; i < 4; i++) {
            final int at = i;
            cells[i] = Kept.scope("leg:" + TAX_NAMES[i], () -> {
                HBox top = Kept.row(6, iconSquare(Icons.ofTax(TAX_NAMES[at]), TAX_RAMP[at], 20, 11), figure(money(booked[at]), Palette.SIZE_BODY + 1, Palette.TEXT_HEAD));
                top.setAlignment(Pos.CENTER_LEFT);
                VBox cell = Kept.column(2, top, muted(names[at] + (total > 0 ? " · " + pct0(Math.max(0, booked[at]) / total) : "")));
                cell.setMinWidth(0);
                cell.setPrefWidth(10);
                HBox.setHgrow(cell, Priority.ALWAYS);
                Kept.give(cell.cursorProperty(), javafx.scene.Cursor.HAND);
                Kept.give(cell.onMouseClickedProperty(), e -> openWhoPays(TAX_NAMES[at]));
                return cell;
            });
        }
        HBox legend = Kept.row(6, cells);
        VBox card = card(total > 0 ? segmentBar(parts, total, List.of(), 0, 14) : muted("no tax was collected last month"), legend);
        box.getChildren().add(card);
        return box;
    }

    /** THE RATES: the three income taxes as one dial, or a dial each once unlinked; property apart, with Farmland's relief under it. */
    VBox ratesSection(TaxPolicy live) {
        VBox box = Kept.column(8);
        box.getChildren().add(Kept.scope("head", () -> sectionHead("THE RATES", null, quiet(CAVEAT_LINE))));
        boolean parted = live.incomeRatesSplit();
        boolean apart = parted || openLines.contains(UNLINKED);
        if (!apart) {
            box.getChildren().add(Kept.scope(EVERY_TAX, () -> togetherCard(live)));
        } else {
            for (String which : new String[] {"Profit", "Sales", "Wage"}) {
                box.getChildren().add(Kept.scope("base:" + which, () -> baseCard(which, live)));
            }
            box.getChildren().add(Kept.scope("link", () -> parted
                    ? muted("The three have parted. Set them to one number to link them again.")
                    : link("Link the three ›", this::linkIncome)));
        }
        box.getChildren().add(Kept.scope("base:Property", () -> baseCard("Property", live)));
        VBox farm = Kept.scope("farmland", () -> farmlandCard(live));
        if (farm != null) box.getChildren().add(farm);
        return box;
    }

    /** The three income rates as one dial, with the three as chips, and the way to a dial each. */
    VBox togetherCard(TaxPolicy live) {
        Lever lever = new Lever(EVERY_TAX, "Income taxes, together", live.getIncomeTaxRate(), 0, TaxPolicy.MAX_INCOME_TAX,
                STEP_INCOME, Money::pct2, live::setIncomeTaxRate);
        Ladder ladder = ladderOf(lever).stepReads(PolicyScreen::stepWord);
        String[] names = {"Profit", "Sales", "Wage"};
        double[] rates = {live.getProfitTaxRate(), live.getSalesTaxRate(), live.getWageTaxRate()};
        FlowPane three = chips(chip(names[0] + " " + pct2(rates[0]), Palette.TEXT_LABEL, icon(Icons.ofTax(names[0]), Palette.TEXT_LABEL, 12)),
                chip(names[1] + " " + pct2(rates[1]), Palette.TEXT_LABEL, icon(Icons.ofTax(names[1]), Palette.TEXT_LABEL, 12)),
                chip(names[2] + " " + pct2(rates[2]), Palette.TEXT_LABEL, icon(Icons.ofTax(names[2]), Palette.TEXT_LABEL, 12)));
        return dialIn(new DialCard(Icons.COIN, Palette.MONEY, "Income taxes, together", EVERY_TAX_INFO, null,
                "profit, sales and wage as one; a sector's own rate stays", List.of(three), ladder, staged(EVERY_TAX, live.getIncomeTaxRate()),
                everyTaxEffects(live), "Property is not on this dial.", PROPERTY_NOT + " " + CAVEAT,
                List.of(Kept.scope("unlink", () -> link("Unlink, set each ›", this::unlinkIncome)))));
    }

    /** The one dial parted into a dial each: what is staged on it goes to each of the three it would move. */
    void unlinkIncome() {
        openLines.add(UNLINKED);
        if (isStaged(EVERY_TAX)) {
            double v = staged(EVERY_TAX, 0);
            unstage(EVERY_TAX);
            TaxPolicy live = policy();
            double[] now = {live.getProfitTaxRate(), live.getSalesTaxRate(), live.getWageTaxRate()};
            String[] names = {"profit", "sales", "wage"};
            for (int i = 0; i < 3; i++) if (moved(v, now[i], STEP_INCOME)) stage(baseKey(names[i]), v);
        }
        showPolicyMenu();
    }

    /** A dial each brought back to the one; what was staged on the three is dropped, as the one dial starts from the city's rate. */
    void linkIncome() {
        openLines.remove(UNLINKED);
        for (String t : new String[] {"profit", "sales", "wage"}) unstage(baseKey(t));
        showPolicyMenu();
    }

    /** OTHER DUTIES: the fuel duty, the port dues and the capital gains, each a row with its figure that opens its own page. */
    VBox dutiesSection(TaxPolicy live) {
        VBox box = Kept.column(6);
        box.getChildren().add(Kept.scope("head", () -> sectionHead("OTHER DUTIES", null, quiet("each opens its own page"))));
        double litres = PolicyPreview.fuelLitres(ui.game), fuelTook = ui.game.getEconomyManager().getFuelDuty();
        double duty = live.getFuelDuty(), level = live.getExpectedLevel();
        box.getChildren().add(Kept.scope("fuel", () -> dutyRow("fuel duty", "Fuel duty", FUEL_PAGE,
                duty <= 0 ? "none" : unitPrice(duty * level) + " a litre",
                money(fuelTook) + " last month on " + shortNumber(litres) + " L of petrol at the pump")));
        double tonnes = PolicyPreview.portTonnes(ui.game), portTook = ui.game.getEconomyManager().getPortDues();
        double dues = live.getPortDues();
        box.getChildren().add(Kept.scope("port", () -> dutyRow("port dues", "Port dues", PORT_DUES_PAGE,
                dues <= 0 ? "none" : times(dues),
                tonnes > 0 ? money(portTook) + " last month on " + shortNumber(tonnes) + " t across the berths" : "no cargo crossed a berth last month")));
        double gains = live.getCapitalGainsInclusion();
        box.getChildren().add(Kept.scope("gains", () -> dutyRow("capital gains", "Capital gains", GAINS_PAGE, pct0(gains),
                "the share of a gain taxed, when shares are sold" + (Math.abs(gains - TaxPolicy.DEFAULT_CAPITAL_GAINS_INCLUSION) < 1e-9 ? " · the default" : ""))));
        return box;
    }

    /** One duty: its icon and name, the line under it, its figure at the right, the whole a door to its page. */
    VBox dutyRow(String tax, String name, String page, String value, String line) {
        Label arrow = Kept.label("›");
        arrow.setStyle(Palette.strong(Palette.SIZE_HEADING + 2, Palette.TEXT_MUTED));
        VBox text = Kept.column(2, words(name, Palette.SIZE_BODY + 1, Palette.TEXT_HEAD), muted(line));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = Kept.row(10, iconSquare(Icons.ofTax(tax), Palette.MONEY, 30, 16), text, figure(value, Palette.SIZE_BODY + 3, Palette.TEXT_HEAD), arrow);
        row.setAlignment(Pos.CENTER_LEFT);
        return doorCard(() -> open(TAXES, page), row);
    }

    /** The capital gains page: the inclusion dial, lifted out of the old Wage page, alone. */
    void gainsPage(VBox page) {
        TaxPolicy live = policy();
        page.getChildren().add(sectionHead("CAPITAL GAINS", null, quiet("the share of a gain taxed, at the holder's wage tax")));
        page.getChildren().add(Kept.scope("gainsInclusion", () -> gainsInclusionCard(live)));
    }

    /** Opens Who pays on a tax: the door that names the tax. */
    void openWhoPays(String tax) {
        whoTax = tax;
        open(TAXES, WHO_PAYS_PAGE);
    }

    /** P5: every tax at once, its (i). */
    static final String EVERY_TAX_INFO = "Moves all three rates to one number. A sector or wage band you've set apart "
            + "keeps its own offset on top of the new rate. While the three have parted, the dial's thumb sits on the "
            + "profit rate - what the save calls the income rate - with the three marked on its track, and its reading "
            + "says \"three rates\" until it is moved: an average of the three would be a rate nobody charges.";

    /* ------------------------------ FUEL (0.7.103) ------------------------------ */

    /** The staged key of the fuel duty dial (0.7.103, batch P4; Jerus's A7). */
    static final String FUEL_DUTY = "fuelDuty";

    /** One step of the fuel duty's ladder: a cent a litre at founding prices, in thousands. */
    static final double FUEL_DUTY_STEP = .00001;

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
                + shortNumber(litres) + " L of petrol at the pump")));
        page.getChildren().add(Kept.scope(FUEL_DUTY, () -> fuelDutyCard(live)));
    }

    /** The fuel duty's dial card: the duty a litre in today's money, what it would raise, the pump's litre and THE BUDGET. */
    VBox fuelDutyCard(TaxPolicy live) {
        double current = live.getFuelDuty(), level = live.getExpectedLevel();
        java.util.function.DoubleFunction<String> reads = v -> v <= 0 ? "none" : unitPrice(v * level) + " a litre";
        Lever lever = new Lever(FUEL_DUTY, "The fuel duty", current, 0, live.maxFuelDuty(), FUEL_DUTY_STEP, reads,
                live::setFuelDuty);
        Ladder ladder = ladderOf(lever);
        DoubleFunction<List<Effect>> effects = fuelDutyEffects(live);
        String status = current <= 0 ? "None: the pump's price is the grocers' and their sales tax."
                : "Set at " + unitPrice(current) + " a litre at founding prices, " + Formats.factor(level)
                  + " the prices people expect.";
        return dialIn(new DialCard(Icons.ofTax("fuel"), Palette.MONEY, "THE FUEL DUTY", FUEL_INFO, null, status, null, ladder,
                staged(FUEL_DUTY, current), effects, CAVEAT_LINE, FUEL_CAVEAT + " " + CAVEAT, null));
    }

    /** The fuel duty's effects at any value of its thumb (pure: the probe reads them): the duty a month, a litre at the pump, THE BUDGET. */
    DoubleFunction<List<Effect>> fuelDutyEffects(TaxPolicy live) {
        double current = live.getFuelDuty();
        return v -> {
            TaxPolicy after = previewFor(FUEL_DUTY, v, current, FUEL_DUTY_STEP);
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
                ? money(took) + " last month on " + shortNumber(tonnes) + " t across the berths"
                : "no cargo crossed a berth last month")));
        page.getChildren().add(Kept.scope(PORT_DUES, () -> portDuesCard(live)));
    }

    /** The port dues' dial card: the multiple of the default due, what the month's tonnes would pay, the handling charge a tonne by kind and THE BUDGET. */
    VBox portDuesCard(TaxPolicy live) {
        double current = live.getPortDues();
        java.util.function.DoubleFunction<String> reads = v -> v <= 0 ? "none" : times(v) + " the default due";
        Lever lever = new Lever(PORT_DUES, "The port dues", current, 0, TaxPolicy.MAX_PORT_DUES, PORT_DUES_STEP, reads,
                live::setPortDues);
        Ladder ladder = ladderOf(lever).marks(new double[] {TaxPolicy.DEFAULT_PORT_DUES}, new String[] {"the default"});
        DoubleFunction<List<Effect>> effects = portDuesEffects(live);
        String status = current <= 0 ? "None: cargo crosses the berths free of dues, and their cost falls on the treasury alone."
                : Math.abs(current - TaxPolicy.DEFAULT_PORT_DUES) <= 1e-9
                  ? "The default: a kind's dues recover its terminals' cost over its life at the city's borrowing rate."
                  : times(current) + " the default due a tonne: " + (current < TaxPolicy.DEFAULT_PORT_DUES
                        ? "short of recovering the berths' cost over their life." : "past recovering the berths' cost over their life.");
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

    /** P6. */
    static final String PROPERTY_NOT = "Property is not on this dial: it is charged on value rather than on income, "
            + "and this dial does not reach it.";

    DoubleFunction<List<Effect>> everyTaxEffects(TaxPolicy live) {
        PolicyPreview.TaxTake now = PolicyPreview.taxTake(ui.game, live);
        return v -> {
            TaxPolicy after = previewFor(EVERY_TAX, v, live.getIncomeTaxRate(), STEP_INCOME);
            PolicyPreview.TaxTake then = PolicyPreview.taxTake(ui.game, after);
            return List.of(
                    Effect.of("Profit tax, a month", now.profitTotal(), then.profitTotal(), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    Effect.of("Sales tax, net", now.salesTotal(), then.salesTotal(), PolicyScreen::amount).delta(PolicyScreen::moneyMove)
                            .info(SALES_SCALED),
                    Effect.of("Wage tax", now.wageTotal(), then.wageTotal(), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                    budgetEffect(after, stagedShare()));
        };
    }

    /* ---------------------------- PROFIT, SALES, WAGE, PROPERTY ---------------------------- */

    /** P8, the profit tax's head. */
    static final String PROFIT_INFO = "Charged on what each sector earned before tax. A sector that lost money "
            + "pays nothing, so this is the half of the city's revenue that falls "
            + "exactly when the city needs it most.";

    /** P4. */
    static final String LOSS_INFO = "A sector that lost money paid no profit tax at all, which is why the "
            + "first line falls in a bad month with nobody having touched a rate.";

    /** P10, the sales tax's head. */
    static final String SALES_INFO = "Charged on VALUE ADDED - what a sector sells, less the tax it already "
            + "paid on what it bought. A sector that only assembles somebody else's "
            + "parts pays on the assembly, which is why this raises money from a "
            + "chain without charging the same dollar twice.";

    /** P12, the wage tax's head. */
    static final String WAGE_INFO = "Taken off every payroll in the city before the household sees it. The "
            + "jobs are grouped by the education they need, which is the only "
            + "grouping the labour market itself uses.";

    /** P14, the property tax's head. */
    static final String PROPERTY_INFO = "Charged on what land and buildings are assessed at, whether or not the "
            + "owner earned anything. That is what makes it the steady half of the "
            + "city's revenue and the unpopular half.";

    /** P15. */
    static final String PROPERTY_STEP_INFO = "A twentieth of a point a step rather than the quarter the other three "
            + "get, because the same step is a very different change: a quarter point "
            + "on a rate of one is a quarter of the tax.";

    /** P11. */
    static final String REFUND_INFO = "\"In refund\" means a sector's credits on what it bought exceed the tax "
            + "on what it sold, so the city owes it rather than the other way round. "
            + "That is the mechanism working, not a fault - it happens to anybody "
            + "building stock or plant faster than they are selling.";

    /** P16. */
    static final String ROLL_INFO = "The power and water plants are the city's own and exempt. Raising what "
            + "land sells for raises what every existing owner is assessed at, so the "
            + "Land Office moves this line without anybody touching this rate.";

    /** The sales tax's preview, scaled (the spec's D11, B6). */
    static final String SALES_SCALED = "Scaled, not recomputed: each sector's net remittance moves by the ratio of its "
            + "new rate to its old. Exact while every sector's sales rate moves together - a move of the sales base with "
            + "no offset moved beside it - because its credits are what its suppliers charged it, at their own rates; "
            + "an estimate when only some move.";

    /** P7, a base rate's (i): what moves off it. */
    static String baseInfo(String offsets) {
        return offsets + " moves off this number, so this one dial moves every one of them "
                + "at once - and only them: the other two income taxes have rates of their "
                + "own. \"Every tax at once\", on the Everything page, sets all three.";
    }

    /** The accepted inclusion dial: the fraction of a net gain, at the holder's wage-tax rate. */
    VBox gainsInclusionCard(TaxPolicy live) {
        double current = live.getCapitalGainsInclusion();
        Lever lever = new Lever("gainsInclusion", "Capital gains inclusion", current, 0, 1, .05,
                PolicyScreen::pct0, live::setCapitalGainsInclusion);
        Ladder ladder = ladderOf(lever).marks(new double[] {TaxPolicy.DEFAULT_CAPITAL_GAINS_INCLUSION}, new String[] {"the default"});
        String info = "This share of realised net gains is taxed at the holder's wage-tax rate. Unused losses carry forward. "
                + "Acquisition cost follows the holder when a household changes shape. "
                + "Dividends credit the company's profit tax by integration.";
        return dialIn(new DialCard(Icons.ofTax("gains"), Palette.MONEY, "CAPITAL GAINS", info,
                pct0(current) + " included", "Collected when shares are sold.", null, ladder,
                staged("gainsInclusion", current), v -> List.of(), "Applied to future realisations.", info, null));
    }

    /** P9, the offsets' note. */
    static final String OFFSET_INFO = "A move is in POINTS off the tax's own rate, so a row left at zero is taxed "
            + "at exactly that rate and follows it wherever it goes. A wage, profit or sales offset is capped at "
            + String.format("%.0f", TaxPolicy.MAX_OFFSET * 100) + " points either way, a property offset at "
            + String.format("%.0f", TaxPolicy.MAX_PROPERTY_TAX * 100) + ": the property rate itself is held between 0 and "
            + String.format("%.0f", TaxPolicy.MAX_PROPERTY_TAX * 100) + "%, so no offset past that could move it.";

    /** A tax's base on a dial card: what it raises and THE BUDGET before and after (and, for profit, the bank at Retail's rate - B5). */
    VBox baseCard(String which, TaxPolicy live) {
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
        double step = property ? STEP_PROPERTY : STEP_INCOME;
        Lever lever = new Lever(key, "The " + which.toLowerCase() + " rate", current, 0,
                property ? TaxPolicy.MAX_PROPERTY_TAX : TaxPolicy.MAX_INCOME_TAX, step, Money::pct2, apply);
        Ladder ladder = ladderOf(lever).stepReads(PolicyScreen::stepWord);
        DoubleFunction<List<Effect>> effects = baseEffects(which, key, current, step, live);
        String status = switch (which) {
            case "Profit" -> "Moves every sector's profit tax, and only those.";
            case "Sales" -> "Moves every sector's sales tax, and only those.";
            case "Wage" -> "Moves every band's wage tax, and only those.";
            default -> "Billed " + String.format("%.4f%%", live.getMonthlyPropertyTaxRate() * 100)
                    + " of assessed value a month, on land and buildings, earning or not.";
        };
        String info = switch (which) {
            case "Profit" -> PROFIT_INFO + " " + LOSS_INFO + " " + baseInfo("Every sector's profit tax");
            case "Sales" -> SALES_INFO + " " + baseInfo("Every sector's sales tax");
            case "Wage" -> WAGE_INFO + " " + baseInfo("Every band's wage tax");
            default -> PROPERTY_INFO + " " + PROPERTY_STEP_INFO + " " + ROLL_INFO;
        };
        return dialIn(new DialCard(Icons.ofTax(which), Palette.MONEY,
                "THE " + which.toUpperCase() + " RATE", info, null, status, null, ladder, staged(key, current), effects,
                "Sales".equals(which) ? "Scaled: exact while every sector's sales rate moves together." : CAVEAT_LINE,
                ("Sales".equals(which) ? SALES_SCALED + " " : "") + CAVEAT, null));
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
    static final String BANK_INFO = "The commercial bank's profit is taxed at Retail's rate - a Commercial Bank is a "
            + "commercial building - so Retail's offset moves it, and it has no dial of its own. It pays in arrears: "
            + "the bill at the top of next month is struck on the month just closed, so this line is next month's, not "
            + "the one last month booked.";

    /** One payer of a tax: its row's key and lever (null: no dial - the bank), its icon and name, what it paid last month, what it is taxed on in words ("on $2.98B"; a sector in refund, its credit against what it owes), its rate now and staged, its offset, a chip (null: none), and its line of the take at the city's dials and the staged ones. */
    record Payer(String key, Lever lever, String svg, String name, double paid, String base,
                 double rateNow, double rateThen, double offset, String chip, double before, double after,
                 DoubleFunction<String> rate, DoubleFunction<String> offsetWords) { }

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
        DoubleFunction<String> propPts = o -> String.format("%+.2f pts", o * 100).replace('-', '−');
        if ("Wage".equals(which)) {
            for (WageBand band : WageBand.values()) {
                double payroll = em.payrollIn(band);
                double paid = now.wage(band);
                String key = "wage:" + band.name();
                Lever lever = new Lever(key, band.label() + ", wage", live.getWageOffset(band),
                        -TaxPolicy.MAX_OFFSET, TaxPolicy.MAX_OFFSET, STEP_INCOME, Money::pts, v -> live.setWageOffset(band, v));
                out.add(new Payer(key, lever, Icons.ofTax("wage"), band.label(), paid,
                        payroll > 0 ? "on " + money(payroll) + " of payroll" : "nobody holds these jobs",
                        live.effectiveWageRate(band), staged.effectiveWageRate(band), live.getWageOffset(band), null,
                        now.wage(band), then.wage(band), percent, Money::pts));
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
                    Lever lever = new Lever(key, s.label() + ", profit", live.getProfitOffset(s), -TaxPolicy.MAX_OFFSET,
                            TaxPolicy.MAX_OFFSET, STEP_INCOME, Money::pts, v -> live.setProfitOffset(s, v));
                    out.add(new Payer(key, lever, Icons.ofSector(s), s.label(), m.tax(),
                            bearing > 0 ? "on " + money(bearing) : "made nothing to be taxed on",
                            live.effectiveProfitRate(s), staged.effectiveProfitRate(s), live.getProfitOffset(s), null,
                            now.profit(sk), then.profit(sk), percent, Money::pts));
                }
                case "Sales" -> {
                    double sold = vat.getTaxableSales(sk);
                    double net = vat.getNet(sk);
                    boolean refund = vat.isInRefund(sk);
                    String key = "sales:" + sk;
                    Lever lever = new Lever(key, s.label() + ", sales", live.getSalesOffset(s), -TaxPolicy.MAX_OFFSET,
                            TaxPolicy.MAX_OFFSET, STEP_INCOME, Money::pts, v -> live.setSalesOffset(s, v));
                    out.add(new Payer(key, lever, Icons.ofSector(s), s.label(), net,
                            refund ? money(vat.getCredit(sk)) + " credit · " + money(vat.getPayable(sk)) + " owed"
                                   : sold > 0 ? "on " + money(sold) : "sold nothing taxable",
                            live.effectiveSalesRate(s), staged.effectiveSalesRate(s), live.getSalesOffset(s),
                            refund ? "in refund" : null, now.sales(sk), then.sales(sk), percent, Money::pts));
                }
                default -> {
                    double assessed = em.getAssessedValue(s);
                    String key = "prop:" + sk;
                    Lever lever = new Lever(key, s.label() + ", property", live.getPropertyOffset(s),
                            -TaxPolicy.MAX_PROPERTY_TAX, TaxPolicy.MAX_PROPERTY_TAX, STEP_PROPERTY, propPts,
                            v -> live.setPropertyOffset(s, v));
                    double paid = em.getPropertyTaxCharged(sk);
                    out.add(new Payer(key, lever, Icons.ofSector(s), s.label(), paid,
                            assessed > 0 ? "on " + money(assessed) + " assessed" : "owns nothing to assess",
                            live.effectivePropertyRate(s), staged.effectivePropertyRate(s), live.getPropertyOffset(s), null,
                            now.property(sk), then.property(sk), annual, propPts));
                }
            }
        }
        out.sort((x, y) -> Double.compare(y.paid(), x.paid()));
        if ("Profit".equals(which)) {
            out.add(new Payer("bank", null, Icons.BANK, "The bank", em.getBankTax(), "taxed at Retail's rate, in arrears",
                    live.effectiveProfitRate(ui.game.getSectors().retail()),
                    staged.effectiveProfitRate(ui.game.getSectors().retail()), 0, null, now.bank(), then.bank(),
                    percent, Money::pts));
        }
        return out;
    }

    /** Whether a payer paid nothing to speak of and is folded into one row (a sector in refund is not: it is owed). */
    static boolean paidNothing(Payer p) {
        return Math.abs(p.paid()) < .0005 && p.chip() == null && !"bank".equals(p.key());
    }

    /* ------------------------------ WHO PAYS (UX23) ------------------------------ */

    /** The tax Who pays shows, one of TAX_NAMES: set by the door that opens the page (homeOf's third word, a part of the take, the refund's button) and by the switch. */
    String whoTax = TAX_NAMES[0];

    /** The page: Who pays, in the panel. One method returns its Node, so a dock beside the panel can take it as it is. */
    void whoPaysPage(VBox page) { page.getChildren().add(Kept.scope("who", this::whoPays)); }

    /** Who pays, for the tax the door named: a switch of the four, what was paid, refunded and the net, the payers by what they pay, and the refunds apart. */
    VBox whoPays() {
        TaxPolicy live = policy();
        final String tax = whoTax;
        List<Payer> all = payersOf(tax, live);
        // Every payer's lever registered, open or not, so the tray can name and apply a move made on a row now shut.
        for (Payer p : all) if (p.lever() != null) policyLevers.put(p.lever().key(), p.lever());
        List<Payer> paying = new ArrayList<>(), refunds = new ArrayList<>(), zero = new ArrayList<>();
        double scale = 0, refundScale = 0;
        for (Payer p : all) {
            if (p.chip() != null) { refunds.add(p); refundScale = Math.max(refundScale, -p.paid()); }
            else if (paidNothing(p)) zero.add(p);
            else { paying.add(p); scale = Math.max(scale, p.paid()); }
        }
        VBox box = Kept.column(Palette.GAP);
        box.getChildren().add(Kept.scope("switch", () -> chipStrip(TAX_NAMES, WHO_ICONS, tax, Palette.SIZE_LABEL, this::chooseTax)));
        box.getChildren().add(Kept.scope("books", () -> booksOf(tax, live, paying.size(), refunds.size())));
        final double top = scale, refundTop = refundScale;
        box.getChildren().add(Kept.scope("payers", () -> {
            VBox list = card();
            list.setSpacing(2);
            for (Payer p : paying) addPayer(list, p, top, tax, false);
            if (!zero.isEmpty()) {
                String key = "zero:" + tax;
                boolean shown = openLines.contains(key);
                list.getChildren().add(Kept.scope("zeroFold", () -> {
                    // Kept (KP6, KP2b): the style set once, whole.
                    Label fold = words((shown ? "▾ " : "▸ ") + zero.size() + " paid nothing · their rates",
                            Palette.SIZE_LABEL + 1, Palette.TEXT_MUTED, " -fx-cursor: hand; -fx-padding: 6 6 6 6;");
                    Kept.give(fold.onMouseClickedProperty(), e -> { if (!openLines.remove(key)) openLines.add(key); showPolicyMenu(); });
                    return fold;
                }));
                if (shown) for (Payer p : zero) addPayer(list, p, top, tax, false);
            }
            return list;
        }));
        if (!refunds.isEmpty()) {
            box.getChildren().add(Kept.scope("refunds", () -> {
                VBox list = card();
                list.setSpacing(2);
                Label title = Kept.label("IN REFUND · " + refunds.size());
                title.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.BAD));
                Label says = words("its credit, against what it owes", Palette.SIZE_CAPTION, Palette.BAD);
                says.setAlignment(Pos.CENTER_RIGHT);
                HBox.setHgrow(says, Priority.ALWAYS);
                says.setMaxWidth(Double.MAX_VALUE);
                HBox head = Kept.row(8, title, Kept.scope("info", () -> infoButton(REFUND_INFO, true)), says);
                head.setAlignment(Pos.CENTER_LEFT);
                list.getChildren().add(head);
                for (Payer p : refunds) addPayer(list, p, refundTop, tax, true);
                return list;
            }));
        }
        box.getChildren().add(Kept.scope("foot", () -> muted("A row opens its own rate: a " + ("Wage".equals(tax) ? "band" : "sector") + " set apart keeps it when the dial moves.")));
        return box;
    }

    /** The switch pressed: the page, redrawn for another tax. What is staged stays, and the payers' dials register again. */
    void chooseTax(String tax) {
        whoTax = tax;
        showPolicyMenu();
    }

    /** PAID, REFUNDED and NET, which reconcile: the sales tax's by the ledger (what the sectors not in refund remitted, what the city paid back, and what was left), the others' the take as it was booked, with nothing refunded. */
    HBox booksOf(String tax, TaxPolicy live, int paying, int refunded) {
        boolean sales = "Sales".equals(tax);
        SalesTaxLedger vat = ui.game.getEconomyManager().getSalesTaxLedger();
        double booked = taxesBooked()[java.util.Arrays.asList(TAX_NAMES).indexOf(tax)];
        double in = sales ? vat.totalPaidIn() : booked, back = sales ? vat.totalRefunded() : 0, net = sales ? vat.getTotalRemitted() : booked;
        String unit = "Wage".equals(tax) ? (paying == 1 ? "band" : "bands") : (paying == 1 ? "sector" : "sectors");
        String rate = switch (tax) {
            case "Profit" -> pct2(live.getProfitTaxRate());
            case "Sales" -> pct2(live.getSalesTaxRate());
            case "Wage" -> pct2(live.getWageTaxRate());
            default -> pct2(live.getPropertyTaxRate()) + " a year";
        };
        return statRow(
                Kept.scope("paid", () -> stat("PAID", money(in), Palette.TEXT_HEAD, "by " + paying + " " + unit)),
                Kept.scope("refunded", () -> stat("REFUNDED", back > 0 ? money(back) : "none", back > 0 ? Palette.WARN : Palette.TEXT_MUTED,
                        back > 0 ? "to " + refunded + " in credit" : "nothing refunded")),
                Kept.scope("net", () -> stat("NET", money(net), Palette.TEXT_HEAD, "a month at " + rate)));
    }

    /** A payer's row, and its own dial under it while it is open. */
    void addPayer(VBox list, Payer p, double scale, String which, boolean refund) {
        String open = "payer:" + p.key();
        // Kept (KP6): a payer is a scope of its own, keyed by its key, so a row that moves up or down the ranking takes its nodes with it.
        Kept.scope(open, () -> {
            boolean shown = p.lever() != null && openLines.contains(open);
            list.getChildren().add(payerRow(p, scale, refund, shown, p.lever() == null ? null
                    : () -> { if (!openLines.remove(open)) openLines.add(open); showPolicyMenu(); }));
            if (shown) list.getChildren().add(offsetCard(p, which));
        });
    }

    /**
     * One payer: its tax's icon (a sector's own for a sector), its name with what it is taxed on under it ("on $2.98B", and its own move
     * off the rate where it has one), a bar on the page's scale (a stub is not drawn), its figure and its rate as a chip ("15.00% →
     * 16.00%" in the accent when staged). A refund draws in red, its figure negative and its chip "refund".
     */
    HBox payerRow(Payer p, double scale, boolean refund, boolean shown, Runnable toggle) {
        String tone = refund ? Palette.BAD : Palette.MONEY;
        HBox lead = Kept.row(8, iconSquare(p.svg(), tone, 24, 13));
        Label name = words(p.name(), Palette.SIZE_BODY, p.paid() == 0 ? Palette.TEXT_MUTED : Palette.TEXT_BODY);
        String under = p.base() + (Math.abs(p.offset()) > 1e-12 ? " · " + p.offsetWords().apply(p.offset()) : "");
        VBox named = Kept.column(0, name, words(under, Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        named.setMinWidth(0);
        named.setPrefWidth(150);
        named.setMaxWidth(170);
        lead.getChildren().add(named);
        lead.setAlignment(Pos.CENTER_LEFT);

        double size = Math.abs(p.paid());
        VBox bars = Kept.column(0, segmentBar(List.of(Segment.of(scale > 0 && size / scale >= MIN_BAR_SHARE ? size : 0, tone)), scale > 0 ? scale : 1,
                List.of(), 0, 8));
        bars.setAlignment(Pos.CENTER_LEFT);
        bars.setMinWidth(40);
        HBox.setHgrow(bars, Priority.ALWAYS);

        VBox paid = Kept.column(0, figure(money(p.paid()), Palette.SIZE_LABEL + 1, refund ? Palette.BAD : Palette.TEXT_HEAD));
        paid.setAlignment(Pos.CENTER_RIGHT);
        paid.setMinWidth(Region.USE_PREF_SIZE);

        boolean rateMoved = !p.rate().apply(p.rateNow()).equals(p.rate().apply(p.rateThen()));
        Label rateChip = refund ? chip("refund", Palette.BAD)
                : chip(rateMoved ? p.rate().apply(p.rateNow()) + " → " + p.rate().apply(p.rateThen()) : p.rate().apply(p.rateNow()),
                        rateMoved ? Palette.ACCENT : Palette.TEXT_LABEL);
        rateChip.setMinWidth(Region.USE_PREF_SIZE);

        HBox row = Kept.row(8, lead, bars, paid, rateChip);
        if (toggle != null) {
            row.getChildren().add(Kept.scope("caret", () -> {
                Label caret = Kept.label(shown ? "▾" : "▸");
                caret.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.ACCENT));
                caret.setMinWidth(Region.USE_PREF_SIZE);
                return caret;
            }));
        }
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(40);
        String rest = "-fx-padding: 4 6 4 6; -fx-background-radius: 6;"
                + " -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;";
        if (toggle != null) {
            // Kept (KP6): the look the pointer calls for is chosen from isHover() where it is set.
            String hand = rest + " -fx-cursor: hand;";
            String over = hand + " -fx-background-color: " + Palette.CONTROL + ";";
            row.setStyle(row.isHover() ? over : hand);
            Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(over));
            Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(hand));
            Kept.give(row.onMouseClickedProperty(), e -> toggle.run());
        } else {
            row.setStyle(rest);
        }
        return row;
    }

    /** The room round a card opened in place under its row (a payer's move, a kind of school's price): one object (KP2b), set where it is not that already (Pieces.vMargin), since setMargin asks the box for a layout whatever it is given. */
    private static final javafx.geometry.Insets OPENED_CARD_ROOM = new javafx.geometry.Insets(2, 0, 8, 34);

    /** A payer's own move, opened in place: its offset's dial, and that payer's tax and THE BUDGET before and after. */
    VBox offsetCard(Payer p, String which) {
        Lever lever = p.lever();
        Ladder ladder = ladderOf(lever).stepReads(PolicyScreen::stepWord);
        DoubleFunction<List<Effect>> effects = offsetEffects(p, which);
        VBox c = dialIn(new DialCard(p.svg(), Palette.MONEY, p.name().toUpperCase() + ": ITS MOVE OFF THE RATE",
                OFFSET_INFO, null, "Taxed at " + p.rate().apply(p.rateNow()) + " now.", null, ladder,
                staged(lever.key(), lever.current()), effects, CAVEAT_LINE,
                ("Sales".equals(which) ? SALES_SCALED + " " : "") + CAVEAT, null));
        Pieces.vMargin(c, OPENED_CARD_ROOM);
        return c;
    }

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
            out.add(Effect.of(p.name() + "'s " + which.toLowerCase() + " tax, a month", b, a, PolicyScreen::amount).delta(PolicyScreen::moneyMove));
            if ("Profit".equals(which) && Sectors.RETAIL.equals(sk)) {
                out.add(Effect.of("The bank, at Retail's rate, next month", now.bank(), then.bank(), PolicyScreen::amount)
                        .delta(PolicyScreen::moneyMove).info(BANK_INFO));
            }
            out.add(budgetEffect(after, stagedShare()));
            return out;
        };
    }

    /** P17. */
    static final String FARMLAND_INFO = "A field is worth what a developer would pay for it and grows what a "
            + "farmer can grow on it. Tax the first and you lose the second, which is "
            + "what happened to every market garden that was ever within a cart ride "
            + "of a growing town. Relieving the land half is what real jurisdictions "
            + "do; the cost is the tax you do not collect.";

    /** P19. */
    static final String FARMLAND_CAVEAT = "Exact against today's land price. What it actually decides is whether "
            + "the next field is worth sinking, which shows up years later.";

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
    VBox farmlandCard(TaxPolicy live) {
        Sector fields = ui.game.getSectors().byKey(Sectors.AGRICULTURE);
        if (fields == null) return null;
        double relief = live.getFarmlandRelief();
        double ground = ui.game.getEconomyManager().landValueOf(fields);
        Lever lever = new Lever("farmland", "Farmland relieved", relief, 0, 1, .05, PolicyScreen::pct0, live::setFarmlandRelief);
        Ladder ladder = ladderOf(lever).stepReads(PolicyScreen::stepWord);
        DoubleFunction<List<Effect>> effects = farmlandEffects(live);
        return dialIn(new DialCard(Icons.FARMS, Palette.MONEY, "FARMLAND, AND WHAT IT IS ASSESSED AT", FARMLAND_INFO,
                pct0(relief) + " relieved", ground > 0 ? "The ground under the fields " + money(ground) + " at today's land price."
                        : "Nothing under cultivation, so the dial costs nothing today. It decides "
                          + "whether a field sunk now survives the city reaching it.",
                null, ladder, staged("farmland", relief), effects, FARMLAND_CAVEAT, FARMLAND_CAVEAT + " " + CAVEAT, null));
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
    static final String FLOOR_INFO = "The least any job may pay. The ladder rests on the going rate - what an unskilled "
            + "post pays where there are exactly enough workers - and the floor lifts only the wages under it: under the "
            + "going rate it binds only in a glut, and over it it holds the bottom of the ladder up, the surplus leaving "
            + "rather than getting cheaper. The doctors, nurses and teachers the city pays out of its own treasury, and the "
            + "researchers in the posts its research grants buy, are paid above it, so it reaches them only if it is raised "
            + "past their pay. Wages walk to their new level over about a year rather than jumping, so a change made now is "
            + "a bill met slowly.";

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

    /** ...no band pinned, but some are paid the floor itself: how many, and that none is short of work at it. */
    static String paidTheFloorWords(double workers) {
        long n = Math.round(workers);
        return people(workers) + (n == 1 ? " worker is" : " workers are") + " paid the floor itself, and no skill level "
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
            case PRICES -> moneyFull(market.getMinimumWage()) + " at founding prices, lifted by the cost of living";
            case AVERAGE_WAGE -> pct0(market.getTieShare()) + " of the average wage, " + moneyFull(ui.game.getPopulationManager().getAverageWage());
            case NOTHING -> "a cash figure, fixed until moved: inflation wears it down";
        };
    }

    /** P24. */
    static final String FLOOR_CAVEAT = "Once wages have walked there, which takes about a year. Only the floor's own move "
            + "is counted: each wage's target at the floor as staged against its target now. The market's drift, where a "
            + "wage is still walking to its target, is drawn apart on the ladder, never folded into this. Nothing about "
            + "this preview knows who leaves or who arrives because of it - a "
            + "higher floor is a bill AND a reason for skilled people to come.";

    /** The dial's column takes this share of the page beside the gauges' column. */
    static final double FLOOR_DIAL_SHARE = .45;

    /** The dial's column is not let shrink under this: its 380 px dial, or its Apply bar (240 px and 170 and the gap between), and the card's padding. */
    static final double FLOOR_DIAL_LEAST = 450;

    /** What the study measured of a floor over the going rate, said under the dial while the floor it shows is over it. */
    static final String ABOVE_GOING_NOTE = "What a floor above the going rate cost, measured: raising it 20% at month 240 held unemployment 7 to 8 points "
            + "higher for twenty years and the city 10 to 24% smaller at month 480, with the median worker 20% better paid (four seeds, the wages study). "
            + "The surplus cannot be priced away, so it leaves.";

    /** The gauge against the going rate, behind its (i): what the three zones are, from FloorView's constants. */
    static final String GOING_INFO = "The floor against the going rate: what an unskilled post pays where there are exactly enough workers for it. Under "
            + pct0(FloorView.NEVER_UNDER) + " of it the floor never binds, since the market alone stops there; from " + pct0(FloorView.NEVER_UNDER) + " to "
            + pct0(FloorView.ALWAYS_OVER) + " it binds in a glut, when there are more workers than posts; over " + pct0(FloorView.ALWAYS_OVER)
            + " it binds even when hands are short, and the surplus of workers leaves rather than getting cheaper. The thin mark is what the unskilled job is paid now.";

    /** The first zone of the gauge against the going rate, named under it. */
    static final String ZONE_NEVER_WORDS = "under " + pct0(FloorView.NEVER_UNDER) + ": never binds (the market alone stops there)";

    /** ...the second. */
    static final String ZONE_GLUT_WORDS = pct0(FloorView.NEVER_UNDER).replace("%", "") + "–" + pct0(FloorView.ALWAYS_OVER) + ": binds in a glut";

    /** ...the third. */
    static final String ZONE_ALWAYS_WORDS = "over " + pct0(FloorView.ALWAYS_OVER) + ": binds even when hands are short";

    /** The gauge against the average wage, behind its (i). */
    static final String AVERAGE_INFO = "The floor over the average wage, the way minimum wages are compared across nations (the Kaitz index). The striped band is where "
            + "the middle eight in ten of the world file's nations sit; the thin marks are the lowest, Canada and the highest. A city whose posts are mostly "
            + "unskilled reads high, since its average wage is near the floor.";

    /** The card of what a full-time floor job pays for, behind its (i). */
    static final String JOB_PAYS_INFO = "A person working full time at the floor: what the payslip leaves of it, set against what one adult living alone pays for "
            + "rent, food and fees. Under 100% such workers cannot carry a home alone and share one.";

    /** ...the sentence under the cover figure. */
    static final String COVER_WORDS = "Under 100% such workers share a home.";

    /** The card of who is near the floor, behind its (i). */
    static final String NEAR_INFO = "The posts filled that pay the floor itself, and those that pay a little over it, which a rise in the floor reaches next: "
            + "by wage band below, and everyone else.";

    /** The card that ties the floor, behind its (i). */
    static final String TIE_INFO = "What the floor keeps pace with. Prices: the founding figure lifted by the cost of living, as it always was. The average wage: "
            + "the floor is struck each month at a share of what the city's workers are paid, held between " + pct0(LabourMarket.MIN_TIE_SHARE) + " and "
            + pct0(LabourMarket.MAX_TIE_SHARE) + ". Nothing: a cash figure that stays where it is set, which inflation wears down.";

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

    /** How far a line's names sit from each other along the line before one goes a row down, in pixels, and how many rows of names a line holds at most. */
    static final double LINE_NAME_GAP = 6;
    static final int LINE_ROWS = 3;

    /**
     * A line of a scale (UX23): a band of coloured zones (each named over it), ticks (each named under it, the names kept apart by rows), and
     * a knob at a value. A tick off the scale is held at its end and its name says so with a "›". It draws what it is told and computes none of
     * it: every position is a value of the model on the scale it is given, which the check reads back (tickX, knobX, zoneX).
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
                zoneBars.clear(); zoneNames.clear(); ticks.clear(); names.clear();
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
                    all.add(t);
                    all.add(n);
                }
                knobDot = null;
                knobLabel = null;
                if (!Double.isNaN(knob)) {
                    knobDot = new Region();
                    knobDot.setStyle("-fx-background-color: " + Palette.ACCENT + "; -fx-background-radius: 9; -fx-border-color: " + Palette.TEXT_HEAD + "; -fx-border-radius: 9;");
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
        double knobX() { return knobDot == null ? Double.NaN : knobDot.getLayoutX() + knobDot.getWidth() / 2; }
        double[] zoneX(int i) { Region z = zoneBars.get(i); return new double[] {z.getLayoutX(), z.getLayoutX() + z.getWidth()}; }

        private double top() { return (knobLabel != null ? ROW : 0) + (zones.isEmpty() ? 0 : ROW); }

        private int[] rows(double w) {
            int[] row = new int[marks.size()];
            double[] end = new double[LINE_ROWS];
            java.util.Arrays.fill(end, -1e9);
            for (int i = 0; i < marks.size(); i++) {
                double nw = names.get(i).prefWidth(-1);
                double left = Math.max(0, Math.min(w - nw, x(marks.get(i).at(), w) - nw / 2));
                int r = 0;
                while (r < LINE_ROWS - 1 && left < end[r] + LINE_NAME_GAP) r++;
                end[r] = left + nw;
                row[i] = r;
            }
            return row;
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
                n.resizeRelocate(a + 3, (knobLabel != null ? ROW : 0), Math.max(0, b - a - 3), ROW);
                n.setMaxWidth(Math.max(0, b - a - 3));
            }
            int[] row = rows(w);
            for (int i = 0; i < marks.size(); i++) {
                double tx = x(marks.get(i).at(), w);
                ticks.get(i).resizeRelocate(Math.round(tx) - 1, bandTop - 2, 2, BAND + 4);
                Label n = names.get(i);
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
    static final String LINE_NEVER = "never binds", LINE_GLUT = "binds in a glut", LINE_ALWAYS = "binds when hands are short";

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
                words("What every course pays against its cost, the ladder, goes to Education.", Palette.SIZE_LABEL, Palette.TEXT_MUTED),
                Kept.scope("door", () -> link("The ladder ›", () -> open(WAGES, LADDER_PAGE))));
        ladder.setAlignment(Pos.CENTER_LEFT);
        page.getChildren().add(ladder);
    }

    /** WHO THE FLOOR REACHES FIRST: the floor, its share of the going rate and who is paid it, then who sits within NEAR_FLOOR above it (FloorView's). */
    VBox reachHead(LabourMarket market, FloorView view) {
        String zone = switch (view.floorZone()) {
            case NEVER -> LINE_NEVER;
            case GLUT -> LINE_GLUT;
            case ALWAYS -> LINE_ALWAYS;
        };
        boolean nobody = Math.round(view.paidTotal()) < 1;
        HBox tiles = statRow(
                Kept.scope("floor", () -> stat("THE FLOOR", moneyFull(view.floor()), Palette.TEXT_HEAD, "a month · " + moneyFull(market.getMinimumWage()) + " at founding prices")),
                Kept.scope("going", () -> stat("OF THE GOING RATE", FORMAT.pct(view.floorOverGoing()), Palette.TEXT_HEAD, zone)),
                Kept.scope("paid", () -> stat("PAID THE FLOOR", people(view.paidTotal()), nobody ? Palette.TEXT_MUTED : Palette.WARN,
                        nobody ? "nobody: unskilled work goes for " + moneyFull(view.unskilledWage()) : "workers, " + FORMAT.pct(view.paidShare()) + " of the workforce")));
        Label big = figure(people(view.nearTotal()), Palette.SIZE_LEAD, Palette.WARN);
        Label what = words("are paid within " + pct0(LabourMarket.NEAR_FLOOR) + " above the floor", Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(Palette.GAP, big, what);
        said.setAlignment(Pos.BASELINE_LEFT);
        String share = FORMAT.pct(view.nearShare()) + " of the workforce";
        Label how = muted((nobody ? "Nobody is paid it, but " : people(view.paidTotal()) + " are paid it, and ") + share + " sits within "
                + pct0(LabourMarket.NEAR_FLOOR) + " above it: a floor raised past what they are paid reaches them first.");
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
     * always); the knob is the floor, the staged one while there is one. Nothing but FloorView's figures and its two thresholds.
     */
    Line wageLine(FloorView view, boolean moved) {
        double binds = FloorView.NEVER_UNDER * view.goingRate(), always = FloorView.ALWAYS_OVER * view.goingRate();
        List<Line.Mark> marks = new ArrayList<>();
        marks.add(new Line.Mark(view.costSum(), Palette.TEXT_MUTED, "adult alone " + moneyFull(view.costSum())));
        marks.add(new Line.Mark(binds, Palette.WARN, "binds from " + moneyFull(binds)));
        marks.add(new Line.Mark(view.unskilledWage(), Palette.GOOD, "unskilled " + moneyFull(view.unskilledWage())));
        marks.add(new Line.Mark(view.goingRate(), Palette.ACCENT_LIGHT, "going rate " + moneyFull(view.goingRate())));
        if (view.averageWage() > 0 && Double.isFinite(view.averageWage())) marks.add(new Line.Mark(view.averageWage(), Palette.PEOPLE, "average " + moneyFull(view.averageWage())));
        double far = always;
        for (Line.Mark m : marks) far = Math.max(far, m.at());
        double top = far * LINE_ROOM;
        List<Line.Zone> zones = List.of(new Line.Zone(0, binds, Palette.CONTROL, LINE_NEVER), new Line.Zone(binds, always, Palette.HOVER, LINE_GLUT),
                new Line.Zone(always, top, Palette.WARN + "33", LINE_ALWAYS));
        double knob = moved ? view.staged() : view.floor();
        Line line = Kept.of(Line.class, Line::new);
        line.getProperties().put("line", "floor");
        line.set(0, top, zones, marks, knob, "the floor " + moneyFull(knob), false, Double.NaN);
        return line;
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
                    "Striped: the middle band of the world file's nations, " + pct0(low.kaitz()) + " to " + pct0(high.kaitz()) + " of the average wage", null));
            parts.add(Segment.of(top - high.kaitz(), Palette.CONTROL));
        } else {
            parts.add(Segment.of(top, Palette.CONTROL));
        }
        List<Tick> ticks = new ArrayList<>();
        ticks.add(new Tick(view.floorOverAverage(), Palette.TEXT_HEAD, 3, FORMAT.pct(view.floorOverAverage()),
                "The floor: " + moneyFull(view.floor()) + " a month, " + FORMAT.pct(view.floorOverAverage()) + " of the average wage, " + moneyFull(view.averageWage())));
        if (moved) ticks.add(new Tick(view.stagedOverAverage(), Palette.ACCENT, 3, FORMAT.pct(view.stagedOverAverage()),
                "The floor as staged: " + moneyFull(view.staged()) + " a month, " + FORMAT.pct(view.stagedOverAverage()) + " of the average wage"));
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
                    n.name() + ": a minimum wage of " + pct0(n.kaitz()) + " of its average wage"));
        }
        VBox c = card(cardHead(Icons.POPULATION, Palette.PEOPLE, "AGAINST THE AVERAGE WAGE · " + FORMAT.pct(view.floorOverAverage()), AVERAGE_INFO, null),
                segmentBar(parts, top, apartNames(ticks, top), 0, 10));
        if (low != null) {
            c.getChildren().add(Kept.scope("striped", () -> muted("Striped: " + view.nationsInBand() + " of the " + view.nations().size()
                    + " nations in the world file, " + pct0(low.kaitz()) + "–" + pct0(high.kaitz()) + " (the OECD's figures)"
                    + (marked.isEmpty() ? "." : "; marked: " + String.join(", ", marked) + "."))));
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
        String[] names = {"rent", "food", "fees"};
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
            String said = "left over " + moneyFull(view.left());
            parts.add(new Segment(view.left(), Palette.GOOD, false, null, null, sentence(said) + " a month", null));
            key.add(Kept.scope("key:left", () -> keyOf(Palette.GOOD, said)));
        }
        // Short of the costs the take-home is a mark on the bar of them, instead of a part of it.
        List<Tick> ticks = view.left() < 0
                ? List.of(new Tick(view.takeHome(), Palette.TEXT_HEAD, 2, "take-home", "Take-home pay: " + moneyFull(view.takeHome()) + " a month"))
                : List.of();
        double cover = view.cover();
        boolean covers = cover >= 1;
        Label covered = figure("Covers " + FORMAT.pct(cover) + ".", Palette.SIZE_LABEL + 1, Double.isNaN(cover) ? Palette.TEXT_MUTED : covers ? Palette.GOOD : Palette.BAD);
        Label why = words(COVER_WORDS, Palette.SIZE_LABEL, covers || Double.isNaN(cover) ? Palette.TEXT_MUTED : Palette.BAD_SOFT);
        HBox.setHgrow(why, Priority.ALWAYS);
        why.setMaxWidth(Double.MAX_VALUE);
        HBox cover0 = Kept.row(Palette.GAP, covered, why);
        cover0.setAlignment(Pos.TOP_LEFT);
        VBox pays = cardBody(cardHead(Icons.BANKNOTE, Palette.MONEY, "WHAT A FULL-TIME MINIMUM JOB PAYS FOR", JOB_PAYS_INFO, null),
                words("Take-home " + moneyFull(view.takeHome()) + " a month (" + share1(view.payslipShare()) + " off the payslip) against one adult living alone, "
                        + moneyFull(view.costSum()) + ":", Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                segmentBar(parts, scale, ticks, 0, 18),
                flowOf(12, 2, key.toArray(new Node[0])),
                cover0);
        // Under the line the card turns red (UX23): the floor job does not cover one adult living alone.
        pays.setStyle(cardStyle(cover < 1 ? Palette.BAD : Palette.EDGE));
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
            case AVERAGE_WAGE -> "The average wage, at " + pct0(share);
            case NOTHING -> "Nothing";
        };
    }

    /** What a tie does, under its chip. */
    static String tieSays(LabourMarket.FloorTie tie) {
        return switch (tie) {
            case PRICES -> "It keeps what it buys (the default).";
            case AVERAGE_WAGE -> "It moves with what people are paid.";
            case NOTHING -> "A dollar figure, which inflation wears down as it does a real one.";
        };
    }

    /** What choosing a tie does now, in words, before it is applied. */
    String enteringWords(LabourMarket market, FloorView view, LabourMarket.FloorTie tie) {
        return switch (tie) {
            case AVERAGE_WAGE -> {
                String s = "Choosing it holds the floor at " + pct0(view.enteringShare()) + " of the average wage"
                        + (view.averageWage() > 0 ? ", " + moneyFull(view.averageWage()) + " now" : "");
                if (view.floorOverAverage() > LabourMarket.MAX_TIE_SHARE) s += "; the floor is " + FORMAT.pct(view.floorOverAverage()) + " of it now, so this lowers it";
                else if (view.floorOverAverage() < LabourMarket.MIN_TIE_SHARE) s += "; the floor is " + FORMAT.pct(view.floorOverAverage()) + " of it now, so this raises it";
                yield s + ".";
            }
            case NOTHING -> "Choosing it holds today's cash figure, " + moneyFull(view.floor()) + " a month, until you move it; inflation wears it down.";
            case PRICES -> "Choosing it lifts the founding figure, " + moneyFull(market.getMinimumWage()) + ", by the cost of living: the floor keeps what it buys.";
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
            VBox o = option(tieName(tie, share), tieSays(tie), tie == want, tie == now, () -> choose(FLOOR_TIE, now, tie));
            options[i] = o;
        }
        VBox c = card(cardHead(Icons.POLICY, Palette.MONEY, "TIE IT TO", TIE_INFO, null), Kept.column(Palette.GAP, options),
                words(want == now ? "The floor is " + floorTieWords(market) + "." : enteringWords(market, view, want), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        if (want != now) {
            double held = want == LabourMarket.FloorTie.AVERAGE_WAGE ? view.enteringShare() : view.tieShare();
            c.getChildren().add(Kept.scope("tieFoot", () -> tieFoot("Tie the floor to " + want.label()
                    + (want == LabourMarket.FloorTie.AVERAGE_WAGE ? ", at " + pct0(held) : ""), () -> ui.game.setFloorTie(want, held))));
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

    /* ===================================================================
       WAGES - the qualification ladder (WG3, including WS2)
       =================================================================== */

    /** The translated zero and common scale let a negative after-cost value extend left without changing Pieces. */
    record SchoolingBars(double zero, double scale, List<ScaleRow> rows) { }

    /** Pure drawing inputs, shared with SchoolingProbe: no course arithmetic belongs in a screen. */
    static SchoolingBars schoolingBars(SchoolingLadder.View view, PopulationManager people) {
        double least = 0, most = 0;
        for (SchoolingLadder.Row row : view.rows()) {
            least = Math.min(least, row.afterCost());
            most = Math.max(most, Math.max(row.paid(), Math.max(row.afterCost(), row.target())));
        }
        double zero = -least;
        List<ScaleRow> bars = new ArrayList<>();
        for (SchoolingLadder.Row row : view.rows()) {
            long posts = SchoolingLadder.posts(row, people);
            SchoolingLadder.Verdict verdict = view.verdict(row.qualification(), posts);
            String tone = posts <= 0 ? Palette.CONTROL_EDGE : Palette.MONEY;
            String afterTone = row.afterCost() < 0 ? Palette.WARN : Palette.GOOD;
            List<Run> runs = List.of(
                    Run.of(zero, row.paid(), tone).tip("Paid now: " + moneyFull(row.paid()) + " a month"),
                    Run.of(zero + Math.min(0, row.afterCost()), Math.abs(row.afterCost()), afterTone).outlined()
                            .tip("After cost: " + moneyFull(row.afterCost()) + " a level month"));
            List<Tick> walk = Math.abs(row.target() - row.paid()) > WALK_SHOWN * row.paid()
                    ? List.of(new Tick(zero + row.target(), Palette.TEXT_MUTED, 1, null,
                            "Where this job's wage is walking: " + moneyFull(row.target()) + "; no policy change staged"))
                    : List.of();
            bars.add(ScaleRow.of(row.label(), moneyFull(row.paid()) + " / " + moneyFull(row.afterCost()), runs)
                    .marks(walk));
            String cost = row.months() == 0 ? "no course" : row.months() + " months · family fees " + money(row.fees())
                    + " · wages forgone " + money(row.forgone());
            bars.add(ScaleRow.caption(people(posts) + " posts · "
                    + people(SchoolingLadder.holders(row, people)) + " holders · "
                    + cost + " · " + verdict.words(), null));
        }
        return new SchoolingBars(zero, Math.max(most - least, 1e-6) * 1.05, List.copyOf(bars));
    }

    void schoolingPage(VBox page) {
        Education schools = ui.game.getEducation();
        // The same call enrolment reads (REV-WG3), so the page and the intake cannot drift apart.
        SchoolingLadder.View view = schools.schoolingLadder(ui.game.getLabourMarket(), schoolingStage);
        String[] stages = java.util.Arrays.stream(AdultStage.values()).map(AdultStage::getLabel).toArray(String[]::new);
        page.getChildren().add(chipStrip(stages, schoolingStage.getLabel(), Palette.SIZE_LABEL, picked -> {
            for (AdultStage stage : AdultStage.values()) if (stage.getLabel().equals(picked)) schoolingStage = stage;
            showPolicyMenu();
        }));
        page.getChildren().add(sectionHead("THE QUALIFICATION LADDER",
                "Pay after cost is a whole path: every fee along it after subsidy, and nothing earned while it studies, valued at the dearer of the loan rate, "
                        + "the policy rate and a three percent annual floor (an estimate of a family's price of waiting). The wages forgone are what the step below earns meanwhile, "
                        + "so they are already in the gap between two bars, not taken off again. A licence follows the university years; each row's details show its own course's bill. "
                        + "A diploma's fees precede adult work; high-school enrollment keeps its coverage and affordability rule. Wages and fees stay at today's level, not a forecast.",
                quiet(view.workingMonths() + " expected working months left · money at " + FORMAT.pct(view.annualRate()) + " a year")));
        page.getChildren().add(muted("Solid: paid now. Outline: pay after cost. Faint tick: the wage's own walk. Figures: paid / after cost, a month."));
        SchoolingBars bars = schoolingBars(view, ui.game.getPopulationManager());
        page.getChildren().add(card(scaleRows(bars.rows(), bars.scale(), List.of(new Rule(bars.zero(), Palette.TEXT_MUTED,
                false, "zero", "Negative after-cost pay extends to the left of zero.", null)), 200, 230, 12)));
        page.getChildren().add(noteLine("Both adult stages may study; the shorter working life changes what a course is worth.",
                "Enrollment applies the same return curve to each stage's after-cost gain, then weights those decisions by the city's current adult-stage shares. "
                        + "Qualification pools are split pro rata, as in the households model; no adult stage means no applicants. "
                        + "Holder counts are the band's labour supply, or the recorded holders of a professional licence. "
                        + "The bars compare the selected stage's expected work left, not everybody's actual age. "
                        + "Steps can invert. A far-above verdict means the gain reaches full willingness on the model's curve; seats or affordability can still stop people.", 1100));
    }

    /** THE MINIMUM WAGE on its dial card: read in today's money, set in founding money (D6); the tie and who is paid it under the reading, the preview of the floor's own move beside the dial. */
    VBox floorCard(LabourMarket market, double floor, FloorView view, boolean moved) {
        double min = market.getMinSettable(), max = market.getMaxSettable(), step = (max - min) / 200;
        DoubleFunction<String> today = v -> moneyFull(market.cashAt(v));
        Ladder ladder = ownLadder("floor", floor, min, max, step, today).stepReads(v -> today.apply(v) + " a month");
        double want = staged("floor", floor);
        String info = FLOOR_INFO + " The floor is tied to " + market.getFloorTie().label() + ": " + floorTieWords(market)
                + ". The dial is set in founding money - " + moneyFull(floor) + " a month at founding "
                + "prices - and read in today's: the cost of living and the "
                + String.format("%+.0f%%", market.getMinimumWageAdjustment() * 100) + " nudge make it "
                + moneyFull(market.cashMinimumWage()) + ". One step is a two-hundredth of the dial's range.";
        List<Node> extras = new ArrayList<>();
        extras.add(Kept.scope("line", () -> wageLine(view, moved)));
        extras.add(Kept.scope("holds", () -> words(view.holdsWords(Money::moneyFull), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL)));
        if (view.tie() == LabourMarket.FloorTie.AVERAGE_WAGE) {
            extras.add(Kept.scope("moves", () -> muted("The dial moves the share: at " + moneyFull(view.staged()) + " the floor is "
                    + FORMAT.pct(view.stagedOverAverage()) + " of the average wage.")));
        }
        return dialCard(new DialCard(Icons.STAFF, Palette.MONEY, "THE MINIMUM WAGE", info,
                moneyFull(market.cashMinimumWage()) + " a month", sentence(floorTieWords(market)) + ".",
                extras, ladder, want, floorEffects(), "Once wages have walked there, about a year.", FLOOR_CAVEAT,
                applyFoot("floor", "Set the floor to " + moneyFull(market.cashAt(want)), () -> ui.game.setMinimumWage(want))),
                PANEL_DIAL, true);
    }

    /** The floor's effects at any value of its thumb (pure: the probe reads them): the floor's own move only, each from FloorView at that value. */
    DoubleFunction<List<Effect>> floorEffects() {
        double payroll = PolicyPreview.cityPayroll(ui.game);
        return v -> {
            FloorView at = FloorView.of(ui.game, v);
            return List.of(
                    Effect.of("The floor, in today's money", at.floor(), at.staged(), Money::moneyFull).delta(PolicyScreen::moneyMoveFull),
                    Effect.of("Workers lifted", 0, at.lifted(), x -> x > 0 ? people(x) + " · " + FORMAT.pct(at.liftedShare()) : "0")
                            .info("The people in the jobs whose wage heads for a different level at this floor: the wages under it. Everyone else's is unchanged."),
                    Effect.of("Their pay", at.liftedPayNow(), at.liftedPayThen(), x -> Double.isNaN(x) ? "—" : moneyFull(x))
                            .delta(PolicyScreen::moneyMoveFull),
                    Effect.of("The payroll, a month", at.payrollNow(), at.payrollThen(), PolicyScreen::amount)
                            .delta(PolicyScreen::moneyMove).info("The city's wage bill a month once wages have walked to the floor as staged, less what it is at the floor in force."),
                    Effect.of("Everyone above it", 0, 0, x -> "unchanged"),
                    Effect.of("The city's own payroll", payroll, PolicyPreview.cityPayrollAt(ui.game, v), PolicyScreen::amount)
                            .delta(PolicyScreen::moneyMove).info("The teachers, the doctors and nurses and the researchers in the posts its research grants buy."));
        };
    }

    /* =====================================================================
       MONEY - the policy rate

       THE DIAL IS THE PLAYER'S. The rule sits beside it saying what it would
       do and why, because a central bank is the most jargon-dense thing in
       this game and a number that moves without a reason on the screen is a
       number that punishes the player for not having read a textbook.

       Jerus picked this over an independent bank with a mandate: "the dial is
       yours, but the screen shows what a Taylor rule would do". Since 0.7.0
       the player can also hand the dial to the rule - the autopilot - and take
       it back.

       Where is the dial against the rule and inflation, and what does a move
       do to every rate in the city? THE RATE LINE (0.7.36): one scale with
       every rate on it as a named rule - inflation and the target, the dial,
       the rule, what savers are paid, what the city borrows at, prime and the
       world's - and a staged dial's rates as ghosts; under it what the city
       pays over the world, plain and real. Then three cards: THE DIAL, THE
       RULE, THE CENTRAL BANK. Then the prices.

       WILL PEOPLE BELIEVE IT (0.7.45; the UI spec's D5): since 0.7.42 what
       people expect prices to do is what the wages and every money constant
       follow, and how far they trust the bank decides what they expect. So
       the page asks that before it asks where the rate is: the rate line,
       then THE ANCHOR - expected inflation, the bank's credibility, how it
       moved and whether the rate leans against the miss - beside THE
       CURRENCY'S DRIFT, the credible part of expected inflation the currency
       slides at; then the three cards; then the prices, with the basket the
       index is struck on.
       ===================================================================== */

    /** The policy rates the dial's chips stage, in percent (0.7.2): the everyday range finely, the spiral's coarsely. */
    static final int[] DIAL_STEPS = { 0, 1, 2, 3, 5, 8, 10, 15, 20, 30, 50, 75, 100 };

    /** The advances ceiling's settings, in months of revenue (0.7.2), up to CentralBank.MAX_ADVANCES_CEILING. */
    static final int[] CEILING_STEPS = { 3, 6, 12, 24, 36 };

    /** The inflation targets the chips set at once, in percent (0.7.4): the everyday range, the ladder beside them reaching the rest. */
    static final int[] TARGET_STEPS = { 0, 1, 2, 3, 4, 5 };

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

    /** P28. */
    static final String OVER_INFO = "Hot money follows this difference in, and leaves the day it closes. "
            + "It is also what the bank prices every loan up from, so the whole city's credit moves with it. "
            + "Against what the city actually pays (2026-09-12), not against the dial: hot money reads the city's "
            + "rate and the bank's deposit rate.";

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

    void ratePage(VBox page) {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        double rate = market.getPolicyRate();
        double want = staged("policy", rate);
        boolean moved = isStaged("policy");

        page.getChildren().add(sectionHead("THE RATE LINE", rateInfo(), quiet(moved
                ? "the ghosts: at the staged dial, from next month" : "every rate in the city on one scale")));
        page.getChildren().add(card(Kept.scope("line", () -> rateLine(rate, want, moved)), row(
                Kept.scope("over", () -> rateCell("OVER THE WORLD", points(market.overTheWorld()), moved
                        ? "→ " + points(market.overTheWorldAt(want)) + " at the staged dial" : "the city's rate less " + (hasUsRate() ? "the US's " : "the world's ") + pct2(market.worldRate()), OVER_INFO)),
                Kept.scope("real", () -> rateCell("REAL, AGAINST THE WORLD", points(ui.game.realRateDifferential()),
                        "the dial less expected inflation, against " + (hasUsRate() ? "the US's rate less the US's inflation" : "the world's"), REAL_INFO)),
                Kept.scope("realDial", () -> rateCell("REAL, THE DIAL", points(ui.game.realPolicyRate()),
                        "the dial less the " + pct2(ui.game.getExpectedInflation()) + " people expect", REAL_DIAL_INFO)))));

        // Will people believe it (0.7.45): the anchor, and the level the real rate holds the currency at (XR1).
        // Kept (KP6): every card is a scope of its own; the dial's is keyed by the regime, since a peg draws another card.
        page.getChildren().add(split(Kept.scope("anchor", this::anchorCard), Kept.scope("gap", this::gapCard), 2.0 / 3));

        boolean peg = market.isTied();   // a peg, or the gold unless the rule aims at inflation (GD3)
        VBox dial = Kept.scope(peg ? "tiedDial" : "dial", () -> theDialCard(market, px, rate, want));
        VBox rule = Kept.scope("rule", () -> ruleCard(market, px));
        VBox bank = Kept.column(TILE_GAP, Kept.scope("holdings", () -> holdingsCard(market)), Kept.scope("ceiling", () -> ceilingCard()));
        page.getChildren().add(row(dial, rule, bank));

        page.getChildren().add(Kept.scope("prices", () -> pricesCard(px)));
        page.getChildren().add(fold("rate:history", "the price level and the policy rate, since founding", this::priceRateChart));
    }

    /**
     * Behind the PRICES strip's "details" (the spec's R4): City History's
     * price level (the index, left axis) and policy rate (percent, right
     * axis) on one small chart - no legend, so the key under it names them.
     * The rate reads to two places, as the dial does (History's percent has one,
     * which reads a 0.13% dial as 0.1%).
     */
    Node priceRateChart() {
        HistorySave h = ui.game.getHistorySave();
        if (h.months() < 2) return Kept.scope("short", () -> quiet("A line needs two months; come back next month."));
        // Kept (KP6): the chart is made once in its scope, told its data and its size at every draw.
        TimeChart chart = TimeChart.kept("policy:priceRate", ui.historyScreen, null, null, false);
        chart.setData(h.getMonth(), List.of(
                        new TimeChart.Line("priceIndex", "price level", Palette.MONEY_LIGHT, 0, h.aligned("priceIndex"),
                                v -> HistoryScreen.plotScale("index", v), v -> ui.historyScreen.fmtUnit("index", v), ""),
                        new TimeChart.Line("policyRate", "the policy rate", Palette.MONEY, 1, h.aligned("policyRate"),
                                v -> HistoryScreen.plotScale("percent", v), Money::pct2, ""),
                        // ...and what people expected (0.7.45), dashed: where the rate was aimed against.
                        new TimeChart.Line("expectedInflation", "expected inflation", Palette.TEXT_2, 1,
                                h.aligned("expectedInflation"), v -> HistoryScreen.plotScale("percent", v), Money::pct2, "")
                                .asDashed()),
                HistoryScreen.axisFor("index"), HistoryScreen.axisFor("percent"), false, false, null, List.of(),
                List.of(), List.of(), "no months recorded yet");
        chart.setSize(1100, 180);
        FlowPane key = flowOf(14, 4, keySwatch(Palette.MONEY_LIGHT, "the price level, founding = 1 (left)"),
                keySwatch(Palette.MONEY, "the policy rate (right)"),
                keySwatch(Palette.TEXT_2, "expected inflation, dashed (right; recorded since 0.7.42)"));
        return Kept.column(4, chart, key);
    }

    /** A cell under the rate line: its label, its figure, a line, and the paragraph behind an (i). */
    static VBox rateCell(String label, String value, String line, String info) {
        Label l = Kept.label(label);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        HBox head = Kept.row(Palette.GAP_TIGHT, l, infoButton(info, true));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(2, head, figure(value, Palette.SIZE_HEADING + 2, Palette.TEXT_HEAD), muted(line));
        c.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6;");
        return c;
    }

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

    /** THE RATE LINE: the dial as a bar, every other rate a named rule across it, on 0 to a quarter past the highest (never under 3%). */
    Node rateLine(double rate, double want, boolean moved) {
        List<RateMark> marks = rateMarks(rate, want, moved);
        double top = 0;
        for (RateMark m : marks) top = Math.max(top, m.at());
        double scale = Math.max(.03, top * 1.25);
        List<Rule> rules = new ArrayList<>();
        for (RateMark m : marks) rules.add(new Rule(m.at(), m.colour(), m.dashed(), m.name(), m.tip(), null));
        List<Run> runs = new ArrayList<>();
        runs.add(Run.of(0, rate, Palette.MONEY).tip("The policy rate " + pct2(rate)));
        if (moved) runs.add(Run.of(0, want, Palette.ACCENT).outlined().tip("Staged " + pct2(want)));
        List<ScaleRow> rows = List.of(ScaleRow.of("the dial", moved ? pct2(rate) + " → " + pct2(want) : pct2(rate), runs));
        VBox line = Kept.column(4, scaleRows(rows, scale, rules, 90, 140, 14));
        if (ui.game.getPriceIndex().hasRate() && ui.game.getPriceIndex().inflation() < 0) {
            line.getChildren().add(Kept.scope("falling", () -> muted("Prices are falling, " + signedPct1(ui.game.getPriceIndex().inflation())
                    + " a year: under the line's nothing, so not drawn on it.")));
        }
        return line;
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

    /**
     * THE DIAL (R5, R7): the ladder with the rule's rate marked on it, the
     * thirteen chips and "do what the rule says", whose hand it is in; what
     * a move does to the city's rate, the savers', prime and what households
     * spend - the savers' as the bank would choose them at the dial
     * (Bank.depositRateAt(), M7: the old page set a share of the dial
     * against the rate the bank had chosen, B12); and its own Apply, which
     * takes the dial from the rule (DebtManager.takeTheDial()).
     */
    VBox theDialCard(DebtManager market, PriceIndex px, double rate, double want) {
        if (market.isTied()) return tiedDialCard(market, rate);
        Bank bank = ui.game.getBank();
        Ladder ladder = ownLadder("policy", rate, DebtManager.MIN_POLICY_RATE, DebtManager.MAX_POLICY_RATE, .0005, Money::pct2);
        double advised = px.hasRate() ? market.advisedPolicyRate(px.ruleInflation()) : Double.NaN;
        if (Double.isFinite(advised)) ladder.marks(new double[] {advised}, new String[] {"rule"});
        FlowPane steps = Kept.flow(6, 6);
        for (int pct : DIAL_STEPS) {
            final double at = pct / 100.0;
            steps.getChildren().add(Kept.scope("step:" + pct, () -> stepChip(pct + "%", () -> {
                if (moved(at, rate, .0005)) stage("policy", at); else unstage("policy");
                showPolicyMenu();
            }, Math.abs(want - at) > 1e-9)));
        }
        if (Double.isFinite(advised) && Math.abs(advised - rate) > 1e-9) {
            steps.getChildren().add(Kept.scope("rule", () -> stepChip("do what the rule says", () -> { stage("policy", advised); showPolicyMenu(); }, true)));
        }
        boolean ruleHasIt = market.isAutopilot();
        HBox hand = Kept.row(8, words(ruleHasIt ? "In the rule's hand: it sets " + pct2(Double.isFinite(advised) ? advised : rate)
                        + " every month." : "In your hand." + (Double.isFinite(advised) ? " The rule would set " + pct2(advised) + "." : ""),
                Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                stepChip(ruleHasIt ? "take the dial back" : "hand the dial to the rule",
                        () -> { market.setAutopilot(!ruleHasIt); showPolicyMenu(); }, false), infoButton(HAND_INFO, true));
        hand.setAlignment(Pos.CENTER_LEFT);
        DoubleFunction<List<Effect>> effects = dialEffects(rate);
        return dialCard(new DialCard(Icons.BANK, Palette.MONEY, "THE DIAL", rateInfo(), pct2(rate),
                "The one number under every other rate in the city.", List.of(steps, hand), ladder, want, effects,
                "It reprices no bond already sold.", REPRICE_INFO,
                applyFoot("policy", "Set the policy rate to " + pct2(want), () -> market.takeTheDial(want))), 360, true);
    }

    /**
     * THE DIAL under a peg (XR2, star 5): tied to the anchor's rate (the US's for a peg to the US$; WN4b), so it offers
     * no chips and no Apply - the dial as the US's rate plus the spread in one
     * line, a door to where the spread is set (Policy › Money › The currency),
     * and the autopilot's toggle, which still decides whether the rule sets the
     * spread.
     */
    VBox tiedDialCard(DebtManager market, double rate) {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double tied = tiedNow(market, fx);
        boolean gold = fx.getRegime() == ForeignAccounts.Regime.GOLD;
        boolean ruleSetsSpread = market.isAutopilot() && market.getAim() != DebtManager.Aim.INFLATION;
        double spread = ruleSetsSpread ? tied - market.tieRate() : market.getPegSpread();
        boolean ruleHasIt = market.isAutopilot();
        HBox hand = Kept.row(8, words(ruleHasIt
                        ? "In the rule's hand: aiming at " + market.getAim().words.toLowerCase() + "."
                        : "In your hand: the spread is yours.", Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL),
                stepChip(ruleHasIt ? "take the dial back" : "hand the dial to the rule",
                        () -> { market.setAutopilot(!ruleHasIt); showPolicyMenu(); }, false), infoButton(HAND_INFO, true));
        hand.setAlignment(Pos.CENTER_LEFT);
        return card(cardHead(Icons.BANK, Palette.MONEY, "THE DIAL", rateInfo(), quiet("tied to " + tieOwner(fx) + " rate")),
                figure(pct2(rate), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                line("Tied to " + tieOwner(fx) + " rate under " + (gold ? "gold" : "the peg") + ": " + tiedWords(tied, spread, " plus ", " less ")
                        + (gold && ruleSetsSpread && market.getAim() == DebtManager.Aim.GOLD ? ". The rule sets the spread from the gold cover."
                                : ". Set the spread on Policy › Money › The currency."), null),
                doorPill("The currency · Policy", Icons.EXCHANGE, Palette.MONEY, () -> open(MONEY, CURRENCY_PAGE)),
                hand);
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

    /**
     * THE RULE (R6): what it aims at - the target, set at once by its chips
     * and its ladder (0.7.4: it moves no price this month, only what the rule
     * says) - and what it says at two targets, and inflation against the
     * target as a bar in its band; and since 0.7.52 how strictly it holds the
     * target, a ladder of five steps under the target's (strictPart()).
     */
    VBox ruleCard(DebtManager market, PriceIndex px) {
        return ruleCard(market, px, this::showPolicyMenu);
    }

    /**
     * ...with what a dial's setting does once it has applied (CBK1, 2026-11-26): the central bank's Policy page in the Bank tab draws this
     * card too, and a dial set there redraws that page and not this one. The card stages nothing - it sets at once - so `again` is all it needs.
     */
    VBox ruleCard(DebtManager market, PriceIndex px, Runnable again) {
        double target = market.getInflationTarget();
        double inflation = px.inflation();
        String[] targets = new String[TARGET_STEPS.length];
        for (int i = 0; i < TARGET_STEPS.length; i++) targets[i] = TARGET_STEPS[i] + "%";
        Node chips = chipStrip(targets, DebtManager.targetWords(target), Palette.SIZE_CAPTION, picked -> {
            market.setInflationTarget(Integer.parseInt(picked.replace("%", "")) / 100.0);
            again.run();
        });
        // Kept (KP6): a dial built outside a dial card is a scope of its own, keyed by its lever, so its slider is its own.
        VBox ladder = Kept.scope("target", () -> Ladder.of(DebtManager.MIN_INFLATION_TARGET, DebtManager.MAX_INFLATION_TARGET, TARGET_STEP,
                        DebtManager::targetWords)
                .current(target)
                .appliesAtOnce(v -> { market.setInflationTarget(halfPoint(v)); again.run(); })
                .wide(360).build());
        // Struck from the rule at both targets - DebtManager.ruleRate(inflation, target) - on this month's
        // inflation once there is a year of it, and on 5% as the example until there is.
        double core = px.ruleInflation();   // what the rule reads, less food, energy and the city's fees (ASH2)
        double example = px.hasRate() ? core : .05;
        double otherTarget = target > 1e-9 ? 0 : DebtManager.DEFAULT_INFLATION_TARGET;
        String reason = px.hasRate() ? market.adviceReason(core)
                : "There is not yet a year of prices to measure inflation against. The rule has nothing to say until there is.";
        // A point of target moves the rule's rate by 1 - TAYLOR_WEIGHT at any inflation since 0.7.42
        // (DebtManager.ruleRate(): the target lifts the neutral rate a point, and the gap it fights
        // TAYLOR_WEIGHT times over falls a point) - the UI spec's B8: it said TAYLOR_WEIGHT. Since 0.7.52
        // the weight is the strictness's, and a loose step's band moves with the target too - and since
        // 0.7.81 under the target a loose step is Standard's rule, so there it moves as Standard's does. At a
        // target nearer MIN_INFLATION_TARGET than a strict step's slack, the step's aim is held there, so a
        // point of target moves it less than a point (aimHeld): the sentence says from which target up it holds.
        DebtManager.Strictness how = market.getStrictness();
        double perPoint = 1 - how.weight;
        boolean aimHeld = how.slack < 0 && target + how.slack < DebtManager.MIN_INFLATION_TARGET;
        String whole = reason + " " + String.format(
                "%s At %s with inflation at %.1f%% it sets %.1f%%; at %s "
                + "it would set %.1f%%. A point more of target sets the rule's rate %s %s at any "
                + "inflation%s: it lifts the neutral rate a point, and the gap the rule fights %s times over falls "
                + "a point. On target it sets %s.",
                how.aim(target) < target ? "The rule aims prices under here." : "The rule aims prices here.",
                DebtManager.targetWords(target), example * 100, market.ruleRate(example) * 100,
                DebtManager.targetWords(otherTarget), market.ruleRate(example, otherTarget) * 100,
                pointsOf(Math.abs(perPoint)), perPoint < 0 ? "lower" : "higher",
                how.band() > 0 ? " past its band (inside it, a point higher; under the target "
                        + pointsOf(DebtManager.TAYLOR_WEIGHT - 1) + " lower, as Standard)"
                        : aimHeld ? " from a " + DebtManager.targetWords(DebtManager.MIN_INFLATION_TARGET - how.slack)
                                + " target up (under it, its aim is held at "
                                + DebtManager.targetWords(DebtManager.MIN_INFLATION_TARGET) + ")" : "",
                plain(how.weight),
                how == DebtManager.Strictness.STANDARD ? "the neutral rate, " + pct2(market.neutralRate())
                        : pct2(market.ruleRate(target)) + ", the neutral rate being " + pct2(market.neutralRate()));
        VBox c = card(cardHead(Icons.POLICY, Palette.MONEY, "THE RULE", whole, null),
                figure(DebtManager.targetWords(target) + " a year", Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                muted(how.aim(target) < target ? "the inflation target it aims under · set at once"
                        : "the inflation target it aims at · set at once"),
                line(firstWords(reason), reason));
        c.getChildren().add(cardLine("On target it sets", pct2(market.ruleRate(target)), null));
        if (px.hasRate()) {
            c.getChildren().addAll(Kept.scope("inflation", () -> {
                List<Node> lines = new ArrayList<>();
                double advised = market.advisedPolicyRate(core), ruleSays = market.ruleRate(core);
                lines.add(cardLine("What the rule would set", pct2(ruleSays), null));
                if (Math.abs(ruleSays - advised) > 1e-9) {
                    lines.add(Kept.scope("stops", () -> cardLine(ruleSays > advised ? "...but the dial stops at" : "...but the dial cannot go below",
                            pct2(advised), null)));
                }
                lines.add(cardLine("Inflation, year on year", signedPct1(inflation), null));
                lines.add(cardLine("...less food, energy and fees, what the rule reads", signedPct1(core), null));
                // The band reads what trust is judged on (0.7.45; the UI spec's D4): the year's rate smoothed,
                // a TOLERANCE either side of the target.
                Expectations e = ui.game.getExpectations();
                double smoothed = e.getSmoothedInflation();
                lines.add(cardLine("...smoothed over a year", signedPct1(smoothed), null));
                lines.add(bandBar(smoothed, target - Expectations.TOLERANCE, target, target + Expectations.TOLERANCE,
                        offTarget(e, target) ? Palette.WARN : Palette.MONEY, 0, 10, true,
                        "Inflation smoothed over a year, " + signedPct1(smoothed) + ", against the target "
                        + DebtManager.targetWords(target) + " and the point either side of it that trust counts as on target"));
                return lines;
            }));
        }
        c.getChildren().add(muted(String.format("at %s it sets %s · at %s %s", DebtManager.targetWords(target),
                pct2(market.ruleRate(example)), DebtManager.targetWords(otherTarget), pct2(market.ruleRate(example, otherTarget)))
                + (px.hasRate() ? "" : " (on 5% inflation, as an example)")));
        c.getChildren().addAll(chips, ladder, strictPart(market, again));
        return c;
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

    /**
     * HOW STRICT (0.7.52): Jerus's dial beside the target, its five steps on
     * a Ladder set at once like the target's, and under it what the bank
     * would aim at and what the rule would set at the step under the thumb
     * (PolicyPreview.ruleAt()), following it as it is dragged.
     */
    VBox strictPart(DebtManager market) {
        return strictPart(market, this::showPolicyMenu);
    }

    /** ...with what the dial does once it has applied (CBK1): ruleCard()'s `again`. */
    VBox strictPart(DebtManager market, Runnable again) {
        DebtManager.Strictness now = market.getStrictness();
        // The line under the dial says what the step under the thumb would do (KP2b): the thumb the dial shows - the held one when a month lands
        // under the player's hand, as a dial card's effects are drawn at Ladder.shown() - not the city's setting. So the dial is built first and
        // the line made after it; the drag reaches the line through this cell.
        Label[] says = new Label[1];
        Ladder dial = Ladder.of(0, DebtManager.Strictness.values().length - 1, 1, v -> strictAt(v).words)
                .current(now.ordinal())
                .stepReads(v -> "one setting")
                .onTrack(v -> says[0].setText(strictWords(PolicyPreview.ruleAt(ui.game, strictAt(v)))))
                .appliesAtOnce(v -> { market.setStrictness(strictAt(v)); again.run(); })
                .wide(360);
        VBox ladder = Kept.scope("strictness", () -> dial.build());
        says[0] = words(strictWords(PolicyPreview.ruleAt(ui.game, strictAt(dial.shown()))), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox head = Kept.row(Palette.GAP_TIGHT, muted("how strictly it holds it · set at once"), infoButton(strictInfo(), true));
        head.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(4, head, ladder, says[0]);
    }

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

    /** ...with what a dial's setting does once it has applied (CBK1): the card sets at once, as ruleCard()'s does, so the Bank tab's central bank page draws it too. */
    VBox holdingsCard(DebtManager market, Runnable again) {
        CentralBank cb = ui.game.getCentralBank();
        int settings = (int) Math.round(CentralBank.MAX_QE_SHARE * 10) + 1;
        String[] shares = new String[settings];
        for (int i = 0; i < settings; i++) shares[i] = (i * 10) + "%";
        Node chips = chipStrip(shares, Math.round(cb.getTargetShare() * 100) + "%", Palette.SIZE_CAPTION, picked -> {
            cb.setTargetShare(Integer.parseInt(picked.replace("%", "")) / 100.0);
            again.run();
        });
        Ladder ladder = Ladder.of(0, CentralBank.MAX_QE_SHARE, HOLDINGS_STEP, PolicyScreen::pct0)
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
        String shown = Money.nothing(gain) ? "no gain or loss"
                : (gain < 0 ? "a loss of " : "a gain of ") + money(Math.abs(gain));
        String tail = ", " + capitalFromTo(g.getBank().bindingRatio(), g.bankRatioAfterHoldingsMove(plan));
        return plan.centralBankBuys()
                ? "At the next press the commercial bank gives up " + money(plan.face()) + " of its paper to it: " + shown + " on what it carries" + tail
                : "At the next press the commercial bank takes " + money(plan.face()) + " of paper from it at the market: " + shown + " against what that paper is carried at" + tail;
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

    /** THE CENTRAL BANK's ceiling (R9): how far it will advance the treasury, set at once; the ceiling in money at another setting (M10); what is owed, red only when it binds (ceilingBound(): a verdict). */
    VBox ceilingCard() {
        return ceilingCard(this::showPolicyMenu);
    }

    /** ...with what a dial's setting does once it has applied (CBK1): the card sets at once, as ruleCard()'s does, so the Bank tab's central bank page draws it too. */
    VBox ceilingCard(Runnable again) {
        CentralBank cb = ui.game.getCentralBank();
        String[] months = new String[CEILING_STEPS.length];
        for (int i = 0; i < CEILING_STEPS.length; i++) months[i] = CEILING_STEPS[i] + " months";
        Node chips = chipStrip(months, Math.round(cb.getAdvancesCeilingMonths()) + " months", Palette.SIZE_CAPTION, picked -> {
            cb.setAdvancesCeilingMonths(Integer.parseInt(picked.replace(" months", "")));
            again.run();
        });
        Ladder ladder = Ladder.of(0, CentralBank.MAX_ADVANCES_CEILING, CEILING_STEP, PolicyScreen::monthsWords)
                .current(cb.getAdvancesCeilingMonths())
                .appliesAtOnce(v -> { cb.setAdvancesCeilingMonths(v); again.run(); });
        DoubleFunction<List<Effect>> effects = ceilingEffects();
        HBox owed = cardLine("The treasury owes it", money(cb.getAdvancesToTreasury()),
                cb.ceilingBound() ? Palette.BAD : Palette.TEXT_HEAD);
        return dialCard(new DialCard(Icons.BANKNOTE, Palette.MONEY, "THE CENTRAL BANK: HOW FAR IT ADVANCES THE TREASURY",
                CEILING_INFO, monthsWords(cb.getAdvancesCeilingMonths()) + " of revenue = " + money(cb.ceiling()),
                "set at once", List.of(owed, chips), ladder, cb.getAdvancesCeilingMonths(), effects, null, null, null), 360, true);
    }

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
       struck at; and (the drift of 0.7.45 until XR1) the level the real rate
       holds the currency at. Every figure a getter; the words pure, for the
       probe. */

    /** True when what trust is judged on - inflation smoothed over a year - is off the target by more than Expectations.TOLERANCE: the rate line's inflation tick and the rule's band go amber (the UI spec's D4). */
    static boolean offTarget(Expectations e, double target) { return Math.abs(e.missFrom(target)) > Expectations.TOLERANCE; }

    /** THE ANCHOR's (i): Expectations, in a player's words. */
    static final String ANCHOR_INFO = "What people expect prices to do decides what they do next. Wages are asked "
            + "for half on what people expect and half on what prices did; every fee, build cost and upkeep, the "
            + "price of land, the shelf's floor, the pension's wage base, the fare and the grants are struck each "
            + "month at the price level people expect. What they expect is a blend: your target, weighted by how far "
            + "they trust the bank, and inflation lately, weighted by the rest. Trust is won slowly while inflation, "
            + "smoothed over a year, sits on the target, and lost while it misses - unless the policy rate leans "
            + "against the miss: set at the rule's advice, a miss costs no trust at all, whatever caused it. The lean "
            + "is measured against what holding the target takes - the Standard rule's advice, however strict the "
            + "bank - so a looser bank loses trust as far as it falls short.";

    /** The struck level's (i). */
    static final String STRUCK_INFO = "Fees, build costs and upkeep, land, the shelf's floor, the pension's wage base, "
            + "the fare and the grants follow what people expect prices to be, not what they were. Each is its "
            + "founding figure times this level, struck at the top of every month.";

    /** THE CURRENCY'S LEVEL's (i). */
    static final String GAP_INFO = "A real rate over the world's brings money here and holds the currency dearer than "
            + "parity's trend; a real rate under the world's holds it cheaper, as far as markets believe the gap "
            + "will last - never past about a third either way. The level builds over a year or two and fades as the "
            + "gap closes. The rate is that level, the balance, the vault's cover and the market's own swing "
            + "together: Trade › The currency shows each month's part of it.";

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

    /**
     * THE ANCHOR (the UI spec's 2.2 item 2): what people expect; how far they
     * trust the bank, as a gauge from nothing to all with the least and the
     * most it can be; how trust moved this month and whether the rate leans
     * against the miss; what trust is judged on; and the level every money
     * constant is struck at. No verdict colour but the move, which is NEEDS
     * YOU's PRICES row.
     */
    VBox anchorCard() {
        AnchorWords w = anchorWords();
        List<Tick> ticks = List.of(
                new Tick(Expectations.KMIN, Palette.TEXT_MUTED, 2, trust(Expectations.KMIN) + " the least", null),
                new Tick(Expectations.KMAX, Palette.TEXT_MUTED, 2, trust(Expectations.KMAX) + " the most", null));
        SegmentBar gauge = segmentBar(List.of(new Segment(w.trust(), Palette.MONEY, false, null, null,
                "How far people trust the bank: " + trust(w.trust()), null)), 1, ticks, 0, 10);
        Label trustLabel = figure(w.trustWords(), Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        return card(cardHead(Icons.POLICY, Palette.MONEY, "THE ANCHOR", ANCHOR_INFO, null),
                figure(w.figure(), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                muted("the inflation people expect a year - wages and every money constant move on it"),
                trustLabel, gauge,
                chips(chip(w.move(), w.moveTone()), chip(w.lean(), Palette.TEXT_LABEL)),
                line(w.judged(), null),
                noteLine(w.struck(), w.struck() + ". " + STRUCK_INFO, 560));
    }

    /** The currency's level words, worked out without drawing them (pure: the probe reads them). */
    record GapWords(String figure, String line, String parity) { }

    GapWords gapWords() {
        Game g = ui.game;
        ForeignAccounts fx = g.getForeignAccounts();
        double gap = fx.getRealRateDifferential();
        String parityLine = String.format("it is %s (rent held to a third)", parityWords(fx.deviationFromParity()));
        if (fx.isPinned()) return new GapWords("Pinned: no gap", "the rate is held where it was pinned", parityLine);
        // gapLevelFor() is a log of the rate: below zero is a dearer D$, above a cheaper one.
        double level = Math.expm1(ForeignAccounts.gapLevelFor(gap));
        String figure = Math.abs(level) < 5e-4 ? "no gap"
                : String.format("holds it %.1f%% %s", Math.abs(level) * 100, level < 0 ? "dearer" : "cheaper");
        String line = String.format("the real rate is %s against the world's", points(gap));
        return new GapWords(figure, line, parityLine);
    }

    /** Where the currency stands against parity, in words: "25.9% weaker than parity", "25.2% stronger", "at parity". */
    static String parityWords(double deviation) {
        if (Math.abs(deviation) < .0005) return "at parity";
        return String.format("%.1f%% %s than parity", Math.abs(deviation) * 100, deviation > 0 ? "weaker" : "stronger");
    }

    /** THE CURRENCY'S LEVEL (XR1; the UI spec's 2.2 item 2 as the drift): where the real rate holds the D$ against parity's trend, the gap that does it, and where the rate stands against parity. */
    VBox gapCard() {
        GapWords w = gapWords();
        return card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE CURRENCY'S LEVEL", GAP_INFO, null),
                figure(w.figure(), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                line(w.line(), null),
                line(w.parity(), null),
                doorPill("The currency · Trade", Icons.EXCHANGE, Palette.MONEY, () -> ui.tradeScreen.open(TradeScreen.CURRENCY)));
    }

    /* ----------------------------- THE BASKET (0.7.45) ----------------------------- */

    /** The basket's colours in PriceIndex order: groceries through services, then new cars, petrol, lamp oil and home coal. */
    static final String[] BASKET_RAMP = {
        Palette.MONEY_DARK, Palette.MONEY, Palette.MONEY_LIGHT, Palette.RAMP_REST, Palette.TEXT_SPENT,
        Palette.BUSINESS_DARK, Palette.BUSINESS_LIGHT, Palette.BUILDING_DARK, Palette.BUILDING_LIGHT
    };

    /** One part of the basket: its name, its weight, its colour and what its key says. */
    record BasketPart(String name, double weight, String colour, String words) { }

    /**
     * The basket in force, part by part (pure: the probe reads them): each
     * component's weight (PriceIndex.getWeight()) and its own inflation over
     * the year off History's line for it (YearBook.componentInflation()) -
     * or, with less than a year of the line, its change since the line began.
     */
    List<BasketPart> basketParts() {
        PriceIndex px = ui.game.getPriceIndex();
        HistorySave h = ui.game.getHistorySave();
        List<BasketPart> out = new ArrayList<>();
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) {
            String name = PriceIndex.COMPONENT_NAMES[k];
            double w = px.getWeight(k);
            String share = Math.round(w * 100) + "%" + (k == PriceIndex.LUXURY && px.isLuxuryCapped()
                    ? ", capped at " + pct0(PriceIndex.LUXURY_WEIGHT_CAP) : "");
            double year = YearBook.componentInflation(h, k);
            String move;
            if (Double.isFinite(year)) {
                move = signedPct1(year) + " over the year";
            } else {
                int recorded = h.monthsRecorded(HistorySave.indexKey(k));
                double since = recorded >= 2 ? h.changeOver(HistorySave.indexKey(k), recorded - 1) : Double.NaN;
                List<Integer> months = h.getMonth();
                move = Double.isFinite(since) && !months.isEmpty()
                        ? signedPct1(since) + String.format(" since m%,d", months.get(months.size() - recorded))
                        : "recorded from this build on";
            }
            out.add(new BasketPart(name, w, BASKET_RAMP[k], name + " " + share + " · " + move));
        }
        return out;
    }

    /** What the PRICES card says of the basket in force: when it was struck, or that it is still to be. */
    String basketWords() {
        PriceIndex px = ui.game.getPriceIndex();
        if (!px.isBased()) return "no basket yet: it is fixed after " + PriceIndex.SETTLING_MONTHS + " months of real shopping";
        if (px.isLinkPending()) return "basket linked next month: the current basket opens where this save's left off";
        return String.format("a basket of m%,d", px.getLinkedMonth());
    }

    /** P30. */
    static final String SWING_INFO = "Prices here have more than doubled and come back at some point. "
            + "Wages, rents and every debt in the city were struck against "
            + "those levels as they passed, and the people who lived through "
            + "it did not get that back. Today's number does not show it.";
    /** P31, once the money has been reformed. */
    static final String REFORMED_INFO = "The index is measured against the city's first basket in founding money, "
            + "chained through every basket struck since, and stays comparable across reforms precisely because a "
            + "reform divides every base too.";

    /**
     * THE PRICES (R4): the index since founding; where it has been - the
     * dearest and the cheapest, on a bar, today marked (Jerus, 2026-09-14:
     * "something as well that stores the highest price index and lowest") -
     * once the two marks have parted; the world's; the money's name.
     */
    VBox pricesCard(PriceIndex px) {
        WorldEconomy world = ui.game.getWorldEconomy();
        Denomination unit = ui.game.getDenomination();
        String info = "Today's level is one sample of a path that moves: cities that finish near founding prices "
                + "can have been to three times them and back, and those are not the same place to live. "
                + (px.swing() >= 2 ? SWING_INFO + " " : "") + (unit.getReforms() > 0 ? REFORMED_INFO : "");
        VBox c = card(cardHead(Icons.COIN, Palette.MONEY, "PRICES", info,
                figure(String.format("%.3f", px.getIndex()) + "× founding", Palette.SIZE_HEADING + 2, Palette.TEXT_HEAD)),
                muted(basketWords()));
        if (px.swing() > 1.005) {
            List<Tick> ticks = List.of(
                    new Tick(px.getTrough(), Palette.TEXT_MUTED, 2, String.format("cheapest %.3f, m%,d", px.getTrough(), px.getTroughMonth()), null),
                    new Tick(px.getIndex(), Palette.MONEY, 3, null, "today " + String.format("%.3f", px.getIndex())),
                    new Tick(px.getPeak(), Palette.TEXT_MUTED, 2, String.format("dearest %.3f, m%,d", px.getPeak(), px.getPeakMonth()), null));
            c.getChildren().addAll(Kept.scope("swing", () -> List.<Node>of(
                    segmentBar(List.of(Segment.of(px.getIndex(), Palette.MONEY_LIGHT)), px.getPeak() * 1.1, ticks, 0, 8),
                    muted(String.format("swung %.2fx between its cheapest and its dearest", px.swing())))));
        } else {
            c.getChildren().add(Kept.scope("noRange", () -> muted("The dearest and the cheapest it has been are still today's: no range yet.")));
        }
        /*
         * THE BASKET (0.7.45): the weights it is struck on, one bar, each part
         * keyed with its own inflation over the year - so a player sees which
         * price is moving the index, and that a link re-weighs it.
         */
        if (px.isBased() && !px.isLinkPending()) {
            c.getChildren().addAll(Kept.scope("basket", () -> {
                List<BasketPart> parts = basketParts();
                List<Segment> segs = new ArrayList<>();
                FlowPane key = Kept.flow(14, 4);
                for (BasketPart p : parts) {
                    if (!(p.weight() > 0)) continue;
                    segs.add(new Segment(p.weight(), p.colour(), false, null, null, p.words(), null));
                    key.getChildren().add(Kept.scope("part:" + p.name(), () -> keySwatch(p.colour(), p.words())));
                }
                return List.<Node>of(words("THE BASKET", Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                        segmentBar(segs, 1, List.of(), 0, 12), key);
            }));
        }
        List<Node> lines = new ArrayList<>();
        // ...the US's where the dollar's prices follow its path (WN4, D29), the world's on the walk.
        if (world != null) lines.add(Kept.scope("world", () -> cardLine(world.isOnUsPath() ? "The US's, likewise" : "The world's, likewise",
                String.format("%.3f", world.getPriceLevel()), null)));
        if (unit.getReforms() > 0) {
            lines.addAll(Kept.scope("reformed", () -> List.<Node>of(
                    cardLine("The money is the", unit.name(ui.game.getCurrency()), null),
                    cardLine("...one of which is", String.format("%,.0f founding", unit.getUnit()), null))));
        }
        c.getChildren().addAll(lines);
        return c;
    }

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
    private String curRate(double rate) { return Money.write(fxRate(rate)); }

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
        Label choice = choiceChip(name, lit, pick);
        FlowPane head = flowOf(6, 4, choice);
        if (inForce) head.getChildren().add(Kept.scope("inForce", () -> chip("in force", Palette.MONEY)));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox col = Kept.column(6, head, words(says, Palette.SIZE_LABEL, lit ? Palette.TEXT_BODY : Palette.TEXT_MUTED));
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
    private HBox stepper(String key, double now, double step, double lo, double hi, String down, String up) {
        double want = staged(key, now);
        HBox row = Kept.row(6,
                stepChip("− " + down, () -> restage(key, now, want - step, step, lo, hi), false),
                stepChip("+ " + up, () -> restage(key, now, want + step, step, lo, hi), false));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A stepped value staged on the grid of its steps from what it is now, held between its limits, or put back when it is where it started. */
    private void restage(String key, double now, double to, double step, double lo, double hi) {
        double next = snapped(Math.max(lo, Math.min(hi, to)), now, step);
        if (moved(next, now, step)) stage(key, next); else unstage(key);
        showPolicyMenu();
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
            Pieces.ActionButton go = actionButton(Icons.TICK, Palette.MONEY, ACTION_INLINE,
                    new Press(Look.GO, label, null), () -> {
                        apply.run();
                        for (String k : keys) unstage(k);
                        again.run();
                    });
            go.setMinWidth(240);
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
            case FLOAT -> "Floating: the " + sym() + " is where the market puts it, " + curRate(fx.getRate()) + " per "
                    + Currency.FOREIGN_SYMBOL + ". The vault does nothing to hold it.";
            case LEAN -> "Leaning against falls: the float's rate, a fall damped by the vault's sales while it has "
                    + "dollars to sell.";
            case BAND -> "In a band of " + curRate(fx.bandStrongEdge()) + " to " + curRate(fx.bandWeakEdge()) + " per "
                    + Currency.FOREIGN_SYMBOL + ": free inside it, the vault holding its edges.";
            // The peg is in its anchor's money (WN4b); under a peg to another money than the US$ the D$ per US$ it holds this month follows.
            case PEG -> "Pegged at " + curRate(fx.getPegPerAnchor()) + " per " + anchorMark(fx.getPegAnchor())
                    + (fx.getPegAnchor() == 0 ? "" : ", " + curRate(fx.getPegRate()) + " per " + Currency.FOREIGN_SYMBOL + " this month")
                    + ": the vault pays what holding it takes.";
            case GOLD -> "On gold at " + mintWords(fx.getMintPrice()) + " an ounce: the rate is held between " + curRate(fx.goldStrongEdge()) + " and "
                    + curRate(fx.goldWeakEdge()) + " per " + Currency.FOREIGN_SYMBOL + " (the gold points), the vault's gold covering the money.";
        };
    }

    /** What entering a regime does, today (pure): a peg pegs at the rate of the day, a band centres on it. */
    String regimeEntering(ForeignAccounts fx, ForeignAccounts.Regime r) {
        return switch (r) {
            case FLOAT -> "Floating: the vault stops selling dollars against a fall, and the " + sym() + " goes where the market takes it.";
            case LEAN -> "Leaning: the vault sells dollars against a fall again, as the city did before there were regimes.";
            case BAND -> "Entering the band centres it on today's rate, " + curRate(fx.getRate()) + ", flat, "
                    + share1(ForeignAccounts.BAND_WIDTH) + " either side. Its centre, slope and width are yours to set "
                    + "once it is in force.";
            // ...in the money the peg is kept in, staged or kept (WN4b): the US$'s is today's text.
            case PEG -> "Entering the peg pegs the " + sym() + " at today's rate, " + curRate(rateIn(fx, stagedAnchor(fx))) + " per "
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
    String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want) { return thinVaultWords(fx, want, sym()); }

    /** ...with the city's money's mark handed in (pure: the harness reads it without a window). */
    static String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want, String sym) {
        if (want != ForeignAccounts.Regime.PEG && want != ForeignAccounts.Regime.BAND) return null;
        String what = want == ForeignAccounts.Regime.PEG ? "a peg" : "a band";
        if (fx.getGdpTrailing() <= 0 || fx.monthlyImports() <= 0) {
            return "The city has not traded a month yet, so nothing says what holding the " + sym + " will cost. " + cap(what)
                    + " chosen now is held with the vault's " + usd(fx.getReservesUsd()) + ", and the vault pays what holding it takes every month.";
        }
        double months = fx.monthsHoldingGap(ForeignAccounts.BREAK_GAP);
        if (!(months < ForeignAccounts.THIN_HOLD_MONTHS)) return null;
        String sits = "Held against the " + sym + " sitting " + pct0(ForeignAccounts.BREAK_GAP) + " weaker (where doubt starts to break a peg), ";
        String floor = "its floor (" + usd(fx.vaultFloorUsd()) + ", " + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports)";
        return "A thin vault for " + what + ". " + sits + (months > 0
                // At the most: monthsHoldingGap() leaves out the thin cover's premium, which only adds pressure (CurrencyRegimeCheck 18: 26.8 projected, 20 held).
                ? "the vault's " + usd(fx.getReservesUsd()) + " would reach " + floor + ": " + floorWords(months) + " at the most. It goes ahead if applied."
                : "the vault's " + usd(fx.getReservesUsd()) + " is already at or under " + floor + ". It goes ahead if applied.");
    }

    /** A word with its first letter capital (pure). */
    private static String cap(String word) { return Character.toUpperCase(word.charAt(0)) + word.substring(1); }

    /** The chip row's Apply button: what pressing it does. */
    private String regimeApplies(ForeignAccounts fx, ForeignAccounts.Regime r) {
        return switch (r) {
            case FLOAT -> "Float the " + sym();
            case LEAN -> "Lean against falls";
            case BAND -> "Hold the " + sym() + " in a band around " + curRate(fx.getRate());
            case PEG -> stagedAnchor(fx) == 0 ? "Peg the " + sym() + " at " + curRate(fx.getRate())
                    : "Peg the " + sym() + " to " + ForeignAccounts.MONEY_NAME[stagedAnchor(fx)] + " at "
                    + curRate(rateIn(fx, stagedAnchor(fx))) + " per " + anchorMark(stagedAnchor(fx));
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
                + " that month; the float's rule had it at " + curRate(fx.getLastBreakShadow()) + ".";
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
                + usd(fx.vaultFloorUsd()) + "), or sooner by chance as the gap passes " + pct0(ForeignAccounts.BREAK_GAP)
                + ": this month's chance " + share1(fx.getLastHazard()) + ". If it broke today the " + sym() + " would land at about "
                + curRate(fx.breakLanding()) + ": the shadow rate, and " + pct0(ForeignAccounts.OVERSHOOT)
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
        VBox shadow = fxCell("THE SHADOW RATE", curRate(fx.getShadowRate()),
                "where the float would be, " + curGap(gap, "the peg"),
                "The rate the float's rule puts the " + sym() + " at, run beside the peg every month. Its gap from the peg is the "
                        + "pressure on it: the vault pays to hold it, and past " + pct0(ForeignAccounts.BREAK_GAP)
                        + " doubt itself starts to break the peg.");
        double doubtUsd = fx.toUsd(ui.game.getCapitalFlows().getDoubtDeparted());
        VBox dealt;
        if (fx.getDefenceUsd() > 0) {
            dealt = Kept.scope("paid", () -> fxCell("THIS MONTH THE VAULT PAID", usd(fx.getDefenceUsd()), "to hold " + curRate(held)
                    + (doubtUsd > 0 ? "; " + usd(doubtUsd) + " of hot money left on doubt, which weakens the shadow" : ""), null));
        } else if (fx.getEdgeBoughtUsd() > 0) {
            dealt = Kept.scope("bought", () -> fxCell("THIS MONTH THE VAULT BOUGHT", usd(fx.getEdgeBoughtUsd()), "at the peg, paid by "
                    + fx.getEdgeOwedPayer().words.toLowerCase() + " at the top of next month", null));
        } else {
            dealt = Kept.scope("dealt", () -> fxCell("THIS MONTH THE VAULT DEALT", "nothing", "the float's rule and the peg were in step", null));
        }
        VBox vault = fxCell("THE VAULT", coverMonths(fx.importCover()), "of imports (" + usd(fx.getReservesUsd()) + ")", null);
        VBox pace = fxCell("AT THIS PACE", floorWords(ui.game.getMonthsToFloor()),
                Double.isInfinite(ui.game.getMonthsToFloor()) ? "the vault is not falling: it sold nothing at the last reprice"
                        : "the floor is " + usd(fx.vaultFloorUsd()) + ", " + curMonths(ForeignAccounts.VAULT_FLOOR) + " of imports",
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
            note.getChildren().add(line("If chosen, the " + sym() + " is pegged at today's rate, " + curRate(rateIn(fx, to)) + " per "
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
        double held = fx.getPegRate(), peg = fx.getPegPerAnchor(), want = staged(XR_PEG, peg), step = peg * PEG_STEP;
        String per = kept == 0 ? "" : " per " + anchorMark(kept);
        HBox big;
        if (reanchor) {
            // A re-peg to another money staged: the steps wait, so the two are never staged together.
            big = Kept.row(8, figure(curRate(want), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                    words("per " + anchorMark(kept), Palette.SIZE_BODY, Palette.TEXT_LABEL));
        } else {
            big = Kept.row(8, figure(curRate(want), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                    words("per " + anchorMark(kept), Palette.SIZE_BODY, Palette.TEXT_LABEL),
                    // Kept (KP6): the steps come and go with a re-peg staged, so they are a scope of their own, and the cards under them keep their nodes.
                    Kept.scope("steps", () -> stepper(XR_PEG, peg, step, step, Double.MAX_VALUE, pct0(PEG_STEP) + " · revalue", pct0(PEG_STEP) + " · devalue")));
        }
        big.setAlignment(Pos.CENTER_LEFT);
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE PEG", pegInfo(),
                quiet("a higher rate is a weaker " + sym())));
        c.getChildren().addAll(anchorPicker(fx, true));
        c.getChildren().add(big);
        if (kept != 0) {
            c.getChildren().add(Kept.scope("today", () -> muted("Today " + curRate(held) + " per " + Currency.FOREIGN_SYMBOL + ", "
                    + ForeignAccounts.MONEY_NAME[kept] + " at " + Currency.FOREIGN_SYMBOL + fxRate(fx.getMoneyUsd(kept)) + ": the " + sym()
                    + " moves against the " + Currency.FOREIGN_SYMBOL + " as " + ForeignAccounts.MONEY_NAME[kept] + " does.")));
        }
        double rePeg = to == 0 ? held : held * fx.getMoneyUsd(to);
        if (reanchor) {
            c.getChildren().add(Kept.scope("restaged", () -> muted("Staged: re-peg to " + ForeignAccounts.MONEY_NAME[to] + " at today's rate, "
                    + curRate(rePeg) + " per " + anchorMark(to) + "; the " + sym() + " stays at " + curRate(held) + " per "
                    + Currency.FOREIGN_SYMBOL + " this month and follows " + ForeignAccounts.MONEY_NAME[to] + " from the next.")));
        } else if (isStaged(XR_PEG)) {
            c.getChildren().add(Kept.scope("staged", () -> muted("Staged: " + (want > peg ? "devalue" : "revalue") + " to " + curRate(want) + per + " from "
                    + curRate(peg) + per + ". The rate follows at the next reprice.")));
        }
        c.getChildren().add(row(pegCells(fx, held)));
        c.getChildren().add(line(pegBreakWords(fx), null));
        String broke = breakLine(fx);
        if (broke != null) c.getChildren().add(Kept.scope("broke", () -> muted(broke)));
        c.getChildren().add(Kept.scope("charts", this::pegCharts));
        if (reanchor) {
            c.getChildren().addAll(currencyFoot("Re-peg to " + ForeignAccounts.MONEY_NAME[to] + " at " + curRate(rePeg) + " per " + anchorMark(to),
                    () -> ui.game.setPegAnchor(WorldMoneys.EIGHT.get(to)), XR_ANCHOR, XR_PEG));
        } else {
            c.getChildren().addAll(currencyFoot((want > peg ? "Devalue" : "Revalue") + " the peg to " + curRate(want) + per,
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
                curLine("fxRate", "the rate", Palette.MONEY, curTail(h.aligned("fxRate"), from), v -> curRate(v)),
                curLine("fxShadow", "the shadow rate", Palette.MONEY_LIGHT, curTail(h.aligned("fxShadow"), from),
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
                    + curRate(fx.getRate()) + ", past the weak edge. The band is still the regime.";
        }
        if (fx.getDefenceUsd() > 0) {
            return "This month the rate touched the weak edge: the vault sold " + usd(fx.getDefenceUsd()) + " to hold it.";
        }
        if (fx.getEdgeBoughtUsd() > 0) {
            return "This month the rate touched the strong edge: the vault bought " + usd(fx.getEdgeBoughtUsd())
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
                    line("If chosen, the band centres on today's rate, " + curRate(fx.getRate()) + ", flat, "
                            + share1(ForeignAccounts.BAND_WIDTH) + " either side. This card then shows its centre, slope "
                            + "and width with steps, the two edges and where the rate has been inside them.", null));
        }
        double centre = fx.getBandCentre(), slope = fx.getBandSlope(), width = fx.getBandWidth();
        double wc = staged(XR_CENTRE, centre), ws = staged(XR_SLOPE, slope), ww = staged(XR_WIDTH, width);
        VBox cCentre = fxCell("CENTRE", curRate(wc), "per " + Currency.FOREIGN_SYMBOL + (isStaged(XR_CENTRE) ? " · staged" : ""), null);
        cCentre.getChildren().add(stepper(XR_CENTRE, centre, centre * CENTRE_STEP, centre * CENTRE_STEP, Double.MAX_VALUE,
                pct0(CENTRE_STEP), pct0(CENTRE_STEP)));
        VBox cSlope = fxCell("SLOPE", signedPct1(ws) + " a year", "the centre crawls" + (isStaged(XR_SLOPE) ? " · staged" : ""), null);
        cSlope.getChildren().add(stepper(XR_SLOPE, slope, SLOPE_STEP, -ForeignAccounts.MAX_BAND_SLOPE,
                ForeignAccounts.MAX_BAND_SLOPE, pointsOf(SLOPE_STEP * 100), pointsOf(SLOPE_STEP * 100)));
        VBox cWidth = fxCell("WIDTH", "±" + share1(ww), "either side of the centre" + (isStaged(XR_WIDTH) ? " · staged" : ""), null);
        cWidth.getChildren().add(stepper(XR_WIDTH, width, WIDTH_STEP, 0, ForeignAccounts.MAX_BAND_WIDTH,
                pointsOf(WIDTH_STEP * 100), pointsOf(WIDTH_STEP * 100)));
        VBox weak = fxCell("THE WEAK EDGE", curRate(fx.bandWeakEdge()), "the vault sells " + Currency.FOREIGN_SYMBOL + " here", null);
        VBox strong = fxCell("THE STRONG EDGE", curRate(fx.bandStrongEdge()), "the vault buys " + Currency.FOREIGN_SYMBOL + " here", null);
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "THE BAND", bandInfo(), quiet("a higher rate is a weaker " + sym())),
                row(cCentre, cSlope, cWidth, weak, strong));
        if (isStaged(XR_CENTRE) || isStaged(XR_SLOPE) || isStaged(XR_WIDTH)) {
            c.getChildren().add(Kept.scope("staged", () -> muted("The edges above are the band now; the staged settings take hold at the next reprice.")));
        }
        c.getChildren().add(line(bandMonthWords(fx), null));
        c.getChildren().add(line("The shadow rate, where the float would be, " + curRate(fx.getShadowRate()) + ", sits "
                + curGap(fx.currencyGap(), "the centre") + ".", null));
        c.getChildren().add(Kept.scope("chart", () -> bandChart(fx)));
        c.getChildren().addAll(currencyFoot("Set the band at " + curRate(wc) + ", ±" + share1(ww) + ", " + signedPct1(ws) + " a year",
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
                curLine("fxRate", "the rate", Palette.MONEY, curTail(h.aligned("fxRate"), from), v -> curRate(v)),
                curLine("fxShadow", "the shadow rate", Palette.MONEY_LIGHT, curTail(h.aligned("fxShadow"), from),
                        v -> curRate(v)).asDashed(),
                curLine("bandWeak", "the weak edge now", Palette.TEXT_LABEL, curFlat(n, fx.bandWeakEdge()), v -> curRate(v)).asDashed(),
                curLine("bandStrong", "the strong edge now", Palette.TEXT_LABEL, curFlat(n, fx.bandStrongEdge()),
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

    /** A mint price with the money's mark, to the four places the mint strikes at: "$20.6718" (pure). */
    private String mintWords(double price) {
        return Double.isFinite(price) ? Money.write(String.format("%,.4f", price)) : "no price";
    }

    /** Gold's price this month, US$ an ounce, as Trade says it: "US$20.67 an ounce" (pure). */
    private static String goldPriceWords(ForeignAccounts fx) {
        double price = fx.getMoneyUsd(ForeignAccounts.GOLD);
        return Double.isFinite(price) ? TradeScreen.goldPrice(price, "ounce") : "no price";
    }

    /** The par gold would be struck at: the one staged, else the day's rate times gold's price, D$ an ounce; NaN where gold has no price (pure). */
    private double goldPar(ForeignAccounts fx) {
        return staged(XR_MINT, fx.mintAtToday());
    }

    /** What entering gold does today: strikes the mint at the par, and the rate that is against the US$ (pure). */
    String goldEntering(ForeignAccounts fx) {
        if (!goldPriced(fx)) return "Gold has no price this month, so it cannot be entered: the mint has nothing to be struck against.";
        double price = fx.getMoneyUsd(ForeignAccounts.GOLD), par = goldPar(fx);
        return "Entering gold strikes the mint at " + mintWords(par) + " an ounce: " + curRate(par / price) + " per "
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
                + curRate(fx.getMintRate()) + " per " + Currency.FOREIGN_SYMBOL + ", times gold's price, and kept there every month - a devaluation with the "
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
        double mint = fx.getMintPrice(), want = staged(XR_MINT, mint), step = mint * MINT_STEP;
        double m0 = ui.game.getGoldBase(), cover = ui.game.getGoldCover(), free = ui.game.getFreeGoldUsd();   // M0 as the cover reads it (FB14: the last sale retired)
        boolean under = cover < ForeignAccounts.COVER_RATIO;
        VBox cMint = fxCell("THE MINT PRICE", mintWords(want), "an ounce" + (isStaged(XR_MINT) ? " · staged" : ""), null);
        cMint.getChildren().add(stepper(XR_MINT, mint, step, step, Double.MAX_VALUE, pct0(MINT_STEP) + " · revalue", pct0(MINT_STEP) + " · devalue"));
        VBox cCentre = fxCell("THE CENTRE", curRate(fx.goldCentre()), "per " + Currency.FOREIGN_SYMBOL + ": the mint price over gold's", null);
        VBox cWeak = fxCell("THE WEAK POINT", curRate(fx.goldWeakEdge()), "the vault sells gold here", null);
        VBox cStrong = fxCell("THE STRONG POINT", curRate(fx.goldStrongEdge()), "the vault buys gold here", null);
        VBox cPrice = fxCell("GOLD'S PRICE", goldPriceWords(fx), "this month", null);
        VBox cCover = fxCell("THE COVER", coverShare(cover), "the vault's gold at the mint price, " + curLocal(fx.goldAtMint()) + ", over M0, " + curLocal(m0)
                + "; the law asks " + pct0(ForeignAccounts.COVER_RATIO), null, under ? Palette.BAD : Palette.TEXT_HEAD);
        VBox cOunces = fxCell("THE VAULT'S GOLD", TradeScreen.ownMoney(ForeignAccounts.GOLD, fx.getHolding(ForeignAccounts.GOLD)),
                "worth " + usd(fx.getHoldingUsd(ForeignAccounts.GOLD)) + " at gold's price", null);
        VBox cFree = fxCell("FREE GOLD", signedUsd(free), curLocal(fx.toLocal(free)) + (free >= 0 ? ", free to leave the vault" : ", short of the law's cover"),
                null, free < 0 ? Palette.BAD : Palette.TEXT_HEAD);
        double months = ui.game.getMonthsToFloor();   // over M0 as FREE GOLD reads it (FB14: the M0 the reprice was handed is not saved)
        VBox cPace = fxCell("AT THIS PACE", coverPace(months), Double.isInfinite(months)
                ? "the gold is not falling: the vault sold none at the last reprice"
                : months <= 0 ? "last month's sale of " + usd(fx.getDefenceUsd()) + " leaves it there"
                : (cover > 1 ? "until the gold is gone (the sales retire M0 first, and the cover only rises), at last month's sale of " : "to the law's cover, at last month's sale of ") + usd(fx.getDefenceUsd()), null);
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
                ? "The mint follows the dollar: the " + sym() + " stays at " + fxRate(fx.getMintRate()) + " per " + Currency.FOREIGN_SYMBOL + " as gold's price moves."
                : "The mint price stays where it was struck: the centre moves with gold's price, " + curRate(fx.goldCentre()) + " per " + Currency.FOREIGN_SYMBOL
                        + " now against " + curRate(fx.getMintRate()) + " when it was struck.", null));
        c.getChildren().add(line("The shadow rate, where the float would be, " + curRate(fx.getShadowRate()) + ", sits " + curGap(fx.currencyGap(), "the centre") + ".", null));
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
        double price = fx.getMoneyUsd(ForeignAccounts.GOLD), day = fx.mintAtToday(), par = goldPar(fx), old = fx.getMintPrice(), step = day * MINT_STEP;
        HBox big = Kept.row(8, figure(mintWords(par), Palette.SIZE_LEAD, Palette.TEXT_HEAD), words("an ounce", Palette.SIZE_BODY, Palette.TEXT_LABEL),
                Kept.scope("steps", () -> stepper(XR_MINT, day, step, step, Double.MAX_VALUE, pct0(MINT_STEP) + " · revalue", pct0(MINT_STEP) + " · devalue")));
        big.setAlignment(Pos.CENTER_LEFT);
        note.getChildren().add(big);
        // A mint price kept from an earlier time on gold is the old par (Britain's 1925): a chip stages it.
        if (old > 0 && moved(old, day, step)) {
            note.getChildren().add(Kept.scope("oldPar", () -> flowOf(6, 4, stepChip("the old par, " + mintWords(old), () -> {
                stage(XR_MINT, old);
                showPolicyMenu();
            }, false, Math.abs(par - old) < 1e-9))));
        }
        note.getChildren().add(line("If chosen, the " + sym() + " is put on gold at " + mintWords(par) + " an ounce: " + curRate(par / price) + " per "
                + Currency.FOREIGN_SYMBOL + " at gold's " + goldPriceWords(fx) + (isStaged(XR_MINT) ? ", " + (par > day ? "a devaluation" : "a revaluation")
                + " from today's " + curRate(fx.getRate()) + " per " + Currency.FOREIGN_SYMBOL : ", the " + sym() + " keeping its value")
                + ". The Apply button under HOW THE " + sym() + " IS SET strikes it.", null));
        double ounces = fx.getHolding(ForeignAccounts.GOLD), m0 = ui.game.getCentralBank().m0();
        // The cover at that par (Game.getGoldCoverAt(): goldCover() reads the mint price in force, which gold not yet entered has not got).
        double cover = ui.game.getGoldCoverAt(par);
        note.getChildren().add(line("The vault holds " + TradeScreen.ownMoney(ForeignAccounts.GOLD, ounces) + " of gold, " + usd(fx.getHoldingUsd(ForeignAccounts.GOLD))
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
        c.getChildren().add(cardLine("Dollars bought at an edge since founding", usd(fx.getEdgeBoughtUsdLifetime()), null));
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
                doorPill("Policy rate · the autopilot", Icons.BANK, Palette.MONEY, () -> open(MONEY, "The policy rate")));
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
                out.add(stepper(XR_SPREAD, spread, SPREAD_STEP, DebtManager.MIN_POLICY_RATE - market.tieRate(),
                        DebtManager.MAX_POLICY_RATE - market.tieRate(),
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
        String size = "A deal of " + pct0(DEAL_SHARE) + " of a year's output, " + curLocal(deal) + " (" + usd(fx.toUsd(deal)) + "): ";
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

    /**
     * THE CURRENCY REFORM, which is a change of units and says so.
     *
     * Jerus: "perhaps even so often the player presses a button and everything
     * gets divided by 10, or 100, or whatever, so that bread doesnt show as
     * 300M and we start getting binary rounding issues all over the place."
     *
     * The screen's whole job is to make clear that nothing is being taken away.
     * A player who has just watched their treasury go from $84 billion to $840
     * million needs to see, in the same instant, that the loaf went from $3.00
     * to $0.03 and that they can still buy exactly as many loaves. So the
     * preview shows a before-and-after of things they know the price of,
     * and the wording is about ZEROS rather than about value.
     */
    void reformPage(VBox page) {
        Denomination unit = ui.game.getDenomination();
        double index = ui.game.getPriceIndex().getIndex();
        VBox head = card(cardHead(Icons.BANKNOTE, Palette.MONEY, "LOPPING THE ZEROS OFF", reformInfo(), null),
                line(firstWords(reformInfo()), reformInfo()),
                figure(String.format("%s of %s", Formats.times(index), Formats.times(Denomination.UNLOCK_AT)), Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                bulletBar(index, Denomination.UNLOCK_AT, Palette.MONEY, 0, "prices since founding, against where a reform unlocks"));
        page.getChildren().add(head);
        if (!ui.game.canReformCurrency()) {
            String notYet = String.format("The numbers are not hard to read yet. At %.0f times "
                    + "founding prices this becomes available, and until then a reform "
                    + "would be a change of units nobody asked for.", Denomination.UNLOCK_AT);
            head.getChildren().add(Kept.scope("notYet", () -> noteLine("Not yet: " + firstWords(notYet), notYet, 1100)));
            return;
        }

        double factor = staged("reform", 0);
        FlowPane pick = Kept.flow(6, 6);
        for (double f : Denomination.FACTORS) {
            boolean can = unit.canLop(f);
            final double chosen = f;
            pick.getChildren().add(Kept.scope("factor:" + f, () -> stepChip(String.format("%,.0f to 1", chosen),
                    () -> { if (can) { stage("reform", chosen); showPolicyMenu(); } },
                    !can || factor != chosen)));
        }
        page.getChildren().add(sectionHead("HOW MANY OLD FOR ONE NEW", foreignInfo(), quiet(factor > 0
                ? "one new one for " + String.format("%,.0f", factor) + " of today's" : "pick one; nothing happens until you do")));
        page.getChildren().add(pick);
        if (factor <= 0) {
            page.getChildren().add(Kept.scope("pickOne", () -> muted("Pick how many of today's " + ui.game.getCurrency().plural() + " one new one should "
                    + "be worth. Nothing happens until you do.")));
            return;
        }
        ham.citybuildersim.sectors.Retail shops = ui.game.getSectors().retail();
        ham.citybuildersim.sectors.RealEstate landlords = ui.game.getSectors().realEstate();
        LabourMarket labour = ui.game.getLabourMarket();
        ForeignAccounts fx = ui.game.getForeignAccounts();
        page.getChildren().add(row(
                Kept.scope("shelf", () -> priceTag("A unit on the shelf", unitPrice(shops.getStoreSellPrice()), unitPrice(shops.getStoreSellPrice() / factor))),
                Kept.scope("rent", () -> priceTag("Rent, per person housed", unitPrice(landlords.getRentPrice()), unitPrice(landlords.getRentPrice() / factor))),
                Kept.scope("wage", () -> priceTag("The minimum wage", unitPrice(labour.cashMinimumWage()), unitPrice(labour.cashMinimumWage() / factor))),
                Kept.scope("cash", () -> priceTag("The city's cash", money(ui.game.getCash()), money(ui.game.getCash() / factor))),
                // A RATE, NOT A SUM: local money per US dollar, so it is divided, never multiplied into dollars.
                Kept.scope("dollar", () -> priceTag("US$1 costs", fxRate(fx.getRate()), fxRate(fx.getRate() / factor))),
                Kept.scope("one", () -> priceTag("One new one is", "1 of today's", String.format("%,.0f of today's", factor)))));
        String now = unit.name(ui.game.getCurrency()), then = afterName(unit, factor, ui.game.getCurrency());
        page.getChildren().add(Kept.scope("foot", () -> {
            Pieces.ActionButton go = actionButton(Icons.BANKNOTE, Palette.MONEY, ACTION_TALL,
                    new Press(Look.GO, "Issue the new " + ui.game.getCurrency().name(),
                            "the " + now + " becomes the " + then + ": one for " + String.format("%,.0f", factor)),
                    () -> {
                        if (ui.game.reformCurrency(factor)) {
                            GameLog.note(String.format("Currency reform: one new %s for %,.0f old ones.",
                                    ui.game.getCurrency().name(), factor));
                        }
                        dropProposal();
                        ui.redraw();
                    });
            go.setMaxWidth(420);
            Pieces.ActionButton no = actionButton(Icons.CLOSE, Palette.TEXT_LABEL, ACTION_INLINE,
                    new Press(Look.CHOOSE, "Leave it as it is", null), () -> { dropProposal(); ui.redraw(); });
            no.setMaxWidth(200);
            HBox foot = Kept.row(10, go, no);
            foot.setAlignment(Pos.CENTER_LEFT);
            return foot;
        }));
    }

    /** P40. */
    String foreignInfo() {
        return "Everything foreign stays where it is. A debt owed in US dollars is still "
                + "owed in US dollars, and food bought abroad still costs abroad what it "
                + "always did - what changes is the number of " + ui.game.getCurrency().plural()
                + " it takes to buy one.";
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
        boolean hungry = hunger.rate() > 0;
        out.add(new Whom(PromisesFlow.HUNGRY, PromisesFlow.FOOD_DOOR, Icons.FOOD, CityNeeds.food(g).level(),
                hungry ? smallShare(hunger.rate()) : "Nobody", "ate less than a basket",
                hungry ? smallShare(hunger.pricedOut()) + " cannot afford one · " + smallShare(hunger.shortOfStock()) + " met empty shelves"
                        + (unmeasured.isEmpty() ? "" : " · " + unmeasured) : unmeasured,
                List.<String[]>of(new String[] {"food help", pct0(policy.getFoodAssistance())}), flow.promise(PromisesFlow.HUNGRY).amount()));

        // The seniors: the pension against a basket, at the level the hub raises it at.
        int retired = HouseholdAccounts.RETIRED;
        boolean seniors = em.getSeniors() >= .5, none = !(policy.pensionPerSenior() > 0);
        int pension = pensionLevel();
        out.add(new Whom(PromisesFlow.SENIORS, PromisesFlow.PENSIONS_DOOR, Icons.CANE, pension,
                seniors ? people(em.getSeniors()) : "No",
                !seniors ? "seniors live here yet" : none ? "seniors, no pension" : pension == 2 ? "seniors, going short"
                        : pension == 1 ? "seniors, eating savings" : "seniors, covered",
                g.getHouseholds().getRowHouseholds(retired) >= .5 ? "a pensioner household is left " + moneyFull(bal.getAfterFixed(retired))
                        + " against a " + moneyFull(bal.getSubsistence(retired)) + " basket" : "no pensioner household yet",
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
                shut.add(sector + " for " + months + (shut.isEmpty() ? " more month" + ("1".equals(months) ? "" : "s") : ""));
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
                unaffordable > 0 ? unaffordable + (unaffordable == 1 ? " course costs" : " courses cost") + " more than anybody can carry"
                        : "the city pays " + pct0(schools.getTuitionSubsidy()) + " of tuition",
                List.of(new String[] {"the city pays", pct0(schools.getTuitionSubsidy())}, new String[] {"price", times(policy.getTuitionScale())}),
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
        for (Whom w : whom()) box.getChildren().add(Kept.scope("row:" + w.key(), () -> whomRow(w)));
        return box;
    }

    /** One row: its icon in the level's colour, how they are doing, what it cost last month, and under them the dials that keep the promise; a card that is a door to the sub-page. */
    VBox whomRow(Whom w) {
        String tone = whomTone(w.level()), figureTone = w.level() >= 2 ? Palette.BAD : w.level() == 1 ? Palette.WARN : Palette.TEXT_HEAD;
        Label figure = figure(w.figure(), Palette.SIZE_LEAD, figureTone);
        Label says = words(w.says(), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(6, figure, says);
        said.setAlignment(Pos.BASELINE_LEFT);
        HBox.setHgrow(says, Priority.ALWAYS);
        VBox how = Kept.column(2, said);
        if (!w.line().isEmpty()) how.getChildren().add(Kept.scope("line", () -> muted(w.line())));
        HBox.setHgrow(how, Priority.ALWAYS);
        how.setMinWidth(0);
        Label cost = figure(money(w.cost()), Palette.SIZE_LEAD, Palette.TEXT_HEAD);
        Label books = words("last month's books", Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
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
        })), cardStyle(w.level() == 0 ? Palette.EDGE : tone), () -> open(PROMISES, w.page()));
        row.getProperties().put(WHOM_OF, w.key());
        return row;
    }

    /** WHAT A PAYSLIP LOSES (moved here from Taxes' old Wage page): the wage tax and the three premiums on one bar, each a door - the premiums to their dials. */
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
        VBox card = card(cardHead(Icons.ofTax("wage"), Palette.MONEY, "WHAT A PAYSLIP LOSES", PAYSLIP_INFO,
                figure(pct2(total), Palette.SIZE_LEAD, Palette.TEXT_HEAD)),
                muted("of every wage, at the wage rate: the tax, and what each promise takes besides"));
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
    static final String PAYSLIP_INFO = "What a full payslip loses at the wage rate: the wage tax, and the pension contribution, the EI premium and the health "
            + "premium - the premiums are the promises' own funding, charged on the same payroll. A line opens where its rate is set.";

    /** THE MONEY: the six promises' last month as one flow, under the head it sums to and over the zeros it does not draw. */
    VBox promisesMoney() {
        PromisesFlow flow = PromisesFlow.of(ui.game);
        boolean narrow = ui.narrowNow();
        VBox box = Kept.column(Palette.GAP);
        PromisesFlow.Source treasury = flow.source(PromisesFlow.TREASURY);
        box.getChildren().add(Kept.scope("head", () -> statRow(
                Kept.scope("total", () -> stat("THE PROMISES, A MONTH", money(flow.total()), Palette.TEXT_HEAD, "paid out, the six together")),
                Kept.scope("treasury", () -> stat("OUT OF THE TREASURY", money(flow.treasuryShare()), Palette.TEXT_HEAD, treasury == null ? "" : treasury.words())),
                Kept.scope("raised", () -> stat("RAISED FOR THEM", money(flow.raised()), Palette.TEXT_HEAD, "care's fees, tuition and the premiums")))));
        Sankey sankey = flow.sankey();
        VBox card = card();
        if (sankey.empty()) {
            card.getChildren().add(Kept.scope("empty", () -> muted("Nothing was paid out for any promise last month.")));
        } else {
            card.getChildren().add(Kept.scope("sankey", () -> SankeyPane.of(sankey, narrow ? SankeyPane.PANEL : SankeyPane.WIDE, 340, this::promiseDoor)));
        }
        if (!flow.zeros().isEmpty()) {
            card.getChildren().add(Kept.scope("zeros", () -> {
                FlowPane line = Kept.flow(8, 6);
                line.setAlignment(Pos.CENTER_LEFT);
                line.getChildren().add(Kept.scope("lead", () -> words("At $0, so not drawn:", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
                for (PromisesFlow.Zero z : flow.zeros()) {
                    line.getChildren().add(Kept.scope("zero:" + z.key(), () -> doorPill(z.label() + " · " + z.words(), zeroIcon(z.key()), Palette.MONEY,
                            () -> promiseDoor(z.door()))));
                }
                return line;
            }));
        }
        box.getChildren().add(card);
        if (flow.pastCost() > 0) {
            box.getChildren().add(Kept.scope("past", () -> words("The premiums, fees and tuition raised " + money(flow.pastCost())
                    + " past what their promises cost: the treasury's revenue, outside the flow.", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        box.getChildren().add(Kept.scope("foot", () -> noteLine("A band's width is its dollars, last month's.", MONEY_FLOW_INFO
                + (flow.tuitionWaived() > 0 ? " The city waived " + money(flow.tuitionWaived()) + " more of tuition: forgone, not paid out, and outside the flow." : ""),
                narrow ? 470 : 1100)));
        return box;
    }

    /** The flow's (i). */
    static final String MONEY_FLOW_INFO = "Left, where the money for each promise came from: the treasury's general revenue, care's fees, tuition and the premiums. "
            + "Right, the six promises, each with whom it reached. A band is what that source paid that promise in the last month's books, "
            + "the getters the six pages print; the six together are the head. A promise opens its page, the treasury opens Finances.";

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
            return new Month("going short", "They are eating less than they need, and that is in the sick rate.", Palette.BAD_TEXT);
        }
        if (left < basket) {
            double drawn = bal.getDrawn(retired), borrowed = bal.getBorrowed(retired);
            return new Month("eating out of savings", String.format("The pension does not cover the basket: they are eating out of savings "
                    + "(%s drawn this month%s).", moneyFull(drawn), borrowed > 0 ? ", " + moneyFull(borrowed) + " borrowed" : ""),
                    Palette.WARN);
        }
        return new Month("covered", "The pension covers rent, bills and the basket.", Palette.GOOD);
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
        Ladder ladder = ownLadder("contrib", contribution, 0, TaxPolicy.MAX_CONTRIBUTION, .0025, Money::pct2);
        double want = staged("contrib", contribution);
        DoubleFunction<List<Effect>> effects = contributionEffects(policy);
        return dialCard(new DialCard(Icons.STAFF, Palette.MONEY, "WHAT WORKERS PAY IN",
                "Off every wage in the city, before the worker sees it - the pension contribution, charged on the same "
                + "payroll as the wage tax and the two premiums.", pct2(contribution) + " of every wage",
                "Off every wage in the city, before the worker sees it.", null, ladder, want, effects,
                payrollBasis(em, "last month's"), (em.getWageBill() > 0 ? "Against last month's payroll, which is the base it is charged on. " : NO_PAYROLL + " ") + CAVEAT,
                applyFoot("contrib", "Set contributions to " + pct2(want), () -> policy.setContributionRate(want))), 380, true);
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
        Ladder ladder = ownLadder("pension", replacement, 0, TaxPolicy.MAX_REPLACEMENT, .01, PolicyScreen::pct0);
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
                applyFoot("pension", "Set the pension to " + pct0(want), () -> policy.setPensionReplacement(want))), 380, true);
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
        page.getChildren().add(doorPill("Food assistance " + pct0(policy.getFoodAssistance()) + " · Promises › Food",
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
        Ladder ladder = ownLadder("foodAssistance", share, 0, TaxPolicy.MAX_FOOD_ASSISTANCE, .05, PolicyScreen::pct0);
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
                applyFoot("foodAssistance", "Set food assistance to " + pct0(want), () -> policy.setFoodAssistance(want))), 380, true);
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

    /** Baskets got per basket needed, as a row says it: "got .58 of a basket", "got every basket". */
    static String basketShare(double share) {
        if (share >= .995) return "got every basket";
        return "got " + String.format("%.2f", Math.max(0, share)).replaceFirst("^0", "") + " of a basket";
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
        Ladder ladder = ownLadder("eiPremium", premium, 0, TaxPolicy.MAX_EI_PREMIUM, .0005, Money::pct2);
        double want = staged("eiPremium", premium);
        DoubleFunction<List<Effect>> effects = eiPremiumEffects(policy);
        return dialCard(new DialCard(Icons.COIN, Palette.MONEY, "WHAT WORKERS PAY FOR EI",
                "Off every wage in the city, beside the pension contribution.", pct2(premium) + " of every wage",
                "Off every wage in the city, beside the pension contribution.", null, ladder, want, effects,
                payrollBasis(em, "last month's"), payrollBasis(em, "last month's") + " " + CAVEAT,
                applyFoot("eiPremium", "Set the EI premium to " + pct2(want), () -> policy.setEiPremiumRate(want))), 380, true);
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
        Ladder ladder = ownLadder("eiBenefit", benefit, 0, TaxPolicy.MAX_EI_BENEFIT, .01, PolicyScreen::pct0);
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
                applyFoot("eiBenefit", "Set EI to " + pct0(want), () -> policy.setEiBenefitRate(want))), 380, true);
    }

    /** What the EI dial's figure is, and the cover's is not (UX23, Checks to settle 6): the claimants as they stand times today's cheque, where the cover and the Promises list print last month's books. */
    String eiNow(Unemployment u, double benefit) {
        if (u.onEi() < .5) return claimantsBasis(u);
        return "now: " + people(u.onEi()) + " claimants at " + moneyFull(u.benefitPerClaimantAt(benefit)) + " - " + amount(u.benefitsAt(benefit)) + " a month";
    }

    /** The EI dial's "now", said whole: against the books the cover and the list print. */
    static final String EI_NOW_INFO = "That is today's claimants at today's cheque, what the treasury pays at the top of next month; the cover above and the "
            + "Promises list say last month's books, what was paid.";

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
                noteLine(coverWords(), whole, ui.narrowNow() ? 470 : 1100))));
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
        Ladder ladder = ownLadder("healthFee", scale, 0, TaxPolicy.MAX_HEALTH_FEE_SCALE, .1, PolicyScreen::times);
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
                applyFoot("healthFee", "Set the fee to " + times(want), () -> policy.setHealthFeeScale(want))), 380, true);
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
        Ladder ladder = ownLadder("healthPremium", premium, 0, TaxPolicy.MAX_HEALTH_PREMIUM, .0005, Money::pct2);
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
                380, true);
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
        Lever shareLever = register(new Lever("tuition", "The city's share of tuition", share, 0, 1, .01,
                PolicyScreen::pct0, schools::setTuitionSubsidy));
        Lever everySchool = register(new Lever(EVERY_SCHOOL, "The price of a place, every school", policy.getTuitionScale(),
                0, TaxPolicy.MAX_TUITION_SCALE, TUITION_STEP, PolicyScreen::scaleWords, policy::setTuitionScale));
        for (EducationType kind : schoolKinds()) register(kindLever(kind, policy));
        Lever loanLever = register(new Lever("loanRate", "Interest on student loans", policy.getStudentLoanRate(),
                0, TaxPolicy.MAX_STUDENT_LOAN_RATE, .0025, Money::pct2, policy::setStudentLoanRate));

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
        return new Lever(schoolKey(kind), "The price of a place, " + kind.getLabel(), policy.tuitionScaleOf(kind), 0,
                TaxPolicy.MAX_TUITION_SCALE, TUITION_STEP, PolicyScreen::scaleWords, v -> policy.setTuitionScaleOf(kind, v));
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
        Ladder ladder = ladderOf(own)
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
        Pieces.vMargin(card, OPENED_CARD_ROOM);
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
        Ladder ladder = ladderOf(lever);
        DoubleFunction<List<Effect>> effects = shareEffects(policy);
        return dialCard(new DialCard(Icons.EDUCATION, Palette.MONEY, "WHO PAYS FOR SCHOOL", SHARE_INFO,
                pct0(schools.getTuitionSubsidy()) + " the city's share", "of every course fee", null, ladder,
                stagedShare(), effects, CAVEAT_LINE, SCHOOL_CAVEAT + " " + CAVEAT, null), 360, true);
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
        Ladder ladder = ladderOf(lever).stages(v -> {
            // Moving every school at once takes back whatever one kind had staged: it is a price for all nine.
            for (EducationType kind : schoolKinds()) unstage(schoolKey(kind));
            propose(lever, v);
        });
        if (split) ladder.idle("a price per school");
        DoubleFunction<List<Effect>> effects = everySchoolEffects(policy);
        return dialCard(new DialCard(Icons.EDUCATION, Palette.MONEY, "WHAT A PLACE IS PRICED AT", PRICE_INFO + struckWords("price"),
                split ? "a price per school" : scaleWords(policy.getTuitionScale()), "Every school at once.", null, ladder,
                staged(EVERY_SCHOOL, lever.current()), effects, CAVEAT_LINE, SCHOOL_CAVEAT + " " + CAVEAT, null), 360, true);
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
                + (Math.abs(ui.game.getTreasuryCashSurplus() - ui.game.getTreasurySurplus()) > .05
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
        register(new Lever("grantBasis", "The grant is", basis.ordinal(), 0, TaxPolicy.GrantBasis.values().length - 1, 1,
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
        double amountMax = policy.maxGrantAmount(wantBasis);
        double amountStep = wantBasis == TaxPolicy.GrantBasis.FIXED ? Math.max(1e-9, amountMax / 100) : .01;
        Lever amountLever = new Lever("grantAmount", "...at", amountNow, 0, amountMax, amountStep,
                v -> amountWords(wantBasis, v, ui.game.getExpectations().getExpectedLevel()), v -> policy.setGrant(wantBasis, v));
        Ladder ladder = ladderOf(amountLever);
        double each = ui.game.grantPerStudentUnder(basis, amount);
        DoubleFunction<List<Effect>> effects = grantEffects(policy);
        String caveat = "Against today's students, wage, surplus and courses. A smaller grant "
                + "is a bigger student loan, repaid out of wages for nine and a half years"
                + (wantBasis == TaxPolicy.GrantBasis.SURPLUS_SHARE
                        ? "; and a share of the surplus is nothing in a deficit month, whoever is studying." : ".");
        return dialCard(new DialCard(Icons.EDUCATION, Palette.MONEY, "WHAT A STUDENT IS GRANTED", grantInfo(policy),
                null, grantWords(basis, amount, ui.game.getExpectations().getExpectedLevel()), List.of(pick), ladder,
                staged("grantAmount", amountNow), effects,
                firstWords(caveat), caveat + " " + CAVEAT, null), 380, true);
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
                    Effect.of("Each student, this month", each, ui.game.grantPerStudentUnder(wantBasis, v), Money::moneyFull)
                            .delta(PolicyScreen::moneyMoveFull),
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
        Ladder ladder = ladderOf(lever);
        List<Node> lines = List.of(
                cardLine("Owed on student loans today", money(bal.totalStudentDebt()), null),
                cardLine("...of it by graduates, repaying", money(bal.totalGraduateDebt()), null),
                cardLine("Repaid last month", money(ui.game.getStudentLoansRepaid()), null),
                cardLine("Interest received last month", money(ui.game.getEconomyManager().getStudentLoanInterest()), null));
        DoubleFunction<List<Effect>> effects = loanEffects(policy);
        return dialCard(new DialCard(Icons.BANKNOTE, Palette.MONEY, "WHAT THE LOAN COSTS THEM AFTERWARDS", LOAN_INFO,
                pct2(rate) + " a year", "on a graduate's balance while they repay it", lines, ladder,
                staged("loanRate", rate), effects, firstWords(LOAN_CAVEAT), LOAN_CAVEAT + " " + CAVEAT, null), 380, true);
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
