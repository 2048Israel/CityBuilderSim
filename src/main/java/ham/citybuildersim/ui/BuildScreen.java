package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Levers.*;

/**
 * The build tab: the Overview it opens on and the fourteen categories' pages
 * (A CATEGORY'S PAGE, UX7: a tile a building, BuildPanel's, and the card of
 * the one picked at the foot - its figures, how it is ordered and what its (i)
 * opens), with the card's own vocabulary for what a building does and what
 * care it gives.
 *
 * Split out of UserInterface on 2026-09-18, the shell's members reached
 * through ui: BUILD: THE CATEGORY SCREEN IS GONE TOO, THE HALF OF THE
 * CATALOGUE THAT BUILDS ITSELF, THE BUILD MENU, ONE BUILDING, AS A CARD and
 * THE STAT CARD came over then; THE OVERVIEW and A CITY CATEGORY, OPENED ON
 * ITS NEEDS joined them in 0.7.24, and since UX7 (2026-12-01) every category
 * is the one page, with one card. The shell still reads
 * which category is open (buildCategory) for the rail and the scroll memory,
 * and the inbox and the panels send the player into a category through
 * openCategory(), which lands in handleAllBuildingMenus(). BuildMenuCheck
 * reads whatItDoes() and its kin, and since 0.7.24 the pages through the
 * window's buildPages() and buildOpensOn().
 * Since 0.7.5 the shell's key filter also calls buildPending() and
 * clearPending(): Enter, and Backspace or Delete, on the page showing.
 */
public final class BuildScreen {

    /** The screen's name, the Overview's and every category's. */
    static final String SCREEN = "handleAllBuildingMenus";

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    private final UserInterface ui;

    /** The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit and a screen shows and reads them through this. */
    private MoneyReform mr() { return ui.game.getMoneyReform(); }

    BuildScreen(UserInterface ui) {
        this.ui = ui;
        this.panel = new BuildPanel(ui, this);
        this.catalogue = new BuildCatalogue(ui, this);
        this.autoChips = new CapChips(() -> ui.game.getAutoBuilder().getCap(),
                cap -> ui.game.getAutoBuilder().setCap(cap, ui.game.getDecisions()), this::showOverview, ui::redrawSoon);
        this.fundChips = new CapChips(this::fundingCap, cap -> fundCap = cap,
                () -> { if (fundingAgain != null) fundingAgain.run(); }, ui::redrawSoon);
    }

    /** Automatic building's cap chips (CD2, D28): its own cap, AutoBuilder.getCap(). */
    private final CapChips autoChips;

    /** The funding page's cap chips (CD2, D30): the cap its previews are quoted at, which starts as the builder's. */
    final CapChips fundChips;

    /** The cap the funding page's previews were last set to by its chips; null until the player moves them, and then the builder's cap is the one used. */
    Auction.Cap fundCap;

    /** The term the funding page's bill card is quoted at, in months: the card's dropdown moves it (UX16); today's BUILD_NOTE_MONTHS until it does. */
    int fundBillMonths = GapFunding.defaultTerm(GapFunding.Way.BILL);

    /** The term the funding page's bond card is quoted at, in years: the card's dropdown moves it (UX16); today's BUILD_BOND_YEARS until it does. */
    int fundBondYears = GapFunding.defaultTerm(GapFunding.Way.BOND);

    /** Which paper card's term dropdown is unfolded on the funding page (UX16): the bill's or the bond's, null for neither. */
    GapFunding.Way fundTermOpen;

    /** Draws the funding page again as it stands, for its chips; set as the page is drawn. */
    private Runnable fundingAgain;

    /** A funding page started afresh (UX16): the builder's cap, today's two terms and no dropdown unfolded - what a new press opens it at, and a new city. */
    void startFunding() {
        fundCap = null;
        fundBillMonths = GapFunding.defaultTerm(GapFunding.Way.BILL);
        fundBondYears = GapFunding.defaultTerm(GapFunding.Way.BOND);
        fundTermOpen = null;
    }

    /**
     * The Build tab's kept nodes (Kept; study UP4, KP3): the Overview, the category pages and the stopped and funding
     * pages are one screen's pages, so one pool serves them. The Overview and every category share the screen name
     * "handleAllBuildingMenus", so a move from one to another is made an arrival by hand (keepBuild()), as the stopped
     * and funding pages are by their screen names of their own.
     */
    final Kept.Pool pool = new Kept.Pool();

    /** The page the pool last drew under "handleAllBuildingMenus" (the Overview, or a category's name): a different page is an arrival, the same one a kept redraw. */
    private String drawnPage;

    /**
     * The month each NEW building's card was first drawn in, by template id (R5): a card shows NEW while the model says the building is new
     * (ResearchView.isNew()) and it has not been drawn in an EARLIER month - drawn this month still shows it, PolicyScreen's biting flags' rule.
     * NOT SAVED, so a reload shows NEW again on what became known within ResearchView.NEW_MONTHS, which is the bound: a building shows NEW for a
     * year at the most, whatever the player does, and past the month the player first sees it in, no longer. Forgotten with the pool (forget()).
     */
    final java.util.Map<Integer, Integer> newSeen = new java.util.HashMap<>();

    /** A new city or a load: nothing of the last city's page is kept. */
    void forget() {
        pool.forget();
        drawnPage = null;
        newSeen.clear();
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): nothing typed, picked, filtered or being placed, and the funding page's cap the new city's builder's. */
    void leaveCity() {
        orderQty.clear();
        paveQty = 0;
        panel.leaveCity();
        chosenReprice = null;
        chosenCount = null;
        chosenName = null;
        startFunding();
        fundChips.leaveCity();
        autoChips.leaveCity();
    }

    /**
     * A Build page of the shared screen name drawn through the window's keepMenu(): the page the pool last drew redrawn
     * (a month landing, a stepper, a click on the same page) is kept over its nodes; another page (the Overview to
     * Residential, one category to another) forgets the pool first, so keepMenu() takes it as the arrival it was when
     * every page was rebuilt - scroll behaviour and all.
     */
    private void keepBuild(String page, Runnable again, Runnable draw) {
        arrival(page);
        ui.keepMenu(SCREEN, again, pool, draw);
    }

    /** Another page than the one the pool last drew forgets the pool (the arrival keepBuild() makes of it), and the page is noted as the one drawn. */
    void arrival(String page) {
        if (!page.equals(drawnPage)) pool.forget();
        drawnPage = page;
    }

    /**
     * The page the Build tab shows for a name - the Overview, or a category (a name that is none is the Overview) - set up as its
     * show method sets it up before its draw, and the draw: the seam KeptBench draws the screen kept and built new through
     * (KP3). The arrival (arrival()) is the caller's, since a page built new takes a pool of its own.
     */
    Runnable drawOf(String name) {
        BuildAdvice.Category c = BuildAdvice.category(name);
        if (c == null) {
            autoChips.noteFocus();
            onPage(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class));
            return this::drawOverview;
        }
        onPage(c.name(), c.types());
        return () -> drawCategory(c);
    }

    /** Which page the Build tab is on, for the rail and the keyboard: what every show method sets first. */
    private void onPage(String name, EnumSet<BuildingType> types) {
        buildCategory = name;
        pageTitle = name;
        pageCategories = types;
    }

    /** The cap the funding page quotes at: the player's if they moved the chips on this page, otherwise automatic building's. */
    Auction.Cap fundingCap() {
        return fundCap != null ? fundCap : ui.game.getAutoBuilder().getCap();
    }

    /* =====================================================================
       BUILD: THE CATEGORY SCREEN IS GONE TOO.

       It was a label and seven identical grey buttons whose only job was to
       route you one level down - and the list it routed you to is the best
       looking screen in the game, priced rows with a card behind every one.
       So the game opened on its worst screen to reach its best, and switching
       from housing to roads cost three clicks: back, chooser, list.

       The categories are a strip across the top of the LIST now. Build lands
       straight on rows you can act on, and moving between categories is one
       click. Two levels of menu became none.

       Healthcare and Education come up to the strip at the same time. They were
       behind a "Services" submenu that existed because they are built for the
       people rather than for the economy - a true distinction, and not one
       worth a click. The strip said it by putting them last; since 0.7.24
       the city's five come first (buildCategories()).
       ===================================================================== */

    /** One tab on the build strip: what it is called and what it contains. */
    record BuildCategory(String name, EnumSet<BuildingType> types) { }

    /* =====================================================================
       THE HALF OF THE CATALOGUE THAT BUILDS ITSELF.

       Jerus: "add a little disclaimer or make the categories orange or
       something idk, to let the player know that industrial, commercial, and
       residential build themselves, so well business will love if you build it,
       but you dont need to."

       This is the single biggest thing the Build tab was not saying. Seven
       categories are laid out identically and three of them are OPTIONAL in a
       way the other four are not: BusinessInvestment puts up housing, shops,
       mills, steel, mines and depots on its own, out of its own money, whenever
       they pay. Nothing puts up a power station, a road, a clinic or a school
       except the city. A new player reading that strip has no way to tell, and
       the failure mode is expensive in both directions - spending the treasury
       on flats that were coming anyway, or waiting for a hospital nobody is
       going to build.

       The list is BusinessInvestment's own, and it is the thirteen types that class
       actually invests in. Derived from the types rather than the category
       NAMES, so a category that later mixes private and public buildings stops
       claiming to be private the moment it does.
       ===================================================================== */
    static EnumSet<BuildingType> investorTypes() {
        return EnumSet.of(BuildingType.RESIDENTIAL, BuildingType.COMMERCIAL,
                BuildingType.INDUSTRIAL, BuildingType.HEAVY_INDUSTRY,
                BuildingType.MINING, BuildingType.CONSTRUCTION,
                BuildingType.BUSINESS_SERVICES, BuildingType.AGRICULTURE,
                BuildingType.RAIL, BuildingType.AUTOMOTIVE,
                BuildingType.LUXURY, BuildingType.HOSPITALITY, BuildingType.HAULAGE);
    }

    /** True when everything in this category is something investors put up. */
    static boolean investorBuilt(EnumSet<BuildingType> types) {
        return !types.isEmpty() && investorTypes().containsAll(types);
    }


    /**
     * What a private business builds to sell something.
     *
     * A FRESH SET EVERY CALL, because EnumSet is mutable and these are handed
     * to screens that have no reason to know they were sharing one.
     */
    static EnumSet<BuildingType> industrialTypes() {
        return EnumSet.of(BuildingType.INDUSTRIAL, BuildingType.HEAVY_INDUSTRY,
                BuildingType.MINING, BuildingType.CONSTRUCTION);
    }

    /**
     * ...and what the city runs because everything else needs it.
     *
     * SPLIT OUT OF INDUSTRIAL - Jerus: "coal power plant and water treatment to
     * a utilities not industrial". He is right, and the old grouping was a
     * filing decision rather than a description: a power plant is not a
     * business the city hopes will turn a profit, it is a network with a
     * coverage figure, and the game already treats it that way everywhere else.
     * The Services tab has had a Utilities section for as long as it has
     * existed; this makes the shelf you buy them from agree with it.
     */
    static EnumSet<BuildingType> utilityTypes() {
        return EnumSet.of(BuildingType.ELECTRICITY, BuildingType.WATER);
    }

    /**
     * The strip, since 0.7.24 in BuildAdvice's order: the five only the city
     * builds - Utilities, Infrastructure (its roads and transit, its ports and
     * its Strategic Reserve since FR4), Healthcare, Education, Safety -
     * then the nine investors build too - Homes, Shops, Industry, Offices,
     * Farms, Freight (Rail until FR4), Vehicles, Luxury shops, Restaurants - under the names
     * Jerus chose ("Yes, rename them": Residential, Commercial, Industrial,
     * Infrastructure and Services until then). The list lives in the model
     * (BuildAdvice.categories()) so the harness can hold that every building
     * sits in exactly one.
     *
     * It ran in the order a city is built until 0.7.24, homes first. Jerus:
     * "when you start the game you start in residential so the player
     * without reading thinks he needs to building houses" - so the city's
     * own works come first, and Build opens on its Overview (BUILD_HOME).
     *
     * Several have a row of their own for a reason the old strip gave
     * beside each: Offices (business services) because its customer is not
     * in the city; Farms because a farm competes with the whole
     * neighbourhood; Freight because its product is a price on every other
     * screen; Vehicles because an assembly plant cannot run on imported
     * parts; Luxury shops and Restaurants because they exist so a rich city
     * has somewhere to spend (BuildingType's notes on each).
     */
    static BuildCategory[] buildCategories() {
        List<BuildAdvice.Category> all = BuildAdvice.categories();
        BuildCategory[] out = new BuildCategory[all.size()];
        for (int i = 0; i < out.length; i++) out[i] = new BuildCategory(all.get(i).name(), all.get(i).types());
        return out;
    }

    /**
     * Where Build opens (BUILD_HOME), and which category the player was last
     * looking at (buildCategory).
     *
     * Remembered because Build is a tab now rather than a screen you arrive at
     * from somewhere: a player who is halfway through putting up a school and
     * goes to check the land price should come back to the schools, not to
     * the front of the catalogue - so within a session Build returns to the
     * category the player was last in (0.7.20; Jerus's play-through came back
     * to Residential every time).
     *
     * THE OVERVIEW IS WHERE IT STARTS (0.7.24): a fresh start, a new city and
     * a load open Build on the Overview (UserInterface.anotherCity() puts it
     * back), and the Overview is a place the player can be "last in" too.
     */
    static final String BUILD_HOME    = BuildAdvice.OVERVIEW;
    String buildCategory = BUILD_HOME;

    /** The Build tab: the Overview, or whichever category you were last in. */
    void showBuildMenu() {
        openCategory(buildCategory);
    }

    /**
     * A category, by its name - or by its label before 0.7.24, which lands in
     * the same place - or the Overview. Arriving from anywhere (the strip, the
     * Overview's tiles, NEEDS YOU's rows, a refusal's way to the schools) the
     * page opens on its worst measure, not the one picked when the player was
     * last there (A CITY CATEGORY, OPENED ON ITS NEEDS).
     */
    void openCategory(String name) {
        BuildAdvice.Category c = BuildAdvice.category(name);
        if (c == null) {
            showOverview();
            return;
        }
        leaves(c);
        measurePicked.remove(c.name());
        showCategory(c);
    }

    /** Another category than the one on show: the tile picked on that one is put away. */
    private void leaves(BuildAdvice.Category next) {
        if (next.name().equals(buildCategory)) return;
        panel.picked = null;
    }

    /**
     * A category opened on one building (PT1): the Bank page's "Build a Commercial Bank" landed at the top of Shops
     * while the bank's card was the last on the page, two scrolls down. Opened as openCategory() opens it with the
     * building picked - its card at the foot, its tile on show whatever was folded or filtered - and the tiles are
     * scrolled so its tile sits at the top, once the page has been laid out (the clock's settle in
     * UserInterface.clearMenu() queues its own run first, so this one runs after it and the position it leaves is the
     * one the monthly redraws keep). A building no tile on the page is named for leaves the page where it opened.
     */
    void openOnBuilding(String category, String buildingName) {
        BuildAdvice.Category c = BuildAdvice.category(category);
        if (c == null) {
            showOverview();
            return;
        }
        leaves(c);
        measurePicked.remove(c.name());
        for (BuildingsTemplate t : BuildAdvice.templatesOf(c, ui.game.getBuildingManager())) {
            if (!t.getName().equals(buildingName)) continue;
            panel.reveal(t);
            for (BuildAdvice.Measure m : BuildAdvice.measuresOf(c.name())) if (m.serves(t)) measurePicked.putIfAbsent(c.name(), m);
        }
        landOn = buildingName;
        land(() -> showCategory(c));
    }

    /** A page opened on a tile or on a ring's group (landOn, landRing): drawn, then its scroller brought to it, once it has been laid out. */
    private void land(Runnable draw) {
        landCard = null;
        try {
            draw.run();
        } finally {
            landOn = null;
            landRing = null;
        }
        Region target = landCard;
        landCard = null;
        if (target != null) javafx.application.Platform.runLater(() -> bringToTop(target));
    }

    /** The building openOnBuilding() is landing on, or the ring openOn() is, while the page is drawn; and its node once the page has made it (landed()). */
    private String landOn;
    private BuildAdvice.Measure landRing;
    private Region landCard;

    /** Pixels of the page kept over the tile or the group it lands on: the group's name and its supply line. */
    private static final double LAND_ABOVE = 56;

    /** A node brought to the top of the scroller it is in: the page's tiles', or the menu's (LandScreen's way). */
    private void bringToTop(Region target) {
        javafx.scene.Parent up = target.getParent();
        while (up != null && !(up instanceof javafx.scene.control.ScrollPane)) up = up.getParent();
        if (!(up instanceof javafx.scene.control.ScrollPane scroller) || target.getScene() == null || scroller.getContent() == null) return;
        scroller.applyCss();
        scroller.layout();
        Pieces.scrollTo(scroller, target, LAND_ABOVE);
    }

    /**
     * A city category opened on one ring (0.7.28): the Services screen's
     * "Build for it ›" doors - opened as openCategory() opens it, with this
     * measure picked rather than its worst. The burial plots are the death
     * care ring; a measure no city category has opens the Overview.
     */
    void openOn(BuildAdvice.Measure m) {
        BuildAdvice.Category c = m == null ? null : BuildAdvice.category(m.category());
        if (c == null) {
            showOverview();
            return;
        }
        leaves(c);
        BuildAdvice.Measure on = m.kind() == BuildAdvice.Kind.PLOTS ? BuildAdvice.Measure.of(BuildAdvice.Kind.DEATH) : m;
        measurePicked.put(c.name(), on);
        panel.unfilter();       // ...the ring's group on show whatever another page was narrowed to
        landRing = on;
        land(() -> showCategory(c));
    }

    /**
     * ...and the way back to the why (0.7.28): the "why ›" at a ring's
     * heading opens the Services page that explains it - the road and
     * transit rings, Infrastructure's, behind "what is on the road" and
     * "who rides" since 0.7.29.
     */
    void why(BuildAdvice.Measure m) {
        switch (m.kind()) {
            case ROADS: case HIGHWAYS: ui.infrastructureScreen.open("Roads");   return;
            case TRANSIT: ui.infrastructureScreen.open("Transit"); return;
            default: {
                String[] at = ServicesScreen.pageFor(m);
                ui.servicesScreen.open(at[0], at[1]);
            }
        }
    }

    /** The key in a kept flow's properties for the scroller its wrap length is bound to (wrapToScroller()). */
    private static final String WRAPPED_TO_SCROLLER = "build.scroller";

    /**
     * A flow's wrap length bound to the menu scroller's width less the page's margins: the strip's, and a category page's
     * rows of cards. Bound once for each scroller, since a flow handed back by a kept draw is bound already and a bind
     * made every month would only churn a listener on the scroller.
     */
    void wrapToScroller(javafx.scene.layout.FlowPane flow) {
        javafx.scene.control.ScrollPane scroller = ui.menuScroller;
        if (flow.getProperties().get(WRAPPED_TO_SCROLLER) == scroller) return;
        flow.prefWrapLengthProperty().unbind();
        flow.prefWrapLengthProperty().bind(scroller.widthProperty().subtract(60));
        flow.getProperties().put(WRAPPED_TO_SCROLLER, scroller);
    }

    /** The colour of "only the city builds these": the building pink, as a tile's count of the city's own (UX7; the money blue until then). */
    static final String CITY_DOT = Palette.BUILDING;

    /** The colour of "investors build these too": the business violet. */
    static final String INVESTOR_DOT = Palette.BUSINESS;

    /** A tab's dot: who builds what is behind it (0.7.21). */
    static Region whoDot(boolean investors) {
        Region dot = Kept.region();
        dot.setMinSize(6, 6);
        Pieces.prefSize(dot, 6, 6);
        dot.setMaxSize(6, 6);
        dot.setStyle("-fx-background-color: " + (investors ? INVESTOR_DOT : CITY_DOT)
                + "; -fx-background-radius: 3;");
        return dot;
    }

    /** The key to the dots, at the right of the page's title: "● only the city builds  ● investors build too". */
    HBox keyLine() {
        Label city = Kept.label("only the city builds", whoDot(false));
        city.setGraphicTextGap(6);
        city.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label them = Kept.label("investors build too", whoDot(true));
        them.setGraphicTextGap(6);
        them.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        HBox key = Kept.row(Palette.GAP_LOOSE, city, them);
        key.setAlignment(Pos.CENTER_RIGHT);
        key.setMinWidth(Region.USE_PREF_SIZE);
        return key;
    }

    /**
     * The page's head (0.7.21): its title with the building area's swatch,
     * the key to the tabs' dots at the right, the way to the construction page
     * (0.7.22), and the receipt's dot beyond it.
     * The page had no title before; the strip was its first line.
     *
     * "Build", and on a category "Build › Healthcare" since 0.7.24, the
     * mockups' title - "Build" a way back to the Overview.
     */
    HBox buildHead(String menuTitle, EnumSet<BuildingType> categories) {
        // Kept (KP3): the way back to the Overview (the crumb) and automatic building's chip come and go, so each is a scope.
        Label title = ui.pageTitle("Build");
        HBox titled = Kept.row(10, title);
        titled.setAlignment(Pos.CENTER_LEFT);
        if (!BuildAdvice.OVERVIEW.equals(menuTitle)) {
            title.setStyle(title.getStyle() + " -fx-cursor: hand;");
            Kept.give(title.onMouseClickedProperty(), e -> showOverview());
            titled.getChildren().addAll(Kept.scope("crumb", () -> {
                Label sep = Kept.label("›");
                sep.setStyle(Palette.words(Palette.SIZE_TITLE, Palette.TEXT_MUTED) + " -fx-padding: 8 0 2 0;");
                Label where = Kept.label(menuTitle);
                where.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0;");
                return List.<javafx.scene.Node>of(sep, where);
            }));
        }
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        // ...and the way to the construction page (0.7.22): what is on site, and the hand on it.
        Label sites = stepChip("Construction ›", () -> ui.constructionScreen.show(), true);
        HBox head = Kept.row(Palette.GAP_LOOSE, titled, gap, Kept.scope("key", this::keyLine), sites,
                Kept.scope("receipt", () -> receiptCorner(menuTitle, categories)));
        // ...and, while it is on, automatic building's chip (0.7.73): the way to its cards on the Overview.
        if (ui.game.getAutoBuilder().isOn() && !BuildAdvice.OVERVIEW.equals(menuTitle)) {
            Label auto = Kept.scope("auto", () -> {
                Label chip = stepChip(AUTO_CHIP, this::showOverview, true);
                chip.setStyle(chip.getStyle() + " -fx-text-fill: " + Palette.GOOD + ";");
                return chip;
            });
            head.getChildren().add(head.getChildren().indexOf(sites), auto);
        }
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMaxWidth(Double.MAX_VALUE);
        head.setStyle("-fx-padding: 0 18 4 18;");
        return head;
    }


    /* =====================================================================
       THE BUILD MENU

       Where a page's name lands (handleAllBuildingMenus()). The 0.7.21 page's
       grid of tiles was drawn here; since UX7 a category is drawn under A
       CATEGORY'S PAGE. It sat inside BORROW, where it landed when the build
       menu was rewritten around the debt screen's tiles; it is its own section
       since 2026-09-18 so that the interface split can file it with the cards,
       not the loans.
       ===================================================================== */

    /**
     * A Build page by its name: the Overview, or a category's
     * (showCategory()). Every way into Build lands here - the categories'
     * buttons, the inbox, NEEDS YOU, a refusal's Back, an order placed - and a
     * label from before 0.7.24 lands where it always did, under its new name;
     * a name that is no category lands on the Overview rather than on an
     * empty page.
     */
    void handleAllBuildingMenus(String asked, EnumSet<BuildingType> categories) {
        BuildAdvice.Category known = asked == null || BuildAdvice.OVERVIEW.equals(asked) ? null : BuildAdvice.category(asked);
        if (known == null) showOverview();
        else showCategory(known);
    }

    /* ----------------------------- THE BUILD SHORTCUT (0.7.61, spec-land star 14) -----------------------------
     *
     * The foot of a category's page says the ground free (a cell of the
     * constraints bar's until UX7; under a hundredth of a km2 in m2 since
     * 0.7.68, LandManager.areaWords()) and has "Buy the best: North 3 · 3.4 km² · US$12.1M ›" (the offer's place
     * since 0.7.69, as the land office's rows and the refusal pages name it;
     * "Buy the best land · ..." until then), and the refusal pages each
     * gain a Buy for what they are short of - each Game.bestOffer() of its
     * need: for room, the most dry ground a dollar among the offers the city
     * can afford that are not mostly sea; on the no-land page the cheapest
     * offer of BARE GROUND that covers the shortfall (0.7.58, batch J1c: a
     * building short of ground has not asked for ore, so an offer holding a
     * priced resource is passed over - the button says so - and with none big
     * enough, the best value, bought again until it is covered); on the
     * no-deposit page the cheapest offer holding the deposit (0.7.64; the most
     * iron sites a dollar until then); on the no-coast page the
     * cheapest offer with sea. Bought as the land office's Buy buys it, paid
     * the way its toggle says, or - short - the land office's funding page,
     * sized to that offer.
     * ------------------------------------------------------------------------------------------------------- */

    /** The ground free's zoned line (0.7.109): "zoned for Iron Mining 1.6 km² ›" for one zone, "zoned for 3 industries 4.0 km² ›" for more - what they hold, free for them alone; null with no zone. */
    String zonedWords() {
        List<Zoning.Zone> zones = ui.game.getZoning().zones();
        if (zones.isEmpty()) return null;
        String who = zones.size() == 1 ? ui.policyScreen.zoning.nameOf(zones.get(0).sector()) : zones.size() + " industries";
        return "zoned for " + who + " " + LandManager.areaWords(ui.game.getLandManager().heldByZones()) + " ›";
    }

    /** Where the zoned line's door opens the Land office's Zoning (UX21 S7a): the zone's own page for one zone, the ground for more. */
    String zonedAt() {
        List<Zoning.Zone> zones = ui.game.getZoning().zones();
        return zones.size() == 1 ? ZoningScreen.zonePage(zones.get(0).sector()) : ZoningScreen.THE_GROUND;
    }

    /** The shortcut's words: "Buy land · North 3 · 0.0288 km² · US$12.1M ›" - the offer's place (0.7.69, spec-grid 2.5), its size and its listed price. */
    String bestLandWords(LandParcel p) {
        return "Buy land · " + p.where() + " · " + LandMap.area(p.getKm2()) + " · " + usdPrice(mr().shownUsd(p.getPriceUsd())) + " ›";
    }

    /** ...and its tooltip: which offer, why it is the best, and what a short city's click opens. */
    static String bestLandTip(LandParcel p, boolean funding) {
        return p.where() + " · Dry land " + LandMap.area(p.getDryKm2()) + (funding
                ? "\nInsufficient funds for this purchase. Select to review funding in Land office."
                : "\nSelect to buy now using the payment method set in Land office.");
    }

    /** Buys an offer as the land office's Buy would, then `after`; short, the land office's funding page for it. */
    void buyBestLand(LandParcel p, Runnable after) {
        List<Integer> ids = List.of(p.getId());
        if (ui.game.landNeedsFunding(ids)) {
            ui.landScreen.showLandFunding(ids);
            return;
        }
        ui.game.buyLandParcels(Kept.gesture(), ids);   // in the money of its gesture (REV-CUR1 delta 7, Game.Gated)
        after.run();
    }

    /** A refusal page's Buy: Pieces' action button, outlined and "on credit" when the city is short. */
    Pieces.ActionButton bestLandButton(LandParcel p, String words, String sub, Runnable after) {
        boolean funding = ui.game.landNeedsFunding(List.of(p.getId()));
        Pieces.Press press = new Pieces.Press(funding ? Pieces.Look.CREDIT : Pieces.Look.GO, words,
                funding ? sub + " · short: ways to pay" : sub);
        Pieces.ActionButton b = actionButton(Icons.MAP, Palette.BUILDING, ACTION_TALL, press, () -> buyBestLand(p, after));
        b.setMaxWidth(Region.USE_PREF_SIZE);
        return b;
    }

    /** The ground free's colour: the GROUND row's verdict, amber or red, and a plain figure while it is fine. */
    static String groundTone(int level) {
        return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.TEXT_HEAD;
    }

    /* =====================================================================
       WHAT IS ON THE CARD, AND WHAT IS ORDERED.

       The row the first card replaced said a name and a price; everything else
       about a building - what it costs to RUN, how much ground it eats, how
       long it takes, how many stand - was behind a hover or nowhere at all.
       Jerus, after seeing 0.7.24: "also the build card for every building, i
       think the card itself needs a redesign dont you think?" Every building
       had the one card from 0.7.25, all of them on the page at once; since UX7
       the page has a tile for each and one card, the picked one's (A CATEGORY'S
       PAGE). The figures are BuildCard's, which BuildCardCheck holds; this
       keeps the words and the layout.
       ===================================================================== */

    /** Which buildings' cards show what their (i) opens, by name. */
    final java.util.Set<String> pinnedStats = new java.util.HashSet<>();

    /** How many of each the player has typed, by building name; nothing typed has no entry. */
    final java.util.Map<String, Long> orderQty = new java.util.HashMap<>();

    /* ----- NEW, WHERE IT CAME FROM, AND WHAT A LAB IS FOR (R5, slice B2; research-design 5.5, mockup 5) ----- */

    /*
     * A building the city came to know after the founding is NEW on its card for NEW_MONTHS months (ResearchView.isNew()), unless the player has
     * seen it: a card shows NEW while the model says so and the card was not drawn in an EARLIER month. Three things say it - the card's chip and
     * violet edge, the category's dot in the strip and the strip under its head - and all three ask showsNew(), the one rule. Nothing here is saved:
     * newSeen is the screen's. In a city founded the default way ResearchView has no origin and no NEW, so no card, dot or strip changes.
     */

    /**
     * Whether a building shows NEW now: the model says it is new, and its card was not first drawn in an earlier month than this one (newSeen).
     * The card, the category's dot and the strip's line all ask this, so the three never disagree.
     */
    boolean showsNew(BuildingsTemplate t) {
        return showsNew(ResearchView.isNew(ui.game, t), newSeen.get(t.getId()), ui.game.getMonth());
    }

    /** The rule on its own: NEW while the model says so and the card was not first drawn in an earlier month (never drawn, or drawn this month, still shows it). */
    static boolean showsNew(boolean modelNew, Integer firstDrawn, int month) {
        return modelNew && (firstDrawn == null || firstDrawn >= month);
    }

    /** The card's: notes the month a NEW building's card is first drawn in (a card drawn again in that month still shows NEW), then asks showsNew(). */
    boolean seeNew(BuildingsTemplate t) {
        if (ResearchView.isNew(ui.game, t)) newSeen.putIfAbsent(t.getId(), ui.game.getMonth());
        return showsNew(t);
    }

    /** The templates that show NEW now, in the templates' order: ResearchView.newTemplates(), less those the player has seen in an earlier month. */
    List<BuildingsTemplate> shownNew() {
        List<BuildingsTemplate> out = new ArrayList<>();
        for (BuildingsTemplate t : ResearchView.newTemplates(ui.game)) if (showsNew(true, newSeen.get(t.getId()), ui.game.getMonth())) out.add(t);
        return out;
    }

    /** The ones of a list that are on a category's page. */
    static List<BuildingsTemplate> newOnPage(List<BuildingsTemplate> shown, String category) {
        List<BuildingsTemplate> out = new ArrayList<>();
        for (BuildingsTemplate t : shown) {
            BuildAdvice.Category c = BuildAdvice.categoryOf(t);
            if (c != null && c.name().equals(category)) out.add(t);
        }
        return out;
    }

    /** Where a building came from, in the strip's words: "found here, June 1979" or "from abroad, June 1955", with the mark after it where its discovery is projected ("from abroad, June 2028 (projected, 2027-2030)"). */
    static String originPlace(ResearchView.Origin o) {
        return ResearchView.marked(o.entry(), (o.source() == ResearchView.Source.HERE ? "local discovery · " : "foreign discovery · ") + CityCalendar.format(o.month()));
    }

    /**
     * The card's line on where the building came from: "Found here, June 1979 · the Institute of technology found it, 1.5 years before the world"
     * (the school the way the inbox says it, Inbox.takeResearch(); the years the way City History's flag does, one decimal and always "years"), or
     * "From abroad, June 1955". A building known by a year (no discovery behind it) came from abroad on that January.
     */
    static String originWords(ResearchView.Origin o) {
        String place = originPlace(o);
        String line = Character.toUpperCase(place.charAt(0)) + place.substring(1);
        if (o.source() == ResearchView.Source.HERE && o.entry() != null) {
            line += String.format(java.util.Locale.ROOT, " · %s · %.1f years before international availability", o.entry().field().school(), o.yearsAhead());
        }
        return line;
    }

    /** A card's line on where the building came from, in the discovery's violet for one the city found and muted for one the world had. */
    private Label originLine(ResearchView.Origin o) {
        Label line = Kept.label(originWords(o));
        line.setWrapText(true);
        line.setMinHeight(Region.USE_PREF_SIZE);
        line.setStyle(Palette.words(Palette.SIZE_LABEL, o.source() == ResearchView.Source.HERE ? Palette.DISCOVERY : Palette.TEXT_MUTED));
        return line;
    }

    /** A card's line on its licence (ResearchView.licenceWords()): in amber while a patent is being paid, in the discovery's violet for what the city found first, muted for the rest. */
    private Label licenceLine(ResearchView.Licence l) {
        Label line = Kept.label(ResearchView.licenceWords(l, v -> money(v)));
        line.setWrapText(true);
        line.setMinHeight(Region.USE_PREF_SIZE);
        line.setStyle(Palette.words(Palette.SIZE_LABEL, l.kind() == ResearchView.LicenceKind.UNDER ? Palette.WARN
                : l.kind() == ResearchView.LicenceKind.HERE ? Palette.DISCOVERY : Palette.TEXT_MUTED));
        return line;
    }

    /**
     * What a Research Lab is for (R4's star 10), one line from the model's constants: the investors' building for a prize, put up when a field's prize
     * pays for an open problem a team could finish before the world (Policy > Research), and shed after LAB_IDLE_MONTHS months idle when ordered by hand
     * with nothing to chase. In a city founded the default way there is never anything on the chase, so a lab ordered there only idles.
     */
    static String labWords(boolean defaultCity) {
        String words = String.format("Each lab has %d research posts in one field. Investors require a prize that covers the cost of finishing a project before international discovery. "
                + "Set prizes in Policy > Research. A lab you order can close after %d idle months.", Research.LAB_POSTS, Research.LAB_IDLE_MONTHS);
        return defaultCity ? words + " The default start has no eligible projects." : words;
    }

    /** A Research Lab's card's line on what a lab is for. */
    private Label labLine() {
        Label line = Kept.label(labWords(!ui.game.foundedUnfitted()));
        line.setWrapText(true);
        line.setMinHeight(Region.USE_PREF_SIZE);
        line.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return line;
    }

    /**
     * A category page's strip on what is new in it (mockup 5): "New: the Pelletising Plant (from abroad, June 1955) · the Wind Farm (found here,
     * June 1979)", for the buildings of the page that show NEW; null when none does, so a played city's page is as it was.
     */
    HBox newStrip(BuildAdvice.Category c) {
        List<BuildingsTemplate> here = newOnPage(shownNew(), c.name());
        if (here.isEmpty()) return null;
        List<String> parts = new ArrayList<>();
        for (BuildingsTemplate t : here) {
            ResearchView.Origin o = ResearchView.origin(ui.game, t);
            parts.add(t.getName() + (o == null ? "" : " (" + originPlace(o) + ")"));
        }
        Label words = Kept.label("New · " + String.join(" · ", parts));
        words.setWrapText(true);
        words.setMinHeight(Region.USE_PREF_SIZE);
        words.setMinWidth(0);
        words.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox strip = Kept.row(10, words);
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setStyle("-fx-padding: 6 12 6 12; -fx-background-color: " + Pieces.tint(Palette.DISCOVERY, .12) + "; -fx-background-radius: 4;"
                + " -fx-border-color: " + Pieces.tint(Palette.DISCOVERY, .5) + "; -fx-border-radius: 4;");
        return strip;
    }

    /** The chip's tooltip after its own words, for a category with something new on it: a line "New here: the Wind Farm, the Electric Arc Furnace". */
    static String newWords(List<BuildingsTemplate> fresh) {
        List<String> names = new ArrayList<>();
        for (BuildingsTemplate t : fresh) names.add(t.getName());
        return "\nNew · " + String.join(", ", names);
    }

    /** A category chip's mark of something new in it: a violet dot a little larger than the who-builds dot, ringed so the two are told apart. */
    static Region newDot() {
        Region dot = Kept.region();
        dot.setMinSize(8, 8);
        Pieces.prefSize(dot, 8, 8);
        dot.setMaxSize(8, 8);
        dot.setStyle("-fx-background-color: " + Palette.DISCOVERY + "; -fx-background-radius: 4;"
                + " -fx-border-color: " + Palette.TEXT_HEAD + "; -fx-border-width: 1; -fx-border-radius: 5;");
        return dot;
    }

    /* ----- PAVING, ON THE GRAVEL ROAD'S CARD (0.7.70) ----- */

    /** How many gravel roads the card's paving is set to: apart from orderQty, so Enter and the order bar never place it. */
    long paveQty;

    /**
     * PAVE THEM (0.7.70; ConstructionControl, F). Jerus: "make it an option
     * to upgrade from gravel to paved ... and that the build menu allows and
     * recommends this if better". Under the Gravel Road card's Build: what
     * paving one does and costs (pavingWords()), the tag "paving beats a new
     * Paved Road" when it does over its life a trip - the advice's own test,
     * BuildAdvice.pavingBeatsPaved(), which BuildCard.paving() reads - and
     * the two figures either way; its
     * own stepper, up to the gravel roads there are to pave, and its button
     * (pavePress()), which pays out of the treasury and puts the paving on
     * the Paved Road site (Game.paveRoads()). Null with nothing to say.
     */
    VBox pavingBlock(BuildingsTemplate gravel, String page, EnumSet<BuildingType> types) {
        BuildCard.Paving p0 = BuildCard.paving(ui.game, gravel);
        if (p0 == null) return null;
        paveQty = Math.max(0, Math.min(paveQty, p0.paveable()));
        Label head = Kept.label(PAVE_HEAD);
        head.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.ACCENT) + " -fx-font-weight: bold; -fx-padding: 6 0 0 0;");
        String[] said = pavingWords(p0, paveQty);
        Label what = Kept.label(said[0]);
        what.setWrapText(true);
        what.setStyle(wordsAt(9.5, Palette.TEXT_LABEL));
        Label against = Kept.label(said[1]);
        against.setWrapText(true);
        against.setStyle(wordsAt(9.5, Palette.TEXT_MUTED));
        Kept.tip(against, PAVE_INFO, 1000);
        VBox block = Kept.column(4, head);
        // Kept (KP3): the tag comes and goes, so it is a scope of its own.
        if (p0.beatsPaved()) block.getChildren().add(Kept.scope("beats", () -> tag(PAVE_TAG, Palette.GOOD)));
        block.getChildren().addAll(what, against);

        Label of = Kept.label(said[3]);
        of.setStyle(wordsAt(9.5, Palette.TEXT_MUTED));
        Label quoted = Kept.label(" ");
        quoted.setWrapText(true);
        quoted.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        Pieces.ActionButton pave = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL, pavePress(p0, 0), null);
        Pieces.CountSteps[] controls = new Pieces.CountSteps[1];
        Runnable reprice = () -> {
            BuildCard.Paving p = BuildCard.paving(ui.game, gravel);
            paveQty = Math.max(0, Math.min(paveQty, p.paveable()));
            controls[0].refresh().run();
            String[] words = pavingWords(p, paveQty);
            pave.show(pavePress(p, paveQty));
            quoted.setText(words[2]);
            quoted.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        };
        controls[0] = Pieces.countSteps(() -> paveQty, n -> paveQty = n, reprice);
        Button all = stepper("all", 30, () -> { paveQty = Long.MAX_VALUE; reprice.run(); });
        HBox steps = controls[0].row();
        steps.getChildren().addAll(all, of);
        steps.setAlignment(Pos.CENTER_LEFT);
        pave.onPress(() -> {
            if (paveQty <= 0) { paveQty = 1; reprice.run(); return; }
            if (ui.game.paveRoads(Kept.gesture(), paveQty)) {
                paveQty = 0;
                handleAllBuildingMenus(page, types);
            } else {
                quoted.setText("Paving refused · " + ui.game.getLastHandRefusal() + ".");
                quoted.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.BAD));
            }
        });
        reprice.run();
        block.getChildren().addAll(steps, pave, quoted);
        return block;
    }

    /** The paving's heading on the Gravel Road card. */
    static final String PAVE_HEAD = "PAVE GRAVEL ROADS";

    /** ...its tag, when paving beats a new Paved Road over its life a trip. */
    static final String PAVE_TAG = "Paving costs less per trip.";

    /** ...and the (i) on its two figures: what it costs and why it may win. */
    static final String PAVE_INFO = "Paving reuses the gravel and adds the cost of removing the old surface. "
            + "Building a Gravel Road and paving it later costs more than building a Paved Road directly. "
            + "Traffic continues until paving is complete. Any excess land becomes available. "
            + "Both costs per trip include land over the road’s lifetime.";

    /**
     * The paving's words (0.7.70), worked out without drawing them (a probe
     * reads them): {what one does and costs, its figure over its life
     * against a new Paved Road's, the quote's line for n, "of N to pave"}.
     */
    String[] pavingWords(BuildCard.Paving p, long n) {
        String does = "Traffic relief per road · " + formatter.format(Math.round(p.unit())) + " trips · Land released "
                + LandManager.areaWords(p.frees()) + " · " + unitPrice(p.one().total) + " per road";
        String against = "Lifetime cost per trip · Paving " + money(p.perTrip()) + " · New road " + money(p.pavedPerTrip());
        String quoted;
        if (n <= 0) {
            quoted = p.paving() > 0 ? formatter.format(p.paving()) + " being paved" : " ";
        } else {
            Game.BuildQuote q = ui.game.quotePave(n);
            quoted = paid(q.total, n) + " with " + paid(q.salesTax, n) + " sales tax  ·  " + atTodaysQueue(q.months)
                    + (p.paving() > 0 ? "  ·  " + formatter.format(p.paving()) + " being paved" : "");
        }
        String of = "of " + formatter.format(p.paveable()) + " available";
        return new String[] { does, against, quoted, of };
    }

    /**
     * The paving's button (0.7.70): "Pave" and "choose how many" with none
     * chosen; "Pave 3 · $85.1k" ready; held with nothing to pave, or short of
     * the cash - paving is paid out of the treasury (Game.paveRoads()). A
     * pure read.
     */
    Pieces.Press pavePress(BuildCard.Paving p, long n) {
        if (p.paveable() <= 0) return new Pieces.Press(Pieces.Look.HELD, "No roads available to pave",
                p.paving() > 0 ? "All gravel roads are being paved." : "No gravel roads are complete.");
        if (n <= 0) return new Pieces.Press(Pieces.Look.CHOOSE, "Pave", "Enter a quantity.");
        Game.BuildQuote q = ui.game.quotePave(n);
        String words = "Pave " + formatter.format(n) + " · " + paid(q.total, n);
        if (q.total > ui.game.getCash()) return new Pieces.Press(Pieces.Look.HELD, words,
                "Shortfall · " + unitPrice(q.total - ui.game.getCash()) + " · The treasury must cover paving.");
        return new Pieces.Press(Pieces.Look.GO, words, null);
    }

    /** A run of words in a TextFlow, at a size and in a colour - so a line wraps where it must and never ends in "...". */
    static javafx.scene.text.Text textRun(String s, String font, double size, String colour) {
        // Kept (KP3): the run handed back, its words, style and fill set again; underlined only where a caller says so.
        javafx.scene.text.Text run = Kept.of(javafx.scene.text.Text.class, javafx.scene.text.Text::new);
        run.setText(s);
        run.setStyle((font == null ? "" : font + " ") + "-fx-font-size: " + size + "px;");
        run.setFill(javafx.scene.paint.Color.web(colour));
        run.setUnderline(false);
        return run;
    }

    /** ...and a TextFlow of them, as wide as a card's face. */
    static javafx.scene.text.TextFlow flow(javafx.scene.Node... runs) {
        // A TextFlow is not one of Kept's boxes, so its runs are set where they differ (Kept.set).
        javafx.scene.text.TextFlow line = Kept.of(javafx.scene.text.TextFlow.class, javafx.scene.text.TextFlow::new);
        Kept.set(line.getChildren(), java.util.Arrays.asList(runs));
        line.setMinWidth(0);
        line.setPrefWidth(NEED_CARD - 24);
        line.setMaxWidth(NEED_CARD - 24);
        return line;
    }

    /** ...and what its land bar is per: a trip it takes off the road (BuildAdvice.unit()). */
    static final String ROAD_OFF = "trip of traffic relief";

    /**
     * The hero's smaller line, by kind: a home's doors and who may live
     * behind them; the branch's capital; the builders' output; an office's
     * exports at the price of a seat; a maker's other goods, what it uses and
     * what it adds at today's prices - or that it adds nothing - and a mine's
     * deposit.
     */
    String heroDetail(BuildCard.Figures f) {
        BuildingsTemplate t = f.template();
        double[] d = f.detail();
        switch (f.kind()) {
            case HOMES:
                return "Housing · " + formatter.format(d[0]) + (d[0] == 1 ? " home" : " homes") + " · Residents per home "
                        + formatter.format(d[1]) + (d[2] > 0 ? " · adults only" : " · children welcome");
            case BRANCH:
                return "Paid-in capital · " + money(d[0]);
            case POINTS:
                return "City construction output · " + formatter.format(d[0]) + " pts/month";
            case PUMP:
                // A filling station (0.7.83): the pump price on today's wholesale.
                return d.length < 2 || !(d[0] > 0) ? "Petrol price unavailable"
                        : "Pump price · " + unitPrice(d[0]) + "/L · Wholesale " + unitPrice(d[1]) + "/L";
            case BERTHS:
                // A sea terminal (0.7.86): the kind's month - what could go by sea, the berths, the share at sea.
                if (d.length < 3) return "";
                return "Eligible cargo last month · " + shortNumber(d[0]) + " t · Berth capacity "
                        + shortNumber(d[1]) + " t, " + Math.round(d[2] * 100) + "% covered";
            case BRIDGE:
                // A long bridge (ET6): what it links once it stands; its crossing is on the card's own line.
                return "The bridge connects the destination to the city. The price covers both landings. The order adds the span cost.";
            case SLOTS:
                // An offshore platform (0.7.91): the city's sea sites it may stand on (a floating platform past the jacket's depth, DW1), the slots standing, the wells in them.
                if (d.length < 3) return "";
                return "Maximum water depth · " + formatter.format(Math.round(ham.citybuildersim.sectors.Oil.FLOATING_MAX_DEPTH_M))
                        + " m · Eligible offshore sites " + formatter.format(d[0]) + ", "
                        + formatter.format(d[1]) + " well slots · " + formatter.format(d[2]) + " wells";
            case PIPE:
                // A kilometre of crude pipeline (0.7.91): the kilometres standing, the fields piped, the shuttle's tonnes.
                if (d.length < 3) return "";
                return "A complete pipeline replaces shuttle tankers. Installed length · " + formatter.format(d[0]) + " km · Connected fields "
                        + formatter.format(d[1]) + " · " + shortNumber(d[2]) + " t by tanker this month";
            case TANKS:
                // Oil storage (0.7.85): what is in store now, against what may be.
                if (d.length < 2) return "";
                return StrategicReserve.isReserve(t)
                        ? "You control purchases and releases. Crude oil · " + shortNumber(d[0]) + " t held of "
                                + shortNumber(d[1]) + " t of capacity"
                        : "Refiners reserve a month of crude storage. Products share the rest. Crude · "
                                + shortNumber(d[0]) + " t on hand of " + shortNumber(d[1]) + " t";
            case OFFICE:
                // ...a Research Lab (BMD1) sells nothing: what it earns is its part of a prize (Research, THE PRIZE).
                if (ResearchView.isLab(t)) return "Labs earn research prizes instead of sales revenue.";
                return f.addsNothing() ? "Net export revenue is zero or negative at current prices."
                        : "Export revenue · " + money(f.valueAdded()) + "/month · " + unitPrice(d[0]) + " per seat per month";
            case MAKER: {
                // ...a planted stand (BMD1) has no inputs and sells nothing: it read "its inputs cost more than it makes".
                if (ham.citybuildersim.sectors.Forestry.isStand(t)) return "The stand replenishes the forest and generates no sales.";
                List<String> parts = new ArrayList<>();
                if (ham.citybuildersim.sectors.Refining.isConversionUnit(t)) {
                    // A conversion unit (0.7.80): the hero names its feed, and this what the feed becomes.
                    parts.add("Outputs · " + goodsList(ham.citybuildersim.sectors.Refining.madeBy(f.newUnit())) + " · Inputs · Refinery feedstock"
                            + (t.refineryUnit() == ham.citybuildersim.sectors.RefineryFlow.Kind.HYDROCRACKER
                            ? " and reformer hydrogen" : ""));
                } else if (ham.citybuildersim.sectors.Refining.isCrudeUnit(t)) {
                    // A crude unit (0.7.76): the hero names its crude, and this what the crude becomes.
                    parts.add(crudeUnitWords(ham.citybuildersim.sectors.Refining.madeBy(f.newUnit())));
                } else {
                    java.util.Map<Good, Double> others = new java.util.LinkedHashMap<>(f.newUnit().goodsMade());
                    others.remove(f.good());
                    if (!others.isEmpty()) parts.add("Other outputs · " + goodsList(others));
                    if (!f.newUnit().goodsUsed().isEmpty()) parts.add("Inputs · " + goodsList(f.newUnit().goodsUsed()));
                }
                parts.add(f.addsNothing() ? "Inputs cost as much as or more than output at current prices."
                        : "Value added at current prices · " + money(f.valueAdded()) + "/month");
                if (d.length == 3 && t.isPlatformWell()) {
                    // ...a platform's well (0.7.91): a slot on a platform standing, not a deposit of its own; its oil the offshore pool's (0.7.93).
                    parts.add("Platform slots · " + formatter.format(d[0]) + " installed · "
                            + formatter.format(d[1]) + " committed · " + shortNumber(d[2]) + " t offshore");
                } else if (d.length == 3 && BuildCard.stands(ui.game, t) == null) {
                    // ...a land Oil Well's count is its dry sites alone (0.7.103, Jerus's B): "dry" on it. A building on a typed
                    // resource's sites says where it stands on its own line since 0.7.142 (materialsWords()).
                    parts.add("Deposit required · The city owns " + formatter.format(d[0]) + BuildCard.siteCountWord(t) + ", "
                            + formatter.format(d[1]) + " committed · " + shortNumber(d[2]) + " t remaining");
                }
                return String.join(" · ", parts);
            }
            default:
                return "";
        }
    }

    /**
     * What a crude unit's crude becomes, for its card's line (0.7.76): the
     * petrol and diesel the city burns, and the rest it ships, in litres -
     * "into 580,170 L of petrol and 1,402,078 L of diesel, and 7.7M L of four
     * products it ships". Off Refining.madeBy(), the model's slate.
     */
    static String crudeUnitWords(java.util.Map<Good, Double> made) {
        double petrol = made.getOrDefault(Good.PETROL, 0.0), diesel = made.getOrDefault(Good.DIESEL, 0.0), rest = 0;
        int others = 0;
        for (java.util.Map.Entry<Good, Double> e : made.entrySet()) {
            if (e.getKey() == Good.PETROL || e.getKey() == Good.DIESEL || !(e.getValue() > 0)) continue;
            rest += e.getValue();
            others++;
        }
        String words = "Outputs · " + formatter.format(Math.round(petrol)) + " L of petrol and "
                + formatter.format(Math.round(diesel)) + " L of diesel";
        if (others > 0) words += ", and " + shortNumber(rest) + " L of " + (others == 1 ? "one product" : others + " products")
                + " for export";
        return words;
    }

    /**
     * What a refinery's conversion unit is, in sentences, before its products
     * (0.7.80, batch O4): its size and its feed, where the feed comes from,
     * what its kind needs or does that the others do not, and when it runs -
     * off the template and RefineryFlow's own figures.
     */
    static List<String> conversionUnitLines(BuildingsTemplate t) {
        ham.citybuildersim.sectors.RefineryFlow.Kind k = t.refineryUnit();
        List<String> out = new ArrayList<>();
        out.add(String.format("Capacity · %s barrels/day. The %s processes %s litres of %s per month from the refinery’s own output.",
                formatter.format(Math.round(t.feedPerMonth() / ham.citybuildersim.sectors.RefineryFlow.LITRES_A_MONTH_PER_BARREL_A_DAY)),
                k.unitName().toLowerCase(), formatter.format(Math.round(t.feedPerMonth())), k.feed().words()));
        switch (k) {
            case REFORMER:
                out.add("Only the reformer supplies hydrogen to the hydrocracker.");
                break;
            case HYDROCRACKER:
                out.add(String.format("The hydrocracker needs reformer hydrogen. Each barrel of heavy naphtha reformed supplies enough to treat %.2f barrels of gas oil.",
                        ham.citybuildersim.sectors.RefineryFlow.HYDROGEN_MADE / ham.citybuildersim.sectors.RefineryFlow.HYDROGEN_USED));
                break;
            case ALKYLATION:
                out.add("The unit needs cracked gas from a cracking unit or a coker.");
                break;
            case COKER:
                out.add("A coker converts heavy residue into lighter products and coke. Without it, the refinery burns any residue it cannot blend into fuel oil.");
                break;
            case ASPHALT:
                out.add("Only local heavy crude supplies the residue this unit needs.");
                break;
            default:
                break;
        }
        out.add("Processing requires a positive margin over the value of unprocessed feedstock. Units with higher margins get feedstock first.");
        return out;
    }

    /** Goods and their counts: "1,320 t of iron ore", "5,000 kg of dairy and eggs and 1,400 kg of meat". */
    static String goodsList(java.util.Map<Good, Double> goods) {
        List<String> out = new ArrayList<>();
        for (java.util.Map.Entry<Good, Double> e : goods.entrySet()) {
            out.add(formatter.format(Math.round(e.getValue())) + BuildCard.goodWords(e.getKey()));
        }
        if (out.size() <= 1) return out.isEmpty() ? "" : out.get(0);
        return String.join(", ", out.subList(0, out.size() - 1)) + " and " + out.get(out.size() - 1);
    }

    /**
     * The builders' two offers (FC1; FC2), a small line under the price row: the city's builders' premium on the work
     * and the months queued at home, and the foreign crews' excess and the months past which the queue is theirs - in
     * Palette.WARN while an order placed now sends work abroad or pays a premium, else in the label's tone. Every figure
     * is the model's (BuildingManager.foreignTerms(), scarcityPremium()); the foreign crews' share and threshold are the
     * card's own order's, one of {@code template} (REV-FC2; Game.abroadOfOrder()): what the price row's quote
     * charges for its work past the threshold. Null with no trade on (the founding's first month, or the switch off),
     * the row as it always was.
     */
    Label shortLine(BuildingsTemplate template) {
        BuildingManager bm = ui.game.getBuildingManager();
        BuildingManager.ForeignTerms now = bm.foreignTerms();
        BuildingManager.OrderAbroad t = ui.game.abroadOfOrder(template, 1);
        if (now == null || t == null) return null;
        boolean abroad = t.buildings() > 0;
        long premiumPct = Math.round(bm.scarcityPremium() * 100);
        Label line = Kept.label(String.format("Construction %s · Queue ≈ %.1f months · Foreign crews +%d%% per point%s",
                premiumPct > 0 ? String.format("+%d%%", premiumPct) : "at base price",
                now.monthsQueued(), Math.round(t.share() * 100),
                abroad ? String.format(" beyond %.1f months, paid abroad", t.thresholdMonths())
                        : String.format(" beyond %.1f months", t.thresholdMonths())));
        line.setStyle(wordsAt(9.5, abroad || premiumPct > 0 ? Palette.WARN : Palette.TEXT_LABEL));
        line.setWrapText(true);
        line.setMinWidth(0);
        Tooltip tip = Kept.tip(line, buildersShortInfo(ui.game.getCurrency()), 1000);
        tip.setWrapText(true);
        tip.setMaxWidth(320);
        return line;
    }

    /**
     * What the builders' premium and the foreign contractor are, in two sentences, from the model's own constants
     * (BuildersShort): the build card's line says it in its tooltip, the Construction page's gauge in its (i). The city's
     * money by its name, never a typed sign (FM1; MoneyWordsCheck), and as an argument of the format, never inside its
     * template (REV-FC2b: a typed "100% Crown" threw; MoneyWordsCheck 4).
     */
    public static String buildersShortInfo(Currency money) {
        return String.format("After repairs, a queue over %.0f months raises local construction prices by up to %.0f%%. "
                + "Foreign crews charge the local price plus a premium in foreign currency. At parity the premium is %.0f%% of the world price. "
                + "A stronger %s lowers the premium. The initial premium cannot exceed %.0f%%. "
                + "Foreign crews take work beyond a queue of at most %.0f months and receive payment abroad. "
                + "They can supply any volume. Their premium rises with volume to a maximum of %.0f%%. "
                + "Below %.0f months, local builders export unused capacity.",
                BuildersShort.KNEE_MONTHS, BuildersShort.CEILING * 100, BuildersShort.FOREIGN_EXCESS * 100, money.name(),
                BuildersShort.capShare() * 100, BuildersShort.KNEE_MONTHS + BuildersShort.SURE_MONTHS,
                BuildersShort.CEILING * 100, BuildersShort.KNEE_MONTHS);
    }

    /**
     * The two bars. Bar 1 is money per unit of the hero - the price per
     * resident, per customer, per thousand meals, per tonne a month, per
     * patient - or for a maker and an office the price in months of what it
     * adds or exports. Bar 2 is the category's scarce resource: land per unit
     * on a market card, the posts the city likely cannot fill per 10,000
     * served on a city card (none for one with no posts), the posts the city
     * could not staff of every 100 on an office's. Both read "—" with no
     * track when there is nothing to price against.
     */
    List<javafx.scene.Node> cardBars(BuildCard.Figures f, BuildCard.Group group, BuildAdvice.Measure m) {
        double wide = NEED_CARD - 26;
        boolean track = group.track() && !f.addsNothing();
        String[] words = barWords(f, m);
        List<javafx.scene.Node> out = new ArrayList<>();
        // Kept (KP3): each bar is a scope of its own, since the second comes and goes.
        VBox money = Kept.scope("money", () -> barRow(words[0], words[1], group.share1(f), Palette.MONEY, wide, null, track));
        // ...and what its money is struck at (0.7.45; the UI spec's 2.10), behind an (i) after its words.
        if (!money.getChildren().isEmpty() && money.getChildren().get(0) instanceof HBox head) {
            boolean road = f.kind() == BuildCard.Kind.CITY && f.bar2Kind() == BuildCard.Bar2.LAND;
            String info = road ? roadBarInfo(f.template()) : moneyBarInfo();
            WorksValue.Value value = f.kind() == BuildCard.Kind.CITY ? BuildCard.worksValue(ui.game, f.template(), m) : null;
            if (value != null) info += "\n" + planWords(value);
            String moneyInfo = info;
            head.getChildren().add(1, Kept.scope("info", () -> infoButton(moneyInfo, false)));
        }
        out.add(money);
        // None for a city building with no posts: its needs line says so.
        if (words[2] == null) return out;
        boolean land = f.bar2Kind() == BuildCard.Bar2.LAND;
        out.add(Kept.scope("second", () -> barRow(words[2], words[3], group.share2(f), land ? Palette.BUILDING : Palette.PEOPLE, wide,
                land ? Icons.LAND : Icons.STAFF, track)));
        return out;
    }

    /** The bars' labels and figures: {label 1, figure 1, label 2, figure 2}, label 2 null for no second bar. */
    static String[] barWords(BuildCard.Figures f, BuildAdvice.Measure m) {
        String label1, value1;
        if (f.inMonths()) {
            label1 = f.kind() == BuildCard.Kind.OFFICE ? "Price in months of export revenue" : "Price in months of value added";
            value1 = Double.isFinite(f.bar1()) ? String.format("%.1f mo", f.bar1()) : "—";
        } else {
            label1 = BuildCard.ROAD_PER.equals(f.per())
                    ? "cost per trip · " + BuildAdvice.LIFE_MONTHS / 12 + " years including land"
                    : "cost per " + f.per();
            value1 = Double.isFinite(f.bar1()) ? money(f.bar1()) : "—";
        }
        switch (f.bar2Kind()) {
            case LAND:
                return new String[] {label1, value1,
                        f.inMonths() ? "land per " + money(1) + " of monthly value added"
                                : f.kind() == BuildCard.Kind.CITY ? "land per " + ROAD_OFF : "land per " + f.per(),
                        landWords(f.bar2())};
            case UNSTAFFABLE:
                return new String[] {label1, value1, "Unfilled jobs per 100 including arrivals",
                        Double.isFinite(f.bar2()) ? String.format("%.0f", f.bar2()) : "—"};
            case UNFILLED:
                return new String[] {label1, value1, "Unfilled jobs per 10,000 " + BuildCard.perPlural(m),
                        perTenThousand(f.bar2())};
            default:
                return new String[] {label1, value1, null, null};
        }
    }

    /** The land a bar reads, kept in square feet, as every area reads since 0.7.68 (LandManager.areaWords(): "23.2 m²", "0.0743 km²"); a dash for none. */
    static String landWords(double sqFt) {
        if (!Double.isFinite(sqFt)) return "—";
        return LandManager.areaWords(sqFt);
    }

    /**
     * THE INVESTORS' LINE, on a market card: if investors have an order on
     * its site, that, with the count and the wait; otherwise the sector's own
     * word for the month (Game.getLastInvestment(), filed per sector, so it
     * can name another building) - and then, in amber, "this one:" and the
     * first gate this building fails for them now, unless the word already
     * names it (BuildCard.Investors). The word is not saved, so after a load
     * the line says nothing was recorded until a month runs. A click opens
     * the owner's Investors page, which keeps the rules it builds by;
     * the tooltip carries the whole word and the investors' estimate.
     */
    HBox investorsLine(BuildingsTemplate t, BuildCard.Investors inv) {
        String[] said = investorsWords(inv);
        // ...the Truck Depot's line is Freight's own (FR4): "Freight would build one: 18 trucks over its depots' room".
        BuildCard.Depot depot = BuildCard.depot(ui.game, t);
        String who = depot == null ? "Investors" : inv.owner().key();
        if (depot != null) said = new String[] {depotWords(depot, inv), said[1]};
        double size = 9.5;
        javafx.scene.text.TextFlow line = Kept.of(javafx.scene.text.TextFlow.class, javafx.scene.text.TextFlow::new);
        List<javafx.scene.Node> runs = new ArrayList<>(List.of(
                textRun(who, Palette.Fonts.sansSemiBold(), size, Palette.BUSINESS),
                textRun(said[0], null, size, Palette.TEXT_MUTED)));
        if (said[1] != null) runs.add(textRun(said[1], null, size, Palette.WARN));
        Kept.set(line.getChildren(), runs);
        line.setMinWidth(0);
        HBox.setHgrow(line, Priority.ALWAYS);
        HBox row = Kept.row(5, icon(Icons.SECTOR, Palette.BUSINESS, 12), line);
        row.setAlignment(Pos.TOP_LEFT);
        row.setStyle("-fx-cursor: hand;");
        investorsTip(row, inv);
        Kept.give(row.onMouseClickedProperty(), e -> ui.sectorScreen.openSectorBooks(inv.owner(), "Investors"));
        return row;
    }

    /** The investors' whole word for the month and their estimate of one, over a line about them. */
    private static void investorsTip(javafx.scene.Node over, BuildCard.Investors inv) {
        Tooltip tip = Kept.tip(over, (inv.word().isEmpty() ? "No investment decision has been recorded since founding or loading. Advance one month."
                : inv.word()) + "\nOwner’s estimated profit · " + money(inv.estimate()) + "/month"
                + "\nOpen " + inv.owner().key() + " > Investors.", 300);
        tip.setWrapText(true);
        tip.setMaxWidth(420);
    }

    /**
     * The Truck Depot's line after "Freight" (FR4, the study's board 4): while a depot of it is on site for investors
     * it is building (investorsWords()' own count and wait); else whether Freight would build one now - the trucks
     * past its depots' room, the order's own test (BuildCard.depot(), Haulage.depotToOrder()) - or what it waits for.
     */
    String depotWords(BuildCard.Depot d, BuildCard.Investors inv) {
        if (inv.theirs()) {
            return " · Construction · " + formatter.format(inv.onSite()) + " on site · " + atTodaysQueue(inv.months())
                    + (inv.yoursToo() ? " · Includes city orders" : "");
        }
        String over = formatter.format(Math.round(d.onStreet())) + " trucks above depot capacity";
        if (d.wouldBuild()) return " would build a depot. Excess · " + over;
        if (!(d.trucks() > 0)) return " has no trucks and needs no depot.";
        if (d.onStreet() > 0) return " would defer construction. Excess · " + over + " · Threshold " + formatter.format(Math.round(d.waitsFor()));
        return " has sufficient depot space.";
    }

    /** Tonnes a year as the berth cards say them: "2.4 Mt a year", "310 kt a year", "850 t a year". */
    static String tonnesAYear(double tonnes) {
        if (!Double.isFinite(tonnes) || tonnes <= 0) return "0 t a year";
        if (tonnes >= 1_000_000) return String.format("%.1f Mt a year", tonnes / 1_000_000);
        if (tonnes >= 1_000) return String.format("%.0f kt a year", tonnes / 1_000);
        return String.format("%.0f t a year", tonnes);
    }

    /**
     * A SEA TERMINAL'S PAYBACK LINE (FR4; the study's board 4: "a line ports
     * never had"). With the port dues (FR3) a berth has one, and the advice
     * judges it (BuildAdvice.berthPayback(), which BuildCard.payback() hands
     * over): "pays back in 11 years: dues D$0.5M a month on 2.4 Mt a year"
     * in green when one more would, else why not in amber - too few tonnes
     * with no berth, the dues at nothing, the dues under its upkeep - or in
     * grey: the berths already take every tonne, or no cargo of its kind
     * crosses the boundary yet. The tooltip has the dues a tonne, the tonnes
     * the advice waits for and the price.
     */
    HBox paybackLine(BuildAdvice.BerthPayback p) {
        String kind = p.terminal().berthCargo().label().toLowerCase();
        String lead, rest, tone = Palette.TEXT_MUTED;
        switch (p.state()) {
            case PAYS:
                lead = "Payback period · " + yearsWords(p.years());
                rest = " · Dues " + money(p.dues()) + "/month on " + tonnesAYear(p.carriedAYear())
                        + (p.upkeep() > 0 ? " · Monthly upkeep " + money(p.upkeep()) : "");
                tone = Palette.GOOD;
                break;
            case SHORT:
                lead = "Below the investment threshold";
                rest = " · " + tonnesAYear(p.uncovered() * 12) + " of " + kind + " above capacity · Threshold "
                        + tonnesAYear(p.needed() * 12) + " at current dues";
                tone = Palette.WARN;
                break;
            case COVERED:
                lead = "No additional revenue";
                rest = " · Existing and planned berths cover all " + kind + " traffic.";
                break;
            case NO_DUES:
                lead = "No payback";
                rest = " · Port dues are zero.";
                tone = Palette.WARN;
                break;
            case UPKEEP:
                lead = "No payback";
                rest = " · Dues " + money(p.dues()) + "/month · Upkeep " + money(p.upkeep()) + "/month";
                tone = Palette.WARN;
                break;
            default:
                lead = "No payback yet";
                rest = " · No trade in " + kind + " cargo";
                break;
        }
        javafx.scene.text.TextFlow line = Kept.of(javafx.scene.text.TextFlow.class, javafx.scene.text.TextFlow::new);
        Kept.set(line.getChildren(), List.of(
                textRun(lead, Palette.Fonts.sansSemiBold(), 9.5, tone), textRun(rest, null, 9.5, Palette.TEXT_MUTED)));
        line.setMinWidth(0);
        HBox.setHgrow(line, Priority.ALWAYS);
        HBox row = Kept.row(5, icon(Icons.COIN, tone, 12), line);
        row.setAlignment(Pos.TOP_LEFT);
        Tooltip tip = Kept.tip(row, String.format("%s · Dues %s/t · Additional freight %s of %s above capacity · Price %s%s. "
                + "Recommendation threshold for excess freight · %s. Set port dues in Policy > Taxes > Port dues.",
                p.terminal().getName(), money(p.duesRate()), tonnesAYear(p.carriedAYear()), tonnesAYear(p.uncovered() * 12),
                unitPrice(p.price()), p.upkeep() > 0 ? " · Monthly upkeep " + money(p.upkeep()) : "",
                Double.isFinite(p.needed()) ? tonnesAYear(p.needed() * 12) : "never"), 300);
        tip.setWrapText(true);
        tip.setMaxWidth(420);
        return row;
    }

    /**
     * WHERE A SEA TERMINAL STANDS, once the city owns shore on more than one landmass (ET5, 2026-10-25): a chip for each landmass
     * with shore (Game.portLandmassChoices(), home first; an island no port links says so), the one the order would stand on
     * lit, and under them what a terminal there links (LandmassView.linkWords()). A pick is the model's (Game.choosePortLandmass():
     * one order's, forgotten at the month's settle), so it survives the funding page and a redraw; this only reads it back, and
     * `after` reprices the card's quote line for it. Null for a city on one landmass and where only home has shore (there is
     * nothing to choose): the card is the card it was. A city whose only shore is on an island is shown it, so that the island
     * can be picked.
     */
    VBox portChooser(BuildingsTemplate template, Runnable after) {
        List<Landmasses.Row> choices = ui.game.portLandmassChoices(template);
        if (!LandmassView.chooserShown(choices)) return null;
        Landmasses lms = ui.game.getLandManager().getLandmasses();
        VBox box = Kept.column(3);
        Runnable[] draw = new Runnable[1];
        draw[0] = () -> {
            box.getChildren().clear();
            int at = lms.portLandmass(template.getId(), Landmasses.CHOSEN);
            Label where = Kept.label(LandmassView.CHOOSER_LABEL);
            where.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            String[] names = LandmassView.choiceNames(choices);
            javafx.scene.layout.FlowPane chips = Pieces.chipStrip(names, LandmassView.currentChoice(choices, at), Palette.SIZE_CAPTION, name -> {
                for (int i = 0; i < names.length; i++) {
                    if (names[i].equals(name)) ui.game.choosePortLandmass(template, choices.get(i).id());
                }
                draw[0].run();
                after.run();
            });
            chips.setAlignment(Pos.CENTER_LEFT);
            box.getChildren().addAll(where, chips);
            String links = LandmassView.linkWords(lms, at);
            if (!links.isEmpty()) {
                // Kept (KP3): what a terminal there links comes and goes, so it is a scope of its own.
                box.getChildren().add(Kept.scope("links", () -> {
                    Label words = Kept.label(links.substring(0, 1).toUpperCase() + links.substring(1) + ".");
                    words.setWrapText(true);
                    words.setStyle(Palette.words(Palette.SIZE_CAPTION, lms.linked(at) ? Palette.GOOD : Palette.WARN));
                    return words;
                }));
            }
        };
        draw[0].run();
        return box;
    }

    /**
     * WHERE A LONG BRIDGE GOES (ET6, 2026-10-26): a chip for each landmass the city owns but home (Game.bridgeChoices(); home
     * alone where it owns no other, and then no chips), the one the order is for lit (Game.bridgeLandmass(): the card's pick, else
     * the rule), and under them the crossing the model surveyed to it - its length and depth, the span and the landings, or the
     * survey's refusal in its own words (bridgeWords()). A pick is the model's (Game.chooseBridgeLandmass(): one order's, forgotten at
     * the month's settle), so it survives the funding page and a redraw; `after` reprices the card's quote line for it.
     */
    VBox bridgeBlock(BuildingsTemplate template, Runnable after) {
        if (BuildCard.bridge(ui.game, template) == null) return null;
        VBox box = Kept.column(3);
        Runnable[] draw = new Runnable[1];
        draw[0] = () -> {
            box.getChildren().clear();
            List<Landmasses.Row> choices = ui.game.bridgeChoices(template);
            // Kept (KP3): the chips come and go with the landmasses the city owns, so they are a scope; so is the survey's line.
            if (LandmassView.chooserShown(choices)) {
                box.getChildren().addAll(Kept.scope("toward", () -> {
                    Label to = Kept.label("Destination");
                    to.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                    String[] names = LandmassView.choiceNames(choices);
                    javafx.scene.layout.FlowPane chips = Pieces.chipStrip(names, LandmassView.currentChoice(choices, ui.game.bridgeLandmass(template)), Palette.SIZE_CAPTION, name -> {
                        for (int i = 0; i < names.length; i++) {
                            if (names[i].equals(name)) ui.game.chooseBridgeLandmass(template, choices.get(i).id());
                        }
                        draw[0].run();
                        after.run();
                    });
                    chips.setAlignment(Pos.CENTER_LEFT);
                    return List.<javafx.scene.Node>of(to, chips);
                }));
            }
            BuildCard.Bridge b = BuildCard.bridge(ui.game, template);
            if (b != null) {
                box.getChildren().add(Kept.scope("survey", () -> {
                    String[] words = bridgeWords(b);
                    Label line = Kept.label(words[0]);
                    line.setWrapText(true);
                    line.setMinHeight(Region.USE_PREF_SIZE);
                    line.setStyle(wordsAt(9.5, words[1]));
                    return line;
                }));
            }
        };
        draw[0].run();
        return box;
    }

    /** NO_BRIDGE's reason for an order, in the survey's words (BridgeView.refusal()); `old` where the survey says none. */
    String noBridgeWhy(BuildingsTemplate t, String old) {
        String why = t == null ? null : BridgeView.refusal(ui.game.bridgeSurvey(t), ui.game.getLandManager().getLandmasses());
        return why != null ? why : old;
    }

    /**
     * "Build a port there" (ET5): the sea terminal's card on the Infrastructure page, with the landmass chosen for its next order
     * (Game.choosePortLandmass(): one order's), so that a notice's button and the no-land page's door land on the card ready to
     * order a terminal on the ground no port links. The category alone where the catalogue has no terminal.
     */
    void openPortCardFor(int landmass) {
        BuildingsTemplate port = LandmassView.portFor(ui.game.getBuildingManager().getTemplates());
        if (port == null) {
            openCategory(BuildAdvice.ROADS);
            return;
        }
        ui.game.choosePortLandmass(port, landmass);
        openOnBuilding(BuildAdvice.ROADS, port.getName());
    }

    /** NO_COAST's reason for an order in the words of the old refusal (`old`), or - once the city owns ground on more than one landmass - on the landmass the card picked (LandmassView.noShoreQuote()). */
    String noCoastWhy(BuildingsTemplate t, String old) {
        Landmasses lms = ui.game.getLandManager().getLandmasses();
        String island = t == null ? null : LandmassView.noShoreQuote(lms, Ports.isPort(t), lms.chosen(t.getId()));
        return island != null ? island : old;
    }

    /** Years as a payback says them: "11 years", "1.5 years", "over 100 years". */
    static String yearsWords(double years) {
        if (!Double.isFinite(years)) return "No payback";
        if (years >= 100) return "over 100 years";
        if (years >= 9.5) return Math.round(years) + " years";
        String one = String.format("%.1f", years);
        return one + (one.equals("1.0") ? " year" : " years");
    }

    /**
     * The line's words after "Investors": {what they are doing or last said,
     * " · this one: " and the gate - or null}.
     */
    String[] investorsWords(BuildCard.Investors inv) {
        String word = inv.word();
        String rest;
        if (inv.theirs()) {
            rest = " · Construction · " + formatter.format(inv.onSite()) + " on site · " + atTodaysQueue(inv.months())
                    + (inv.yoursToo() ? " · Includes city orders" : "");
        } else if (word.isEmpty()) {
            rest = " · No decision recorded since founding or loading";
        } else if (word.startsWith("Holding: ")) {
            rest = " · Deferred · " + word.substring("Holding: ".length());
        } else {
            rest = " · " + word;
        }
        // ...a materials building's first gate its sector's planner's, in its words (0.7.142): the planner asks before consider().
        if (inv.showPlanned()) return new String[] {rest, " · Selected building · " + inv.planned().why()};
        // ...and where it passes the planner's, consider()'s, which buildStack() asks after it (the licence, above all).
        boolean planned = inv.planned() != null && !inv.planned().passes();
        return new String[] {rest, !planned && inv.showOwn() ? " · Selected building · " + gateWords(inv.own()) : null};
    }

    /** A gate, in the words its own refusal uses: the deposit, the licence, the staffing test's why, landReason()'s land, the estimate's loss, consider()'s interest on its whole cost (0.7.122), and a landlord's home's mortgage lender (I13-L). */
    String gateWords(BuildCard.Gate gate) {
        switch (gate.kind()) {
            case DEPOSIT:
                // ...a land Oil Well's count is its dry sites alone (0.7.103, Jerus's B): said so.
                if (BuildCard.DRY_OIL.equals(gate.why())) {
                    return "Insufficient onshore oil sites (owned " + formatter.format(gate.a()) + ", "
                            + formatter.format(gate.b()) + " committed)";
                }
                return "Insufficient " + (gate.why() == null ? "iron" : gate.why()) + " sites (owned "
                        + formatter.format(gate.a()) + ", " + formatter.format(gate.b()) + " committed)";
            case LICENCE:
                return "Required · " + formatter.format(Math.ceil(gate.a() - 1e-9)) + " " + jobPlural(gate.licence())
                        + " · Available " + formatter.format(Math.floor(gate.b() + 1e-9));
            case STAFFING:
                return gate.why();
            case LAND:
                // ...and what the other sectors' zones hold, as the investors' word says it (0.7.109, Z2).
                return "Land required · " + LandManager.areaWords(gate.a()) + " · Available "
                        + LandManager.areaWords(gate.b()) + (gate.why() == null ? "" : " · " + gate.why());
            case INTEREST:
                return interestWords(gate);
            case LENDER:
                return lenderWords(gate);
            default:
                // ...a conversion unit nothing feeds (0.7.103, Jerus's B): no feed, not a loss.
                if (gate.why() != null) return gate.why();
                return gate.a() > 0 ? "Estimated loss · " + money(gate.a()) + "/month" : "No expected profit";
        }
    }

    /**
     * An INTEREST gate in words (0.7.122, batch C1): what one would earn a
     * month against PROFIT_OVER_INTEREST times its interest on its whole cost
     * - a month's interest and the rate it is struck at, the real one the
     * test reads (BusinessInvestment.realTestRate()), so the two figures make
     * each other - every figure the model's test's (Game.interestTest());
     * or, under a borrowing ban, consider()'s words for it.
     */
    static String interestWords(BuildCard.Gate gate) {
        if (gate.why() != null) return gate.why();
        Game.InterestTest test = gate.test();
        String bar = String.format("%.2f× interest on total cost (%s/month at %.2f%%)",
                BusinessInvestment.PROFIT_OVER_INTEREST, money(test.interest()), test.real() * 100);
        return gate.a() > 0 ? "Estimated profit · " + money(gate.a()) + "/month · Required profit " + bar
                : "Estimated loss · " + money(-gate.a()) + "/month · Required profit " + bar;
    }

    /**
     * A LENDER gate in words (I13-L): the mortgage lender's test of a landlord's home, in the lender's words and the figures of
     * Game.lenderTest() - the call the landlords' order makes (Mortgage.Decision.refusal()'s sentence, with the loan and the payment
     * it reads). Short of the down payment: what the lender wants of its own funds and what it would put in. Otherwise: what it would
     * lend, the payment a month at the rate the lender tests it at (the real rate, under the insured one when inflation is
     * expected), the rent left after carrying the building, and the cover that gives against the cover the lender asks.
     */
    static String lenderWords(BuildCard.Gate gate) {
        Game.LenderTest t = gate.lender();
        if (t.shortOfDown()) {
            return String.format("Required down payment · %s (%.0f%%) · Available cash %s",
                    money(t.down()), (1 - t.maxLoanToCost()) * 100, money(t.cash()));
        }
        if (Mortgage.Decision.DEBT_TO_INCOME.equals(t.decision().trimmedBy()))
            return "The mortgage exceeds the debt-to-income limit based on annual net rent.";
        String rate = t.tested() < t.insured()
                ? String.format("Real rate %.2f%% (insured rate %.2f%% less expected inflation)", t.tested() * 100, t.insured() * 100)
                : String.format("Insured rate %.2f%%", t.insured() * 100);
        String lends = "Mortgage · " + money(t.loan()) + " · Monthly payment " + money(t.payment()) + " · " + rate + " · ";
        return t.noi() > 0
                ? lends + String.format("Net operating income %s/month · Debt service coverage %.2f× · Minimum %.2f×",
                        money(t.noi()), t.coverage(), t.asks())
                : lends + String.format("Rent does not cover operating costs. Minimum debt service coverage · %.2f×", t.asks());
    }

    /* =====================================================================
       THE MATERIALS' LINES (0.7.142, batch I13; docs/studies/spec-materials.md
       2.13, its last bullet)

       A materials building's card says, under the investors' line, what the
       0.7.25 card could not (BuildCard, THE MATERIALS' CARDS): where it
       stands - "stands on 20 sites of one hematite field", the city's sites
       by type, and whether one more fits or the field it lacks; how its
       sector weighs it - its whole cost with its ground and lorries, what it
       would earn on it and the money gate's bar (its first refusal is the
       investors' line's "this one:"); its own power; the city's old metal a
       yard buys; who here buys what it makes, or that it ships; and a crew's
       E. Each a line of muted words, the refusal in amber, a field it lacks
       in red. The figures are BuildCard's, which BuildCardCheck 12 holds;
       these are the words, worked out without a node (materialsWords()).
       ===================================================================== */

    /** The block: one label a line, each {words, colour} of materialsWords(). */
    VBox materialsBlock(BuildingsTemplate t) {
        VBox box = Kept.column(2);
        // Kept (KP3): a line is a scope keyed by what it says of the building (w[2]), so one that comes or goes shifts none of the rest.
        for (String[] w : materialsWords(t)) {
            box.getChildren().add(Kept.scope(w[2], () -> {
                Label line = Kept.label(w[0]);
                line.setWrapText(true);
                line.setMinHeight(Region.USE_PREF_SIZE);
                line.setStyle(wordsAt(9.5, w[1]));
                return line;
            }));
        }
        return box;
    }

    /** A materials building's lines, worked out without drawing them (a probe reads them): each {words, colour, key}, in the block's order; the key says which line it is, for the scope that draws it. */
    List<String[]> materialsWords(BuildingsTemplate t) {
        Game g = ui.game;
        List<String[]> out = new ArrayList<>();
        BuildCard.Stands at = BuildCard.stands(g, t);
        if (at != null) { String[] stands = standsWords(at); out.add(new String[] {stands[0], stands[1], "stands"}); }
        BuildCard.Weighed w = BuildCard.weighed(g, t);
        if (w != null) out.add(new String[] {weighedWords(w), Palette.TEXT_MUTED, "weighed"});
        BuildCard.Power p = BuildCard.power(g, t);
        if (p != null) out.add(new String[] {powerWords(p), Palette.TEXT_MUTED, "power"});
        BuildCard.OldMetalBought o = BuildCard.oldMetal(g, t);
        if (o != null) out.add(new String[] {oldMetalWords(o), o.spare() < o.intake() ? Palette.WARN : Palette.TEXT_MUTED, "old metal"});
        String goes = outletWords(BuildCard.outlets(g, t));
        if (!goes.isEmpty()) out.add(new String[] {goes, Palette.TEXT_MUTED, "outlets"});
        if (ham.citybuildersim.sectors.Forestry.isCrew(t)) {
            BuildCard.CrewRule rule = BuildCard.crewRule(g, t);
            out.add(new String[] {crewWords(rule, t), rule.room() ? Palette.TEXT_MUTED : Palette.WARN, "crew"});
        }
        return out;
    }

    /**
     * Where it stands: "stands on 20 sites of one hematite field · the
     * city's: 4 hematite, 23 magnetite, 3 of its kind spoken for · 161.7M t
     * of hematite ore left · fits" - "does not fit" in red, the field it
     * lacks being the investors' "this one:" in the plan's words; a quarry on
     * either type, and what one more would make where it would stand.
     */
    static String[] standsWords(BuildCard.Stands at) {
        Resource r = at.resource();
        List<Deposit.FieldType> types = r.typesOf();
        String field = ham.citybuildersim.sectors.ExtractionSector.fieldWords(r, at.type());
        StringBuilder w = new StringBuilder("Site requirement · ");
        w.append(at.sites() == 1 ? "1 site of " + (field.matches("^[aeiou].*") ? "an " : "a ") : formatter.format(at.sites()) + " sites of one ")
                .append(field).append(at.anyType() ? ", either type" : "");
        List<String> owns = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            owns.add(formatter.format(at.byType()[i]) + " " + types.get(i).name().toLowerCase(java.util.Locale.ROOT).replace('_', ' '));
        }
        w.append(" · City sites · ").append(String.join(", ", owns)).append(", ").append(formatter.format(at.committed()))
                .append(at.anyType() ? "" : " of its kind").append(" committed · ").append(shortNumber(at.left())).append(" t of ")
                .append(ham.citybuildersim.sectors.ExtractionSector.oreWords(r, at.type())).append(" left");
        if (!at.fits()) return new String[] {w.append(" · Not enough suitable sites").toString(), Palette.BAD};
        if (at.anyType()) {
            // ...a quarry on either type (0.7.131): limestone while a limestone field has room for it - not its row's aggregate.
            double lime = at.makes().getOrDefault(Good.LIMESTONE, 0.0);
            if (lime > 0) w.append(" · Additional limestone output · ").append(formatter.format(Math.round(lime)))
                    .append(" t/month instead of aggregate");
            else if (at.makes().getOrDefault(Good.AGGREGATE, 0.0) > 0) w.append(" · Hard rock yields aggregate.");
        }
        return new String[] {w.append(" · Suitable sites available").toString(), Palette.TEXT_MUTED};
    }

    /**
     * A long bridge's crossing as its card says it (ET6; BuildCard.bridge(), BridgeView): with a crossing found, "To Island 2:
     * 12.4 km over water up to 24 m deep (mean 11 m); the span $1.92B and 1.4M points, the landings $3.7M" (the span and the
     * landings before the builders' tax, for one bridge); without one, the survey's refusal in its own words, in red.
     */
    String[] bridgeWords(BuildCard.Bridge b) {
        Landmasses lms = ui.game.getLandManager().getLandmasses();
        String refusal = BridgeView.refusal(b.survey(), lms);
        if (refusal != null) return new String[] {refusal, Palette.BAD};
        String span = b.span() == null ? "" : " · Span " + money(b.span().cost()) + " and " + pointsWords(b.span().points())
                + " construction points · Landings " + money(b.landings());
        return new String[] {BridgeView.crossingWords(b.survey(), lms) + span, Palette.TEXT_MUTED};
    }

    /** A count of construction points as a card says it: "3,899", "1.4M" from a million. */
    static String pointsWords(double points) {
        if (points >= 1e6) return String.format("%.1fM", points / 1e6);
        if (points >= 1e3) return formatter.format(Math.round(points));
        return String.format("%.1f", points);
    }

    /** The quote's line for a long bridge's span (ET6; Game.BuildQuote's bridgeLengthM, bridgePoints and bridgeCost): "Span of 12.4 km: 1.4M points of builders' work, $1.92B". null for every order but a bridge's with a crossing. */
    static String bridgeSpanWords(Game.BuildQuote q) {
        if (q == null || !(q.bridgePoints > 0)) return null;
        return "Span · " + BridgeView.lengthWords(q.bridgeLengthM) + " · " + pointsWords(q.bridgePoints) + " construction points · " + money(q.bridgeCost);
    }

    /** The quote's line for a floating platform's or its well's deep-water works (DW1; Game.BuildQuote's deepWaterDepthM, deepWaterPoints and deepWaterCost): "Deep water, 656 m down: 40K points of builders' work, $199M" (a platform at 12.07 times a jacket's price). null for every order but one standing in a sea deeper than a jacket's. */
    static String deepWaterWords(Game.BuildQuote q) {
        if (q == null || !(q.deepWaterPoints > 0)) return null;
        return "Water depth · " + formatter.format(Math.round(q.deepWaterDepthM)) + " m · " + pointsWords(q.deepWaterPoints) + " construction points · " + money(q.deepWaterCost);
    }

    /** A hydro station's river (HY1): "stands on a river with a drop: 2 of 3 free · the best site 60 m wide, 30 m of head", red when there is none. */
    static String[] hydroWords(BuildCard.Hydro h) {
        if (h.sites() == 0) {
            return new String[] {"The city owns no river sites with a drop in elevation.", Palette.BAD};
        }
        if (h.slots() == 0) {
            return new String[] {"River sites with a drop in elevation · " + formatter.format(h.sites())
                    + (h.sites() == 1 ? " site" : " sites") + " · Insufficient capacity for a station", Palette.BAD};
        }
        String best = Double.isNaN(h.widthM()) ? "" : " · Best site · " + formatter.format(Math.round(h.widthM())) + " m wide, "
                + formatter.format(Math.round(h.headM())) + " m of head";
        return new String[] {"Available station slots · " + formatter.format(h.free()) + " of " + formatter.format(h.slots())
                + " on " + formatter.format(h.sites()) + (h.sites() == 1 ? " site" : " sites") + best,
                h.free() > 0 ? Palette.TEXT_MUTED : Palette.WARN};
    }

    /** The sector's investment, monthly profit or loss, return and required monthly profit. */
    static String weighedWords(BuildCard.Weighed w) {
        Formats formats = Formats.INSTANCE;
        StringBuilder s = new StringBuilder("Investment · ").append(formats.reported(w.cost()));
        if (w.vans() > 0) {
            s.append(" including land and ").append(formatter.format(Math.round(w.vans())))
                    .append(Math.round(w.vans()) == 1 ? " lorry (" : " lorries (").append(formats.reported(w.fleet())).append(")");
        } else {
            s.append(" including land");
        }
        s.append(" · Estimated ").append(w.earns() >= 0 ? "profit " : "loss ")
                .append(formats.reported(Math.abs(w.earns()))).append("/month");
        if (w.earns() > 0) s.append(String.format(" · Monthly return %.2f%%", 100 * w.score()));
        if (w.hurdle() > 0) s.append(" · Required monthly profit ").append(formats.reported(w.hurdle()));
        return s.toString();
    }

    /** Its own power: "makes 60,000 kW of its own power: its 51,400 kW draw, and 8,600 kW sold to the grid, $X a month at the works' price". */
    static String powerWords(BuildCard.Power p) {
        String made = "On-site generation · " + formatter.format(Math.round(p.gen())) + " kW · ";
        if (p.sold() > 0) {
            return made + (p.draw() > 0 ? "Demand · " + formatter.format(p.draw()) + " kW used · " : "")
                    + formatter.format(Math.round(p.sold())) + " kW sold to the grid"
                    + (Double.isFinite(p.soldValue()) ? ", " + money(p.soldValue()) + "/month at the plant price" : "");
        }
        return made + "Grid purchases · " + formatter.format(Math.round(p.bought())) + " kW of its " + formatter.format(p.draw()) + " kW draw";
    }

    /** The old metal it buys: "buys the city's old steel first: 10,500 t a month at $X a tonne · 12,300 t arose last month, 10,500 t of it the yards standing take". */
    static String oldMetalWords(BuildCard.OldMetalBought o) {
        String metal = o.metal() == Good.COPPER ? "copper" : "steel";
        return "Local scrap " + metal + " first · " + formatter.format(Math.round(o.intake())) + " t a month at "
                + unitPrice(o.price()) + " a tonne, " + Math.round(100 * OldMetal.PAY_SHARE) + "% of the scrap export price · "
                + formatter.format(Math.round(o.arisen())) + " t recovered last month · " + formatter.format(Math.round(o.standingTake()))
                + " t of intake capacity at existing " + (o.metal() == Good.COPPER ? "scrap refineries" : "yards");
    }

    /** Where what it makes goes: "acid to Copper Mining, 3,500 t a month at nameplate · anode to its own works first" - or "nobody here buys lumber: it ships". */
    static String outletWords(List<BuildCard.Outlet> outlets) {
        List<String> parts = new ArrayList<>();
        for (BuildCard.Outlet o : outlets) {
            String good = o.good().label().toLowerCase(java.util.Locale.ROOT);
            if (o.ships()) { parts.add("No local industrial buyers for " + good + "."); continue; }
            List<String> who = new ArrayList<>();
            if (o.captive()) who.add("Internal use first" + (o.ownTakes() > 0 ? ", " + Formats.INSTANCE.units(o.ownTakes(), o.good()) : ""));
            for (BuildCard.Buyer b : o.others()) {
                who.add(b.sector().label() + (b.takes() > 0 ? ", " + Formats.INSTANCE.units(b.takes(), o.good()) + "/month at full capacity"
                        : " · No plants built"));
            }
            parts.add(good + " to " + String.join("; ", who));
        }
        return String.join(" · ", parts);
    }

    /** A crew's E: "E: the forest it may cut, 3.5M m³, would last 150 months of the crews' cut with one more; it asks 120 · room for 3 more, 7 in all". */
    static String crewWords(BuildCard.CrewRule rule, BuildingsTemplate t) {
        return "Harvestable timber · " + shortNumber(rule.cuttable()) + " m³ · Supply with another crew · "
                + formatter.format(Math.round(rule.monthsWith())) + " months · Minimum months "
                + ham.citybuildersim.sectors.Forestry.FOREST_CREW_MONTHS + " · Additional crews " + formatter.format(rule.more())
                + " · Total crews " + formatter.format(rule.carries());
    }

    /**
     * What it needs: its posts by job - or "needs no staff" - then, on a
     * market card, the share of them the owner's staffing test says the
     * city could fill, below 99.5%; then its land, red with " - more than is
     * free" when it is, else the share of what is free from 1% up (the
     * 0.7.21 card's); then what it costs to run (BuildCard.runningCost()),
     * which for a city building is the treasury's bill.
     */
    Label needsLine(BuildCard.Figures f) {
        Label needs = Kept.label(needsWords(f));
        needs.setWrapText(true);
        needs.setStyle(wordsAt(9.5, f.template().getLandSqFt() > f.landFree() ? Palette.BAD : Palette.TEXT_MUTED));
        return needs;
    }

    /**
     * PW8: the card's Electricity words: the draw the building will be billed when it opens (BuildCard.Figures.drawWhenOpen()), and its
     * building's nameplate beside it where the year draws less, "26 W, of its 1.0 kW" on a 1900 House; the nameplate alone elsewhere.
     * WHY (REV-PW8 on 30e2a6531): the card said 1.0 kW for a House that would draw 22/720 of it.
     */
    static String electricityWords(BuildCard.Figures f) {
        double nameplate = f.newUnit().getElectricityConsumption(), draw = f.drawWhenOpen();
        if (f.steamCoal() > 0)
            return power(draw) + String.format(" from grid, %.2f t steam coal/mo", f.steamCoal());
        if (!(draw < nameplate - 1e-9)) return power(nameplate);
        return (draw > 0 && draw < 1 ? Math.round(draw * 1000) + " W" : power(draw)) + " of " + power(nameplate);
    }

    /** ...its words. */
    String needsWords(BuildCard.Figures f) {
        BuildingsTemplate t = f.template();
        StringBuilder line = new StringBuilder();
        for (JobType job : JobType.values()) {
            long n = f.posts(job);
            if (n == 0) continue;
            if (line.length() > 0) line.append(" · ");
            line.append(jobChangeWords(job, n));
        }
        if (line.length() == 0) line.append("No staff required");
        else if (f.market() && f.staffable() < .995) {
            // The spare workers alone, and with the arrivals the owner's gate counts (GW1).
            String arrivals = Sector.Staffing.arrivalsWords();
            double now = f.staffable() * 100, with = f.staffableWithArrivals() * 100;
            if (f.staffableWithArrivals() >= .995) {
                line.append(String.format(" · Staffing now %.0f%% · About 100%% with %s", now, arrivals));
            } else if (Math.round(now) == Math.round(with)) {
                line.append(String.format(" · Staffing %.0f%% now or with %s", now, arrivals));
            } else {
                line.append(String.format(" · Staffing now %.0f%% · %.0f%% with %s", now, with, arrivals));
            }
        }
        double free = f.landFree();
        double land = t.getLandSqFt();
        boolean noRoom = land > free;
        line.append(" · ").append(LandManager.areaWords(land));
        if (noRoom) line.append(" · Insufficient land");
        else if (free > 0 && land / free >= .01) line.append(String.format(" · %.1f%% of available land", land / free * 100));
        line.append(" · ");
        if (f.running() > 0) line.append("Upkeep and wages ").append(monthlyCostWords(f.running()));
        else if (f.running() < 0) line.append(monthlyCostWords(f.running()));
        else line.append("No upkeep or wages");
        return line.toString();
    }

    /**
     * The quote's line for a foothill site (ET2; Game.BuildQuote's prepSqFt, prepPoints, prepCost): "Preparing 743 m² of
     * foothill: 3.1 points of builders' work, $82.4k" - the ground the order has to cut pads in before its first
     * building finishes, the construction points that is and the money in the quote's sticker. null for a building
     * on flat ground, a works, and every order that has none to prepare, so a flat city's quote reads as it did.
     */
    static String prepWords(Game.BuildQuote q) {
        if (q == null || !(q.prepSqFt > 0)) return null;
        return "Preparing " + LandManager.areaWords(q.prepSqFt) + " of foothill land · "
                + String.format("%.1f", q.prepPoints) + " construction points · " + money(q.prepCost);
    }

    /**
     * The quote's line for a highway or a railway over the city's slopes (ET4; Game.BuildQuote's worksSqFt, worksPoints,
     * worksCost and worksMix): "Cuts, viaducts and tunnels for its 5,853 m² over the city's ground (foothill 48%, steep
     * 24%, very steep 1%): 3,780.5 points of builders' work, $3.6M" - the run's land, the classes above flat the city's
     * ground holds in their shares (RunWorks prices the works at that mix), the construction points that is and the money
     * in the quote's sticker. null for every order that has no works, a building, a run on a flat city, so their quote
     * reads as it did.
     */
    static String worksWords(Game.BuildQuote q) {
        if (q == null || !(q.worksPoints > 0) || !(q.worksSqFt > 0) || q.worksMix == null || q.worksMix.length < 4) return null;
        String[] names = { "flat", "foothill", "steep", "very steep" };
        StringBuilder mix = new StringBuilder();
        for (int i = 1; i < 4; i++) {
            if (!(q.worksMix[i] > 0)) continue;
            double percent = q.worksMix[i] * 100;
            mix.append(mix.length() == 0 ? "" : ", ").append(names[i]).append(' ')
                    .append(percent < 0.5 ? "under 1%" : String.format("%.0f%%", percent));
        }
        return "Cuts, viaducts and tunnels · " + LandManager.areaWords(q.worksSqFt) + " ("
                + mix + "): " + String.format("%,.1f", q.worksPoints) + " construction points · " + money(q.worksCost);
    }

    /**
     * What a Build button says for n of a building (0.7.34), off the verdict
     * the quote line reads (BuildCard.verdict(), Game.quoteBuild()): with
     * none chosen, "Build" and "choose how many"; ready, "Build 3 ·
     * $37.5M", the count and the all-in total; short of cash, "Build 3 on
     * credit · $37.5M" - the press opens Build › Funding (0.7.40; the credit
     * page until then); and
     * where buildStack() would refuse - no deposit, nobody licensed, short
     * of land - why, on the button, and the way out under it, which the
     * press's page offers. A pure read: no node, so a probe reads it.
     */
    Pieces.Press orderPress(BuildCard.Verdict v, long n) {
        return orderPress(v, n, null);
    }

    /** ...for the building ordered (ET5): once the city owns ground on more than one landmass a sea terminal's NO_COAST names the landmass it was asked for ("No shore on Island 2"), a plant's the linked ground; `t` null, or a city on one landmass, is the old words. */
    Pieces.Press orderPress(BuildCard.Verdict v, long n, BuildingsTemplate t) {
        if (n <= 0 || v == null) return new Pieces.Press(Pieces.Look.CHOOSE, "Build", "Enter a quantity.");
        String count = formatter.format(n), total = paid(v.quote().total, n);
        switch (v.kind()) {
            case NO_DEPOSIT: return new Pieces.Press(Pieces.Look.HELD, "Insufficient " + BuildCard.depositWord(v.site()) + " sites",
                    "Check deposits in Land office.");
            // ...a desalination plant's or, since 0.7.86, a sea terminal's: the words fit both.
            case NO_COAST: {
                Landmasses lms = ui.game.getLandManager().getLandmasses();
                String island = t == null ? null : LandmassView.noShoreTitle(lms, Ports.isPort(t), lms.chosen(t.getId()));
                return island != null ? new Pieces.Press(Pieces.Look.HELD, island, LandmassView.NO_SHORE_WAY)
                        : new Pieces.Press(Pieces.Look.HELD, "No coastal land", "Check coastal sites in Land office.");
            }
            // ...a hydro station's (HY1): no river with a drop owned, or none of its slots left.
            case NO_RIVER:   return new Pieces.Press(Pieces.Look.HELD, "Not enough suitable river sites",
                    "Check the available sites.");
            // ...a steam plant's (PW2): no sea, lake or river owned to cool it.
            case NO_WATER:   return new Pieces.Press(Pieces.Look.HELD, "No cooling water on city land",
                    "Check coastal, lake or river sites in Land office.");
            // ...a long bridge's (ET6): no way across the water to the landmass chosen, in the words of the survey.
            case NO_BRIDGE:  return new Pieces.Press(Pieces.Look.HELD, "No suitable crossing",
                    "See the reason below. Check sites in Land office.");
            case NO_LICENCE: return new Pieces.Press(Pieces.Look.HELD, "Not enough licensed staff",
                    "Check the licence requirements.");
            case NO_LAND:    return new Pieces.Press(Pieces.Look.HELD, v.quote().landFree <= 0 ? "No suitable land available"
                    : "Land shortage · " + LandManager.areaWords(v.figure()), "Check available land in Land office.");
            case BILL:       return new Pieces.Press(Pieces.Look.CREDIT, "Build " + count + " on credit · " + total, null);
            default:         return new Pieces.Press(Pieces.Look.GO, "Build " + count + " · " + total, null);
        }
    }

    /**
     * The quote's verdict and its colour, in buildStack()'s order: no
     * deposit, no coast (0.7.59) and nobody licensed in red - warned here
     * since 0.7.25, where they were found only after the click - then short
     * of land in red,
     * short of cash in amber (the bill and the credit offers follow the
     * click), else the wait at today's queue in green.
     */
    String[] quoteVerdict(BuildCard.Verdict v) {
        return quoteVerdict(v, null);
    }

    /** ...for the building ordered (ET5): NO_COAST on a city that owns ground on more than one landmass says which ("no shore on Island 2"); `t` null, or a city on one landmass, is the old words. */
    String[] quoteVerdict(BuildCard.Verdict v, BuildingsTemplate t) {
        switch (v.kind()) {
            case NO_DEPOSIT: return new String[] {"Insufficient " + BuildCard.depositWord(v.site()) + " sites", Palette.BAD};
            case NO_COAST:   return new String[] {noCoastWhy(t, "No coastal land"), Palette.BAD};
            case NO_RIVER:   return new String[] {"Not enough suitable river sites", Palette.BAD};
            case NO_WATER:   return new String[] {"No cooling water on city land", Palette.BAD};
            case NO_BRIDGE:  return new String[] {noBridgeWhy(t, "No suitable crossing"), Palette.BAD};
            case NO_LICENCE: return new String[] {"Not enough licensed staff", Palette.BAD};
            case NO_LAND:    return new String[] {"Land shortage · " + LandManager.areaWords(v.figure()), Palette.BAD};
            case BILL:       return new String[] {"Shortfall · " + unitPrice(v.figure()) + ". Review Treasury bill and bond options.", Palette.WARN};
            default:         return new String[] {"Current queue · " + monthsWait(v.figure()), Palette.GOOD};
        }
    }

    // The stepper's buttons are Pieces.stepper() since 0.7.26, which the land office draws too.

    /* ---------------------------- the keyboard ---------------------------- */

    /*
     * ENTER BUILDS WHAT IS PENDING, BACKSPACE CLEARS IT (0.7.5). Jerus: "in
     * the building rail, when you have lets say 3 ready to build, i want to be
     * able to press enter to build, instead of having to click the green
     * button, you can still click it, but just a short cut, and
     * backspace/delete to reset it."
     *
     * The keys arrive through the window's key filter (UserInterface.start),
     * which calls the two methods below only while this page is the screen.
     * They act on the page the player is LOOKING AT and on nothing else:
     * orderQty is kept by name across every category, so a hundred flats
     * dialled up on Homes and left there are not built by an Enter
     * pressed on Healthcare. Each tile files itself in pageCards as it is
     * drawn, and the page then has every kind of it there, in the game's order
     * under its group headings (filed()) - one whose tile a fold or a filter
     * hides too: its count is an order of the page as main's card's was.
     */

    /** One card on the page showing now: what it builds, and how it reprices itself in place. */
    record PageCard(BuildingsTemplate template, Runnable reprice) { }

    /** The kinds of the category page showing now, in its whole order (filed()); each draw starts it again. */
    final List<PageCard> pageCards = new ArrayList<>();

    /** Which page those are on, so an order placed from the keyboard comes back to it. */
    private String pageTitle = BUILD_HOME;
    private EnumSet<BuildingType> pageCategories = EnumSet.noneOf(BuildingType.class);

    /** The caption under the grid that says the two keys; shown only while something on the page is pending. */
    private Label pendingHint;

    /** The order bar's displayed offer, also submitted by Enter for the same pending rows. */
    private Game.BuildRun pendingOffer;

    /** Submit the pending rows in page order. Each unplaced row keeps its quantity. Return true to consume Enter. */
    boolean buildPending() {
        java.util.LinkedHashMap<BuildingsTemplate, Long> run = new java.util.LinkedHashMap<>();
        for (PageCard card : pageCards) {
            long n = orderQty.getOrDefault(card.template().getName(), 0L);
            if (n > 0) run.putIfAbsent(card.template(), n);
        }
        if (run.isEmpty()) return false;
        RunFrom from = new RunFrom(pageTitle, pageCategories, true);
        if (pendingOffer != null && pendingOffer.requested().equals(run)) placeRun(pendingOffer, from);
        else placeRun(run, from);
        return true;
    }

    /**
     * Every quantity on the page back to none, each repriced in place rather
     * than the page redrawn (see REPRICED IN PLACE, in orderControls()). True
     * when something pending was cleared.
     */
    boolean clearPending() {
        boolean cleared = false;
        for (PageCard card : pageCards) {
            Long n = orderQty.remove(card.template().getName());
            if (n == null) continue;
            if (n > 0) cleared = true;
            card.reprice().run();
        }
        // The field on the foot's card says none typed too.
        if (cleared && chosenCount != null) chosenCount.run();
        return cleared;
    }

    /**
     * The keys' caption, shown at the foot while anything on the page is typed: the foot grows into the tiles' scroller, so
     * the tiles over it keep their place and it takes no line while there is nothing to say (it kept one from 0.7.20, when
     * it was under the cards and coming and going moved them).
     */
    void showPendingHint() {
        boolean any = false;
        for (PageCard card : pageCards) {
            if (orderQty.getOrDefault(card.template().getName(), 0L) > 0) {
                any = true;
                break;
            }
        }
        if (pendingHint != null) showIf(pendingHint, any);
    }


    /* =====================================================================
       THE OVERVIEW (0.7.24)

       Jerus: "when you start the game you start in residential so the player
       without reading thinks he needs to building houses". Build opens here
       now, as the round-2 mockups draw it (BuildB, "Keep all three rows"):

         one line - the city's own works are the player's job, and investors
         build homes, shops and industry by themselves;
         THE CITY'S JOB - a tile for each of the five only the city builds,
         its ring the category's worst need from NEEDS YOU (CityNeeds.least()
         since UX4, the one verdict, not a second scoring), a caption, a smaller
         line and what is on site;
         WHAT WOULD HELP MOST - up to three orders by BuildAdvice's rule, each
         with the need, before and after, the count and the building, three
         lines (a line until 0.7.51: what it does, then when it opens and what
         it is sized for, and its ground - cardWords()), the quote its button
         charges, Show and the button (Show and Order until 0.7.34: a pill
         now, and Build's action button saying the order); over them what the
         run charges and "Build all three", read off the run the model places;
         and (PT1-M3) under a building automatic building's last pass held
         back as not paying back, that verdict in the inbox's own words
         (AutoBuilder.heldBackWords());
         AUTOMATIC BUILDING (0.7.73) - its two dials and what it has done,
         and the switch: see that section below;
         THE MARKET BUILDS THESE - the nine the investors build, quieter, with
         what stands and what is on site.

       The drawn city strip the mockups tried is saved for the city view, as
       Jerus chose; it is not here. Every figure is the model's.
       ===================================================================== */

    /** A ring's size on the Overview's tiles (its stroke is 6 px). */
    static final double JOB_RING = 58;

    /** The Build tab's front page. */
    void showOverview() {
        if (!BuildAdvice.OVERVIEW.equals(buildCategory)) {
            panel.picked = null;
        }
        autoChips.noteFocus();
        onPage(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class));
        // Kept (KP3): a redraw of the Overview (a month landing, a dial moved, the switch) is drawn over last time's nodes;
        // another page is an arrival (keepBuild()).
        keepBuild(BuildAdvice.OVERVIEW, this::showOverview, this::drawOverview);
    }

    /**
     * The Overview itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and
     * what KeptBench runs kept and built new for KeptCheck. Kept (KP3): every section is a scope of its own - the city's
     * job's tiles each keyed by its category, each advice tile by what it advises, each open ask by its order, the
     * market row's tiles by category - so a section that comes and goes (the total, the open asks) slides nothing.
     */
    void drawOverview() {
        // The site's completion schedule and draws held for the draw (AP1, WorksValue.hold()): its advice asks the power ahead hundreds of times.
        try (WorksValue.Scope works = WorksValue.hold(ui.game)) {
            Kept.scope(BuildAdvice.OVERVIEW, () -> {
                // The keyboard's page: nothing on it to build or clear.
                pageCards.clear();
                pendingHint = null;

                List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);
                List<BuildAdvice.Suggestion> advice = BuildAdvice.suggest(ui.game, all);
                if (ui.narrowNow()) {
                    panel.lay(Kept.scope("panel head", () -> panel.head(BuildAdvice.OVERVIEW, null, null, all, true)),
                            null, Kept.scope("panel", () -> overviewPanel(all, advice)), null);
                    return;
                }

                VBox page = widePage();
                page.getChildren().add(Kept.scope("head", () -> {
                    HBox head = buildHead(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class));
                    head.setStyle("-fx-padding: 0 0 4 0;");
                    return head;
                }));
                page.getChildren().addAll(Kept.scope("lead", this::overviewLead),
                        Kept.scope("job head", () -> sectionHead(BuildPanel.CITYS_JOB, hint("Select a service."))),
                        Kept.scope("job", () -> cityJob(all)),
                        Kept.scope("advice head", () -> sectionHead("RECOMMENDED PROJECTS",
                                Kept.scope("total", () -> adviceTotal(advice)))),
                        Kept.scope("advice", () -> adviceRow(advice)));
                // AN ISLAND TO LINK (FB13, AL1-W): the card for the link the rule would order, only while it has an island to link - with none, nothing.
                page.getChildren().addAll(Kept.scope("link", this::linkSection));
                page.getChildren().addAll(
                        Kept.scope("auto head", () -> sectionHead("AUTOMATIC BUILDING", AUTO_INFO, hint(autoHint(ui.game.getAutoBuilder())))),
                        Kept.scope("auto", () -> autoRow(false)));
                // THE OPEN ASKS (CD2, D30): only while some order waits for its money - with none, nothing, not an empty card.
                page.getChildren().addAll(Kept.scope("asks", () -> autoAsks(false)));
                page.getChildren().addAll(
                        Kept.scope("market head", () -> sectionHead(BuildPanel.MARKETS, hint("You can also build these."))),
                        Kept.scope("market", this::marketRow));
                ui.setPage(page);
            });
        }
    }

    /**
     * The Overview in the panel (UX7): the city's job a line each, what would help most a line each with its Build, the island to link, and
     * automatic building; whose the rest is the head's two sets say. Wide, it is the page as it was, with every card whole.
     */
    private VBox overviewPanel(List<CityNeeds.Need> all, List<BuildAdvice.Suggestion> advice) {
        VBox page = Kept.column(6);
        page.setFillWidth(true);
        page.setMinWidth(BuildPanel.INNER);
        page.setMaxWidth(BuildPanel.INNER);
        page.getChildren().add(Kept.scope("job head", () -> sectionHead(BuildPanel.CITYS_JOB, null)));
        // The city's categories as one column (TOUR1): the one control the tour's build card points at (TOUR2), the lines laid as they were (the page's own gap between them).
        page.getChildren().add(Kept.scope("jobs", () -> {
            VBox jobs = Kept.column(6);
            jobs.setFillWidth(true);
            for (BuildAdvice.Category c : BuildAdvice.categories()) {
                if (c.cityBuilds()) jobs.getChildren().add(Kept.scope("job:" + c.name(), () -> jobLine(c, all)));
            }
            Kept.give(jobs.idProperty(), FirstHour.BUILD_CONTROL);
            return jobs;
        }));
        page.getChildren().add(Kept.scope("advice head", () -> sectionHead("RECOMMENDED PROJECTS", null)));
        if (advice.isEmpty()) page.getChildren().add(Kept.scope("advice", () -> adviceRow(advice)));
        for (BuildAdvice.Suggestion s : advice) page.getChildren().add(Kept.scope(List.of("advice", s.measure(), suggestionName(s)), () -> suggestionLine(s)));
        if (!BuildAdvice.builds(advice).isEmpty()) page.getChildren().add(Kept.scope("total", () -> adviceTotal(advice)));
        page.getChildren().addAll(Kept.scope("link", this::linkSection));
        page.getChildren().addAll(
                Kept.scope("auto head", () -> sectionHead("AUTOMATIC BUILDING", AUTO_INFO, hint(autoHint(ui.game.getAutoBuilder())))),
                Kept.scope("auto", () -> autoRow(true)));
        page.getChildren().addAll(Kept.scope("asks", () -> autoAsks(true)));
        return page;
    }

    /** One of the city's five as a line (the panel's Overview): its worst need as a small ring, its caption, and what is on site. */
    private HBox jobLine(BuildAdvice.Category c, List<CityNeeds.Need> all) {
        CityNeeds.Need worst = tileNeed(c.name(), all);
        String tone = verdict(worst == null ? 0 : worst.verdictLevel());
        Shown s = worst == null ? fine(c.name(), all) : shown(worst);
        Label name = Kept.label(c.name());
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        name.setMinWidth(100);
        Label caption = Kept.label(s.caption());
        caption.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        caption.setMinWidth(0);
        HBox.setHgrow(caption, Priority.ALWAYS);
        caption.setMaxWidth(Double.MAX_VALUE);
        Label figure = Kept.label(s.figure());
        figure.setStyle(Palette.figure(Palette.SIZE_HEADING, tone));
        figure.setMinWidth(Region.USE_PREF_SIZE);
        long onSite = onSiteIn(c);
        HBox row = Kept.row(9, iconSquare(Icons.ofCategory(c.name()), tone, 28, 15), name, caption);
        if (onSite > 0) row.getChildren().add(Kept.scope("on site", () -> onSiteLine(onSite, "")));
        row.getChildren().addAll(figure, bar(s.arc(), tone, 44, 5));
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 5 9 5 7; -fx-background-radius: 7; -fx-border-radius: 7; -fx-cursor: hand; -fx-border-color: " + Palette.EDGE + "; -fx-background-color: ";
        row.setStyle(rest + (row.isHover() ? Palette.HOVER : Palette.RAISED) + ";");
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + Palette.HOVER + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest + Palette.RAISED + ";"));
        Kept.tip(row, s.detail().isEmpty() ? c.name() : s.detail(), 300);
        Kept.give(row.onMouseClickedProperty(), e -> openCategory(c.name()));
        return row;
    }

    /** One suggested order as a line (the panel's Overview): the building's icon, how many, what it moves and by how much, its price and its Build; the rest of its card's words are its tooltip, and a click shows it on its page. */
    private HBox suggestionLine(BuildAdvice.Suggestion s) {
        CityNeeds.Need need = s.need();
        CityNeeds.Served afterServed = BuildAdvice.verdictAfter(ui.game, s);
        String now = afterServed != null ? CityNeeds.servedPct(need.served().share()) : beforeFigure(s);
        BuildingLook.Look look = BuildingLook.of(s.template());
        Label name = Kept.label(formatter.format(s.count()) + " × " + suggestionName(s));
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        name.setMinWidth(0);
        boolean mixed = plotsAndBacklog(s);
        Label before = Kept.label(mixed ? PLOT_SUPPLY + now : need.label().charAt(0) + need.label().substring(1).toLowerCase() + " " + now);
        before.setStyle(Palette.words(Palette.SIZE_LABEL, verdict(need.verdictLevel())));
        before.setMinWidth(0);
        Label after = Kept.label((mixed ? PROJECTED_BACKLOG : "→ ") + (afterServed != null ? CityNeeds.servedPct(afterServed.share()) : figureText(s.measure(), s.after())));
        after.setStyle(Palette.words(Palette.SIZE_LABEL, afterServed != null ? servedTone(afterServed)
                : BuildAdvice.clear(s.measure(), s.after()) ? Palette.GOOD : Palette.WARN));
        after.setMinWidth(Region.USE_PREF_SIZE);
        Region moves = mixed ? Kept.column(1, before, after) : Kept.row(4, before, after);
        VBox words = Kept.column(1, name, moves);
        Game.BuildRun offer = quoteSuggestion(s);
        CardWords cw = cardWords(s, offer);
        // AUTOMATIC BUILDING'S VERDICT (PT1-M3), the model's line, as on the whole card.
        if (cw.heldBack() != null) {
            words.getChildren().add(Kept.scope("held back", () -> {
                Label held = Kept.label(cw.heldBack());
                held.setWrapText(true);
                held.setMinWidth(0);
                held.setStyle(wordsAt(9.5, Palette.WARN));
                return held;
            }));
        }
        words.setMinWidth(0);
        HBox.setHgrow(words, Priority.ALWAYS);
        Pieces.ActionButton order = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_INLINE,
                cw.press(), () -> placeSuggestion(s, offer));
        order.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(9, iconSquare(look.icon(), look.colour(), 30, 17), words, order);
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 6 8 6 8; -fx-background-radius: 7; -fx-border-radius: 7; -fx-cursor: hand; -fx-border-color: " + Palette.EDGE + "; -fx-background-color: ";
        row.setStyle(rest + (row.isHover() ? Palette.HOVER : Palette.RAISED) + ";");
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + Palette.HOVER + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest + Palette.RAISED + ";"));
        Tooltip tip = Kept.tip(row, cw.does() + "\n" + cw.sized() + "\n" + cw.land() + "\nSelect to review the order. Quantity · "
                + formatter.format(s.count()), 400);
        tip.setWrapText(true);
        tip.setMaxWidth(420);
        Kept.give(row.onMouseClickedProperty(), e -> showSuggestion(s));
        return row;
    }

    /** A suggestion's Show: its category, on the ring it serves, its building picked and its count typed. */
    private void showSuggestion(BuildAdvice.Suggestion s) {
        // A paving's count on the Gravel Road card's own stepper (0.7.70), not as a build order.
        if (s.paving()) paveQty = s.count();
        else orderQty.put(s.template().getName(), s.count());
        BuildAdvice.Category c = BuildAdvice.category(s.measure().category());
        measurePicked.put(c.name(), showOn(s));
        panel.reveal(s.template());
        handleAllBuildingMenus(c.name(), c.types());
    }

    private Game.BuildRun quoteSuggestion(BuildAdvice.Suggestion s) {
        return s.paving() ? null : ui.game.quoteBuildRun(runOf(s.template(), s.count()));
    }

    /** An opening takes the offer shown on its advice; resurfacing uses the Gravel Road card's command. */
    private void placeSuggestion(BuildAdvice.Suggestion s, Game.BuildRun offer) {
        if (offer != null) placeRun(offer, new RunFrom(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class), false));
        else if (ui.game.paveRoads(Kept.gesture(), s.count())) showOverview();
    }

    /** The one line: whose job the city's works are. */
    HBox overviewLead() {
        javafx.scene.text.Text first = textRun("The city builds public services. ", Palette.Fonts.sansSemiBold(), 12.5, Palette.TEXT_HEAD);
        javafx.scene.text.Text rest = textRun("You can also order buildings listed under Private investment.",
                null, 12.5, Palette.TEXT_LABEL);
        // A TextFlow is not one of Kept's boxes, so its runs are set where they differ (Kept.set).
        javafx.scene.text.TextFlow words = Kept.of(javafx.scene.text.TextFlow.class, javafx.scene.text.TextFlow::new);
        Kept.set(words.getChildren(), List.of(first, rest));
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox line = Kept.row(10, icon(Icons.OVERVIEW, Palette.ACCENT, 16), words);
        line.setAlignment(Pos.CENTER_LEFT);
        line.setStyle("-fx-padding: 9 12 9 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + Palette.EDGE + ";"
                + " -fx-border-width: 1 1 1 3; -fx-border-color: " + Palette.EDGE + " " + Palette.EDGE + " "
                + Palette.EDGE + " " + Palette.ACCENT + ";");
        return line;
    }

    /*
     * The page, the section's heading and its hint, and the grid of equal
     * columns are Pieces' since 0.7.26 (widePage(), sectionHead(), hint(),
     * equalColumns(), PAGE_WIDE): the land office is laid out with them too.
     */

    /* ----------------------------- the city's job ----------------------------- */

    /** The five, a tile each. */
    javafx.scene.layout.GridPane cityJob(List<CityNeeds.Need> all) {
        List<BuildAdvice.Category> mine = new ArrayList<>();
        for (BuildAdvice.Category c : BuildAdvice.categories()) if (c.cityBuilds()) mine.add(c);
        javafx.scene.layout.GridPane grid = equalColumns(mine.size(), 10);
        // Kept (KP3): a tile is a scope keyed by its category (whatever need is its worst today).
        for (int i = 0; i < mine.size(); i++) {
            BuildAdvice.Category c = mine.get(i);
            grid.add(Kept.scope(c.name(), () -> jobTile(c, all)), i, 0);
        }
        Kept.give(grid.idProperty(), FirstHour.BUILD_CONTROL);      // the row the tour's build card points at (TOUR1, TOUR2)
        return grid;
    }

    /** Which of NEEDS YOU's doors a city category is. */
    static CityNeeds.Go goOf(String category) {
        switch (category) {
            case BuildAdvice.UTILITIES:  return CityNeeds.Go.UTILITIES;
            case BuildAdvice.ROADS:      return CityNeeds.Go.ROADS;
            case BuildAdvice.HEALTHCARE: return CityNeeds.Go.HEALTHCARE;
            case BuildAdvice.EDUCATION:  return CityNeeds.Go.EDUCATION;
            case BuildAdvice.SAFETY:     return CityNeeds.Go.SAFETY;
            case BuildAdvice.SHOPS:      return CityNeeds.Go.SHOPS;     // FOOD's door when the shelves are short (HG1)
            default:                     return CityNeeds.Go.HOMES;
        }
    }

    /** A verdict's colour: green, amber or red, as NEEDS YOU colours its rows; -1, no verdict, is the city's blue. */
    static String verdict(int level) {
        return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : level == 0 ? Palette.GOOD : Palette.ACCENT;
    }

    /**
     * What a ring says: its figure, how much of it is drawn, a caption of a
     * few words and a smaller line.
     */
    record Shown(String figure, double arc, String caption, String detail) { }

    /**
     * A need, as a ring shows it: the figure NEEDS YOU judged, worded for the
     * ring. A SERVED ROW (0.7.41) shows what it serves - the row's own share
     * (Need.served()), its arc that share held to a whole ring, and its
     * name, "served" and the verdict's word: "general care served, short".
     */
    Shown shown(CityNeeds.Need n) {
        BuildAdvice.Measure m = BuildAdvice.measureOf(n);
        double[] sd = m == null ? new double[] {0, 0} : BuildAdvice.supplyDemand(ui.game, m, java.util.Map.of());
        double share = sd[1] > 0 ? Math.max(0, Math.min(1, sd[0] / sd[1])) : 1;
        double v = n.value();
        // UX4: every ring's arc and words are the need's own verdict's (CityNeeds' Need.met()), a stock's and a flag's too.
        CityNeeds.Served s = n.met();
        String said = s == null || m == null ? null : m.label().toLowerCase() + " " + servedWords(s);
        switch (n.kind()) {
            case POWER: case WATER: {
                boolean power = n.kind() == CityNeeds.Kind.POWER;
                double gap = sd[1] - sd[0];
                // Power in kW scaled, a rate (0.7.28: "units short a month" until then).
                return new Shown(CityNeeds.servedPct(s.share()), arc(s), said,
                        power ? (gap > 0 ? power(gap) + " short" : power(-gap) + " spare")
                              : gap > 0 ? shortNumber(gap) + " units short a month" : shortNumber(-gap) + " units spare");
            }
            case ROADS:
                // The road's pair (0.7.29), served since 0.7.41: "62%" "road capacity served, short · 56% flow".
                return new Shown(CityNeeds.servedPct(s.share()), arc(s),
                        said + " · " + pct(ui.game.getInfrastructureManager().getThroughputRatio()) + " flow",
                        shortNumber(sd[1]) + " trips · Road capacity " + shortNumber(sd[0]));
            case HIGHWAYS:
                // The through need's (FR7): the share of the through trips the highways carry, a whole ring when they all do.
                return new Shown(s.figure(), arc(s), said,
                        shortNumber(sd[1]) + " through trips · Free-flow capacity " + shortNumber(sd[0]));
            case CARE: {
                // The places are the beds less the priced out since 0.7.106 (Jerus's A20): say how many of
                // those without are the fee's.
                // Those without are the people less the treated (UX4): a spare bed is nobody's who cannot pay.
                double without = n.b() - n.a(), fee = Math.min(without, ui.game.getHealthcare().getPricedOut(n.care()));
                return new Shown(CityNeeds.servedPct(s.share()), arc(s), said,
                        without >= .5 ? people(without) + " without care" + (fee >= .5 ? " · " + people(fee) + " cannot afford care" : "")
                                : "Sufficient places");
            }
            case DEAD:
                return new Shown(people(v), arc(s), v > 0 ? "Awaiting burial" : "No burial backlog",
                        people(ui.game.getHealthcare().getDeaths()) + " deaths/month");
            case PLOTS:
                return new Shown(String.format("%.0f mo", v), arc(s), "Burial plot supply",
                        shortNumber(Healthcare.plotsRemaining(ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL),
                                ui.game.getHealthcare().getPlotsUsed())) + " plots free");
            case BASIC_SCHOOLS:
                return new Shown(CityNeeds.servedPct(s.share()), arc(s), said,
                        sd[1] - sd[0] >= .5 ? "short " + people(sd[1] - sd[0]) + " places" : "Sufficient places");
            case HIGHER_SCHOOL:
                // Seats over who would come, served (0.7.41): it read "of would-be students seated", held to 100%.
                // ...and be hired (0.7.51): the row's second number is CityNeeds.wanted() now.
                return new Shown(CityNeeds.servedPct(s.share()), arc(s), said,
                        people(sd[0]) + " seats · " + people(sd[1]) + " expected enrolments (limited by graduate jobs)");
            case CRIME:
                return new Shown(String.format("%.1f×", v), arc(s), "Canada's crime rate",
                        String.format("Police coverage %.0f%%", share * 100));
            case CELLS:
                // The caught who were held, of the caught (UX4): the row's own pair. It read the cells over the caught at full sentences, and a full ring sat over people not held.
                return new Shown(s.enough() ? "100%" : CityNeeds.servedPct(s.share()), arc(s), "Arrests leading to detention", Alerts.needLine(n));
            default:
                return new Shown("", 1, n.label().toLowerCase(), Alerts.needLine(n));
        }
    }

    /** A share as a whole per cent; a dash for one that is not a number (a network with nothing supplying it). */
    static String pct(double share) { return Formats.INSTANCE.percentage(share, "%.0f%%"); }

    /** A served gauge's words after its figure (0.7.41), the same on every screen: the verdict's own since UX4 (CityNeeds' Served.words()) - "short", "served, tight", "served, enough", never "served" under a short ring. */
    static String servedWords(CityNeeds.Served s) { return s == null ? "" : s.words(); }

    /** ...its colour: the one verdict's, or the city's blue where no line judges it. */
    static String servedTone(CityNeeds.Served s) {
        return verdict(s == null ? -1 : s.level());
    }

    /** ...and its ring's arc, the verdict's own (Served.arc()): a ring is full when the need is met, and a short one shows its gap (0.7.41: a load's ring was full when it was over). */
    static double arc(CityNeeds.Served s) { return s == null ? 0 : s.arc(); }

    /** A category with nothing near its line: a few words, and the figure nearest one. */
    Shown fine(String category, List<CityNeeds.Need> all) {
        CityNeeds.Go go = goOf(category);
        CityNeeds.Need nearest = null;
        for (CityNeeds.Need n : all) {
            if (n.go() == go && (nearest == null || n.near() > nearest.near())) nearest = n;
        }
        String caption;
        switch (category) {
            case BuildAdvice.UTILITIES:  caption = "No utility warnings"; break;
            case BuildAdvice.ROADS:      caption = "No infrastructure warnings"; break;
            case BuildAdvice.HEALTHCARE: caption = "No healthcare warnings"; break;
            case BuildAdvice.EDUCATION:  caption = "No education warnings"; break;
            default:                     caption = "No safety warnings"; break;
        }
        return new Shown(null, 1, caption,
                nearest == null ? "" : nearest.label().toLowerCase() + " · " + Alerts.needLine(nearest));
    }

    /** Buildings on site in a category, for anybody's order (the Strategic Reserve in Infrastructure's, not Industry's: Category.holds()). */
    long onSiteIn(BuildAdvice.Category c) {
        long n = 0;
        for (BuildingsStacks s : ui.game.getBuildingManager().getStacksUnderConstruction()) {
            if (c.holds(s.getBuilding())) n += s.getUnderConstruction();
        }
        return n;
    }

    /** ...and standing. */
    long standingIn(BuildAdvice.Category c) {
        BuildingManager bm = ui.game.getBuildingManager();
        long n = 0;
        for (BuildingsTemplate t : BuildAdvice.templatesOf(c, bm)) n += bm.getQuantity(t.getId());
        return n;
    }

    /** A crane and "N on site", in the building colour, or a quiet word when there is nothing. */
    HBox onSiteLine(long n, String none) {
        Label words = Kept.label(n > 0 ? formatter.format(n) + " on site" : none);
        words.setStyle(Palette.words(Palette.SIZE_LABEL, n > 0 ? Palette.BUILDING : Palette.TEXT_MUTED));
        HBox line = Kept.row(5);
        // Kept (KP3): the crane comes and goes, so it is a scope of its own.
        if (n > 0) line.getChildren().add(Kept.scope("crane", () -> icon(Icons.CRANE, Palette.BUILDING, 13)));
        line.getChildren().add(words);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    /**
     * One of the city's five: its worst need as a ring, a caption, a line, and
     * what is on site. NOTHING LISTED IS NOT ALWAYS ENOUGH (0.7.41): with no
     * NEEDS YOU row of its own, a tile shows a served row that is still short
     * or tight (tileNeed()) before it shows its tick - Jerus:
     * "shows check no issues yet if you click general care is at 90%". The
     * ring's colour is the row's verdict (Need.verdictLevel()). Since UX4 the
     * row is CityNeeds.least()'s, as the sidebar's circle and the Services
     * system's dot show it: the worst verdict, of equals the least met.
     */
    VBox jobTile(BuildAdvice.Category c, List<CityNeeds.Need> all) {
        CityNeeds.Need worst = tileNeed(c.name(), all);
        String tone = verdict(worst == null ? 0 : worst.verdictLevel());
        Shown s = worst == null ? fine(c.name(), all) : shown(worst);

        Label name = Kept.label(c.name());
        name.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label go = Kept.label("›");
        go.setStyle(Palette.words(13, Palette.TEXT_MUTED));
        HBox top = Kept.row(8, iconSquare(Icons.ofCategory(c.name()), CITY_DOT, 28, 15), name, gap, go);
        top.setAlignment(Pos.CENTER_LEFT);

        Label caption = Kept.label(s.caption());
        caption.setWrapText(true);
        caption.setStyle(Palette.words(12, Palette.TEXT_HEAD));
        Label detail = Kept.label(s.detail());
        detail.setWrapText(true);
        detail.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox words = Kept.column(2, caption, detail);
        words.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(words, Priority.ALWAYS);
        words.setMinWidth(0);
        HBox middle = Kept.row(10, ring(s.arc(), tone, JOB_RING, 6, s.figure(), 13), words);
        middle.setAlignment(Pos.CENTER_LEFT);

        long onSite = onSiteIn(c);
        String none = worst == null ? "No current warnings" : "None under construction";
        VBox tile = Kept.column(10, top, middle,
                Kept.scope("on site", () -> onSiteLine(onSite, none)));
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.setMinHeight(150);
        String rest = "-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 3 1 1 1; -fx-cursor: hand;"
                + " -fx-border-color: " + tone + " ";
        String edge = Palette.EDGE + " " + Palette.EDGE + " " + Palette.EDGE + ";";
        String over = Palette.ACCENT + " " + Palette.ACCENT + " " + Palette.ACCENT + ";";
        // The look the pointer calls for is chosen from isHover(), where it is set (a kept tile sends no mouse-entered to a pointer that has not moved).
        tile.setStyle(rest + (tile.isHover() ? over : edge));
        Kept.give(tile.onMouseEnteredProperty(), e -> tile.setStyle(rest + over));
        Kept.give(tile.onMouseExitedProperty(), e -> tile.setStyle(rest + edge));
        Kept.tip(tile, worst == null ? c.name() + " · No current warnings. Select to view buildings."
                : c.name() + " · " + worst.label() + " · " + Alerts.needLine(worst) + "\nSelect to view buildings.", 300);
        Kept.give(tile.onMouseClickedProperty(), e -> openCategory(c.name()));
        return tile;
    }

    /* ----------------------------- what would help most ----------------------------- */

    /** The combined price for the suggested orders and the button that submits that same offer. */
    javafx.scene.Node adviceTotal(List<BuildAdvice.Suggestion> cards) {
        // ...of the build orders (0.7.70): a paving is not one, and has its card's own button.
        List<BuildAdvice.Suggestion> advice = BuildAdvice.builds(cards);
        if (advice.isEmpty()) return null;
        Game.BuildRun offer = ui.game.quoteBuildRun(BuildAdvice.run(advice));
        double sum = offer.total();
        Label what = Kept.label(advice.size() == cards.size() ? "Total ≈ " : "Excluding paving ≈ ");
        what.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label total = Kept.label(money(sum));
        total.setStyle(Palette.figure(Palette.SIZE_BODY, sum > ui.game.getCash() ? Palette.WARN : Palette.TEXT_HEAD));
        Label of = Kept.label("  ·  Treasury ");
        of.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label cash = Kept.label(money(ui.game.getCash()));
        cash.setStyle(Palette.figure(Palette.SIZE_BODY, ui.game.getCash() < 0 ? Palette.BAD : Palette.TEXT_HEAD));
        HBox row = Kept.row(0, what, total, of, cash);
        row.setAlignment(Pos.CENTER_RIGHT);
        if (advice.size() > 1) {
            // The cards' button, inline (0.7.34): it orders every suggestion, as each card's would.
            row.getChildren().add(Kept.scope("all", () -> {
                Pieces.ActionButton order = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_INLINE,
                        allPress(advice, offer), () -> placeRun(offer, new RunFrom(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class), false)));
                order.setMinWidth(Region.USE_PREF_SIZE);
                Pieces.hMargin(order, new javafx.geometry.Insets(0, 0, 0, 10));
                return order;
            }));
        }
        Kept.tip(row, "This estimate uses available materials in order and excludes paving and land purchases.", 1000);
        return row;
    }

    /**
     * "Build all three" or "Build both" (0.7.34), read off the run the model
     * will place (0.7.51; each card's own look, until then, said GO for runs
     * the model stopped): held when Game.buildRunAhead() stops it short,
     * with the card it stops at and why; on credit when the run's invoice is
     * more than the cash (Game.buildFundingGap()), with by how much.
     */
    Pieces.Press allPress(List<BuildAdvice.Suggestion> cards) {
        return allPress(cards, ui.game.quoteBuildRun(BuildAdvice.run(BuildAdvice.builds(cards))));
    }

    private Pieces.Press allPress(List<BuildAdvice.Suggestion> cards, Game.BuildRun offer) {
        var run = offer.requested();
        String all = run.size() == 3 ? "Build all three" : "Build both";
        int ahead = offer.ready();
        if (ahead < run.size()) {
            BuildingsTemplate at = null;
            int i = 0;
            for (BuildingsTemplate t : run.keySet()) if (i++ == ahead) { at = t; break; }
            int card = 0;
            // ...its place among the cards on the page, a paving's included (0.7.70).
            while (card < cards.size() - 1 && (cards.get(card).paving() || cards.get(card).template() != at)) card++;
            BuildingsTemplate stopAt = at;
            String why = switch (offer.stop()) {
                case NO_DEPOSIT -> "No available " + BuildCard.depositWord(Game.siteOf(stopAt)) + " deposit";
                case NO_COAST   -> noCoastWhy(stopAt, "No coastal land");
                case NO_RIVER   -> "Not enough suitable river sites";
                case NO_WATER   -> "No cooling water on city land";
                case NO_BRIDGE  -> noBridgeWhy(stopAt, "No suitable crossing");
                case NO_LICENCE -> "Not enough licensed staff";
                default         -> "Insufficient land. Buy land in Land office.";
            };
            return new Pieces.Press(Pieces.Look.HELD, all, "Blocked project · " + (card + 1) + " · " + why);
        }
        double gap = offer.readyInvoice() - ui.game.getCash();
        if (gap > 0) return new Pieces.Press(Pieces.Look.CREDIT, all + " on credit",
                "Shortfall · " + unitPrice(gap) + ". Review Treasury bill and bond options.");
        return new Pieces.Press(Pieces.Look.GO, all, null);
    }

    /** Price and place the suggested orders as one run when no offer has been displayed. */
    void orderAll(List<BuildAdvice.Suggestion> advice) {
        placeRun(BuildAdvice.run(BuildAdvice.builds(advice)), new RunFrom(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class), false));
    }

    /** Up to three cards, or a line saying there is nothing to suggest. */
    javafx.scene.Node adviceRow(List<BuildAdvice.Suggestion> advice) {
        if (advice.isEmpty()) {
            Label none = Kept.label("No projects are recommended.");
            none.setWrapText(true);
            none.setStyle(Palette.words(12, Palette.TEXT_LABEL) + " -fx-padding: 4 0 4 0;");
            return none;
        }
        javafx.scene.layout.GridPane grid = equalColumns(3, 10);
        // Kept (KP3): a card is a scope keyed by what it advises (the measure it keeps ahead and the building), so a card that
        // goes takes its nodes with it and the others keep theirs.
        for (int i = 0; i < advice.size(); i++) {
            BuildAdvice.Suggestion s = advice.get(i);
            grid.add(Kept.scope(List.of(s.measure(), suggestionName(s)), () -> suggestionCard(s)), i, 0);
        }
        return grid;
    }

    /** A measure's gauge with these buildings standing as well, as its ring writes it (0.7.41): what a served measure serves, else figureText() of its figure. */
    String gaugeText(BuildAdvice.Measure m, java.util.Map<BuildingsTemplate, Long> added) {
        return BuildAdvice.isServed(m) ? CityNeeds.servedPct(BuildAdvice.served(ui.game, m, added))
                : figureText(m, BuildAdvice.figure(ui.game, m, added));
    }

    /** A measure's figure, worded as its ring words it: a share, a load, months, people, or a multiple of Canada's crime - for a served measure (0.7.41) gaugeText() reads what it serves instead. */
    String figureText(BuildAdvice.Measure m, double f) {
        // A network drawing something with nothing supplying it has no load to print.
        if (Double.isNaN(f) || Double.isInfinite(f)) return "—";
        switch (m.kind()) {
            case DEATH:  return people(f) + " unburied";
            case PLOTS:  return f >= 1e6 ? "≥1M mo" : String.format("%.0f mo", f);
            case POLICE: return String.format("%.1f×", f);
            case CELLS:  return people(f) + " not held";
            case PORT:   return people(f) + " t a month";
            case SCHOOL:
                if (!m.school().isBasic()) return pct(f > 0 ? Math.min(1, 1 / f) : 1);
                return pct(f);
            default:     return pct(f);
        }
    }

    /**
     * What a suggested order does, in a line. A served measure (0.7.41) goes
     * from what its NEEDS YOU row serves to what the order and what is on
     * site leave it serving (BuildAdvice.verdictAfter()): "brings power from
     * 92% to 140% served" - it was the load, "of its capacity".
     */
    String doesWhat(BuildAdvice.Suggestion s) {
        BuildAdvice.Measure m = s.measure();
        boolean served = BuildAdvice.isServed(m);
        String from = served ? CityNeeds.servedPct(s.need().served().share()) : beforeFigure(s);
        String to = served ? CityNeeds.servedPct(BuildAdvice.verdictAfter(ui.game, s).share()) : figureText(m, s.after());
        String label = switch (m.kind()) {
            case POWER -> "Power";
            case WATER -> "Water";
            case ROADS -> "Streets";
            case HIGHWAYS -> "Through traffic";
            case CARE -> careHeading(m.care()).split("  -  ")[0];
            case DEATH -> "Burial backlog";
            case PLOTS -> "Burial plot supply";
            case SCHOOL -> m.school().getLabel();
            case POLICE -> "Crime relative to Canada";
            case CELLS -> "Arrested but not held";
            case PORT -> "Cargo above berth capacity";
            default -> m.label();
        };
        String line = m.kind() == BuildAdvice.Kind.CELLS ? label + " · " + people(s.before()) + " → " + people(s.after())
                : label + " · " + from + " → " + to + (served ? demandLabel(to) : "");
        if (plotsAndBacklog(s)) line = PLOT_SUPPLY + from + " · " + PROJECTED_BACKLOG + to;
        if (s.onSite() > 0) line += " · Already under construction " + formatter.format(s.onSite());
        return line;
    }

    /** The measure Show opens a category on, for a suggestion: transit's ring for a line, death care's for the plots. */
    static BuildAdvice.Measure showOn(BuildAdvice.Suggestion s) {
        BuildAdvice.Measure m = s.measure();
        if (m.kind() == BuildAdvice.Kind.ROADS && s.template().getTransitCapacity() > 0) return BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT);
        if (m.kind() == BuildAdvice.Kind.PLOTS) return BuildAdvice.Measure.of(BuildAdvice.Kind.DEATH);
        return m;
    }

    /** A plot warning can prompt a death care project. The warning measures months, the project people. */
    private static final String PLOT_SUPPLY = "Burial plot supply · ", PROJECTED_BACKLOG = "Projected backlog · ";

    private static boolean plotsAndBacklog(BuildAdvice.Suggestion s) {
        return s.need().kind() == CityNeeds.Kind.PLOTS && s.measure().kind() == BuildAdvice.Kind.DEATH;
    }

    private static String demandLabel(String ratio) {
        return ratio.endsWith("×") ? " demand" : " of demand";
    }

    private String beforeFigure(BuildAdvice.Suggestion s) {
        BuildAdvice.Measure measure = s.need().kind() == CityNeeds.Kind.PLOTS ? BuildAdvice.measureOf(s.need()) : s.measure();
        return figureText(measure, s.before());
    }

    /** One suggested order: the need, before and after, the count and the building, its three lines (cardWords(), 0.7.51), its price, Show, and its Build button. */
    VBox suggestionCard(BuildAdvice.Suggestion s) {
        CityNeeds.Need need = s.need();
        // SERVED (0.7.41): a served need's chip, its before and its after read what it serves, each in
        // the one verdict's colour - an order that stops at NEEDS YOU's line short of 100% reads amber.
        CityNeeds.Served afterServed = BuildAdvice.verdictAfter(ui.game, s);
        String now = afterServed != null ? CityNeeds.servedPct(need.served().share()) : beforeFigure(s);
        String tone = verdict(need.verdictLevel());
        Label chip = Kept.label(need.label().charAt(0) + need.label().substring(1).toLowerCase() + " "
                + now + (afterServed != null ? demandLabel(now) : ""));
        chip.setStyle(Palette.words(Palette.SIZE_LABEL, tone) + " -fx-padding: 1 7 1 7; -fx-border-color: " + tone + ";"
                + " -fx-border-radius: 9; -fx-background-radius: 9; -fx-background-color: " + tone + "22;");
        boolean mixed = plotsAndBacklog(s);
        Label before = Kept.label(mixed ? PLOT_SUPPLY + now : now + " → ");
        before.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        boolean clears = BuildAdvice.clear(s.measure(), s.after());
        Label after = Kept.label((mixed ? PROJECTED_BACKLOG : "") + (afterServed != null ? CityNeeds.servedPct(afterServed.share()) : figureText(s.measure(), s.after())));
        after.setStyle(Palette.figure(Palette.SIZE_LABEL, afterServed != null ? servedTone(afterServed)
                : clears ? Palette.GOOD : Palette.WARN));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = mixed ? Kept.row(0, chip, gap, Kept.column(1, before, after)) : Kept.row(0, chip, gap, before, after);
        top.setAlignment(Pos.CENTER_LEFT);

        Label count = Kept.label(formatter.format(s.count()) + " × ");
        count.setStyle(Palette.figure(Palette.SIZE_HEADING + 1, Palette.BUILDING));
        Label name = Kept.label(suggestionName(s));
        name.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        HBox what = Kept.row(0, count, name);
        what.setAlignment(Pos.BASELINE_LEFT);
        Game.BuildRun offer = quoteSuggestion(s);
        CardWords cw = cardWords(s, offer);
        Label line = Kept.label(cw.does());
        line.setWrapText(true);
        line.setStyle(wordsAt(10.5, Palette.TEXT_LABEL));
        Label sized = Kept.label(cw.sized());
        sized.setWrapText(true);
        sized.setStyle(wordsAt(10.5, Palette.TEXT_LABEL));
        Label land = Kept.label(cw.land());
        land.setWrapText(true);
        land.setStyle(wordsAt(10.5, s.landShort() > 0 ? Palette.WARN : Palette.TEXT_LABEL));
        Kept.tip(land, cw.landTip(), 1000);
        VBox words = Kept.column(2, what, line, sized, land);
        // AUTOMATIC BUILDING'S VERDICT (PT1-M3, Jerus 2026-10-12: "yes do rec"): a building its last pass held back as
        // not paying back says so under the card, in the inbox's words - the model's line, never worked out here.
        if (cw.heldBack() != null) {
            words.getChildren().add(Kept.scope("held back", () -> {
                Label held = Kept.label(cw.heldBack());
                held.setWrapText(true);
                held.setMinWidth(0);
                held.setStyle(wordsAt(10.5, Palette.WARN));
                HBox.setHgrow(held, Priority.ALWAYS);
                HBox heldRow = Kept.row(5, icon(Icons.COIN, Palette.WARN, 12), held);
                heldRow.setAlignment(Pos.TOP_LEFT);
                heldRow.setStyle("-fx-padding: 3 0 0 0;");
                Kept.tip(heldRow, "Essential services have priority. For other projects, automatic building can count avoided output losses "
                        + "towards operating costs. You can still order this project. Check the inbox for details.", 1000);
                return heldRow;
            }));
        }
        HBox.setHgrow(words, Priority.ALWAYS);
        words.setMinWidth(0);
        HBox middle = Kept.row(10, iconSquare(Icons.ofCategory(s.measure().category()), CITY_DOT, 34, 18), words);
        middle.setAlignment(Pos.TOP_LEFT);

        double total = offer == null ? s.price() : offer.total();
        Label price = Kept.label(paid(total, s.count()));
        price.setStyle(Palette.figure(Palette.SIZE_SECTION, cw.shortfall() != null ? Palette.WARN : Palette.TEXT_HEAD));
        Label allIn = Kept.label(" total");
        allIn.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        HBox cost = Kept.row(0, price, allIn);
        cost.setAlignment(Pos.BASELINE_LEFT);
        Region spread = Kept.region();
        HBox.setHgrow(spread, Priority.ALWAYS);
        // A door to the category (0.7.34: a pill), and the order itself as the card's button under it.
        HBox show = doorPill("Show", Icons.BUILD, Palette.BUILDING, () -> showSuggestion(s));
        Kept.tip(show, "Open " + s.measure().category() + ". Quantity · " + formatter.format(s.count()), 1000);
        Pieces.ActionButton order = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL,
                cw.press(), () -> placeSuggestion(s, offer));
        Kept.tip(order, cw.press().sub() != null ? cw.press().sub()
                : cw.shortfall() != null ? cw.shortfall()
                : s.paving() ? "Pave " + formatter.format(s.count()) + " × " + ConstructionControl.PAVE_FROM + "."
                : "Order " + formatter.format(s.count()) + " × " + s.template().getName() + ".", 1000);
        HBox bottom = Kept.row(6, cost, spread, show);
        bottom.setAlignment(Pos.CENTER_LEFT);

        VBox card = Kept.column(10, top, middle, bottom, order);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return card;
    }

    /**
     * A suggestion card's three lines (0.7.51), worked out without drawing
     * them (a probe reads them): what the order does - and, on credit, by
     * how much the cash the cards before leave falls short; when it opens
     * and what it is sized for; and its ground - what it is worth, any of
     * it to buy first, and with more than one, why so many - with the
     * ranking behind the choice in the land line's tooltip. And (PT1-M3)
     * where automatic building's last pass held its building back as not
     * paying back, the model's line saying so in the inbox's words
     * (AutoBuilder.heldBackWords()); null where it did not.
     */
    record CardWords(String does, String sized, String land, String landTip, String heldBack,
                     Pieces.Press press, String shortfall) { }

    CardWords cardWords(BuildAdvice.Suggestion s) {
        return cardWords(s, quoteSuggestion(s));
    }

    private CardWords cardWords(BuildAdvice.Suggestion s, Game.BuildRun offer) {
        String does = doesWhat(s);
        if (!s.closes()) does += s.paving() ? "\nPaving alone cannot meet the target."
                : "\n" + s.template().getName() + " alone cannot meet the target.";
        // A single click buys this order first. Only the full plan spends cash on earlier orders.
        Game g = ui.game;
        Pieces.Press press;
        double total;
        if (s.paving()) {
            BuildCard.Paving p = BuildCard.paving(g, g.getBuildingManager().getTemplateByName(ConstructionControl.PAVE_FROM));
            press = p == null ? new Pieces.Press(Pieces.Look.HELD, "No roads available to pave", "No gravel roads are complete.")
                    : pavePress(p, s.count());
            total = g.quotePave(s.count()).total;
        } else {
            BuildCard.Verdict v = BuildCard.verdict(g, s.template(), offer);
            press = orderPress(v, s.count(), s.template());
            total = v.quote().total;
        }
        // Include a negative balance, just as Game.buildFundingGap does for this one invoice.
        String shortfall = total > g.getCash() ? "Cash shortfall · " + unitPrice(total - g.getCash())
                + (s.paving() ? ". Paving requires cash." : press.look() == Pieces.Look.CREDIT ? ". Review funding options." : "") : null;
        if (shortfall != null) does += "\n" + shortfall;

        BuildAdvice.Ahead a = s.ahead();
        String growth = a.k() > 1 ? growthWords(a.k())
                : ui.game.getBusinessInvestment().getPopulationGrowth() <= 0 ? "No population growth"
                : "Housing limits population growth";
        String sized = "Completion · " + monthsWait(s.lead()) + " · Forecast " + formatter.format(Math.round(a.months()))
                + " mo · " + growth + " · Spare margin " + pct(a.slack());

        String land = s.paving()
                ? "Land released · " + LandManager.areaWords(-s.landSqFt()) + " ≈ " + money(-s.landValue())
                : "Land · " + LandManager.areaWords(s.landSqFt()) + " ≈ " + money(s.landValue())
                + (s.landShort() > 0 ? " · Buy another " + LandManager.areaWords(s.landShort()) + " first." : "");
        if (s.value() != null && s.count() > 1) land += (s.closes() ? "\nRecommended order · " : "\nRecommended partial order · ")
                + formatter.format(s.count()) + " × " + s.template().getName();
        String next = s.runnerUpValue() == null ? "" : "\nNext best · " + s.runnerUp().getName()
                + " · Net cost " + money(s.runnerUpValue().net());
        String tip = s.value() == null ? "Order total · " + paid(total, s.count())
                : planWords(s.value()) + "\nSpare capacity affects order size and does not count as lost output." + next;
        return new CardWords(does, sized, land, tip, deferralWords(g.getAutoBuilder(), s), press, shortfall);
    }

    /** Show the same components and money units as WorksValue.Value.words in a building card. */
    private static String planWords(WorksValue.Value v) {
        return String.format("Present value over %d years\nOrder · %s · Land · %s\n"
                        + "Additional buildings · %d · Cost including land · %s\nFinancing · %s · Operating costs · %s\n"
                        + "Avoided output losses · %s · Payroll taxes and contributions · %s\nNet cost · %s\n"
                        + "Average reduction in monthly shortage · %.1f units\n"
                        + "Initial jobs · %.0f · Vacancies · %.0f\nInitial monthly payroll · %s · Time to open · %.1f months",
                BuildAdvice.LIFE_MONTHS / 12, DecisionLog.money(v.capital()), DecisionLog.money(v.land()),
                v.futureUnits(), DecisionLog.money(v.futureCapital()), DecisionLog.money(v.financing()),
                DecisionLog.money(v.running()), DecisionLog.money(v.avoided()), DecisionLog.money(v.payrollReturned()),
                DecisionLog.money(v.net()), v.used(), v.jobs(), v.unfilled(), DecisionLog.money(v.payroll()), v.lead());
    }

    /** Funding and crew holds take precedence over a payback comparison, as in heldBackWords. */
    private static String deferralWords(AutoBuilder builder, BuildAdvice.Suggestion s) {
        String hold = builder.heldBackWords(s);
        if (hold == null || !hold.startsWith(AutoBuilder.HELD_BACK)) return hold;
        AutoBuilder.Payback p = builder.heldForPayback(s);
        return String.format("Automatic building deferred this project. For one building, estimated benefits fall short of operating costs. "
                        + "Residents served per month (weighted average over %d years) · %,.0f. Monthly revenue per resident · %s. Monthly cost per resident · %s. "
                        + "Avoided output losses per month · %s. Net monthly benefit · %s. Monthly operating costs · %s. "
                        + "Share covered · %.0f%%.",
                BuildAdvice.LIFE_MONTHS / 12, p.covered(), DecisionLog.money(p.paid()), DecisionLog.money(p.costs()),
                DecisionLog.money(p.prevented()), DecisionLog.money(p.net()), DecisionLog.money(p.runs()), p.share() * 100);
    }

    /** A suggestion's building as its card names it (0.7.70): its own name, or the gravel roads a paving paves. */
    static String suggestionName(BuildAdvice.Suggestion s) {
        return s.paving() ? ConstructionControl.PAVE_FROM + ", paved" : s.template().getName();
    }

    /** A share in the usual short format, also used by Trade. */
    static String pct1(double share) { return Formats.INSTANCE.percentage(share, "%.1f%%"); }

    static String growthWords(double factor) {
        // A percentage increase always uses the current population as its base, even above 1,000%.
        return String.format("Population growth +%.1f%%", (factor - 1) * 100);
    }

    /* -----------------------------------------------------------------------
       AUTOMATIC BUILDING (0.7.73)

       Jerus: "an automatic build and acquire debt button for basically
       automatic building, with a required slack button that you add, aka
       maintain say 15% surplus service of everything ... right in the build
       menu, and on/off, so that one can focus on other things." Under WHAT
       WOULD HELP MOST, because it builds what that row advises: three cards
       in its columns - the spare margin and the debt limit, each a Ladder
       set at once as every dial is, and what it has done with the switch
       under it. The model is AutoBuilder; every figure is its or the
       Finances tab's. The words are worked out apart from the nodes
       (autoMarginWords(), autoLimitWords(), autoStatusWords(), autoPress(),
       and since 0.7.81 autoCashWords()), so a probe measures them at the
       1,389 window. Since 0.7.81 (batch N6) the limit is the city's debt over
       a year of GDP, its "now" mark the city's own ratio, and under it the
       choice Jerus asked for beside it: "with an optional button of if cash
       available build regardless" - over the limit, build nothing, or build
       from cash anyway.

       Since CD2 (slice 9, D28 and D30) the debt card also carries the highest
       yield its bond sells at - the same three chips as Borrow (CapChips), on
       AutoBuilder.getCap() - and, under the row, THE OPEN ASKS: a row for each
       order whose bond sold short and which waits for its money (the order,
       what it costs, raised so far, still to raise, the months open) and a
       Withdraw button, AutoBuilder.withdraw(); with none, no section.
       ----------------------------------------------------------------------- */

    /** Build's heading chip on every page but the Overview while it is on: the way back to its cards. */
    static final String AUTO_CHIP = "Automatic building on ›";

    /** The section's (i). */
    static final String AUTO_INFO = "Each month the city checks public services and can order projects and buy land. "
            + "It reserves one month of tax revenue and can issue " + Game.BUILD_BOND_YEARS + "-year bonds within the debt limit. "
            + "Essential services include utilities, roads, healthcare, funeral services, schools, police and prisons. "
            + "For other projects, the city targets one year of construction and may compare operating costs with net revenue and avoided output losses. "
            + "If funding or benefits fall short, the city may consider alternatives.";

    /** The heading's quiet words: on or off. */
    static String autoHint(AutoBuilder ab) {
        return ab.isOn() ? "Monthly orders" : "Manual orders";
    }

    /** The two dials and what it has done, a card each: abreast, or in the panel one over another, what it has done first. */
    javafx.scene.layout.Pane autoRow(boolean narrow) {
        AutoBuilder ab = ui.game.getAutoBuilder();
        if (narrow) {
            return Kept.scope("panel", () -> {
                VBox column = Kept.column(8, Kept.scope("status", () -> autoStatusCard(ab)), Kept.scope("margin", () -> autoMarginCard(ab)),
                        Kept.scope("limit", () -> autoLimitCard(ab)));
                column.setFillWidth(true);
                return column;
            });
        }
        javafx.scene.layout.GridPane grid = equalColumns(3, 10);
        // Kept (KP3): a card is a scope each, so the dials and the chips are the ones the last draw made.
        grid.add(Kept.scope("margin", () -> autoMarginCard(ab)), 0, 0);
        grid.add(Kept.scope("limit", () -> autoLimitCard(ab)), 1, 0);
        grid.add(Kept.scope("status", () -> autoStatusCard(ab)), 2, 0);
        return grid;
    }

    /** A dial's width in its card at the 1,389 window: a third of the page less the card's padding. */
    static final double AUTO_DIAL = (1389 - Palette.RAIL - 36 - 20) / 3.0 - 24;

    /** The spare margin's card's two lines: its title and what it means. */
    static String[] autoMarginWords(double slack) {
        return new String[] { "Spare margin",
                "Automatic building targets capacity " + pct(slack) + " above forecast demand for essential services." };
    }

    /** The debt limit's card's two lines, and the mark under its slider: where the city stands now (0.7.81: its debt over a year of GDP; since 0.7.101 all it owes over the output of its last twelve months). */
    static String[] autoLimitWords(AutoBuilder ab, Game g) {
        double now = AutoBuilder.ratio(g);
        // Each debt-to-GDP figure named for what it counts (0.7.129, Jerus's call 6):
        // this one all the city owes; the left panel's Debt/GDP its bonds and bills.
        String stands = Double.isFinite(now) ? "Current debt · " + AutoBuilder.gdpShare(now) + " of GDP"
                + (ab.within(g) ? "" : " (over limit)") : "GDP is unavailable.";
        return new String[] { "Debt limit",
                "Debt limit · " + AutoBuilder.gdpShare(ab.getDebtLimit()) + " of GDP over the last year or since founding, whichever is shorter. "
                        + "Above the limit, automatic building stops borrowing. Debt includes bonds, bills, overdrafts and central bank advances. " + stands
                        + "\nDebt/GDP in the summary includes only bonds and bills.",
                Double.isFinite(now) ? "Total debt/GDP " + AutoBuilder.gdpShare(now) : null };
    }

    /** "Build from cash anyway" (0.7.81): the lead, the two chips, and each chip's tooltip. */
    static String[] autoCashWords() {
        return new String[] { "Over the limit", "Pause new orders", "Use available cash",
                "Pause new orders and borrowing above the limit.",
                "Use only cash above one month of tax revenue. The city stops borrowing for construction." };
    }

    /**
     * The third card's words: on or off, what it has done all told, its
     * latest orders (each with why, for its tooltip), and what holds it back
     * - {state, line, totals, held, held tooltip, then order and why in pairs}.
     */
    static List<String> autoStatusWords(AutoBuilder ab, int month) {
        List<String> w = new ArrayList<>();
        w.add(ab.isOn() ? "On" : "Off");
        w.add(ab.isOn() ? "The city reviews demand monthly."
                : "Enable monthly public service orders.");
        w.add(ab.getOrders() == 0 ? "No orders yet."
                : formatter.format(ab.getOrders()) + (ab.getOrders() == 1 ? " order · " : " orders · ")
                + formatter.format(ab.getBuildings()) + (ab.getBuildings() == 1 ? " building · " : " buildings · ")
                + money(ab.getSpent())
                + (ab.getLandOffers() > 0 ? " · Land " + money(ab.getLandSpent()) : "")
                + (ab.getBorrowed() > 0 ? " · Borrowed " + money(ab.getBorrowed()) : ""));
        List<String> held = ab.held();
        if (ab.isOn() && !held.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (String h : held) names.add(h.substring(0, Math.max(0, h.indexOf(':'))));
            w.add("Deferred · " + String.join(", ", names) + "\nCheck the inbox for details.");
            w.add(String.join("\n", held.stream().map(Alerts::deferral).toList()));
        } else {
            w.add(null);
            w.add(null);
        }
        for (AutoBuilder.Entry e : ab.latest(3)) {
            int ago = Math.max(0, month - e.month());
            String when = ago == 0 ? "This month" : ago == 1 ? "Last month" : ago + " months ago";
            w.add(when + " · " + formatter.format(e.count()) + " × " + e.building() + ", " + paid(e.cost(), e.count())
                    + (e.landCost() > 0 ? " · Land " + Formats.INSTANCE.reported(e.landCost()) : "")
                    + (e.borrowed() > 0 ? " (" + Formats.INSTANCE.reported(e.borrowed()) + " borrowed)" : ""));
            w.add(e.why());
        }
        return w;
    }

    /** The switch, as its button says it. */
    static Pieces.Press autoPress(boolean on) {
        return on ? new Pieces.Press(Pieces.Look.HELD, "Turn automatic building off", "Use manual orders only.")
                : new Pieces.Press(Pieces.Look.GO, "Turn automatic building on", "Use these settings.");
    }

    /** A card in the row: its title, a dial and its words. */
    VBox autoCard(String title, javafx.scene.Node dial, String words) {
        Label head = Kept.label(title);
        head.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        Label line = Kept.label(words);
        line.setWrapText(true);
        line.setStyle(wordsAt(10.5, Palette.TEXT_LABEL));
        VBox card = Kept.column(4, head, dial, line);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return card;
    }

    // Kept (KP3): the two dials are Ladders (kept-safe since KP2): their callbacks read the automatic builder of the game
    // as it stands when they fire, never the one the draw held, and a redraw does not set a slider the player is holding.
    VBox autoMarginCard(AutoBuilder ab) {
        String[] w = autoMarginWords(ab.getSlack());
        VBox dial = Ladder.dimensionless(0, AutoBuilder.SLACK_MOST * 100, AutoBuilder.STEP * 100)
                .readBy(v -> String.format("%.0f%%", v))
                .current(ab.getSlack() * 100)
                .appliesAtOnce(v -> { ui.game.getAutoBuilder().setSlack(v / 100, ui.game.getDecisions()); showOverview(); })
                .wide(AUTO_DIAL).build();
        return autoCard(w[0], dial, w[1]);
    }

    VBox autoLimitCard(AutoBuilder ab) {
        String[] w = autoLimitWords(ab, ui.game);
        double now = AutoBuilder.ratio(ui.game);
        Ladder ladder = Ladder.dimensionless(0, AutoBuilder.DEBT_LIMIT_MOST * 100, AutoBuilder.DEBT_STEP * 100)
                .readBy(v -> String.format("%.0f%%", v))
                .current(ab.getDebtLimit() * 100)
                .appliesAtOnce(v -> { ui.game.getAutoBuilder().setDebtLimit(v / 100, ui.game.getDecisions()); showOverview(); })
                .wide(AUTO_DIAL);
        if (w[2] != null && now * 100 <= AutoBuilder.DEBT_LIMIT_MOST * 100) {
            ladder.marks(new double[] { now * 100 }, new String[] { w[2] });
        }
        VBox card = autoCard(w[0], ladder.build(), w[1]);
        // ...and Build from cash anyway (0.7.81), under the words: two chips, applied at once.
        String[] c = autoCashWords();
        card.getChildren().add(Kept.scope("cash", () -> {
            javafx.scene.layout.FlowPane chips = chipStrip(new String[] { c[1], c[2] }, ab.isCashAnyway() ? c[2] : c[1],
                    Palette.SIZE_LABEL, name -> {
                        ui.game.getAutoBuilder().setCashAnyway(c[2].equals(name), ui.game.getDecisions());
                        showOverview();
                    });
            chips.setAlignment(Pos.CENTER_LEFT);
            for (int i = 0; i < chips.getChildren().size(); i++) {
                if (chips.getChildren().get(i) instanceof Button b) Kept.tip(b, c[3 + i], 300);
            }
            Label lead = Kept.label(c[0]);
            lead.setStyle(wordsAt(10.5, Palette.TEXT_MUTED));
            lead.setMinWidth(Region.USE_PREF_SIZE);
            HBox row = Kept.row(8, lead, chips);
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        }));
        // ...and the highest yield its bond sells at (CD2, D28), the same three chips as Borrow, on the builder's own cap.
        card.getChildren().addAll(Kept.scope("cap", () -> autoChips.controls(AUTO_CAP_TITLE, AUTO_CAP_INFO, autoFair(), false)));
        card.getChildren().add(Kept.scope("cap line", () -> {
            Label capLine = Kept.label(AUTO_CAP_LINE);
            capLine.setWrapText(true);
            capLine.setStyle(wordsAt(10.5, Palette.TEXT_MUTED));
            return capLine;
        }));
        return card;
    }

    /** What the builder's "at …" chip starts from: the fair yield today of the bond it sells. */
    double autoFair() {
        return ui.game.getDebtManager().fairYield(Auction.Kind.BOND, Game.BUILD_BOND_YEARS * 12, 0);
    }

    /** The cap block's caption and (i) on automatic building's debt card (CD2, D28 and D30). */
    static final String AUTO_CAP_TITLE = "MAXIMUM BOND YIELD";
    static final String AUTO_CAP_INFO = "Automatic building issues " + Game.BUILD_BOND_YEARS
            + "-year bonds. The default limit is fair yield plus one percentage point. "
            + "Select “at …” to enter a yield. Fill it uses the market limit. The limit cannot fall below fair yield. "
            + "All buyers receive the lowest yield that sells the issue. If bids fall short, the city sells only the amount bid at the limit. "
            + "Borrow and rollover have separate settings.";

    /** The line under the chips: what a short sale does here (D30). */
    static final String AUTO_CAP_LINE = "If your limit is below fair yield, the city uses fair yield. "
            + "Each monthly retry uses the current setting and fair yield. The city must be able to pay before it can order.";

    static final String WITHDRAW_INFO = "Withdraw the funding request. This leaves treasury cash and outstanding bonds unchanged.";
    static final String ASKS_INFO = "Bills can use the proceeds. Each month the city reviews the order and may offer bonds "
            + "for the remaining shortfall at the current yield limit. Grid capacity, land or construction crews can delay a sale. "
            + "Once proceeds cover the cost, the city sells no more bonds for that amount. It still needs enough cash or "
            + "overdraft credit to pay. It can withdraw the request if it cannot pay, the project is no longer recommended "
            + "or borrowing would exceed the debt limit. Check the inbox for withdrawals. " + WITHDRAW_INFO;

    /**
     * One open ask in words, apart from the nodes (a probe reads them):
     * {the order, the measure it keeps ahead, what the order costs, raised so
     * far, still to raise, the months open}. The model's figures through
     * AutoBuilder.OpenAsk's getters, none recomputed.
     */
    static String[] askWords(AutoBuilder.OpenAsk a, int now) {
        int open = a.monthsOpen(now);
        return new String[] {
            formatter.format(Math.max(1, a.count())) + " × " + a.building(),
            a.measure(),
            paid(a.cost(), Math.max(1, a.count())),
            money(a.raised()),
            money(a.toRaise()),
            open == 0 ? "This month" : "" + open + (open == 1 ? " month" : " months") };
    }

    /**
     * THE OPEN ASKS (CD2, D30): a row for each order automatic building is
     * waiting on - the order and what it keeps ahead, what it costs, what is
     * raised so far, what is still to raise, the months open - with Withdraw.
     * Nothing, not an empty card, when there are none.
     */
    List<javafx.scene.Node> autoAsks(boolean narrow) {
        AutoBuilder ab = ui.game.getAutoBuilder();
        List<javafx.scene.Node> out = new ArrayList<>();
        List<AutoBuilder.OpenAsk> asks = ab.asks();
        if (asks.isEmpty()) return out;
        out.add(Kept.scope("head", () -> sectionHead("PENDING BOND SALES", ASKS_INFO,
                hint("Pending orders · " + asks.size() + " · Total raised · " + money(ab.askedRaised())))));
        VBox rows = Kept.column(8);
        // Kept (KP3): a row is a scope keyed by its order (the building and the measure it keeps ahead), so an ask withdrawn
        // takes its row's nodes with it and the rows after it keep theirs.
        for (int i = 0; i < asks.size(); i++) {
            final int index = i;
            AutoBuilder.OpenAsk ask = asks.get(i);
            rows.getChildren().add(Kept.scope(ask.building() + "/" + ask.measure(), () -> {
                String[] w = askWords(ask, ui.game.getMonth());
                Label order = Kept.label(w[0]);
                order.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
                Label keeps = Kept.label(w[1]);
                keeps.setWrapText(true);
                keeps.setStyle(wordsAt(10.5, Palette.TEXT_MUTED));
                VBox name = Kept.column(2, order, keeps);
                name.setMinWidth(180);
                HBox.setHgrow(name, Priority.ALWAYS);
                HBox figures = Kept.row(18, askFigure("Order", w[2], Palette.TEXT_BODY),
                        askFigure("Raised so far", w[3], Palette.GOOD),
                        askFigure("Still to raise", w[4], Palette.WARN),
                        askFigure("Time open", w[5], Palette.TEXT_BODY));
                figures.setAlignment(Pos.CENTER_LEFT);
                Button withdraw = Kept.of(Button.class, Button::new);
                withdraw.setText("Withdraw");
                Kept.tip(withdraw, WITHDRAW_INFO, 300);
                Kept.give(withdraw.onActionProperty(), e -> { ui.game.getAutoBuilder().withdraw(index, ui.game.getDecisions()); showOverview(); });
                String box = "-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
                        + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";";
                // In the panel its figures are under it.
                if (narrow) {
                    return Kept.<Region>scope("panel", () -> {
                        HBox top = Kept.row(10, name, withdraw);
                        top.setAlignment(Pos.CENTER_LEFT);
                        VBox tall = Kept.column(6, top, figures);
                        tall.setStyle(box);
                        return tall;
                    });
                }
                HBox row = Kept.row(16, name, figures, withdraw);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle(box);
                return row;
            }));
        }
        out.add(rows);
        return out;
    }

    /* ----- AN ISLAND TO LINK (FB13, AL1-W) ----- */

    /*
     * AL1 made the automatic builders link the island the city most needs (BuildAdvice.linkFor(): a bridge where one is allowed, else sea
     * terminals) and left the Build tab without a card for it. The card is that rule's answer as the screens read it (BuildAdvice.linkShown()),
     * worded by LandmassView.linkCard(): the island and its ground, what links it, its price and its wait, and a door to the card of the
     * building that would. Nothing is drawn while no island is waiting to be linked, so a played city's Overview is as it was.
     */

    /** The section: its head and its card, or nothing while the rule has no island to link. */
    List<javafx.scene.Node> linkSection() {
        List<javafx.scene.Node> out = new ArrayList<>();
        Landmasses lms = ui.game.getLandManager().getLandmasses();
        LandmassView.Card card = LandmassView.linkCard(lms, BuildAdvice.linkShown(ui.game));
        if (card == null) return out;
        out.add(Kept.scope("head", () -> sectionHead(LandmassView.LINK_HEAD, hint(LandmassView.LINK_HINT))));
        out.add(Kept.scope("card", () -> linkCard(card)));
        return out;
    }

    /** The card itself, in the open ask's shape: the island and what links it at the left, the price and the wait, and the door to the building's card. */
    HBox linkCard(LandmassView.Card card) {
        Label title = Kept.label(card.title());
        title.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        Label does = Kept.label(card.does());
        does.setWrapText(true);
        does.setStyle(wordsAt(10.5, card.door() == null ? Palette.WARN : Palette.TEXT_MUTED));
        VBox name = Kept.column(2, title, does);
        name.setMinWidth(180);
        HBox.setHgrow(name, Priority.ALWAYS);
        HBox row = Kept.row(16, name);
        if (card.door() != null) {
            // ...the wait only where the quote has one (NaN: a site with no output to build from, which monthsWait() would call stalled).
            HBox figures = Kept.row(18, askFigure("Price", unitPrice(card.price()), Palette.TEXT_BODY));
            if (!Double.isNaN(card.months())) figures.getChildren().add(askFigure("Opens in", monthsWait(card.months()), Palette.TEXT_BODY));
            figures.setAlignment(Pos.CENTER_LEFT);
            HBox door = doorPill(card.label(), Icons.BUILD, Palette.BUILDING, () -> openLinkDoor(card));
            row.getChildren().addAll(figures, door);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return row;
    }

    /** The card's door: the card of the building the link orders, with the landmass its next order is for chosen (a bridge's far landmass, or a terminal's island; the rule's, home, needs none). */
    void openLinkDoor(LandmassView.Card card) {
        BuildingsTemplate t = card.template();
        if (t == null) return;
        if (card.door() == LandmassView.Door.BRIDGE) ui.game.chooseBridgeLandmass(t, card.landmass());
        else if (card.asked() >= 0) ui.game.choosePortLandmass(t, card.asked());
        BuildAdvice.Category c = BuildAdvice.categoryOf(t);
        openOnBuilding(c == null ? BuildAdvice.ROADS : c.name(), t.getName());
    }

    /**
     * "Build a bridge there" (FB13): the bridge's card, with the island chosen for its next order (Game.chooseBridgeLandmass()), as a notice's
     * button lands on it - the one the rule would order where `link` names it, else the catalogue's first Road Bridge (one is already on site).
     * The Infrastructure page alone where the catalogue has no bridge.
     */
    void openBridgeCardFor(int landmass, BuildAdvice.Link link) {
        BuildingsTemplate bridge = link != null && link.bridge() != null ? link.bridge() : LandmassView.bridgeFor(ui.game.getBuildingManager().getTemplates());
        if (bridge == null) {
            openCategory(BuildAdvice.ROADS);
            return;
        }
        ui.game.chooseBridgeLandmass(bridge, landmass);
        BuildAdvice.Category c = BuildAdvice.categoryOf(bridge);
        openOnBuilding(c == null ? BuildAdvice.ROADS : c.name(), bridge.getName());
    }

    /** One figure of an open ask's row: its small label over its value. */
    private VBox askFigure(String label, String value, String tone) {
        Label what = Kept.label(label);
        what.setStyle(wordsAt(10, Palette.TEXT_MUTED));
        what.setMinWidth(Region.USE_PREF_SIZE);
        Label figure = Kept.label(value);
        figure.setStyle(Palette.figure(Palette.SIZE_BODY, tone));
        figure.setMinWidth(Region.USE_PREF_SIZE);
        return Kept.column(2, what, figure);
    }

    VBox autoStatusCard(AutoBuilder ab) {
        List<String> w = autoStatusWords(ab, ui.game.getMonth());
        Label state = Kept.label(w.get(0));
        state.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, ab.isOn() ? Palette.GOOD : Palette.TEXT_MUTED));
        Label line = Kept.label(w.get(1));
        line.setWrapText(true);
        line.setStyle(wordsAt(10.5, Palette.TEXT_LABEL));
        Label totals = Kept.label(w.get(2));
        totals.setWrapText(true);
        totals.setStyle(wordsAt(10.5, Palette.TEXT_LABEL));
        VBox card = Kept.column(4, state, line, totals);
        // What it held back, and its latest orders, come and go: each is a scope of its own.
        if (w.get(3) != null) {
            card.getChildren().add(Kept.scope("held", () -> {
                Label held = Kept.label(w.get(3));
                held.setWrapText(true);
                held.setStyle(wordsAt(10.5, Palette.WARN));
                Kept.tip(held, w.get(4), 300);
                return held;
            }));
        }
        for (int i = 5; i + 1 < w.size(); i += 2) {
            final int at = i;
            card.getChildren().add(Kept.scope("latest " + i, () -> {
                Label order = Kept.label(w.get(at));
                order.setWrapText(true);
                order.setStyle(wordsAt(10, Palette.TEXT_BODY));
                Kept.tip(order, w.get(at + 1), 300);
                return order;
            }));
        }
        Region push = Kept.region();
        VBox.setVgrow(push, Priority.ALWAYS);
        Pieces.ActionButton toggle = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL, autoPress(ab.isOn()),
                () -> { AutoBuilder now = ui.game.getAutoBuilder(); now.setOn(!now.isOn(), ui.game.getDecisions()); showOverview(); });
        card.getChildren().addAll(push, toggle);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setStyle("-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: "
                + (ab.isOn() ? Palette.GOOD : Palette.EDGE) + ";");
        Kept.give(card.idProperty(), FirstHour.AUTO_CONTROL);       // the card with the switch: where the tour's automatic building card points (TOUR1, TOUR2)
        return card;
    }

    /* ----------------------------- the market builds these ----------------------------- */

    /** The nine, quieter. */
    javafx.scene.layout.GridPane marketRow() {
        List<BuildAdvice.Category> theirs = new ArrayList<>();
        for (BuildAdvice.Category c : BuildAdvice.categories()) if (!c.cityBuilds()) theirs.add(c);
        javafx.scene.layout.GridPane grid = equalColumns(theirs.size(), 8);
        // Kept (KP3): a tile is a scope keyed by its category.
        for (int i = 0; i < theirs.size(); i++) {
            BuildAdvice.Category c = theirs.get(i);
            grid.add(Kept.scope(c.name(), () -> marketTile(c)), i, 0);
        }
        return grid;
    }

    /** One of the market's: its icon, its name, what stands and what is on site. */
    HBox marketTile(BuildAdvice.Category c) {
        // Nine to a row: at 1,280 a column is about 118 px, and "Luxury shops"
        // wraps to two lines there rather than running into its neighbour.
        Label name = Kept.label(c.name());
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        name.setWrapText(true);
        name.setMinWidth(0);
        Label standing = Kept.label(formatter.format(standingIn(c)));
        standing.setStyle(Palette.figure(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        long onSite = onSiteIn(c);
        Label under = Kept.label(onSite > 0 ? formatter.format(onSite) + " on site" : "built");
        under.setStyle(wordsAt(9.5, onSite > 0 ? Palette.BUILDING : Palette.TEXT_MUTED));
        VBox words = Kept.column(0, name, standing, under);
        words.setMinWidth(0);
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox tile = Kept.row(8, iconSquare(Icons.ofCategory(c.name()), INVESTOR_DOT, 28, 15), words);
        tile.setAlignment(Pos.CENTER_LEFT);
        tile.setMaxWidth(Double.MAX_VALUE);
        String rest = "-fx-padding: 8 8 8 8; -fx-background-color: " + Palette.PANEL + ";"
                + " -fx-background-radius: 6; -fx-border-radius: 6; -fx-cursor: hand; -fx-border-color: ";
        // The look the pointer calls for is chosen from isHover(), where it is set (a kept tile sends no mouse-entered to a pointer that has not moved).
        tile.setStyle(rest + (tile.isHover() ? Palette.BUSINESS : Palette.EDGE) + ";");
        Kept.give(tile.onMouseEnteredProperty(), e -> tile.setStyle(rest + Palette.BUSINESS + ";"));
        Kept.give(tile.onMouseExitedProperty(), e -> tile.setStyle(rest + Palette.EDGE + ";"));
        Kept.tip(tile, c.name() + " · Investors and the city can both build these.", 1000);
        Kept.give(tile.onMouseClickedProperty(), e -> openCategory(c.name()));
        return tile;
    }

    /* =====================================================================
       A CITY CATEGORY, OPENED ON ITS NEEDS (0.7.24)

       A measure a group (BuildAdvice.measuresOf()): its figure, how far short
       in people or places, and what is on site with its wait, at the head of
       the buildings that serve it - a ring each until UX7, the picked one's
       buildings alone under them. The worst is picked first, and a click on
       another's head, or on a tile of it, picks that one: the order bar's
       measure, and the sidebar's lit circle (NeedsBar). With anything typed,
       the order bar at the foot: the order, its price against the cash, the
       measure now, when what is on site opens and with the order, what it
       needs, and one Build for all of it - Enter's own path.

       INFRASTRUCTURE'S PORTS AND RESERVE (FR4, 2026-10-19; spec-freight 5),
       and its long bridges (ET6), serve no measure (BuildAdvice.measuresOf()
       is what it was): groups of their own after the rings' (BuildCard.ringless()).
       ===================================================================== */

    /** Which ring each city category has picked, by name; none picks its worst. Forgotten on arriving (openCategory()). */
    final java.util.Map<String, BuildAdvice.Measure> measurePicked = new java.util.HashMap<>();

    /** A card's width: its bars' in the card's details, and the stopped pages' blocks. */
    static final double NEED_CARD = 300;

    /** The order bar, refilled in place as what is typed changes. */
    private VBox orderBar;

    /** The measure the order bar reads, the picked one; null on a market page (orderMarket). */
    private BuildAdvice.Measure orderMeasure;

    /** The ring a city category's page is on: the one picked (measurePicked), else its worst - read by the page as it is drawn and, for the sidebar's lit circle on Utilities, as the frame is (UX4). */
    BuildAdvice.Measure measureOn(BuildAdvice.Category c, List<BuildAdvice.Measure> measures, List<CityNeeds.Need> all) {
        BuildAdvice.Measure picked = measurePicked.get(c.name());
        return picked == null || !measures.contains(picked) ? worstMeasure(c, measures, all) : picked;
    }

    /** The need a category's tile shows, which its page opens on (UX4): CityNeeds.least() of the rows its door answers, the sidebar circle's and the Services dot's; null while every one is enough. */
    static CityNeeds.Need tileNeed(String category, List<CityNeeds.Need> all) {
        CityNeeds.Go door = goOf(category);
        CityNeeds.Need least = CityNeeds.least(all, n -> n.go() == door);
        return least == null || least.level() == 0 && least.verdictLevel() == 0 ? null : least;
    }

    /** The worst of a category's measures: its tile's need (tileNeed(); its first NEEDS YOU row until UX4), else the first ring. */
    BuildAdvice.Measure worstMeasure(BuildAdvice.Category c, List<BuildAdvice.Measure> measures, List<CityNeeds.Need> all) {
        CityNeeds.Need worst = tileNeed(c.name(), all);
        BuildAdvice.Measure m = worst == null ? null : BuildAdvice.measureOf(worst);
        if (m != null && m.kind() == BuildAdvice.Kind.PLOTS) m = BuildAdvice.Measure.of(BuildAdvice.Kind.DEATH);
        return m != null && measures.contains(m) ? m : measures.get(0);
    }

    /**
     * A measure's verdict. Since 0.7.41 a served measure's is the one verdict
     * on what it serves (BuildAdvice.verdict()) - transit's and a school's
     * NEEDS YOU would not list (CityNeeds.listsSchool()) none, -1 - which
     * also reads a stage of the basic ladder that is not the bottleneck on
     * the SCHOOLS row's lines, as this did; the dead, the plots, the police
     * and the cells, their NEEDS YOU row's level, or -1 with none. Since UX4
     * all of it is BuildAdvice.shown().
     */
    int levelOf(BuildAdvice.Measure m, List<CityNeeds.Need> all) {
        CityNeeds.Served s = BuildAdvice.shown(ui.game, m, all);
        return s == null ? -1 : s.level();
    }

    /** A few words on what a measure is for, beside its heading. */
    String measureSubtitle(BuildAdvice.Measure m) {
        switch (m.kind()) {
            case POWER:   return "Electricity generation";
            case GRID:    return "Grid capacity at peak demand";
            case WATER:   return "Water treatment";
            case ROADS:   return "Local road traffic";
            case HIGHWAYS: return "Through traffic";
            case TRANSIT: return "Public transport";
            case CARE:    return m.care() == CareType.GENERAL ? "General healthcare"
                               : m.care() == CareType.CHILDCARE ? "Childcare" : "Senior care";
            case DEATH:   return "Burial and cremation";
            case SCHOOL: {
                String[] head = schoolHeading(m.school()).split("  -  ");
                return head.length > 1 ? head[1] : m.school().getLabel().toLowerCase();
            }
            case POLICE:  return "Police coverage";
            case PORT:    return "Cargo handling capacity";
            default:      return "Prison capacity";
        }
    }

    /** What its kinds' posts are short of, for a ring's group. */
    String scarceOf(BuildTiles.Cluster k) {
        List<BuildingsTemplate> kinds = new ArrayList<>();
        for (BuildCard.Figures f : k.group().cards()) kinds.add(f.template());
        return scarceWords(kinds, ui.game.getPopulationManager().getJobFillRate());
    }

    /** The scarcest post of some kinds, in words (0.7.28: the Services care heading says them too). */
    String scarceWords(List<BuildingsTemplate> shown, double[] fill) {
        JobType worst = null;
        double at = 2;
        for (BuildingsTemplate t : shown) {
            JobType j = BuildAdvice.scarceJob(t, fill);
            if (j == null) continue;
            double f = j.ordinal() < fill.length ? fill[j.ordinal()] : 1;
            if (f < at) { at = f; worst = j; }
        }
        return worst == null ? "No staff required"
                : at >= .995 ? "At least 99.5% of posts are filled in each occupation."
                : String.format("Lowest staffing rate · %s · %.0f%% of posts filled", jobPlural(worst), at * 100);
    }

    /** A job type in plain words, plural: "doctors", "nurses", "unskilled workers". */
    String jobPlural(JobType job) {
        switch (job) {
            case NO_DIPLOMA:          return "workers without diplomas";
            case DIPLOMA:             return "diploma holders";
            case COLLEGE_HEALTH:      return "nurses";
            case COLLEGE_BUSINESS:    return "business-college graduates";
            case COLLEGE_ENGINEERING: return "technicians";
            case UNIV_DOCTOR:         return "doctors";
            case UNIV_LAW:            return "lawyers";
            case UNIV_FINANCE:        return "finance graduates";
            case UNIV_SCIENCE:        return "scientists";
            case UNIV_HIGHTECH_ENG:   return "high-tech engineers";
            case UNIV_POLICY:         return "policy graduates";
            default:                  return jobLabel(job);
        }
    }

    /** A gap in a ring's line: the verdict's word and how much, once (UX4). */
    private static String shortBy(String amount) { return CityNeeds.SHORT + " by " + amount; }

    /** What a measure is counted in, for a ring's "short by N ..." - only care reaches it since 0.7.25, when the cards' "serves N ..." moved to BuildCard.doesWords(). */
    static String unitWords(BuildAdvice.Measure m) {
        switch (m.kind()) {
            case POWER: case GRID: return "kW";
            case WATER:   return "units a month";
            case ROADS: case HIGHWAYS: return "trips a month";
            case TRANSIT: return "riders";
            case CARE:    return m.care() == CareType.CHILDCARE ? "children" : m.care() == CareType.SENIOR ? "seniors" : "people";
            case DEATH:   return "burials and cremations";
            case SCHOOL:  return "places";
            case POLICE:  return "officers";
            case PORT:    return "t a month";
            default:      return "cells";
        }
    }

    /** The staff bar's figure: a tenth below a hundred, whole and grouped above. */
    static String perTenThousand(double staff) {
        return !Double.isFinite(staff) ? "—" : staff >= 100 ? formatter.format(Math.round(staff)) : String.format("%.1f", staff);
    }

    /**
     * What a ring says, worked out without drawing it: its figure, how much
     * of it is drawn, its verdict's colour, how far short in people or
     * places, and what is on site with its wait. measureCard() draws it; a
     * probe can read it without the toolkit.
     */
    record RingWords(String figure, double arc, String tone, String shortLine, String onSite, long units,
                     CityNeeds.Need need) { }

    RingWords ringWords(BuildAdvice.Measure m, List<CityNeeds.Need> all) {
        Game game = ui.game;
        CityNeeds.Need need = BuildAdvice.rowOf(all, m);
        CityNeeds.Served served = BuildAdvice.shown(game, m, all);
        String tone = servedTone(served);
        double[] sd = BuildAdvice.supplyDemand(game, m, java.util.Map.of());
        String figure, shortLine;
        double arc;
        double gap = sd[1] - sd[0];
        // SERVED (0.7.41): the figure is what the measure serves, unclamped, the arc that held to a
        // whole ring, and the line opens with the verdict's words - for power, water and
        // the road it was the load, a ring full when it was over. UX4: the verdict is the NEEDS YOU
        // row's own where one watches the measure (BuildAdvice.shown()), for the dead, the police and the cells too.
        String says = served == null ? null : served.enough() ? "Adequate · " : served.opens();
        // The line says short where the verdict does, and how much: the measure's gap, or what the row's share leaves (a month's
        // coverage under the whole of it, with the room there now).
        boolean under = served != null && served.share() < 1;
        double lacks = gap > 0 ? gap : under ? (1 - served.share()) * sd[1] : 0;
        switch (m.kind()) {
            case POWER: case WATER: case GRID: {
                figure = CityNeeds.servedPct(served.share());
                arc = arc(served);
                // "short by 3.2 MW" since UX4: the verdict's word and the gap's are the same word, said once ("served, short · 3.2 MW short").
                boolean mw = m.kind() != BuildAdvice.Kind.WATER;
                shortLine = under ? shortBy(mw ? power(lacks) : shortNumber(lacks) + " units")
                        : says + (mw ? power(Math.max(0, -gap)) : shortNumber(Math.max(0, -gap)) + " units") + " spare";
                break;
            }
            case ROADS: {
                figure = CityNeeds.servedPct(served.share());
                arc = arc(served);
                // ...with the flow beside it (0.7.29): the ring is what it serves, the flow what it costs.
                shortLine = says + pct(game.getInfrastructureManager().getThroughputRatio()) + " flow · "
                        + (gap > 0 ? shortNumber(gap) + " trips over capacity" : shortNumber(Math.abs(gap)) + " spare trips");
                break;
            }
            case HIGHWAYS: {
                // The through need (FR7): the share of the through trips the highways carry, a whole ring when they all do.
                figure = served.figure();
                arc = arc(served);
                shortLine = says + (gap > 0 ? shortNumber(gap) + " through trips on local roads"
                        : shortNumber(Math.abs(gap)) + " spare trips");
                break;
            }
            case TRANSIT:
                figure = CityNeeds.servedPct(served.share());
                arc = arc(served);
                // ROOM, NOT RIDERS (0.7.29): the ring is what the stock could carry, and it
                // said "carries 62.5k" where 41.4k rode - the riders under it are the car-less
                // in reach and the owners who chose the bus since 0.7.49 (Infrastructure ›
                // Transit draws them by reason).
                shortLine = sd[0] > 0 ? says + "Can serve " + shortNumber(Math.min(sd[0], sd[1])) + " of " + shortNumber(sd[1])
                        + " · Riders " + shortNumber(game.getInfrastructureManager().getTransitRiders())
                        : "No usable transit capacity";
                break;
            case DEATH:
                if (need != null && need.kind() == CityNeeds.Kind.PLOTS) {
                    figure = String.format("%.0f mo", need.value());
                    arc = arc(served);
                    shortLine = "Burial plot supply";
                } else {
                    double waiting = game.getHealthcare().getUnburied();
                    arc = served != null ? arc(served) : game.getHealthcare().getDeathCareRatio();
                    figure = served != null && !served.enough() ? CityNeeds.servedPct(served.share()) : pct(arc);
                    shortLine = waiting > 0 ? (waiting < .5 ? "<1" : people(waiting)) + " unburied" : "No burial backlog";
                }
                break;
            case SCHOOL:
                // A school above the ladder NEEDS YOU would not list, short of who would come: not needed yet, so no figure (UX4; it read "0%" over "served").
                if (served.level() < 0 && served.share() < 1) {
                    arc = 0;
                    figure = "—";
                    shortLine = "Below the planning threshold · " + people(sd[1]) + " expected enrolments (limited by graduate jobs)";
                    break;
                }
                arc = arc(served);
                figure = CityNeeds.servedPct(served.share());
                shortLine = m.school().isBasic()
                        ? (under ? shortBy(people(Math.max(1, lacks)) + " places") : says + "Sufficient places")
                        : says + (sd[1] < CityNeeds.SEATS_FLOOR ? people(sd[1]) + " expected enrolments (limited by graduate jobs)"
                        : people(sd[0]) + " seats · " + people(sd[1]) + " expected enrolments (limited by graduate jobs)");
                break;
            case POLICE: {
                double vs = need != null ? need.value() : BuildAdvice.figure(game, m, java.util.Map.of());
                figure = String.format("%.1f×", vs);
                // The crime row's verdict (UX4): a full ring is crime in hand, and says so over the officers full cover would still take ("71 officers short" until then).
                arc = served != null ? arc(served) : 1;
                shortLine = (served == null ? "" : (served.enough() ? "At or below Canada’s rate" : served.word()) + " · ")
                        + (gap >= .5 ? people(gap) + " additional officers needed for full coverage" : "Full coverage");
                break;
            }
            case CELLS: {
                arc = served != null ? arc(served) : BuildAdvice.cover(game, m, java.util.Map.of());
                figure = served != null && !served.enough() ? CityNeeds.servedPct(served.share()) : pct(arc);
                double unheld = game.getCrime().getNotHeld();
                shortLine = "Arrested but not held · " + (unheld > 0 && unheld < .5 ? "<1" : people(unheld));
                break;
            }
            case PORT: {
                // A berth (FR3): the share of the tonnes that could go by sea that a berth takes (supplyDemand()'s pair), not a place for everyone.
                arc = sd[1] > 0 ? Math.max(0, Math.min(1, sd[0] / sd[1])) : 1;
                figure = pct(arc);
                shortLine = gap >= .5 ? people(gap) + " t/month above berth capacity" : "Sufficient berth capacity";
                break;
            }
            default: {
                arc = arc(served);
                figure = CityNeeds.servedPct(served.share());
                // ...of whom the fee turned some away (UX4): with places to spare, all of them.
                double without = under ? Math.max(lacks, (1 - served.share()) * sd[1]) : 0;
                double fee = m.kind() == BuildAdvice.Kind.CARE ? Math.min(without, game.getHealthcare().getPricedOut(m.care())) : 0;
                shortLine = under ? shortBy(people(Math.max(1, without)) + " " + unitWords(m)) + (fee >= .5 ? " · " + people(fee) + " cannot afford care" : "")
                        : says + "Sufficient places";
            }
        }
        java.util.Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(game, m);
        long units = BuildAdvice.units(site);
        double soonest = Double.NaN;
        BuildingManager.Plan pace = site.isEmpty() ? null : game.sitesPlan();
        for (BuildingsTemplate t : site.keySet()) {
            double months = game.onSitePaceMonths(t, pace);
            if (!Double.isNaN(months) && !(months >= soonest)) soonest = months;
        }
        String onSite = units > 0 ? formatter.format(units) + " on site · " + monthsWait(soonest) : "None under construction";
        return new RingWords(figure, arc, tone, shortLine, onSite, units, need);
    }

    /** Words at a size between Palette's steps (0.7.24's cards and rings), in a colour. */
    static String wordsAt(double size, String colour) {
        return "-fx-font-size: " + size + "px; -fx-text-fill: " + colour + ";";
    }

    /** A figure at a size between Palette's steps: Palette.figure()'s face. */
    static String figureAt(double size, String colour) {
        return Palette.Fonts.monoSemiBold() + " -fx-font-size: " + size + "px; -fx-text-fill: " + colour + ";";
    }

    /** A figure that may be large: "2,500", "120k", "1.2M". */
    static String shortOrWhole(double v) {
        return v >= 100_000 ? shortNumber(v) : formatter.format(Math.round(v));
    }

    // A card's tag - the best of these on one count - is Pieces.tag() in green since 0.7.26.

    /** The money bar's (i) (0.7.45): what a build's money is struck at this month. */
    String moneyBarInfo() {
        return String.format("Expected price level relative to founding · %s. Cash costs and upkeep reflect that level. "
                + "Construction labour uses current wages.", Formats.factor(ui.game.getExpectations().getStruckLevel()));
    }

    /** A road card's money bar's (i) (0.7.70): what its cost over its life is made of - BuildAdvice.lifetime(), the advice's own figure. */
    String roadBarInfo(BuildingsTemplate road) {
        return String.format("Cost per trip over %d years includes construction, land, repairs and utilities. "
                + "Base annual repairs · %.2f%% of construction cost. Heavy traffic increases gravel road repairs. "
                + "Annual discount rate · %.1f%%. The city uses its %d-year borrowing rate less expected inflation, "
                + "with a minimum of %.0f%% of the borrowing rate.",
                BuildAdvice.LIFE_MONTHS / 12, road.repairsPerYear() * 100, BuildAdvice.lifeRate(ui.game) * 100,
                Game.BUILD_BOND_YEARS, BusinessInvestment.REAL_HURDLE_FLOOR * 100);
    }

    /**
     * One of the card's two bars: what it measures, its figure, and the bar
     * scaled across its group - with no track when `track` is false (0.7.25):
     * a group of one, where a full bar compares nothing, or a card with
     * nothing to price against.
     */
    VBox barRow(String label, String value, double share, String colour, double wide, String svg, boolean track) {
        // Kept (KP3): the card reaches this, so it is converted with the card; the icon is set on both sides of its
        // condition (the gap is the Label's own 4 either way), the track is a scope for it comes and goes.
        Label what = Kept.label(label, svg == null ? null : icon(svg, colour, 11));
        what.setStyle(wordsAt(9.5, Palette.TEXT_LABEL));
        // "posts the city can't fill, per 10,000 patients" nearly fills the
        // card: it wraps to a second line rather than losing its end.
        what.setWrapText(true);
        what.setMinWidth(0);
        what.setGraphicTextGap(4);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label figure = Kept.label(value);
        figure.setStyle(figureAt(9.5, Palette.TEXT_HEAD));
        figure.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(4, what, gap, figure);
        row.setAlignment(Pos.CENTER_LEFT);
        return track ? Kept.column(2, row, Kept.scope("track", () -> bar(share, colour, wide, 4))) : Kept.column(0, row);
    }

    /** How many times the order bar has been filled (KeptCheck 36 and 45 count them: a kept draw fills it once, after the last card; a stepper's press, between draws, once). */
    int barFills;

    /**
     * The order bar: what the page's steppers add up to, its price against
     * the cash, the picked measure now, when what is on site opens and with
     * the order - as a stacked bar and in figures - what the order needs,
     * and one Build for all of it (buildPending(), Enter's path). On a
     * market page (0.7.25) it has no measure: the order, its price, what it
     * needs, and Build.
     */
    void refreshOrderBar() {
        if (orderBar == null || (orderMeasure == null && !orderMarket)) return;
        barFills++;
        Game game = ui.game;
        java.util.Map<BuildingsTemplate, Long> order = new java.util.LinkedHashMap<>();
        for (PageCard card : pageCards) {
            long n = orderQty.getOrDefault(card.template().getName(), 0L);
            if (n > 0) order.put(card.template(), n);
        }
        // Kept (KP3): drawn by a page, the bar's parts are its scope's (the page calls this once, after the last card); called by
        // a stepper, between draws, the bar is refilled in place with plain new nodes, as it always was (the next draw hands the
        // bar the nodes its own last draw made).
        orderBar.getChildren().clear();
        if (order.isEmpty()) {
            pendingOffer = null;
            showIf(orderBar, false);
            // Kept (KP3): an unmanaged box is laid out by nobody, so it rests where a new one does, not where the bar last stood
            // (KeptCheck 38: 18,663 and 1420 wide on the kept page, the origin and nothing on a page built new).
            orderBar.resizeRelocate(0, 0, 0, 0);
            return;
        }
        showIf(orderBar, true);
        BuildAdvice.Measure m = orderMeasure;
        // ...an order of Infrastructure's ports and reserve alone (FR4) moves no ring's figure: the market page's bar, with no measure.
        boolean inARing = false;
        for (BuildingsTemplate t : order.keySet()) if (BuildCard.kindOf(t) == BuildCard.Kind.CITY) inARing = true;
        if (!inARing) m = null;

        long units = 0;
        StringBuilder names = new StringBuilder();
        for (java.util.Map.Entry<BuildingsTemplate, Long> e : order.entrySet()) {
            units += e.getValue();
            if (names.length() > 0) names.append(" + ");
            names.append(formatter.format(e.getValue())).append(" × ").append(e.getKey().getName());
        }
        Game.BuildRun offer = game.quoteBuildRun(order);
        pendingOffer = offer;
        double total = offer.total();
        Label what = Kept.label(names.toString());
        what.setStyle(Palette.strong(Palette.SIZE_HEADING + (ui.narrowNow() ? 0 : 1), Palette.TEXT_HEAD));
        what.setWrapText(true);
        Label price = Kept.label(paid(total, units) + " total · Treasury " + money(game.getCash()));
        price.setStyle(Palette.figure(Palette.SIZE_LABEL, total > game.getCash() ? Palette.WARN : Palette.TEXT_LABEL));
        double[] needs = offer.needs();
        StringBuilder staff = new StringBuilder();
        for (JobType job : JobType.values()) {
            long n = Math.round(needs[job.ordinal()]);
            if (n == 0) continue;
            if (staff.length() > 0) staff.append(" · ");
            staff.append(jobChangeWords(job, n));
        }
        if (staff.length() > 0) staff.append(" · ");
        double land = needs[needs.length - 1];
        staff.append(LandManager.areaWords(land));
        Label wants = Kept.label(staff.toString());
        wants.setWrapText(true);
        wants.setStyle(wordsAt(9.5,
                land > game.getLandManager().getAvailableSqFt() ? Palette.BAD : Palette.TEXT_MUTED));
        // In the panel the foot's card says its own order: the bar is for an order of more kinds than that, or of another's.
        boolean narrow = ui.narrowNow();
        if (narrow && m == null && order.size() == 1 && order.keySet().iterator().next().getName().equals(chosenName)) {
            showIf(orderBar, false);
            orderBar.resizeRelocate(0, 0, 0, 0);
            return;
        }
        VBox left = Kept.column(2, what, price, wants);
        left.setPrefWidth(narrow ? 10 : 300);
        left.setMinWidth(narrow ? 0 : 220);

        // The cards' button (0.7.34), saying the whole order: on credit when it is more than the cash,
        // where the funding page opens for the whole run (0.7.40; for the first order short of it before).
        Pieces.ActionButton go = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL,
                orderBarPress(units, total, game.getCash()), () -> placeRun(offer, new RunFrom(pageTitle, pageCategories, true)));
        go.setMinWidth(Region.USE_PREF_SIZE);
        Kept.tip(go, "Select or press Enter to submit all pending orders in this category.", 1000);

        // A market page (0.7.25): the order and Build, no measure between them; in the panel every page, the measure's line under
        // them. (Each bar is a scope of its own, so the market's and a ring's never hand each other a node; `left` is set on both
        // sides of the difference.)
        if (m == null || narrow) {
            HBox.setHgrow(left, Priority.ALWAYS);
            left.setMaxWidth(Double.MAX_VALUE);
        } else {
            HBox.setHgrow(left, null);
            left.setMaxWidth(Region.USE_COMPUTED_SIZE);
        }
        final BuildAdvice.Measure ring = m;
        final long ordered = units;
        if (narrow) {
            orderBar.getChildren().add(Kept.scope("panel bar", () -> {
                HBox top = Kept.row(10, left, go);
                top.setAlignment(Pos.CENTER_LEFT);
                VBox bar = Kept.column(6, top);
                if (ring != null) bar.getChildren().add(Kept.scope("measure", () -> orderMeasured(ring, order, ordered, true)));
                return orderBox(bar, "8 10 8 10");
            }));
        } else if (ring == null) {
            orderBar.getChildren().add(Kept.scope("market bar", () -> {
                HBox bar = Kept.row(18, left, go);
                bar.setAlignment(Pos.CENTER_LEFT);
                return orderBox(bar, "12 14 12 14");
            }));
        } else {
            orderBar.getChildren().add(Kept.scope("ring bar", () -> {
                VBox middle = orderMeasured(ring, order, ordered, false);
                HBox.setHgrow(middle, Priority.ALWAYS);
                HBox bar = Kept.row(18, left, middle, go);
                bar.setAlignment(Pos.CENTER_LEFT);
                return orderBox(bar, "12 14 12 14");
            }));
        }
    }

    /** The order bar's box. */
    private static <R extends Region> R orderBox(R bar, String padding) {
        bar.setStyle("-fx-padding: " + padding + "; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.BUILDING + ";");
        return bar;
    }

    /** The order bar's middle: the measure now, when what is on site opens and with the order, in figures and as a stacked bar. */
    private VBox orderMeasured(BuildAdvice.Measure ring, java.util.Map<BuildingsTemplate, Long> order, long ordered, boolean narrow) {
        Game game = ui.game;
        java.util.Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(game, ring);
        java.util.Map<BuildingsTemplate, Long> withOrder = BuildAdvice.plus(site, order);
        // The bar is the words' own share (UX4): a care's places serve the people who can pay.
        double now = served01(ring, java.util.Map.of());
        double whenOpen = served01(ring, site);
        double with = served01(ring, withOrder);
        Label measure = Kept.label(ring.label().toLowerCase());
        measure.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        measure.setMinWidth(0);
        long onSiteUnits = BuildAdvice.units(site);
        // SERVED (0.7.41): a served measure's three figures are what it serves, "served 92% now · ...", and
        // they turn green when the order leaves it enough (the one verdict) - not merely off NEEDS YOU's list.
        CityNeeds.Served withServed = BuildAdvice.verdict(game, ring, withOrder);
        Label figures = Kept.label((withServed != null ? "Capacity vs. demand · " : "")
                + gaugeText(ring, java.util.Map.of()) + " now · "
                + (onSiteUnits > 0 ? gaugeText(ring, site) + " when the "
                        + formatter.format(onSiteUnits) + " on site open · " : "")
                + gaugeText(ring, withOrder) + " with this order");
        figures.setStyle(Palette.figure(Palette.SIZE_LABEL, (withServed != null ? withServed.enough()
                : BuildAdvice.clear(ring, BuildAdvice.figure(game, ring, withOrder))) ? Palette.GOOD : Palette.TEXT_HEAD));
        figures.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox labels = Kept.row(6, measure, gap, figures);
        labels.setAlignment(Pos.CENTER_LEFT);
        // The stacked bar is the house's segment bar (0.7.40): a Pane that lays its parts out at the width
        // it is given, its minimum nothing. It was an HBox of three Regions whose minimum widths were bound
        // to a share of the HBox's own width, so rounding up made them add to more than it - the bar
        // widened, the shares followed, and the order bar crept right while nothing moved (Jerus).
        SegmentBar stacked = segmentBar(List.of(Segment.of(Math.max(0, Math.min(1, now)), Palette.MONEY),
                Segment.of(Math.max(0, Math.min(1, whenOpen - now)), Palette.BUILDING_DARK),
                Segment.of(Math.max(0, Math.min(1, with - Math.max(now, whenOpen))), Palette.BUILDING)),
                1, List.of(), 0, narrow ? 6 : 10);
        if (narrow) return Kept.column(3, labels, stacked);
        HBox key = Kept.row(Palette.GAP_LOOSE, keySwatch(Palette.MONEY, withServed != null ? "served" : "covered"),
                keySwatch(Palette.BUILDING_DARK, "on site"), keySwatch(Palette.BUILDING, "this order"));
        return Kept.column(4, labels, stacked, key);
    }

    /** The order bar's share of a measure, 0 to 1: what it serves, or its cover where it is not served. */
    private double served01(BuildAdvice.Measure m, java.util.Map<BuildingsTemplate, Long> added) {
        double share = BuildAdvice.served(ui.game, m, added);
        return Double.isNaN(share) ? BuildAdvice.cover(ui.game, m, added) : Math.max(0, Math.min(1, share));
    }

    /** The order bar's Build (0.7.34): "Build 5 · $X" with the order's total, or "Build 5 on credit · $X" past the cash. */
    Pieces.Press orderBarPress(long units, double total, double cash) {
        String words = "Build " + formatter.format(units) + (total > cash ? " on credit · " : " · ") + paid(total, units);
        return new Pieces.Press(total > cash ? Pieces.Look.CREDIT : Pieces.Look.GO, words, null);
    }

    /* =====================================================================
       A CATEGORY'S PAGE (UX7, 2026-12-01; UX1's P4 A, its mockups 9 and 10)

       One page for the city's five categories and the market's nine, which
       had a page of cards each in two shapes (0.7.24's rings over their
       cards, 0.7.25's groups): Industry's was 63 cards, fourteen screens
       tall, every figure of every building on its face. The figures are the
       same (BuildCard's); a building is a tile now, and the one picked has
       its card at the page's foot.
         BuildPanel     the head - the categories, the filters, the sort - the
                        tiles under their groups and families, the foot's box
         chosen()       the foot's card, below: what its building gives and
                        what the city used, its price, its price in months of
                        what it adds, its staff, the warning where its owner
                        would lose on it, and how it is ordered
         BuildCatalogue what Wide opens: every kind of the category in a table
       What each is worked out from is BuildTiles', once a draw. What the
       city's category opens on, the rings' words and the order bar are as
       they were.
       ===================================================================== */

    /** The page's head, its tiles and its foot's box; the catalogue Wide opens. */
    final BuildPanel panel;
    final BuildCatalogue catalogue;

    /** How the foot's card reprices in place, and whose it is; null with no card. */
    private Runnable chosenReprice, chosenCount;
    private String chosenName;

    /** A category's page, drawn over its last draw's nodes (KP3); another page is an arrival (keepBuild()). */
    private void showCategory(BuildAdvice.Category c) {
        onPage(c.name(), c.types());
        keepBuild(c.name(), () -> showCategory(c), () -> drawCategory(c));
    }

    /** A city category's page. */
    void showCityCategory(BuildAdvice.Category c) { showCategory(c); }

    /** The kind picked on the category on show, or null: none, one of another's, or the Overview. */
    String pickedOnPage() {
        if (panel.picked == null || !SCREEN.equals(ui.currentScreen)) return null;
        BuildingsTemplate t = ui.game.getBuildingManager().getTemplateByName(panel.picked);
        BuildAdvice.Category c = t == null ? null : BuildAdvice.categoryOf(t);
        return c != null && c.name().equals(buildCategory) ? panel.picked : null;
    }

    /** The page on show drawn again: a filter, a tile or a family pressed. */
    void again() { handleAllBuildingMenus(pageTitle, pageCategories); }

    /**
     * A category's page itself, put in the window through BuildPanel.lay(): what keepMenu runs as a kept draw from the pool, and what
     * KeptBench runs kept and built new for KeptCheck. Every tile is a scope keyed by its building, every group one keyed by its title;
     * the page remakes what the keyboard reads (pageCards, pendingHint) and refills the order bar once, after the last tile. What is new on
     * it is said over the tiles in the panel (BuildPanel.tiles()) and over the sheet, which the catalogue's two tables fill, wide.
     */
    void drawCategory(BuildAdvice.Category c) {
        Kept.scope("category:" + c.name(), () -> {
            boolean narrow = ui.narrowNow();
            pageCards.clear();
            panel.forgetHeads();
            chosenReprice = null;
            chosenCount = null;
            chosenName = null;
            pendingHint = Kept.scope("hint", this::pendingHintLabel);

            List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);
            BuildAdvice.Measure on = c.cityBuilds() ? measureOn(c, BuildAdvice.measuresOf(c.name()), all) : null;
            orderMeasure = on;
            orderMarket = on == null;
            BuildTiles.Page whole = BuildTiles.of(ui.game, c, all);
            BuildTiles.Page shown = whole.shown(panel.show, panel.mine && !c.cityBuilds(), panel.sort.on(narrow, !c.cityBuilds()), narrow ? "" : panel.find);

            // The order bar first: each tile reprices into it as it is drawn (between draws; in one the page refills it once, below).
            orderBar = Kept.scope("order bar", () -> Kept.column(0));
            VBox head = Kept.scope(narrow ? "head" : "wide head", () -> panel.head(c.name(), c, whole, all, narrow));
            Region body = narrow ? Kept.scope("tiles", () -> panel.tiles(c, whole, shown, all, on))
                    : Kept.scope("sheet", () -> catalogue.sheet(c, whole, shown, all));
            filed(whole);
            Region fresh = narrow ? null : Kept.scope("new strip", () -> newStrip(c));
            BuildTiles.Tile tile = panel.picked == null ? null : whole.tile(panel.picked);
            VBox foot = Kept.scope("foot", () -> foot(c, whole, tile, narrow));
            showPendingHint();
            // ONCE, after the last tile.
            Kept.scope("order", this::refreshOrderBar);
            panel.lay(head, fresh, body, foot);
        });
    }

    /** The foot: the card of the tile picked, else what a tile is for and what limits a build; under it the order bar while anything on the page is ordered. */
    private VBox foot(BuildAdvice.Category c, BuildTiles.Page page, BuildTiles.Tile tile, boolean narrow) {
        Region top = tile == null ? Kept.scope("idle", () -> idle(narrow))
                : Kept.scope("chosen:" + tile.name() + (narrow ? "" : ":wide"), () -> chosen(c, page.clusterOf(tile), tile, narrow));
        return panel.foot(top, orderBar, pendingHint);
    }

    /** A tile or a row drawn, filed for the keyboard and the order bar: its own reprice, then the foot's card's while it is its, then the bar. */
    void file(BuildingsTemplate t, Runnable own) {
        Runnable reprice = () -> {
            own.run();
            if (chosenReprice != null && t.getName().equals(chosenName)) chosenReprice.run();
            else if (!Kept.drawing()) ordered();
        };
        pageCards.add(new PageCard(t, reprice));
        reprice.run();
    }

    /** Every kind of the page filed in its whole order, whatever is drawn: one no tile is drawn of says its count in its folded family's header, if that is where it is. */
    private void filed(BuildTiles.Page whole) {
        java.util.Map<String, PageCard> drawn = new java.util.HashMap<>();
        for (PageCard card : pageCards) drawn.put(card.template().getName(), card);
        pageCards.clear();
        for (BuildTiles.Tile t : whole.tiles()) {
            PageCard card = drawn.get(t.name());
            if (card != null) pageCards.add(card);
            else file(t.template(), () -> panel.typedIn(BuildingLook.family(t.template())));
        }
    }

    /** What is ordered changed: the keys' caption and the order bar said again. */
    private void ordered() {
        showPendingHint();
        refreshOrderBar();
    }

    /** The count of a kind set by the foot's field: its tile's corner, its card, the bar. */
    private void count(String name, long n) {
        if (n > 0) orderQty.put(name, n);
        else orderQty.remove(name);
        for (PageCard card : pageCards) {
            if (!card.template().getName().equals(name)) continue;
            card.reprice().run();
            return;
        }
    }

    /** A building or a ring the page was opened on (openOnBuilding(), openOn()) is brought to the top once it is laid. */
    void landed(Object key, Region node) {
        if (key != null && (key.equals(landOn) || key.equals(landRing))) landCard = node;
    }

    /** At the head's right: automatic building while it is on, what is on site (the way to the construction page: Sites, Timeline, Demolish), the receipts. */
    HBox ways(String current) {
        HBox row = Kept.row(6);
        row.setAlignment(Pos.CENTER_RIGHT);
        row.getChildren().add(Kept.scope("receipt", () -> receiptCorner(pageTitle, pageCategories)));
        if (ui.game.getAutoBuilder().isOn() && !BuildAdvice.OVERVIEW.equals(current)) {
            row.getChildren().add(Kept.scope("auto", () -> {
                Label chip = stepChip("auto ›", this::showOverview, true);
                chip.setStyle(chip.getStyle() + " -fx-text-fill: " + Palette.GOOD + ";");
                Kept.tip(chip, AUTO_CHIP, 300);
                return chip;
            }));
        }
        int sites = ui.game.getBuildingManager().getUnderConstruction();
        row.getChildren().add(Kept.scope("sites", () -> {
            Label chip = stepChip(sites == 0 ? "Sites ›" : formatter.format(sites) + (sites == 1 ? " site ›" : " sites ›"),
                    () -> ui.constructionScreen.show(), true);
            Kept.tip(chip, "Open Construction for projects, completion dates and demolition options.", 300);
            return chip;
        }));
        return row;
    }

    /** With no tile picked: what a click does, and the four limits every order meets - the ground, the yard, the import price, the builders. */
    private VBox idle(boolean narrow) {
        Label say = Kept.label("Select a building for costs and staffing.");
        say.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        LandManager land = ui.game.getLandManager();
        int level = CityNeeds.ground(ui.game, SummaryScreen.WORDS).level();
        double yard = ui.game.getConstructionMaterials();
        int points = ui.game.getConstructionOutput();
        javafx.scene.layout.FlowPane limits = Kept.flow(16, 4);
        limits.setAlignment(Pos.CENTER_LEFT);
        limits.setPrefWrapLength(narrow ? BuildPanel.INNER : 1200);
        limits.getChildren().add(Kept.scope("land", () -> {
            HBox l = limit("Available land", LandManager.areaWords(land.getAvailableSqFt()), groundTone(level));
            l.setStyle("-fx-cursor: hand;");
            Kept.tip(l, "Buy land in Land office.", 300);
            Kept.give(l.onMouseClickedProperty(), e -> ui.landScreen.showLandMenu());
            return l;
        }));
        String zoned = zonedWords();
        if (zoned != null) {
            limits.getChildren().add(Kept.scope("zoned", () -> {
                Label door = Kept.label(zoned);
                door.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
                String at = zonedAt();
                Kept.give(door.onMouseClickedProperty(), e -> ui.landScreen.openZoning(at));
                Kept.tip(door, "Zoning reserves this land for specific sectors.\nOpen Land office > Zoning.", 250);
                return door;
            }));
        }
        limits.getChildren().addAll(
                Kept.scope("yard", () -> limit("Materials", formatter.format(yard) + " in stock", yard <= 0 ? Palette.WARN : Palette.TEXT_HEAD)),
                Kept.scope("import", () -> limit("Import price", unitPrice(ui.game.getBuildingManager().getConstructionMaterialPrice()), Palette.TEXT_HEAD)),
                Kept.scope("builders", () -> limit("Builders", formatter.format(points) + " pts/month", points <= 0 ? Palette.BAD : Palette.TEXT_HEAD)));
        LandParcel best = ui.game.bestOffer(Game.LandNeed.room());
        if (best != null) {
            boolean funding = ui.game.landNeedsFunding(List.of(best.getId()));
            limits.getChildren().add(Kept.scope("best", () -> {
                Label shortcut = Kept.label(bestLandWords(best));
                shortcut.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.BUILDING) + " -fx-cursor: hand;");
                Kept.give(shortcut.onMouseClickedProperty(), e -> buyBestLand(best, this::showBuildMenu));
                Kept.tip(shortcut, bestLandTip(best, funding), 250);
                return shortcut;
            }));
        }
        return Kept.column(4, say, limits);
    }

    /** The yard, the import price and the builders in words: the idle foot's limits, for the card's price. */
    private String limitsWords() {
        return "Materials · " + formatter.format(ui.game.getConstructionMaterials()) + " in stock · Import price " + unitPrice(ui.game.getBuildingManager().getConstructionMaterialPrice())
                + "\nBuilders · " + formatter.format(ui.game.getConstructionOutput()) + " pts/month";
    }

    private static HBox limit(String what, String figure, String tone) {
        Label l = Kept.label(what);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label f = Kept.label(figure);
        f.setStyle(Palette.figure(Palette.SIZE_LABEL, tone));
        HBox row = Kept.row(4, l, f);
        row.setAlignment(Pos.BASELINE_LEFT);
        return row;
    }

    /* ----- THE CARD AT THE FOOT (UX7) ----- */

    /** What the foot's card says between its figures and its buttons before it scrolls. */
    static final double MORE_MOST = 190;

    /** A scroller as tall as what it holds, to a most. */
    private static final class Fitted extends javafx.scene.control.ScrollPane {
        private double most;
        @Override public javafx.geometry.Orientation getContentBias() { return javafx.geometry.Orientation.HORIZONTAL; }
        @Override protected double computePrefHeight(double width) {
            javafx.scene.Node content = getContent();
            return content == null ? 0 : Math.min(most, content.prefHeight(width < 0 ? -1 : width - 2) + 2);
        }
    }

    /**
     * The card of the tile picked: its head, its four figures, what the city used of what it makes, the warning where its owner would lose,
     * what comes with it - where it came from, where a port or a bridge stands, a gravel road's paving - what the (i) opens, and how it is
     * ordered where the map itself puts it, one or as many as are typed.
     */
    private VBox chosen(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile tile, boolean narrow) {
        BuildCard.Figures f = tile.figures();
        BuildingsTemplate template = tile.template();
        BuildAdvice.Measure m = k.measure();
        Runnable[] repriced = new Runnable[1];
        Runnable after = () -> { if (repriced[0] != null) repriced[0].run(); };

        VBox said = Kept.column(6, Kept.scope("who", () -> chosenHead(narrow, k, tile)));
        List<javafx.scene.Node> figures = new ArrayList<>();
        figures.add(Kept.scope("figures", () -> chosenFigures(k, tile, narrow)));
        HBox used = Kept.scope("used", () -> chosenUsed(k, tile));
        if (used != null) figures.add(used);
        if (tile.loses()) figures.add(Kept.scope("loses", () -> losesLine(tile)));

        VBox more = Kept.scope("more", () -> {
            VBox column = Kept.column(5);
            ResearchView.Origin origin = ResearchView.origin(ui.game, template);
            if (origin != null) column.getChildren().add(Kept.scope("origin", () -> originLine(origin)));
            // ...and (FB13, R5-L) what its patent costs: the licence line of mockup 5, from the model's own reading of the discovery.
            ResearchView.Licence licence = ResearchView.licence(ui.game, template);
            if (licence != null) column.getChildren().add(Kept.scope("licence", () -> licenceLine(licence)));
            if (ResearchView.isLab(template)) column.getChildren().add(Kept.scope("lab", this::labLine));
            // ...a sea terminal's payback, which ports never had (FR4; the advice's own read, BuildAdvice.berthPayback()), and (ET5), once
            // the city owns shore on more than one landmass, where it stands.
            if (f.kind() == BuildCard.Kind.BERTHS) {
                column.getChildren().add(Kept.scope("payback", () -> paybackLine(BuildCard.payback(ui.game, template))));
                VBox where = Kept.scope("port", () -> portChooser(template, after));
                if (where != null) column.getChildren().add(where);
            }
            // ...a long bridge's crossing (ET6): where it goes, and what the survey finds.
            if (template.isBridge()) {
                VBox crossing = Kept.scope("crossing", () -> bridgeBlock(template, after));
                if (crossing != null) column.getChildren().add(crossing);
            }
            // ...a hydro station's river (HY1): the slots free of the city's, and the best site's width and head.
            BuildCard.Hydro river = BuildCard.hydro(ui.game, template);
            if (river != null) {
                column.getChildren().add(Kept.scope("river", () -> {
                    String[] words = hydroWords(river);
                    Label line = Kept.label(words[0]);
                    line.setWrapText(true);
                    line.setMinHeight(Region.USE_PREF_SIZE);
                    line.setStyle(wordsAt(9.5, words[1]));
                    return line;
                }));
            }
            // ...(FC1), while the builders are short, why the work costs more than it did.
            Label builders = Kept.scope("builders short", () -> shortLine(template));
            if (builders != null && (dearBuilders(template) || pinnedStats.contains(tile.name()))) column.getChildren().add(builders);
            // ...and on the Gravel Road's, paving them (0.7.70; ConstructionControl, F).
            if (m != null && m.kind() == BuildAdvice.Kind.ROADS && ConstructionControl.paves(template) && f.owned() > 0) {
                VBox pave = Kept.scope("paving", () -> pavingBlock(template, c.name(), c.types()));
                if (pave != null) column.getChildren().add(pave);
            }
            if (pinnedStats.contains(tile.name())) column.getChildren().addAll(Kept.scope("details", () -> details(k, tile)));
            column.setMinHeight(Region.USE_PREF_SIZE);
            return column;
        });
        Fitted scroller = null;
        if (!more.getChildren().isEmpty()) {
            scroller = Kept.scope("more scroller", () -> {
                Fitted s = Kept.of(Fitted.class, Fitted::new);
                if (s.getContent() != more) s.setContent(more);
                s.most = MORE_MOST;
                s.setFitToWidth(true);
                s.setMinHeight(0);
                s.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
                s.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
                return s;
            });
        }
        Order order = Kept.scope("order", () -> orderControls(template, tile.name(), c.name(), c.types()));
        repriced[0] = order.reprice();
        chosenName = tile.name();
        chosenReprice = order.reprice();
        chosenCount = () -> order.count().clear();
        order.reprice().run();

        if (narrow) {
            VBox card = said;
            card.getChildren().addAll(figures);
            if (scroller != null) card.getChildren().add(scroller);
            card.getChildren().addAll(order.row(), order.quoted());
            card.setFillWidth(true);
            return card;
        }
        // Over the map there is the width for a row: who it is, its figures, how it is ordered.
        final Fitted below = scroller;
        return Kept.scope("wide", () -> {
            VBox middle = Kept.column(5);
            middle.getChildren().addAll(figures);
            HBox.setHgrow(middle, Priority.ALWAYS);
            middle.setMinWidth(0);
            VBox right = Kept.column(4, order.row(), order.quoted());
            right.setPrefWidth(470);
            right.setMinWidth(440);
            said.setPrefWidth(400);
            said.setMinWidth(300);
            HBox row = Kept.row(18, said, middle, right);
            row.setAlignment(Pos.TOP_LEFT);
            VBox card = Kept.column(6, row);
            if (below != null) card.getChildren().add(below);
            card.setFillWidth(true);
            return card;
        });
    }

    /** Whether an order placed now pays more for the builders' work, or sends some of it abroad: what the builders' line is on the card for, rather than behind its (i). */
    private boolean dearBuilders(BuildingsTemplate t) {
        BuildingManager.OrderAbroad abroad = ui.game.abroadOfOrder(t, 1);
        return Math.round(ui.game.getBuildingManager().scarcityPremium() * 100) > 0 || abroad != null && abroad.buildings() > 0;
    }

    /** The card's head: the building's own icon and colour, its name, whose it is and what is on site of it, the way to its page, the (i) and the ×. */
    private HBox chosenHead(boolean narrow, BuildTiles.Cluster k, BuildTiles.Tile tile) {
        BuildCard.Figures f = tile.figures();
        BuildingsTemplate t = tile.template();
        BuildingLook.Look look = BuildingLook.of(t);
        Label name = Kept.label(t.getName());
        name.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, f.price() <= ui.game.getCash() ? Palette.TEXT_HEAD : Palette.TEXT_FAINT));
        name.setMinWidth(0);
        name.setWrapText(true);
        name.setMinHeight(Region.USE_PREF_SIZE);
        HBox title = Kept.row(6, name);
        title.setAlignment(Pos.CENTER_LEFT);
        if (showsNew(t)) title.getChildren().add(Kept.scope("new", () -> tag("NEW", Palette.DISCOVERY)));
        Label crumbs = Kept.label(BuildingLook.family(t).label().equalsIgnoreCase(k.title()) || BuildingLook.family(t) == BuildingLook.Family.CITY
                ? k.title() : (BuildingLook.family(t) == BuildingLook.Family.MARKET ? "Private investment" : BuildingLook.family(t).label()) + " · " + k.title());
        crumbs.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        crumbs.setMinWidth(0);
        crumbs.setWrapText(true);
        crumbs.setMinHeight(Region.USE_PREF_SIZE);
        // In Wide the name shares the row with the figures and the order. Give the category its own line.
        if (narrow) title.getChildren().add(crumbs);

        String whose = tile.citys() ? Palette.BUILDING : Palette.BUSINESS;
        javafx.scene.text.Text have = textRun(tile.none() ? "None built" : formatter.format(f.owned()) + (tile.citys() ? " public" : " private"),
                null, Palette.SIZE_LABEL, tile.none() ? Palette.TEXT_LABEL : whose);
        javafx.scene.text.TextFlow line = Kept.of(javafx.scene.text.TextFlow.class, javafx.scene.text.TextFlow::new);
        if (tile.onSite().all() > 0) {
            javafx.scene.text.Text coming = textRun(" · " + BuildPanel.siteWords(tile) + " · " + atTodaysQueue(f.siteMonths()),
                    null, Palette.SIZE_LABEL, tile.onSite().citys() > 0 ? Palette.BUILDING : Palette.BUSINESS);
            coming.setUnderline(true);
            Kept.give(coming.cursorProperty(), javafx.scene.Cursor.HAND);
            Kept.give(coming.onMouseClickedProperty(), e -> ui.constructionScreen.showSite(ConstructionControl.keyOf(t)));
            Kept.set(line.getChildren(), List.of(have, coming));
        } else {
            Kept.set(line.getChildren(), List.of(have));
        }
        line.setMinWidth(0);
        VBox who = narrow ? Kept.column(1, title, line) : Kept.column(1, title, crumbs, line);
        HBox.setHgrow(who, Priority.ALWAYS);
        who.setMinWidth(0);
        HBox top = Kept.row(8, iconSquare(look.icon(), look.colour(), 36, 20), who);
        top.setAlignment(Pos.CENTER_LEFT);
        Sector owner = tile.investors() == null ? null : tile.investors().owner();
        if (owner != null) {
            top.getChildren().add(Kept.scope("page", () -> {
                Label page = stepChip(owner.key() + " ›", () -> ui.sectorScreen.openSectorBooks(owner, SectorScreen.SECTOR_HOME), true);
                page.setWrapText(true);
                page.setMinHeight(Region.USE_PREF_SIZE);
                Kept.tip(page, "View owner.", 300);
                return page;
            }));
        } else if (k.measure() != null) {
            top.getChildren().add(Kept.scope("why", () -> stepChip("why ›", () -> why(k.measure()), true)));
        }
        top.getChildren().addAll(Kept.scope("info", () -> infoDot(tile.name())), Kept.scope("close", () -> {
            Label x = Kept.label("×");
            x.setAlignment(Pos.CENTER);
            x.setMinSize(18, 18);
            x.setStyle(Palette.words(15, Palette.TEXT_MUTED) + " -fx-cursor: hand;");
            Kept.tip(x, "Close card.", 300);
            Kept.give(x.onMouseClickedProperty(), e -> {
                panel.picked = null;
                again();
            });
            return x;
        }));
        return top;
    }

    /** The (i): a click opens what the card leaves out (details()), a second puts it away. */
    Label infoDot(String key) {
        Label info = Kept.label("i");
        info.setAlignment(Pos.CENTER);
        info.setMinSize(18, 18);
        Pieces.prefSize(info, 18, 18);
        info.setMaxSize(18, 18);
        info.setStyle("-fx-background-radius: 50%; -fx-background-color: "
                + (pinnedStats.contains(key) ? Palette.ACCENT_FILL : Palette.CONTROL) + ";"
                + " -fx-text-fill: " + Palette.TEXT_BODY + "; -fx-font-size: 10px;"
                + " -fx-font-weight: bold; -fx-font-family: 'Georgia'; -fx-cursor: hand;");
        Kept.give(info.onMouseClickedProperty(), e -> {
            if (!pinnedStats.remove(key)) pinnedStats.add(key);
            again();
        });
        Kept.tip(info, "Show or hide building details and comparisons.", 400);
        return info;
    }

    /** The card's four figures: what it gives, its price all in, its price in months of what it adds (or per unit of what it gives), its staff. */
    private javafx.scene.layout.GridPane chosenFigures(BuildTiles.Cluster k, BuildTiles.Tile tile, boolean narrow) {
        BuildCard.Figures f = tile.figures();
        javafx.scene.layout.GridPane grid = equalColumns(4, 10);
        // A power plant's figure is kilowatts, written scaled with its unit (0.7.28).
        boolean kw = BuildCard.KILOWATTS.equals(f.words());
        String gives = kw ? "" : f.words().trim();
        if (f.kind() == BuildCard.Kind.CITY && f.unit() < f.built() - .5) {
            gives += (gives.isEmpty() ? "" : " · ") + (kw ? power(f.built()) : shortOrWhole(f.built())) + " at full capacity";
        }
        final String unit = gives;
        grid.add(Kept.scope("gives", () -> figure(f.verb().trim(), kw ? power(f.figure()) : shortOrWhole(f.figure()), Palette.TEXT_HEAD, unit, Palette.TEXT_MUTED, null)), 0, 0);
        boolean afford = f.price() <= ui.game.getCash();
        double ground = tile.template().getLandSqFt();
        grid.add(Kept.scope("price", () -> {
            VBox box = figure("Total price", unitPrice(f.price()), afford ? Palette.GOOD : Palette.BAD,
                    "Base " + unitPrice(f.sticker()) + (ground > 0 ? " · " + LandManager.areaWords(ground) : ""), Palette.TEXT_MUTED, null);
            Kept.tip(box, (ground > 0 ? "Land required · " + LandManager.areaWords(ground) + " of " + LandManager.areaWords(ui.game.getLandManager().getAvailableSqFt()) + " available for general use\n" : "") + limitsWords(), 300);
            return box;
        }), 1, 0);
        String[] bars = barWords(f, k.measure());
        String of = f.kind() == BuildCard.Kind.OFFICE ? "of exports" : "of value added";
        grid.add(Kept.scope("months", () -> {
            VBox box = f.inMonths() ? figure("Price", bars[1], Palette.TEXT_HEAD, of, Palette.TEXT_MUTED, tile.best() ? "star" : null)
                    : figure("Cost", bars[1], Palette.TEXT_HEAD, bars[0].replaceFirst("^cost ", ""), Palette.TEXT_MUTED, tile.best() ? "star" : null);
            Kept.tip(box, bars[0] + (tile.best() ? "\n" + BuildPanel.bestWords(tile) : ""), 300);
            return box;
        }), 2, 0);
        long posts = tile.posts();
        boolean releases = f.releasesStaff();
        boolean changesStaff = posts != 0 || releases;
        grid.add(Kept.scope("staff", () -> {
            String breakdown = !changesStaff ? ""
                    : tile.staffed() || releases ? staffWords(f, narrow ? 2 : 4)
                    : f.kind() == BuildCard.Kind.CITY ? "Below capacity" : "Staff shortage";
            VBox box = figure(releases ? "net staff" : "staff", changesStaff ? formatter.format(posts) : "none",
                    tile.staffed() ? Palette.TEXT_HEAD : Palette.WARN, breakdown, tile.staffed() ? Palette.TEXT_MUTED : Palette.WARN, null);
            Kept.tip(box, needsWords(f), 300);
            return box;
        }), 3, 0);
        return grid;
    }

    /** One of the card's figures: its caption, the figure, and what it is of. */
    private static VBox figure(String caption, String value, String tone, String of, String ofTone, String star) {
        Label head = Kept.label(caption.toUpperCase());
        head.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        head.setMinWidth(0);
        Label v = Kept.label(value);
        v.setStyle(Palette.figure(Palette.SIZE_HEADING + 1, tone));
        v.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(4);
        row.setAlignment(Pos.CENTER_LEFT);
        if (star != null) row.getChildren().add(Kept.scope("star", () -> BuildPanel.mark(BuildPanel.STAR, Palette.GOOD, 11, 11)));
        row.getChildren().add(v);
        Label under = Kept.label(of);
        under.setWrapText(true);
        under.setMinWidth(0);
        under.setStyle(wordsAt(9.5, ofTone));
        VBox box = Kept.column(0, head, row, under);
        box.setMinWidth(0);
        return box;
    }

    /** The changes by kind, releases first, with the remaining kinds counted. */
    private String staffWords(BuildCard.Figures f, int most) {
        List<JobType> jobs = new ArrayList<>();
        for (JobType j : JobType.values()) if (f.posts(j) != 0) jobs.add(j);
        jobs.sort(java.util.Comparator.<JobType>comparingInt(job -> f.posts(job) < 0 ? 0 : 1)
                .thenComparingLong(job -> -Math.abs(f.posts(job))));
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < Math.min(most, jobs.size()); i++) {
            JobType job = jobs.get(i);
            s.append(i == 0 ? "" : ", ").append(jobChangeWords(job, f.posts(job)));
        }
        return jobs.size() > most ? s + " +" + (jobs.size() - most) + (jobs.size() == most + 1 ? " role" : " roles") : s.toString();
    }

    String jobChangeWords(JobType job, long posts) {
        if (posts >= 0) return formatter.format(posts) + " " + (posts == 1 ? jobLabel(job) : jobPlural(job));
        String workers = jobPlural(job);
        if (posts == -1 && workers.endsWith("s")) workers = workers.substring(0, workers.length() - 1);
        return formatter.format(-posts) + " fewer " + workers;
    }

    private static String monthlyCostWords(double amount) {
        return (amount < 0 ? "saves " : "") + money(Math.abs(amount)) + "/mo";
    }

    /** What the city used of what it makes, against what is made here: a maker's own good, else its group's pair; null where there is none (a city building's is its ring's, over its tiles). */
    private HBox chosenUsed(BuildTiles.Cluster k, BuildTiles.Tile tile) {
        if (k.measure() != null) return null;
        BuildCard.Supply own = BuildCard.supplyOf(ui.game, tile.figures());
        BuildTiles.Cluster of = own == null ? k : new BuildTiles.Cluster(k.group(), null, -1, own, k.tiles());
        return of.supply() == null ? null : panel.supplyLine(of, "", true);
    }

    /** The warning: what its owner would lose on one a month, by the investors' own estimate - and that what the city builds of a market kind is its owner's, loss and all. */
    private HBox losesLine(BuildTiles.Tile tile) {
        double loss = -tile.investors().estimate();
        Label words = Kept.label((loss > 0 ? "Expected monthly loss per building · " + money(loss) : "The owner expects to break even at current prices.")
                + " The business keeps the earnings even if the city builds it.");
        words.setWrapText(true);
        words.setMinWidth(0);
        words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.WARN));
        HBox row = Kept.row(7, BuildPanel.mark(BuildPanel.TRIANGLE, Palette.WARN, 10, 9), words);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 4 8 4 8; -fx-background-radius: 6; -fx-cursor: hand; -fx-background-color: " + Pieces.tint(Palette.WARN, .12) + ";");
        investorsTip(row, tile.investors());
        Kept.give(row.onMouseClickedProperty(), e -> ui.sectorScreen.openSectorBooks(tile.investors().owner(), "Investors"));
        return row;
    }

    /** What the (i) opens: the rest of what it gives, its two bars, what it needs, the investors' line, the materials' lines, what it does in sentences, and the figures a card leaves out. */
    private List<javafx.scene.Node> details(BuildTiles.Cluster k, BuildTiles.Tile tile) {
        BuildCard.Figures f = tile.figures();
        BuildingsTemplate t = tile.template();
        List<javafx.scene.Node> out = new ArrayList<>();
        String detail = heroDetail(f);
        // Kept (KP3): each line that comes and goes is a scope of its own.
        if (!detail.isEmpty()) {
            out.add(Kept.scope("detail", () -> {
                Label more = Kept.label(detail);
                more.setWrapText(true);
                more.setMinHeight(Region.USE_PREF_SIZE);
                more.setStyle(wordsAt(9.5, Palette.TEXT_LABEL));
                return more;
            }));
        }
        out.addAll(Kept.scope("bars", () -> cardBars(f, k.group(), k.measure())));
        out.add(Kept.scope("needs", () -> needsLine(f)));
        if (tile.investors() != null) out.add(Kept.scope("investors", () -> investorsLine(t, tile.investors())));
        // ...a materials building's own lines (0.7.142, batch I13): where it stands, how its sector weighs it, its power, its old
        // metal and who buys what it makes (THE MATERIALS' LINES).
        if (BuildCard.materials(ui.game, t)) out.add(Kept.scope("materials", () -> materialsBlock(t)));
        List<String> does = whatItDoes(t, f.newUnit());
        out.addAll(Kept.scope("does", () -> {
            List<javafx.scene.Node> lines = new ArrayList<>();
            for (String line : does) {
                Label l = Kept.label(line);
                l.setWrapText(true);
                l.setMinHeight(Region.USE_PREF_SIZE);
                l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_BODY) + " -fx-padding: 3 0 0 0;");
                lines.add(l);
            }
            return lines;
        }));
        out.addAll(Kept.scope("figures", () -> {
            List<javafx.scene.Node> rows = new ArrayList<>(List.of(cardGap(),
                    statPair("Materials", formatter.format(t.getConstructionMaterials())),
                    statPair("Construction points", formatter.format(t.getConstructionPoints())),
                    statPair("Road load", formatter.format(t.getRoadLoad())),
                    statPair("Electricity", electricityWords(f)),
                    statPair("Water", formatter.format(f.newUnit().getWaterConsumption()))));
            if (tile.posts() != 0 || f.releasesStaff()) rows.add(statPair(
                    f.releasesStaff() ? "Change in wages" : "Wages at full staffing", monthlyCostWords(f.fullPayroll(ui.game))));
            if (tile.investors() != null) rows.add(statPair("Owner’s estimated profit", money(tile.investors().estimate()) + "/mo"));
            return rows;
        }));
        return out;
    }

    /** A label and a figure, on one line. */
    HBox statPair(String label, String value) {
        // Kept (KP3): a stat row is a scope keyed by its label.
        return Kept.scope(label, () -> {
            Label what = Kept.label(label);
            what.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            Label figure = Kept.label(value);
            figure.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_BODY));
            HBox row = Kept.row(6, what, gap, figure);
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
    }

    /* ----- HOW IT IS ORDERED (UX7) ----- */

    /** The card's order line: how many, Build (or why not, and what would mend it), the quote under it, and how they reprice in place. */
    record Order(HBox row, Pieces.ActionButton build, javafx.scene.control.TextField count, Label quoted, Runnable reprice) { }

    /**
     * How the card's building is ordered: at once, where the map itself puts it (UX5's packing, when it opens), one, or as many as are typed
     * beside it. No stepper: the count was four buttons, a figure and a reset on every card.
     *
     * ONE WAY TO ORDER (UX18, 2026-12-02). Jerus, of UX7's map button and the footprint that followed the pointer: "get rid of it and remove the option
     * to place it on the map". The model never had a place for a building, so a click there ordered exactly what Build orders; with
     * it gone there is nothing for "on the best plot" to be told from, and the button says just "Build n · $X". The card, the console's
     * quick-build tiles (BottomConsole) and the order bar all order through placeRun().
     *
     * BUILD ASKS TO BE PRESSED (0.7.34). Jerus: "everywhere you have build, like the build button, it should be more intuitive aka like an actual
     * button that is basically asking to be pressed". The order is said on it - "Build 3 · $37.5M", on credit, or why it cannot go ahead
     * (orderPress()). Its first press orders one now with none typed (it set the count to one until UX7, when the count was on every card and a
     * press from 0 could be a slip; the one card is the one chosen, and a double-click's second click is no press).
     *
     * A press places the order - since 0.7.40 a run of one (placeRun()): the refusals' pages are the same doors, and short of cash the funding
     * page, Build › Funding (showBuildFunding()).
     *
     * REPRICED IN PLACE, not by redrawing the screen: the figures come from Game.quoteBuild(), the method that CHARGES, through BuildCard.verdict(),
     * so the card cannot quote a price the city then declines to honour. What is typed is the order the page's Enter builds and the order bar
     * adds up (orderQty); nothing typed is no order, and the buttons order one.
     */
    Order orderControls(BuildingsTemplate template, String key, String page, EnumSet<BuildingType> types) {
        Label quoted = Kept.label(" ");
        quoted.setWrapText(true);
        quoted.setMinHeight(Region.USE_PREF_SIZE);
        quoted.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        Pieces.ActionButton build = Kept.scope("build", () -> actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL, orderPress(null, 0), null));
        build.setMaxWidth(Double.MAX_VALUE);
        build.setPrefWidth(10);
        HBox.setHgrow(build, Priority.ALWAYS);
        javafx.scene.control.TextField count = Kept.scope("count", () -> countField(key));
        HBox row = Kept.row(8, count, build);
        row.setAlignment(Pos.CENTER_LEFT);
        Runnable reprice = () -> {
            long typed = orderQty.getOrDefault(key, 0L), n = Math.max(1, typed);
            Game.BuildRun offer = ui.game.quoteBuildRun(runOf(template, n));
            BuildCard.Verdict v = BuildCard.verdict(ui.game, template, offer);
            build.onPress(() -> placeRun(offer, new RunFrom(page, types, true)));
            // The row's one button: the order it places, or, held, why not (orderPress()).
            build.show(orderPress(v, n, template));
            List<javafx.scene.Node> kids = new ArrayList<>(List.of(count, build));
            LandParcel best = v.kind() == BuildCard.VerdictKind.NO_LAND ? ui.game.bestOffer(Game.LandNeed.room()) : null;
            if (best != null) kids.add(bestLandButton(best, "Buy " + best.where(), LandMap.area(best.getKm2()) + " · " + usdPrice(mr().shownUsd(best.getPriceUsd())), this::again));
            if (!row.getChildren().equals(kids)) row.getChildren().setAll(kids);
            String[] said = quoteVerdict(v, template);
            // The city's rebate is the tax coming home (revised 0.7.19; EconomyManager, THE REBATES ON A NEW HOME, AND THE CITY'S): the
            // builders remit it to the treasury as they bill the work.
            String prep = prepWords(v.quote());
            String works = worksWords(v.quote());
            String span = bridgeSpanWords(v.quote());
            String deep = deepWaterWords(v.quote());
            quoted.setText(paid(v.quote().total, n) + " includes " + paid(v.quote().salesTax, n)
                    + " sales tax returned to the treasury during construction.  ·  " + said[0]
                    + (prep == null ? "" : "\n" + prep)
                    + (works == null ? "" : "\n" + works)
                    + (span == null ? "" : "\n" + span)
                    + (deep == null ? "" : "\n" + deep));
            quoted.setStyle(Palette.words(Palette.SIZE_CAPTION, said[1]));
            // Kept (KP3): a card drawn inside a kept draw leaves the order bar to the page, which refills it once, last.
            if (!Kept.drawing()) ordered();
        };
        // The shortcut, said on the button it stands in for.
        Kept.tip(build, "The city selects the site. Press Enter to submit all pending orders in this category. Press Backspace to clear them.", 300);
        return new Order(row, build, count, quoted, reprice);
    }

    /** How many: empty is one. Typed as a number, in short too ("2k"); the arrows step it by its leading digit's unit (MagnitudeSteps). */
    private javafx.scene.control.TextField countField(String key) {
        javafx.scene.control.TextField field = Kept.of(javafx.scene.control.TextField.class, javafx.scene.control.TextField::new);
        long n = orderQty.getOrDefault(key, 0L);
        String text = n > 0 ? Long.toString(n) : "";
        Kept.text(field, text);
        field.setPromptText("1");
        field.setMinWidth(58);
        field.setPrefWidth(58);
        field.setMaxWidth(58);
        field.setMinHeight(ACTION_TALL);
        field.setAlignment(Pos.CENTER);
        field.setFocusTraversable(false);
        field.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_HEAD + "; -fx-prompt-text-fill: " + Palette.TEXT_MUTED
                + "; -fx-background-color: " + Palette.FIELD + "; -fx-border-color: " + Palette.CONTROL_EDGE + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 0 4 0 4;");
        Kept.tip(field, "Enter a quantity. Leave it blank to order 1.", 300);
        // Kept: the field is the one the last draw made, so its listener goes on once; its scope is this building's alone.
        if (Kept.isNew(field)) {
            field.textProperty().addListener((o, was, now) -> {
                if (!Kept.drawing()) count(key, countTyped(now));
            });
        }
        // An order placed, cleared or stepped while the field has the focus: a kept draw never sets a field under the typing (Kept.text).
        if (field.isFocused() && countTyped(field.getText()) != n) {
            field.setText(text);
            field.positionCaret(text.length());
        }
        Kept.give(field.onActionProperty(), e -> {
            if (ui.rootMenu != null) ui.rootMenu.requestFocus();
            buildPending();
        });
        Kept.give(field.onKeyPressedProperty(), e -> {
            int way = e.getCode() == javafx.scene.input.KeyCode.UP ? 1 : e.getCode() == javafx.scene.input.KeyCode.DOWN ? -1 : 0;
            if (way == 0) return;
            long at = Math.max(0, countTyped(field.getText())), next = Math.min(COUNT_MOST, ham.citybuildersim.MagnitudeSteps.count(at, way * ham.citybuildersim.MagnitudeSteps.count(at)[0]));
            field.setText(next > 0 ? Long.toString(next) : "");
            field.positionCaret(field.getText().length());
            e.consume();
        });
        return field;
    }

    /** The most a count may be: a billion of a kind, past anything a city has ground for, so a page's counts add up. */
    static final long COUNT_MOST = 1_000_000_000L;

    /** What is typed in the count: a whole number, with a thousand's comma or "k" and "m" for thousands and millions, COUNT_MOST at most; 0 for nothing and for anything else. */
    static long countTyped(String typed) {
        String s = typed == null ? "" : typed.replace(",", "").replace(" ", "").toLowerCase();
        if (!s.matches("[0-9]{1,15}(\\.[0-9]{1,6})?[km]?")) return 0;
        double by = s.endsWith("k") ? 1e3 : s.endsWith("m") ? 1e6 : 1;
        return (long) Math.min(COUNT_MOST, Math.floor(Double.parseDouble(by > 1 ? s.substring(0, s.length() - 1) : s) * by + 1e-6));
    }

    /** Whether the order bar is a market page's, which has no measure to draw. */
    private boolean orderMarket;

    /** The caption under the grid that says the two keys, made for the page's scope. */
    private Label pendingHintLabel() {
        Label hint = Kept.label("↵ builds pending orders · ⌫ clears them");
        hint.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        return hint;
    }

    /**
     * What a market group is for, beside its name: the goods a maker group
     * makes and what from, off the templates' own goods; a few words for the
     * rest.
     */
    String groupSubtitle(BuildCard.Group group) {
        BuildCard.Figures first = group.cards().get(0);
        switch (first.kind()) {
            case HOMES:     return "Housing";
            case CUSTOMERS: return first.template().makes(Good.LUXURY_TRADE) > 0
                                   ? "Luxury retail" : "Food retail";
            case MEALS:     return "Food service";
            case BRANCH:    return "Bank branches";
            case RAIL:      return "Intercity freight";
            case DEPOT:     return "Truck storage";
            case POINTS:    return "Construction capacity";
            case PUMP:      return "Petrol sales";
            case TANKS:     return StrategicReserve.isReserve(first.template()) ? "Crude oil storage" : "Oil and fuel storage";
            case BERTHS:    return "Maritime trade";
            case BRIDGE:    return "Water crossings";
            case SLOTS:     return "Offshore well capacity";
            case PIPE:      return "Offshore oil transport";
            case OFFICE:    return "Business services";
            default: {
                java.util.Set<String> made = new java.util.LinkedHashSet<>(), used = new java.util.LinkedHashSet<>();
                for (BuildCard.Figures f : group.cards()) {
                    for (Good g : ham.citybuildersim.sectors.Refining.madeBy(f.newUnit()).keySet()) made.add(g.label().toLowerCase());
                    for (Good g : f.newUnit().goodsUsed().keySet()) used.add(g.label().toLowerCase());
                }
                used.removeAll(made);
                String what = andList(new ArrayList<>(made));
                if (what.equalsIgnoreCase(group.title())) what = "";
                if (!used.isEmpty()) what += (what.isEmpty() ? "" : " · ") + "Inputs · " + andList(new ArrayList<>(used));
                return what;
            }
        }
    }

    /** "a, b and c". */
    static String andList(List<String> words) {
        if (words.size() <= 1) return words.isEmpty() ? "" : words.get(0);
        return String.join(", ", words.subList(0, words.size() - 1)) + " and " + words.get(words.size() - 1);
    }

    /** A group's note, in words (BuildCard.NoteKind). */
    String groupNote(BuildCard.Note n) {
        switch (n.kind()) {
            case DOORS:
                return "Studios · " + doors(n.a()) + " · Family homes · " + doors(n.b());
            case SHOPS:
                return "Capacity · " + formatter.format(Math.round(n.a())) + " customers/month · Population " + formatter.format(Math.round(n.b()));
            case MADE:
                return "Demand · " + formatter.format(Math.round(n.a())) + BuildCard.goodWords(n.good())
                        + " · Capacity " + formatter.format(Math.round(n.b()));
            case RAIL:
                return "Trade · " + formatter.format(Math.round(n.a())) + " t/month · Rail capacity " + formatter.format(Math.round(n.b()));
            case PUMP:
                return "Petrol purchases · " + formatter.format(Math.round(n.a())) + " L · Capacity " + formatter.format(Math.round(n.b())) + " L";
            case LUXURY:
                return (Double.isNaN(n.a()) ? "" : "Demand · " + formatter.format(Math.round(n.a())) + " customers · ")
                        + "Capacity · " + formatter.format(Math.round(n.b())) + " customers";
            case MEALS:
                return (Double.isNaN(n.a()) ? "" : "Demand · " + formatter.format(Math.round(n.a())) + " meals · ")
                        + "Capacity · " + formatter.format(Math.round(n.b())) + " meals";
            default:
                return "";
        }
    }

    /** Households of a segment without a door, or the doors to spare (RealEstate.doorShortfall(), negative when there are). */
    static String doors(double shortfall) {
        if (shortfall >= .5) return formatter.format(Math.round(shortfall)) + " needed";
        if (shortfall <= -.5) return formatter.format(Math.round(-shortfall)) + " in surplus";
        return "No shortage";
    }

    /* =====================================================================
       THE STAT CARD

       EVERY FIGURE ON IT IS READ OFF THE MODEL. There is no description field
       on a building and none was added, because a sentence typed into a data
       file is a claim that stops being checked the moment somebody rebalances
       the building it describes - and this game rebalances constantly. What the
       card says a building does, it works out from what the building is: the
       wage bill from today's wages, the all-in price from today's materials
       market, the revenue from the fee the service actually charges. A card
       that cannot go stale is worth more than a card that reads better.
       ===================================================================== */


    /** A hairline of space, used where a blank line would be too much. */
    Region cardGap() {
        Region r = Kept.region();
        r.setMinHeight(7);
        return r;
    }

    /** Some of a kind of cargo's goods, in words (0.7.86; Good.cargo()): four or fewer, never the whole list. */
    static String cargoWords(ham.citybuildersim.Ports.Cargo k) {
        switch (k) {
            case LIQUID:    return "crude, petrol and diesel";
            case DRY_BULK:  return "ore, coal, grain and cement";
            case CONTAINER: return "boxed food, drinks and watches";
            default:        return "steel, machinery, logs and cars";
        }
    }


    /**
     * What this building actually does for the city, worked out from its own
     * numbers.
     *
     * Every branch reads the field the SIMULATION reads for that category -
     * production1 is tonnes for a mine and construction points for a depot and
     * kilowatts for a power plant, and capacity is people for a house, shelf
     * space for a shop, warehouse space for a mill and treatments for a clinic.
     * Getting that mapping wrong would produce a confident sentence about the
     * wrong number, which is worse than no sentence, so each one is taken from
     * the handler that consumes it rather than from the field's name.
     */
    // Package-private, not private, so BuildMenuCheck can read the sentences
    // back. A description that is derived can still be derived WRONGLY - the
    // whole risk of reading production1 is that it means a different thing in
    // each category - and the only way to hold that is to print every one and
    // assert on them. Same for the two below.
    public List<String> whatItDoes(BuildingsTemplate t) {
        return whatItDoes(t, ham.citybuildersim.NewUnit.standing(t));
    }

    /** ...for one new building already resolved (QN1): its output, draw and inputs are the unit's (a card's, BuildCard.Figures.newUnit()); its kind and words the template's. */
    List<String> whatItDoes(BuildingsTemplate t, ham.citybuildersim.NewUnit u) {
        List<String> out = new ArrayList<>();

        /*
         * A SECTOR'S BUILDING SAYS WHAT IT MAKES AND USES, off the template's
         * own goods (2026-09-11, the sector template): the same two maps the
         * simulation reads, priced at today's market. That replaced five
         * category branches each reading production1 as a different thing.
         * The homes are the exception - a home "makes" housing, and nobody
         * needs telling that.
         */
        if (t.getCategory() == BuildingType.RESIDENTIAL) {
            out.add(String.format("Housing · %s %s for up to %s residents.",
                    formatter.format(Math.max(t.getDwellings(), 1)),
                    t.getDwellings() == 1 ? "home" : "homes",
                    formatter.format(t.getCapacity())));
            return out;
        }
        // ...a filling station (0.7.83): what it sells and at what, the grocers' forecourts' rule (sectors.Retail, THE FORECOURTS).
        if (ham.citybuildersim.sectors.Retail.isStation(t)) {
            ham.citybuildersim.sectors.Retail grocers = ui.game.getSectors().retail();
            double pump = grocers.pumpPriceToday(ui.game);
            out.add(String.format("Petrol capacity · %s L/month. The pump price includes the wholesale cost, a %.0f%% markup, sales tax and fuel duty%s.",
                    formatter.format(t.pumpLitres()), ham.citybuildersim.sectors.Retail.PUMP_MARGIN * 100,
                    pump > 0 ? ". Current price · " + unitPrice(pump) + "/L" : ""));
            out.add(String.format("Retailers buy locally first and import the balance. Above capacity, drivers queue and pay wholesale plus %.0f%% instead. Retailers consider another station.", ham.citybuildersim.sectors.Retail.QUEUE_MARGIN * 100));
            return out;
        }
        // ...a planted stand (0.7.138): Forestry's plantation or woodlot, what it grows and where it may stand (sectors.Forestry, PLANTING).
        if (ham.citybuildersim.sectors.Forestry.isStand(t)) {
            double grows = ham.citybuildersim.sectors.Forestry.growthOf(t);
            out.add(String.format("Forest growth · %s m³/month on %s hectares. Growth stops at full forest stock.", formatter.format(Math.round(grows)),
                    formatter.format(Math.round(grows * 12 / ham.citybuildersim.sectors.Forestry.PLANTED_M3_A_HA_A_YEAR))));
            out.add("When harvesting exceeds growth, Forestry can plant one stand per month. It needs land zoned for Forestry and pays the zone price.");
            return out;
        }
        // ...oil storage (0.7.85): the refiners' Tank Farm and the city's Strategic Reserve (sectors.Refining, THE TANK FARM; StrategicReserve).
        if (ham.citybuildersim.sectors.Refining.isTankFarm(t)) {
            out.add(String.format("Storage · %s L. Refiners reserve space for one month of crude oil. Refined products share the rest.", formatter.format(t.getStock())));
            out.add("Refineries process existing stocks and new purchases. Crude deliveries from a Tanker Terminal require storage space.");
            return out;
        }
        // ...a sea terminal (0.7.86): its berth, its kind's goods, and what a tonne by sea costs (Ports).
        if (ham.citybuildersim.Ports.isPort(t)) {
            ham.citybuildersim.Ports.Cargo k = t.berthCargo();
            out.add(String.format("Annual capacity · %s t of %s, including %s. Berth capacity limits sea traffic. Sea freight costs %.0f%% of the truck rate.",
                    formatter.format(t.berthTonnesAYear()), k.label().toLowerCase(), cargoWords(k), k.seaFreightShare() * 100));
            out.add("The city builds and maintains the terminal. Freight operates it and pays the crew. The city must own coastal water"
                    // ...and (ET5), once the city owns ground on more than one landmass, in front of dry shore on the landmass it serves.
                    + LandmassView.seaClause(ui.game.getLandManager().getLandmasses())
                    + (k == ham.citybuildersim.Ports.Cargo.LIQUID
                            ? ". Crude deliveries require enough Tank Farm space for a tanker’s cargo." : "."));
            return out;
        }
        // ...the oil at sea (0.7.91): a platform's jacket and a kilometre of pipeline (sectors.Oil, THE OIL AT SEA).
        if (t.isPlatform()) {
            ham.citybuildersim.sectors.Oil oil = ui.game.getSectors().oil();
            out.add(String.format("The city must own the offshore field. Fixed platforms operate to %.0f m. Floating production, storage and offloading vessels operate in deeper water to %.0f m. A platform has %d well slots, one per offshore site. Only Platform Wells produce oil. Greater depth increases platform, well and upkeep costs.",
                    ham.citybuildersim.sectors.Oil.PLATFORM_MAX_DEPTH_M, ham.citybuildersim.sectors.Oil.FLOATING_MAX_DEPTH_M,
                    t.platformSlots()));
            double next = oil == null ? 0 : oil.depthOfNext(t);
            if (next > 0) {
                int slots = oil.slotsEach();
                out.add(ham.citybuildersim.sectors.Oil.isFloating(next)
                        ? String.format("Next depth · %,.0f m. Relative to a fixed platform, construction costs %.1f times as much, wells %.1f times and upkeep %.1f times.",
                                next, ham.citybuildersim.sectors.Oil.platformCostFactor(next, slots),
                                ham.citybuildersim.sectors.Oil.wellCostFactor(next), ham.citybuildersim.sectors.Oil.upkeepFactor(next, slots))
                        : String.format("Next depth · %,.0f m. A fixed platform costs the base price.", next));
            }
            out.add("Until the field has a complete Crude Pipeline, local deliveries use shuttle tankers. The oil producer pays the international freight rate abroad.");
            return out;
        }
        if (t.isPipeline()) {
            out.add(String.format("Pipeline price per km · %s offshore and %s on land. The route runs directly from the field to the city.", money(t.getCashCost()), money(t.onshoreCashPerKm())));
            out.add(String.format("A completed pipeline replaces shuttle tankers. Over up to %d years of production, freight savings after repairs and property tax must reach %.2f times the cost.",
                    ham.citybuildersim.sectors.Oil.PIPE_LIFE_MONTHS / 12, ham.citybuildersim.sectors.Oil.PIPE_PAYBACK));
            return out;
        }
        if (StrategicReserve.isReserve(t)) {
            out.add(String.format("City crude oil reserve · %s L, or %s t.", formatter.format(t.getStock()),
                    formatter.format(Math.round(t.getStock() / ham.citybuildersim.sectors.Refining.CRUDE_LITRES_PER_TONNE))));
            out.add("The city buys local crude first and imports the balance. Releases supply refiners and any unsold crude stays in reserve. Payment follows at the next settlement.");
            return out;
        }
        // ...what it makes: a crude unit's slate since 0.7.76 (Refining.madeBy()), a conversion unit's products of its feed since 0.7.80.
        java.util.Map<Good, Double> makesNow = ham.citybuildersim.sectors.Refining.madeBy(u);
        if (t.isOwnedBySector() && !makesNow.isEmpty()) {
            if (ham.citybuildersim.sectors.Refining.isConversionUnit(t)) out.addAll(conversionUnitLines(t));
            for (java.util.Map.Entry<Good, Double> e : makesNow.entrySet()) {
                Good g = e.getKey();
                if (g == Good.GROCERIES) {
                    // stock is the room for each good; coverage is the people it serves in a month.
                    out.add(String.format("Monthly grocery capacity · %s customers. Storage · %s units per product.",
                            formatter.format(t.getCoverage()),
                            formatter.format(t.getStock())));
                } else if (g == Good.BUILDING_WORK) {
                    out.add(String.format("Construction capacity · %s points/month.",
                            formatter.format(e.getValue())));
                } else if (g.traded()) {
                    double price = ui.game.getMarkets().get(g).getLocalPrice();
                    String made = String.format("Monthly production · %s%s", formatter.format(e.getValue()), unitsOf(g));
                    if (price > 0) made += String.format(" · Value %s at %s per %s",
                            money(e.getValue() * price), unitPrice(price), g.unit());
                    // ...a refinery's tanks are shared by its products (Refining.getStockCapacity()): said once, below.
                    out.add(made + (t.getStock() > 0 && !ham.citybuildersim.sectors.Refining.isCrudeUnit(t)
                            ? String.format(" · Storage %s.", formatter.format(t.getStock()))
                            : "."));
                }
            }
            if (t.getStock() > 0 && ham.citybuildersim.sectors.Refining.isCrudeUnit(t)) {
                out.add(String.format("Products share %s litres of tank capacity.", formatter.format(t.getStock())));
            }
            for (java.util.Map.Entry<Good, Double> e : u.goodsUsed().entrySet()) {
                Good g = e.getKey();
                if (!g.traded()) continue;
                double price = ui.game.getMarkets().get(g).getLocalPrice();
                out.add(String.format("Monthly inputs · %s%s%s. The plant buys these locally%s.",
                        formatter.format(e.getValue()), unitsOf(g),
                        price > 0 ? " · " + money(e.getValue() * price) + " at today's price" : "",
                        g.importable() ? " or imports them" : ""));
            }
            if (t.isPlatformWell()) {
                // ...a platform's well (0.7.91): at sea, in a platform's slot.
                out.add("Each well needs a free slot on an Offshore Platform. Shuttle tankers deliver oil until the pipeline is complete.");
                ham.citybuildersim.sectors.Oil oil = ui.game.getSectors().oil();
                double next = oil == null ? 0 : oil.depthOfNext(t);
                if (ham.citybuildersim.sectors.Oil.isFloating(next)) {
                    out.add(String.format("Next well depth · %,.0f m. Construction costs %.1f times the price at %.0f m.",
                            next, ham.citybuildersim.sectors.Oil.wellCostFactor(next), ham.citybuildersim.sectors.Oil.PLATFORM_MAX_DEPTH_M));
                }
            } else if (Game.siteOf(t) != null) {
                // ...a coal field's mine says its type (0.7.126): a coking mine's coal is raw until a plant washes it.
                Resource r = Game.siteOf(t);
                // ...and iron's its type too (BMD1): a magnetite mine stands on no hematite field.
                String field = (r == Resource.OIL ? "an oil" : r == Resource.IRON ? "an iron" : "a " + BuildCard.depositWord(r))
                        + (t.site().type() == null ? "" : " (" + t.site().type().name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ') + ")");
                out.add("The site requires " + field + " deposit.");
                if (ham.citybuildersim.sectors.CoalMining.digsRaw(t)) {
                    out.add("Unwashed coal sells as thermal coal, tonne for tonne. A Coal Preparation Plant can wash it.");
                }
                // ...a quarry on either stone (0.7.131): limestone on a limestone field, the rest sold as aggregate (sectors.Quarrying).
                if (r == Resource.STONE && t.site().any()) {
                    out.add("Kilns, cement plants and blast furnaces buy limestone. Surplus limestone sells as aggregate, tonne for tonne. Hard rock produces aggregate directly.");
                }
            }
            return out;
        }
        // ...a Research Lab (R4; BMD1): what its researchers work on, what a find pays, and the prize now.
        if (ResearchView.isLab(t)) return labLines(t);
        // ...a coal preparation plant (0.7.126): the raw coal it washes, Coal Mining's flow (sectors.CoalMining).
        if (t.getWash() > 0) {
            out.add(String.format("Monthly processing · %s t of raw underground coal. Output · %.0f%% coking coal and %.0f%% thermal coal. The rest is waste.", formatter.format(t.getWash()),
                    ham.citybuildersim.sectors.CoalMining.COKING_YIELD * 100, ham.citybuildersim.sectors.CoalMining.THERMAL_YIELD * 100));
            out.add("Coal Mining builds the plant for its coking mines. The plant processes the sector’s coal. Unwashed coal sells as thermal coal.");
            return out;
        }

        // ...a long bridge (ET6): what it links, where it may go, and what its price is.
        if (t.isBridge()) {
            out.add("The completed bridge allows development across the water without a port. It carries no simulated road traffic and cannot be demolished.");
            out.add(String.format("Choose a destination where the city owns land. The crossing can span fresh water or sea no deeper than %s. Maximum length · %s. The survey finds the shortest crossing to city-owned flat land or foothills on a connected landmass and reports any obstacles.",
                    BridgeView.shallowWords(), BridgeView.capWords()));
            out.add(String.format("The base price covers both landings. Span costs depend on length and depth. "
                    + "Construction points use deck costs in founding US dollars per m². At depths up to %.0f m, the rate is %s. "
                    + "At the Confederation Bridge’s %.0f m depth, it is %s. Rail costs %.2f times as much per metre as highway. "
                    + "Construction uses available building capacity.", BridgeWorks.BASE_DEPTH_M, usdPrice(BridgeWorks.deckUsdPerM2(0) / 1000),
                    BridgeWorks.CONFEDERATION_DEPTH_M, usdPrice(BridgeWorks.CONFEDERATION_USD_PER_M2 / 1000), BridgeWorks.RAIL_OVER_HIGHWAY));
            return out;
        }

        switch (t.getCategory()) {

            case COMMERCIAL:
                // The one commercial building no sector owns: the bank's counters.
                out.add(String.format("The bank considers expansion above %,.0f customers per branch. Each branch adds %s in paid-in capital to support lending.",
                        // In today's money (0.7.45; the UI spec's B12): the bank's paid-in is struck at the
                        // expected price level; PAID_IN_PER_BRANCH is its founding figure.
                        Bank.CUSTOMERS_PER_BRANCH, money(ui.game.getBank().getPaidInPerBranch())));
                out.add("After the first branch, account fees must cover staff, repairs and running costs or the branch closes.");
                break;

            case ELECTRICITY:
                // ...the wires (PW5, ASH1) carry power and make none.
                if (Substations.isSubstation(t)) {
                    double founding = ui.game.getServicesManager().getUtilitiesHandler().getFoundingGridKw();
                    out.add(String.format("Transmission capacity · %s. Substations generate no power.",
                            power(Substations.unitKw(t))));
                    if (t.getId() == Substations.DISTRIBUTION_ID) out.add("This substation expands the existing grid.");
                    else if (founding > 0) out.add(String.format("The first substation replaces the original grid capacity of %s.", power(founding)));
                    break;
                }
                // ...what the weather gives is an average (UtilitiesHandler.rowFor()); what burns fuel is dispatched up to its figure.
                if (t.isSolar()) out.add("Reference power · " + power(u.getProduction1())
                        + ". This is the US annual average with tracking, before adjustments for latitude, tracking and month.");
                else out.add((t.isWind() || t.isHydro() ? "Annual average power · " : "Maximum generation · ")
                        + power(u.getProduction1()) + ".");
                break;

            case WATER:
                // Where it draws from (0.7.59): fresh water up to the city's
                // limit, or the sea, which the limit does not reach.
                if (t.isSeaWater()) {
                    out.add(String.format("Monthly desalination · %s units. Power demand · %s.",
                            formatter.format(u.getProduction1()), power(u.getElectricityConsumption())));
                    out.add("The fresh water limit does not apply. The city must own a coastal site with sea access.");
                } else {
                    out.add(String.format("Fresh water treatment · %s units/month.",
                            formatter.format(u.getProduction1())));
                    // ...and a new city is founded with one plant's (0.7.106, Jerus's A24; LandManager.FOUNDING_FRESH_UNITS).
                    out.add(String.format("Fresh water supply depends on lakes and rivers. The city can treat %s units per month for each km² it owns. Initial supply covers one plant.",
                            formatter.format(UtilitiesHandler.FRESH_UNITS_PER_KM2)));
                }
                break;

            case INFRASTRUCTURE: {
                // ...a transit line's capacity is its riders', and no freight's (BuildingsTemplate.getTransitCapacity()).
                if (t.isTransit()) {
                    out.add(String.format("Monthly capacity · %s commuters. Transit carries no freight.",
                            formatter.format(t.getTransitCapacity())));
                    break;
                }
                // ...and a highway gives no access (InfrastructureManager, STREETS AND HIGHWAYS, TWO NEEDS).
                out.add(String.format(t.isHighway() ? "Monthly capacity · %s through trips, including cross-city trips and external freight. Buildings have no direct highway access."
                                : "Monthly capacity · %s trips. Buildings share the local road network.",
                        formatter.format(t.getCapacity())));
                /*
                 * PER TRIP CARRIED, because that is the only way three roads of
                 * different sizes can be compared at all. A Gravel Road is
                 * cheaper than an Elevated Highway in every single column and
                 * carries 40% of the traffic - so a player comparing sticker
                 * prices would conclude the gravel road simply wins, which is
                 * the opposite of true in a city that has run out of room.
                 *
                 * These two numbers were the choice, ground or labour, until
                 * 0.7.70: the card now weighs both in money over the road's
                 * life (BuildAdvice.lifetime(), its first bar), and the
                 * sentence says so.
                 */
                if (t.getCapacity() > 0) {
                    // ...weighed since 0.7.70 by money over its life, its ground in it: the card's first bar
                    // (BuildAdvice.lifetime()), where "the whole choice" was ground against points.
                    out.add(String.format("Per 1,000 trips of capacity · %s of land and %s construction points. The comparison shows the cost per trip of traffic relief over %d years, including land.",
                            LandManager.areaWords(t.getLandSqFt() * 1000.0 / t.getCapacity()),
                            formatter.format(Math.round(
                                    t.getConstructionPoints() * 1000.0 / t.getCapacity())),
                            BuildAdvice.LIFE_MONTHS / 12));
                }
                // PAVING (0.7.70; ConstructionControl, F): said on both roads it joins.
                if (ConstructionControl.paves(t)) {
                    out.add("Paving reuses the gravel. The price deducts its material value and adds surface removal. Traffic continues during work. Completion releases excess land.");
                } else if (ConstructionControl.PAVE_TO.equals(t.getName())) {
                    out.add("You can convert a Gravel Road to a Paved Road. Paved Roads cannot become Elevated Highways.");
                }
                break;
            }

            case RAIL: {
                /*
                 * THE ONE BUILDING WHOSE VALUE IS A PRICE SOMEWHERE ELSE. A
                 * player can read tonnes off a line and still have no idea what
                 * it is for, because what it buys is a narrower import and
                 * export band on every screen in the game. So the card says
                 * what the freight costs today and what the railway charges,
                 * and leaves the tonnage as the second sentence.
                 */
                ham.citybuildersim.sectors.Freight rail = ui.game.getSectors().freight();
                out.add(String.format("Rail capacity · %s t/month of external trade. Trucks carry goods beyond rail and shipping capacity at the international rate.",
                        formatter.format(t.getRailCapacity())));
                double lorry = rail.lorryRatePerTonne();
                if (lorry > 0) {
                    out.add(String.format("Truck freight · about %s/t. Rail charges %.0f%% of that rate. A local operator receives the rail revenue.",
                            unitPrice(lorry), rail.getQuote() * 100));
                }
                out.add(String.format("Monthly trade · %s t. Rail can cover %s t.",
                        formatter.format(rail.getTradeTonnes()),
                        formatter.format(Math.min(rail.getTradeTonnes(), rail.getCapacityTonnes()))));
                // ...Freight's, since FR2 (the card said "the rail sector" until the docs pass of 2026-10-20 found it).
                out.add(String.format("Owner · %s. The operator invests when freight revenue warrants expansion. Trucks still serve local routes.", BuildCard.ownerOf(ui.game, t).key()));
                break;
            }

            case HAULAGE:
                out.add(String.format("Depot capacity · %s trucks, with drivers and mechanics. Trucks parked on the street wear out a tenth faster.",
                        formatter.format(t.getTruckRoom())));
                // ...and whose it is: Freight orders one when its trucks pass its depots' room by half a depot (FR4).
                out.add(String.format("Owner · %s. The operator considers expansion when excess trucks reach %.0f%% of one depot’s capacity.", BuildCard.ownerOf(ui.game, t).key(),
                        ham.citybuildersim.sectors.Haulage.DEPOT_ORDER_MARGIN * 100));
                break;

            case HEALTHCARE:
                out.addAll(whatCareItGives(t));
                break;

            case EDUCATION: {
                EducationType teaches = t.getTeaches();
                double perMonth = t.getCapacity() / (double) teaches.months();

                out.add(String.format("Places · %s. Course duration · %d years. Estimated monthly completions at steady full enrolment · %s.",
                        formatter.format(t.getCapacity()), teaches.months() / 12,
                        formatter.format(Math.max(1, Math.round(perMonth)))));

                if (teaches.isProfessional()) {
                    /*
                     * The whole point of a professional school, and it has to be
                     * the first thing on the card: this is not a bigger version
                     * of a university, it is the only way the city will ever
                     * have one of these people who was not already one.
                     */
                    out.add(String.format("This school trains residents for a licensed %s position. Without it, new licensees must already be qualified when they arrive.",
                            jobLabel(teaches.licenses())));
                    out.add("University graduates earn a professional licence. Their education level stays the same.");
                } else if (teaches.isBasic()) {
                    out.add(String.format("This school serves %s. Diploma attainment depends on the lowest coverage among the three school stages.", teaches == EducationType.HIGH ? "the teens"
                                    : teaches == EducationType.MIDDLE ? "the older children" : "the younger children"));
                } else {
                    out.add(String.format("Required education · %s. Qualification · %s.", teaches.requires().label().toLowerCase(),
                            teaches.produces().label().toLowerCase()));
                }

                out.add(String.format("Tuition · %s/month per student. Education policy sets the city’s share.",
                        unitPrice(ui.game.getEducation().feeFor(teaches))));
                break;
            }

            case SAFETY:
                out.addAll(whatSafetyItGives(t));
                break;

            default:
                break;
        }
        return out;
    }

    /** A good after its count, as a card's hero writes it (BuildCard.goodWords()), with the tonne in full: " tonnes of steel", " cars". */
    static String unitsOf(Good g) {
        return g.unit().equals("tonne") ? " tonnes of " + g.label().toLowerCase() : BuildCard.goodWords(g);
    }

    /**
     * What a Research Lab does (BMD1), off the model: the problems its researchers take (Research.month()), how a find's prize
     * is split (Research.Purse; Game.payPrizes()), and the field's prize now. What a lab is for is the face's line (labWords()).
     * WHY. A lab makes no good and is no care or school, so it fell through every branch and its cover was empty (FS5 found it).
     */
    List<String> labLines(BuildingsTemplate t) {
        ResearchCatalog.Field f = t.getResearches();
        String field = ResearchScreen.fieldName(f).toLowerCase(java.util.Locale.ROOT);
        double prize = ui.game.getResearch().prize(f);
        List<String> out = new ArrayList<>();
        out.add(String.format("The lab has %s research posts in %s. Researchers favour the lowest remaining cost. The prize must cover it and a full team must be able to finish before discovery abroad.", formatter.format(Research.LAB_POSTS), field));
        out.add(String.format("Labs earn prizes instead of sales revenue. Each local discovery earns one prize, split according to work contributed. The lab share goes to %s and the rest to schools.", t.getSector()));
        if (!ui.game.foundedUnfitted()) {
            out.add("The default start has no eligible projects.");
        } else if (!(prize > 0)) {
            out.add(String.format("No prize is set for %s. The lab has no eligible projects.", field));
        } else {
            ResearchCatalog.Entry next = ui.game.getResearch().labTarget(f, ui.game.getMonth(),
                    ui.game.getPopulationManager().getWagesPerType());
            out.add(String.format("Prize per discovery · %s. %s.", money(prize), next == null ? "No current project qualifies"
                    : "First project · " + next.name()));
        }
        return out;
    }

    /**
     * The police and the prisons (2026-09-11). What the card has to say is the
     * one thing a player would get wrong: police cut crime a great deal and
     * never to nothing, and a cell is only worth building if the police are
     * catching people. See Crime.
     */
    List<String> whatSafetyItGives(BuildingsTemplate t) {
        List<String> out = new ArrayList<>();
        Crime crime = ui.game.getCrime();
        double cap = t.getCapacity();
        if (t.getSafety() == SafetyType.POLICE) {
            double fullFor = cap * 100_000.0 / Crime.FULL_OFFICERS_PER_100K;
            out.add(String.format("Full staff · %s officers. This provides full coverage for %s residents or the Canadian staffing rate for %s.", formatter.format(cap),
                    formatter.format(Math.round(fullFor)), formatter.format(Math.round(2 * fullFor))));
            out.add("Full coverage eliminates the extra crime from police shortages and deters 90% of the remaining crime. Unemployment, homelessness, overcrowding and financial hardship increase crime.");
            out.add(String.format("Full coverage leads to arrests in %.1f%% of crimes. Without police there are no arrests. Each six-month sentence requires a vacant cell.",
                    100 * Crime.CAUGHT_AT_FULL));
            out.add(String.format("Current coverage · %.0f%%. Annual crime rate · %s per 100,000 residents (%.1f times Canada’s rate).", 100 * crime.getCoverage(),
                    formatter.format(Math.round(crime.getRatePer100k())), crime.getRateVsCanada()));
        } else if (t.getSafety() == SafetyType.PRISON) {
            out.add(String.format("Staffed cells · %s at full staffing. Each cell holds one prisoner serving a six-month sentence.", formatter.format(cap)));
            out.add("Prisoners keep their savings but cannot work or shop. The city pays for food and accommodation. Released prisoners can seek work.");
            out.add(String.format("Arrested but not held last month because no cell was available · %s.", formatter.format(Math.round(crime.getNotHeld()))));
        }
        return out;
    }

    /**
     * The healthcare version, which needs the care type and not the category.
     *
     * A cemetery and a hospital are the same BuildingType and could not be less
     * alike: one sells a permanent asset once, the other runs a monthly service
     * that shuts if the doctors do not turn up. That distinction is exactly what
     * CareType exists to carry.
     */
    public List<String> whatCareItGives(BuildingsTemplate t) {
        List<String> out = new ArrayList<>();
        CareType care = t.getCare();
        double cap = t.getCapacity();
        double fee = ui.game.getHealthcare().feeNow(care);

        switch (care) {
            case CHILDCARE:
                out.add(String.format("Monthly capacity at full staffing · %s children.",
                        formatter.format(cap)));
                // ...the swing is each way from half coverage (Healthcare.swing()).
                out.add(String.format("Compared with half coverage, annual mortality for children under 13 is %1$.0f times as high without childcare and 1/%1$.0f as high at full coverage. Full coverage doubles the birth rate relative to no childcare and removes the extra risk that can double illness rates in children under six.", Healthcare.CHILDCARE_SWING));
                break;

            case GENERAL:
                out.add(String.format("Monthly capacity at full staffing · %s patients.",
                        formatter.format(cap)));
                out.add(String.format("Baseline illness falls from %.0f%% without care to %.0f%% with full coverage. Monthly recovery rises from %.0f%% to %.0f%%. Illness lasting more than two months can be fatal.",
                        Health.UNTREATED_RATE * 100, Health.WELL_SERVED_RATE * 100,
                        // ...this month's, which an older medicine holds lower (Sickness.recoveryAt()).
                        ui.game.getSickness().recoveryAt(0) * 100, ui.game.getSickness().servedRecovery() * 100));
                break;

            case SENIOR:
                out.add(String.format("Monthly capacity at full staffing · %s seniors.",
                        formatter.format(cap)));
                out.add(String.format("Senior care reduces mortality. Full coverage removes the extra risk that can double illness rates in seniors and increases the housing component of the migration target by %.0f%%.", Migration.SENIOR_CARE_PULL * 100));
                break;

            case BURIAL:
                out.add(String.format("Burial plots · %s. Burials permanently occupy the land.", formatter.format(cap)));
                out.add(String.format("At %s per burial, all plots generate %s in total revenue. This is lifetime revenue. It may take decades to recover costs.",
                        unitPrice(fee), money(cap * fee)));
                break;

            case CREMATION:
                out.add(String.format("Monthly capacity at full staffing · %s cremations. Cremation requires little land but substantial electricity.",
                        formatter.format(cap)));
                out.add(String.format("Fee per cremation · %s. Monthly revenue at full use · %s. At founding wages and full use, revenue roughly covers operating costs. Higher wages or lower use can cause losses.", unitPrice(fee), money(cap * fee)));
                break;

            default:
                break;
        }

        /*
         * The revenue line, for the three that run as a monthly service.
         *
         * Deliberately the TOTAL and not the per-head fee. A general treatment
         * fee is $0.010 in the game's units, and a card that says "charges
         * $0.01 a head" beside a building that costs $1,400 reads as a bug -
         * the units are consistent, but nothing else on the screen is small
         * enough for the player to have calibrated on them. The monthly figure
         * is in the same register as the upkeep and the wages directly above
         * it, which is the comparison that actually matters: this is what it
         * brings in, that is what it costs.
         */
        if (care.servesTheLiving() && fee > 0) {
            out.add(String.format("Monthly revenue at full use · %s. Households pay for the care they receive.", money(cap * fee)));
        }
        return out;
    }

    /** JobType, in words a player reads rather than the enum constant. */
    public String jobLabel(JobType job) {
        switch (job) {
            case NO_DIPLOMA:          return "unskilled worker";
            case DIPLOMA:             return "diploma holder";
            case COLLEGE_HEALTH:      return "nurse";
            case COLLEGE_BUSINESS:    return "business graduate";
            case COLLEGE_ENGINEERING: return "technician";
            case UNIV_DOCTOR:         return "doctor";
            case UNIV_LAW:            return "lawyer";
            case UNIV_FINANCE:        return "finance graduate";
            case UNIV_SCIENCE:        return "scientist";
            case UNIV_HIGHTECH_ENG:   return "high-tech engineer";
            case UNIV_POLICY:         return "policy graduate";
            default:                  return job.name().toLowerCase();
        }
    }

    /**
     * The receipt dot, top-right of the menu, and the popover it opens with
     * the last purchases (0.7.20; the card was in the page and showed one).
     *
     * It flashes only while there is a receipt this window has not shown yet -
     * compared by serial, not by contents, because building the same three
     * clinics twice in a row produces two identical receipts and the second one
     * is still news. Once opened it goes solid: the flash means "something
     * happened", and a permanent flash means nothing at all.
     */
    HBox receiptCorner(String menuTitle, EnumSet<BuildingType> categories) {

        HBox corner = Kept.row(0);
        corner.setAlignment(Pos.CENTER_RIGHT);
        // At the end of the page's head since 0.7.21 (buildHead()): the inbox's
        // envelope that shared this corner is the header's now. Its room is
        // kept whether or not there is a dot (0.7.20), so the first purchase
        // moves nothing.
        corner.setMinSize(18, 18);
        Pieces.prefSize(corner, 18, 18);
        if (receipts.isEmpty()) {
            // Kept (KP3): a pulse that outlived its dot (another city's receipts forgotten) goes with it.
            if (ui.receiptPulse != null) {
                ui.receiptPulse.stop();
                ui.receiptPulse = null;
            }
            return corner;
        }

        boolean unseen = ui.game.getReceiptSerial() != ui.receiptSeen;

        // Kept (KP3): the dot is a scope of its own, since a corner with no receipt has none.
        Button dot = Kept.scope("dot", () -> Kept.of(Button.class, Button::new));
        dot.setMinSize(18, 18);
        Pieces.prefSize(dot, 18, 18);
        dot.setMaxSize(18, 18);
        dot.setStyle("-fx-background-color: " + Palette.CONFIRM + "; -fx-background-radius: 50%;"
                + " -fx-border-color: " + Palette.CONFIRM + "; -fx-border-width: 1;"
                + " -fx-border-radius: 50%; -fx-cursor: hand; -fx-padding: 0;");
        Kept.tip(dot, unseen
                ? "Purchase complete. Select to view receipts."
                : "View recent purchases.", 200);

        /*
         * A POPOVER, NOT A ROW (0.7.20). The receipt card used to open in the
         * page, at its top, and push the strip and the whole grid down while
         * it was open - one more thing moving under the pointer. It is a
         * popup under the dot now, over the page, pushing nothing: a click
         * anywhere else or Esc closes it (the popup keeps Esc for closing
         * itself), and it goes when the build page does (UserInterface
         * .clearMenu() -> closeReceipt()).
         */
        Kept.give(dot.onActionProperty(), e -> {
            ui.receiptSeen = ui.game.getReceiptSerial();
            if (ui.receiptPulse != null) {
                ui.receiptPulse.stop();
                ui.receiptPulse = null;
            }
            Kept.give(dot.opacityProperty(), 1);
            if (receiptPopup != null) closeReceipt(); else openReceipt(dot);
        });

        if (unseen && receiptPopup == null) {
            // Kept (KP3): through Kept.play, so a dot kept across the month is not given a second pulse over the first.
            ui.receiptPulse = new FadeTransition(Duration.millis(600), dot);
            ui.receiptPulse.setFromValue(1.0);
            ui.receiptPulse.setToValue(.15);
            ui.receiptPulse.setAutoReverse(true);
            ui.receiptPulse.setCycleCount(Animation.INDEFINITE);
            Kept.play(dot, ui.receiptPulse);
        } else {
            // ...and a dot seen since stops pulsing: the pulse its last draw gave it would go on over the kept node.
            Animation was = Kept.animationOf(dot);
            if (was != null) {
                was.stop();
                Kept.give(dot.opacityProperty(), 1);
            }
        }
        // A redraw while it is open shows the newest purchases in it.
        if (receiptPopup != null) Kept.set(receiptPopup.getContent(), List.of(Kept.scope("receipt card", this::receiptCard)));

        corner.getChildren().add(dot);
        return corner;
    }

    /* ----- the last purchases (0.7.20) ----- */

    /**
     * One purchase, as the receipt shows it: what and how many, what it cost
     * all in, the sales tax in that, and when. The paid unit lets a receipt
     * from before a reform read in today's money (REV-CUR1 delta 8, 4).
     */
    record Receipt(int serial, String name, long quantity, double total, double salesTax, int month, double unit) { }

    /** How many purchases the receipt keeps. */
    static final int RECEIPTS = 5;

    /**
     * The last RECEIPTS purchases, newest first. This window's, for the
     * session, like receiptSeen: the model keeps only the last order's
     * receipt (Game.getTotalBuildingCost() and the rest), and the play-through
     * found the receipt showing the school and not the wind farm bought just
     * before it. Emptied when another city is founded or loaded
     * (forgetReceipts()), not when the player comes back to the same one.
     */
    final java.util.ArrayDeque<Receipt> receipts = new java.util.ArrayDeque<>();

    /** The receipt's popover while it is open, or null. */
    private javafx.stage.Popup receiptPopup;

    /**
     * After an order went through: the receipt the model wrote for it, with
     * the sales tax off the quote it was charged on - quoted just before the
     * order, against the city the order was then placed in, as
     * Game.processBuildOrder() quotes it, so it is the same quote.
     */
    void noteReceipt(Game.BuildQuote quote) {
        noteReceipt(ui.game.getReceiptSerial(), ui.game.getBuildingName(), ui.game.getBuildQuantity(), ui.game.getTotalBuildingCost(), quote);
    }

    private void noteReceipt(int serial, String name, long count, double paid, Game.BuildQuote quote) {
        if (!receipts.isEmpty() && receipts.peekFirst().serial() == serial) return;
        receipts.addFirst(new Receipt(serial, name, count, paid, quote.salesTax, ui.game.getMonth(), ui.game.getDenomination().getUnit()));
        while (receipts.size() > RECEIPTS) receipts.removeLast();
    }

    /** Another city, founded or loaded (UserInterface.anotherCity()): its purchases are not this one's. */
    void forgetReceipts() {
        closeReceipt();
        receipts.clear();
    }

    private void openReceipt(Button dot) {
        javafx.geometry.Bounds at = dot.localToScreen(dot.getBoundsInLocal());
        if (at == null) return;
        javafx.stage.Popup pop = new javafx.stage.Popup();
        pop.setAutoHide(true);
        pop.setHideOnEscape(true);
        pop.getContent().add(receiptCard());
        pop.setAnchorLocation(javafx.stage.PopupWindow.AnchorLocation.CONTENT_TOP_RIGHT);
        pop.setOnHidden(e -> {
            if (receiptPopup == pop) {
                receiptPopup = null;
                ui.receiptOpen = false;
            }
        });
        receiptPopup = pop;
        ui.receiptOpen = true;
        pop.show(dot, at.getMaxX(), at.getMaxY() + 6);
    }

    /** Close the receipt, if it is open. */
    void closeReceipt() {
        javafx.stage.Popup pop = receiptPopup;
        receiptPopup = null;
        ui.receiptOpen = false;
        if (pop != null) pop.hide();
    }

    /** The card in the popover: the last purchases, newest first, each with its total and the tax in it. */
    private VBox receiptCard() {
        VBox card = Kept.column(4);
        card.setStyle("-fx-background-color: " + Palette.CONFIRM_GROUND + "; -fx-border-color: " + Palette.CONFIRM + ";"
                + " -fx-border-width: 1; -fx-background-radius: 4;"
                + " -fx-border-radius: 4; -fx-padding: 8 12 9 12;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 12, 0, 0, 3);");

        Label head = Kept.label(receipts.size() == 1 ? "LAST PURCHASE" : "LAST " + receipts.size() + " PURCHASES");
        head.setStyle("-fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: " + Palette.GOOD + ";");
        card.getChildren().add(head);

        // Kept (KP3): a purchase is a scope keyed by its receipt, so a new one at the top shifts none of the others.
        for (Receipt r : receipts) {
            card.getChildren().add(Kept.scope(r.serial(), () -> {
                Label what = Kept.label(formatter.format(r.quantity()) + " \u00d7  " + r.name());
                what.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + Palette.GOOD + ";");
                Label paid = receiptLine(paidWords(r), CityCalendar.format(r.month()));
                return Kept.column(0, what, paid);
            }));
        }
        return card;
    }

    /** What a purchase cost and the tax in it, in today's money: a receipt paid before a reform is scaled by the units between. */
    double[] paidToday(Receipt r) {
        double toToday = r.unit() / ui.game.getDenomination().getUnit();
        return new double[] {r.total() * toToday, r.salesTax() * toToday};
    }

    /** ...as the receipt card says it. */
    String paidWords(Receipt r) {
        double[] p = paidToday(r);
        return paid(p[0], r.quantity()) + "  with " + paid(p[1], r.quantity()) + " sales tax";
    }

    Label receiptLine(String label, String value) {
        Label l = Kept.label(String.format("%-30s %s", label, value));
        l.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px;"
                + " -fx-text-fill: #8bc34a;");
        return l;
    }

    /**
     * A school's heading, and what it is actually for.
     *
     * The professional schools get the blunt version because the mechanic is
     * not guessable from the name: nothing else in the game makes a job type
     * possible, and a player who does not know that will read a Medical School
     * as an expensive university and never build one.
     */
    String schoolHeading(EducationType type) {
        switch (type) {
            case ELEMENTARY: return "ELEMENTARY  -  ages 6 to 10";
            case MIDDLE:     return "MIDDLE SCHOOL  -  ages 10 to 13";
            case HIGH:       return "HIGH SCHOOL  -  the diploma";
            case COLLEGE:    return "COLLEGE  -  a trade or a technical qualification";
            case UNIVERSITY: return "UNIVERSITY  -  degrees";
            default:         return type.getLabel().toUpperCase()
                                     + "  -  makes " + jobLabel(type.licenses())
                                     + "s possible at all";
        }
    }

    /**
     * One line, like the care subtitles beside it.
     *
     * The first version wrote a paragraph per group. Nine paragraphs plus nine
     * headings plus nine rows is a screen and a half, which is how the Back
     * button ended up off the bottom - a menu is an index, and the full
     * explanation is one hover away on every row.
     */
    String schoolSubtitle(EducationType type) {
        if (type.isProfessional()) {
            return "Without one, no resident can ever hold a "
                    + jobLabel(type.licenses()) + " post - only migrants.";
        }
        switch (type) {
            case ELEMENTARY:
            case MIDDLE:
                return "The pipeline is only as wide as its narrowest stage.";
            case HIGH:
                return "Where the diploma comes from.";
            case COLLEGE:
                return "Diploma in, college tier out. Cheaper and faster than a degree.";
            case UNIVERSITY:
                return "Degrees - and the entry requirement for all four schools below.";
            default:
                return "";
        }
    }

    /** The group's name, in the player's words rather than the enum's. */
    String careHeading(CareType care) {
        switch (care) {
            case CHILDCARE: return "CHILDCARE  -  babies and children";
            case GENERAL:   return "GENERAL CARE  -  everybody";
            case SENIOR:    return "SENIOR CARE  -  the over-seventies";
            case BURIAL:    return "CEMETERIES  -  land, permanently";
            case CREMATION: return "CREMATORIA  -  power, not land";
            default:        return care.getLabel();
        }
    }

    /**
     * What building one of these actually gets you.
     *
     * The numbers are read off the model rather than written down, because a
     * menu that describes yesterday's balance is worse than one that describes
     * nothing - and every one of these figures has already moved once.
     */
    String careSubtitle(CareType care) {
        switch (care) {
            case CHILDCARE:
                return String.format("Full coverage cuts infant deaths to 1/%.0f and doubles"
                        + " the birth rate.", Healthcare.CHILDCARE_SWING);
            case GENERAL:
                return String.format("Sets how much of the city is off sick (%.0f%% to"
                        + " %.0f%%) and how fast the sick get better - the long sick can die.",
                        Health.UNTREATED_RATE * 100, Health.WELL_SERVED_RATE * 100);
            case SENIOR:
                return String.format("Cuts senior deaths, and lifts the homes' draw by up to"
                        + " %.0f%%.", Migration.SENIOR_CARE_PULL * 100);
            case BURIAL:
                return "Plots are consumed forever and the land never comes back."
                        + " Turns a profit.";
            case CREMATION:
                return "Almost no land, a great deal of electricity, and breaks even"
                        + " only when busy.";
            default:
                return "";
        }
    }

    /**
     * The city has the money, the land, and nothing to dig.
     *
     * Its own refusal for the same reason no-land has one: the answer is
     * specific. A mine is not short of cash or short of space, it is short of
     * ore, and the only thing that fixes that is a land parcel with iron under
     * it. Sending the player to the funding screen would sell them a bond that
     * cannot help. Since 0.7.61 it buys the most iron sites a dollar (THE
     * BUILD SHORTCUT). Since 0.7.64 (batch L) it says plainly that an offer
     * holds every field centred in it whole, and its Buy names the sites and
     * the tonnes: the founding field of the default world was 35 sites and
     * 449 Mt, about US$180M, which the land office's funding page sizes a
     * bond to when the city is short (to 0.7.98; since 0.7.99, batch W1, a
     * founding asks no iron, and the default world's nearest field lies
     * twelve kilometres out).
     *
     * ...AND AN OIL WELL'S (0.7.62, batch K): the same page on its own
     * resource - an Oil Well is short of an oil site - and the same Buy
     * (Game.bestOffer(LandNeed.deposit(OIL))).
     *
     * ...THE CHEAPEST FIELD (0.7.64, batch L2): the Buy offers what the test
     * player buys (LongPlaytest.ironWhenNeeded()) - the cheapest offer holding
     * the deposit, LandMarket.cheapestWith() - where it offered the most sites
     * a dollar, which on the default world was the 35-site founding field at
     * about US$180M while a one-site field lay further out for a thirtieth of
     * that (to 0.7.98). Its words name the offer, its sites, tonnes and price; short of
     * cash, the land office's funding page, sized to it, as before. The land
     * office still lists every offer.
     */
    void showNoDepositMenu(BuildingsTemplate selected, long quantity,
                                   String menuTitle, EnumSet<BuildingType> categories) {
        ui.keepMenu("showNoDepositMenu", () -> showNoDepositMenu(selected, quantity, menuTitle, categories), pool,
                () -> drawNoDeposit(selected, quantity, menuTitle, categories));
    }

    /** The no-deposit page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. */
    void drawNoDeposit(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories) {
        Kept.scope("showNoDepositMenu", () -> {
            Resource site = Game.siteOf(selected) == null ? Resource.IRON : Game.siteOf(selected);
            // ...counted against its own kind (0.7.91, Game.committedFor()): a land well the land wells, a platform's well the slots;
            // the tonnes its own pool's (0.7.93, Game.remainingFor()): a land well the ground's, the sea's buildings the sea's.
            String[] words = selected.standsAtSea()
                    ? noDepositAtSea(selected.isPlatform(), selected.getName(), quantity, ui.game.sitesFor(selected),
                            ui.game.committedFor(selected), ui.game.remainingFor(selected))
                    : noDepositPage(site, selected.getName(), quantity, ui.game.sitesFor(selected),
                            ui.game.committedFor(selected), ui.game.remainingFor(selected));

            Label title = refusalTitle(words[0]);

            VBox explanation = Kept.scope("why", () -> reportSection("WHY", words[1], words[2], "", words[3], words[4], words[5]));

            Label reserves = monoLabel(words[6]);
            reserves.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-padding: 6 0 0 0;");

            HBox toLand = doorPill("Go to the Land Office", Icons.LAND, Palette.BUILDING, () -> ui.landScreen.showLandMenu());

            Button back = pageButton("Back", () -> handleAllBuildingMenus(menuTitle, categories));

            List<javafx.scene.Node> shown = new ArrayList<>(List.of(title, explanation, reserves));
            // The Build shortcut (0.7.61, star 14): since 0.7.64 the cheapest offer holding the resource, then back to the order.
            LandParcel cheapest = ui.game.bestOffer(Game.LandNeed.deposit(site));
            if (cheapest != null) {
                shown.add(Kept.scope("buy", () -> bestLandButton(cheapest, noDepositWords(cheapest, site), words[7],
                        () -> handleAllBuildingMenus(menuTitle, categories))));
                // ...and whether an iron field pays back here (0.7.101, Jerus's decision B): the test player's own rule.
                if (site == Resource.IRON && !selected.standsAtSea()) {
                    BuildAdvice.Payback field = BuildAdvice.ironPayback(ui.game, cheapest);
                    shown.add(Kept.scope("pays", () -> {
                        Label pays = Kept.label(ironPaybackWords(field));
                        pays.setWrapText(true);
                        pays.setMaxWidth(PAYBACK_LINE);
                        pays.setStyle(wordsAt(10.5, field.pays() ? Palette.TEXT_LABEL : Palette.WARN) + " -fx-padding: 2 0 6 0;");
                        return pays;
                    }));
                }
            }
            shown.add(toLand);
            shown.add(back);
            ui.setPage(shown.toArray(new javafx.scene.Node[0]));
        });
    }

    /**
     * The no-deposit page's words, for iron or oil (0.7.62; pure, so a probe
     * measures them): the title, the WHY section's five lines, the reserve
     * line and the Buy's sub-line.
     */
    static String[] noDepositPage(Resource site, String building, long quantity, long owned, long committed, double left) {
        boolean oil = site == Resource.OIL;
        String word = BuildCard.depositWord(site);
        return new String[] {
            "NO " + word.toUpperCase(java.util.Locale.ROOT) + " DEPOSIT",
            quantity + " x " + building + " needs " + (committed + quantity) + (oil ? " oil site(s)." : " deposit(s)."),
            "The city owns " + owned + ", with " + committed + " already spoken for.",
            oil ? "A well has to stand on ground with oil under it. Sites are" : "A mine has to stand on ground with ore under it. Deposits are",
            oil ? "the world's oil fields, sold whole: an offer holds every" : "the world's iron fields, sold whole: an offer holds every",
            "field centred in it, all its sites and tonnes, in its price.",
            String.format(oil ? "Oil still in the ground: %,.0f tonnes" : "Ore still in the ground: %,.0f tonnes", left),
            oil ? "the cheapest offer holding oil: whole fields, the oil in its price"
                : "the cheapest offer holding iron: whole fields, the ore in its price" };
    }

    /**
     * ...and for the oil at sea (0.7.91; pure, as above): an Offshore
     * Platform with no sea field to take it (Oil.FLOATING_MAX_DEPTH_M deep at most, DW1), or a Platform Well with
     * no free slot - `owned` is Game.sitesFor()'s, the platforms the fields
     * could still take or the slots standing; `left` the offshore pool's
     * tonnes (0.7.93).
     */
    static String[] noDepositAtSea(boolean platform, String building, long quantity, long owned, long committed, double left) {
        return new String[] {
            "NO OIL DEPOSIT",
            platform ? quantity + " x " + building + " needs a sea field with room."
                     : quantity + " x " + building + " needs " + (committed + quantity) + " platform slot(s).",
            platform ? "The city's sea fields could take " + owned + " more, " + committed + " on site."
                     : "The platforms standing hold " + owned + ", " + committed + " spoken for.",
            platform ? "A platform stands on an oil field in the sea, " + String.format("%,.0f", ham.citybuildersim.sectors.Oil.FLOATING_MAX_DEPTH_M) + " m deep"
                     : "A platform's well stands in one of its slots, one a sea",
            platform ? "at most, its wells one a sea site. Sites are the world's"
                     : "site of its field: an Offshore Platform on a sea",
            platform ? "oil fields, sold whole: an offer holds every field in it."
                     : "field the city owns brings its slots with it.",
            String.format("Oil still under the sea: %,.0f tonnes", left),
            "the cheapest offer holding oil: whole fields, the oil in its price" };
    }

    /** The pay-back line's width on the no-deposit page (0.7.101): two of Build's need cards, about as wide as the WHY section's hand-wrapped lines above it. */
    static final double PAYBACK_LINE = 2 * NEED_CARD;

    /**
     * Whether the cheapest iron field pays back here, as the no-deposit page
     * says it under its Buy (0.7.101, Jerus's decision B: "the build advice
     * says when an iron field won't pay back for a small town"): the test
     * player's rule since 0.7.67 (BuildAdvice.ironPayback()) - the mines the
     * city could staff on it, what they would earn a month, and the month's
     * payment that repays its price over Game.BUILD_BOND_YEARS. Pure, so a
     * probe measures it.
     */
    static String ironPaybackWords(BuildAdvice.Payback p) {
        String repays = money(p.payment()) + " a month that repays its price over " + Game.BUILD_BOND_YEARS + " years";
        if (p.pays()) return "It pays back: the " + p.mines() + (p.mines() == 1 ? " mine" : " mines") + " the city could staff"
                + " on it would earn " + money(p.earns()) + " a month, over the " + repays + ".";
        if (p.mines() == 0) return "It would not pay back for a city this size: none of the mines it could staff on it would"
                + " pay yet, against the " + repays + ".";
        return "It would not pay back for a city this size: the " + p.mines() + (p.mines() == 1 ? " mine" : " mines")
                + " it could staff on it would earn " + money(p.earns()) + " a month, under the " + repays + ".";
    }

    /** The no-deposit page's Buy: "Buy the cheapest: East 7 · 1 iron site, 12.8 Mt for US$6.16M" (or oil sites, 0.7.62) - its sites and, since 0.7.64, its tonnes: the whole of every field centred in it; "the cheapest" since 0.7.64 ("the best" was the most sites a dollar). */
    String noDepositWords(LandParcel p, Resource site) {
        Resource r = site == null ? Resource.IRON : site;
        int sites = p.getSites(r);
        String word = BuildCard.depositWord(r);
        return "Buy the cheapest: " + p.where() + " · " + sites + " " + word + (sites == 1 ? " site, " : " sites, ")
                + LandMap.tonnes(p.getAmount(r)) + " for " + usdPrice(mr().shownUsd(p.getPriceUsd()));
    }

    /**
     * The city has the money and the land, and no sea to draw (0.7.59).
     *
     * Its own refusal for the reason the deposit has one: a desalination
     * plant is not short of cash or ground, it is short of a coast, and the
     * only thing that fixes that is an offer that runs out to the sea. The
     * page names the cheapest one standing (Game.bestOffer(LandNeed.coast())),
     * and since 0.7.61 buys it (THE BUILD SHORTCUT), or sends the player to
     * the land office.
     */
    void showNoCoastMenu(BuildingsTemplate selected, long quantity,
                         String menuTitle, EnumSet<BuildingType> categories) {
        ui.keepMenu("showNoCoastMenu", () -> showNoCoastMenu(selected, quantity, menuTitle, categories), pool,
                () -> drawNoCoast(selected, quantity, menuTitle, categories));
    }

    /** The no-coast page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. */
    void drawNoCoast(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories) {
        Kept.scope("showNoCoastMenu", () -> {
            LandParcel coast = ui.game.bestOffer(Game.LandNeed.coast());

            Label title = refusalTitle("NO COAST");

            // ...or a sea terminal's quay (0.7.86): the same refusal, its own why.
            boolean port = ham.citybuildersim.Ports.isPort(selected);
            VBox explanation = Kept.scope("why", () -> reportSection("WHY",
                    quantity + " x " + selected.getName() + (port ? " needs the sea for its quay." : " needs the sea to draw."),
                    "The city owns none: its land is all dry ground, lake and river.",
                    "",
                    port ? "A terminal's berth stands on the coast, and its ships come in" : "A desalination plant stands on the coast and draws seawater, so",
                    port ? "from the open sea. Offers in the land office" : "the fresh water limit does not reach it. Offers in the land office",
                    "that run out to the sea carry some, its square kilometre priced",
                    String.format("at %.0f%% of dry ground's.", LandMarket.SEA_PRICE_SHARE * 100)));

            // ...and (ET5), once the city owns ground on more than one landmass, that the shore is the landmass's own.
            String shore = LandmassView.noCoastParagraph(ui.game.getLandManager().getLandmasses());

            Label cheapest = monoLabel(coast == null
                    ? "No offer standing reaches the sea."
                    : String.format("Cheapest with sea: %s, %s of sea for %s",
                            coast.where(), LandManager.areaWords(LandManager.sqFt(coast.getKm2(CityLand.SEA))),
                            usdPrice(mr().shownUsd(coast.getPriceUsd()))));
            cheapest.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-padding: 6 0 0 0;");

            HBox toLand = doorPill("Go to the Land Office", Icons.LAND, Palette.BUILDING, () -> ui.landScreen.showLandMenu());

            Button back = pageButton("Back", () -> handleAllBuildingMenus(menuTitle, categories));

            List<javafx.scene.Node> shown = new ArrayList<>(List.of(title, explanation));
            if (shore != null) {
                shown.add(Kept.scope("shore", () -> {
                    Label landmasses = Kept.label(shore);
                    landmasses.setWrapText(true);
                    landmasses.setMaxWidth(560);
                    landmasses.setStyle(Palette.words(Palette.SIZE_BODY, Palette.WARN) + " -fx-padding: 6 0 0 0;");
                    return landmasses;
                }));
            }
            shown.add(cheapest);
            // The Build shortcut (0.7.61, star 14): the cheapest offer with sea, then back to the order.
            if (coast != null) {
                shown.add(Kept.scope("buy", () -> bestLandButton(coast, "Buy the cheapest with sea: " + coast.where() + " for "
                                + usdPrice(mr().shownUsd(coast.getPriceUsd())), LandManager.areaWords(LandManager.sqFt(coast.getKm2(CityLand.SEA)))
                                + (port ? " of sea for the quay" : " of sea for the plant to draw"),
                        () -> handleAllBuildingMenus(menuTitle, categories))));
            }
            shown.add(toLand);
            shown.add(back);
            ui.setPage(shown.toArray(new javafx.scene.Node[0]));
        });
    }

    /**
     * The city has the money and the land, and no river with a drop to dam (HY1).
     *
     * Its own refusal for the reason the coast has one: a hydro station is not short of cash or ground, it is
     * short of a river, and the only thing that fixes that is ground with one on it - a drop is read from the
     * banks of a river the city owns (HydroSites), so no loan would help, and the page says so.
     */
    void showNoRiverMenu(BuildingsTemplate selected, long quantity,
                         String menuTitle, EnumSet<BuildingType> categories) {
        ui.keepMenu("showNoRiverMenu", () -> showNoRiverMenu(selected, quantity, menuTitle, categories), pool,
                () -> drawNoRiver(selected, quantity, menuTitle, categories));
    }

    /** The no-river page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. */
    void drawNoRiver(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories) {
        Kept.scope("showNoRiverMenu", () -> {
            BuildCard.Hydro h = BuildCard.hydro(ui.game, selected);
            Label title = refusalTitle("NO RIVER WITH A DROP");

            VBox explanation = Kept.scope("why", () -> reportSection("WHY",
                    quantity + " x " + selected.getName() + " needs a river with a drop on the ground the city owns.",
                    h == null || h.slots() == 0
                            ? "The city owns none: no river it owns falls between banks that rise."
                            : "The city's rivers hold " + formatter.format(h.slots()) + " of them, " + formatter.format(h.free()) + " free.",
                    "",
                    "A drop is read from a river's banks: a dam backs the water up no higher",
                    "than its lower side, so a river needs rising ground on both. A site holds",
                    "as many stations as the river's flow allows, and the ground has to be linked.",
                    "",
                    "This is not a funding problem. A bond would not fix it."));

            HBox toLand = doorPill("Go to the Land Office", Icons.LAND, Palette.BUILDING, () -> ui.landScreen.showLandMenu());

            Button back = pageButton("Back", () -> handleAllBuildingMenus(menuTitle, categories));

            ui.setPage(title, explanation, toLand, back);
        });
    }

    /**
     * The city has the money and the land, and no water to cool a steam plant (PW2).
     *
     * Its own refusal for the reason the river has one: a coal, oil or biomass plant condenses its steam with water drawn
     * from the sea, a lake or a river (BuildingsTemplate.cooling()), and the only thing that fixes a city with none is
     * ground with some on it, so no loan would help, and the page says so.
     */
    void showNoWaterMenu(BuildingsTemplate selected, long quantity,
                         String menuTitle, EnumSet<BuildingType> categories) {
        ui.keepMenu("showNoWaterMenu", () -> showNoWaterMenu(selected, quantity, menuTitle, categories), pool,
                () -> drawNoWater(selected, quantity, menuTitle, categories));
    }

    /** The no-water page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. */
    void drawNoWater(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories) {
        Kept.scope("showNoWaterMenu", () -> {
            Label title = refusalTitle("NO WATER TO COOL IT");

            VBox explanation = Kept.scope("why", () -> reportSection("WHY",
                    quantity + " x " + selected.getName() + " needs water to cool its steam on the ground the city owns.",
                    "The city owns no sea, lake or river.",
                    "",
                    "A steam plant condenses its steam with water drawn from the sea, a",
                    "lake or a river, so it stands only where the city owns some. A diesel",
                    "station, an oil-fired turbine, a wind or a solar farm needs none.",
                    "",
                    "This is not a funding problem. A bond would not fix it."));

            HBox toLand = doorPill("Go to the Land Office", Icons.LAND, Palette.BUILDING, () -> ui.landScreen.showLandMenu());

            Button back = pageButton("Back", () -> handleAllBuildingMenus(menuTitle, categories));

            ui.setPage(title, explanation, toLand, back);
        });
    }

    /**
     * The city has the money and the land, and the model finds no way across the water (ET6).
     *
     * Its own refusal for the reason the river has one: a long bridge is not short of cash or ground, it is short of a
     * crossing - fresh or shallow water all the way from the city's own ground on the far landmass to its own buildable ground
     * on a linked one, no longer than a bridge can be - and the only thing that fixes that is other ground or another landmass,
     * so no loan would help, and the page says so in the survey's own words.
     */
    void showNoBridgeMenu(BuildingsTemplate selected, long quantity,
                          String menuTitle, EnumSet<BuildingType> categories) {
        ui.keepMenu("showNoBridgeMenu", () -> showNoBridgeMenu(selected, quantity, menuTitle, categories), pool,
                () -> drawNoBridge(selected, quantity, menuTitle, categories));
    }

    /** The no-way-across page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. */
    void drawNoBridge(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories) {
        Kept.scope("showNoBridgeMenu", () -> {
            Label title = refusalTitle("NO WAY ACROSS THE WATER");

            VBox explanation = Kept.scope("why", () -> reportSection("WHY",
                    quantity + " x " + selected.getName() + " needs a crossing the model can find.",
                    noBridgeWhy(selected, "No crossing was found."),
                    "",
                    "A bridge runs from ground the city owns across the far landmass's water to flat or",
                    "foothill ground it owns on a landmass it has linked, over fresh water or shallow sea",
                    "(" + BridgeView.shallowWords() + " or less) all the way, and no longer than " + BridgeView.capWords() + ".",
                    "",
                    "This is not a funding problem. A bond would not fix it."));

            HBox toLand = doorPill("Go to the Land Office", Icons.LAND, Palette.BUILDING, () -> ui.landScreen.showLandMenu());

            Button back = pageButton("Back", () -> handleAllBuildingMenus(menuTitle, categories));

            ui.setPage(title, explanation, toLand, back);
        });
    }

    /**
     * Nobody licensed to practise in it.
     *
     * The second refusal of its kind - a mine with no deposit was the first -
     * and the sentence that matters is the last one: this is not a money
     * problem, so the screen must not offer a bond to fix it.
     */
    void showNoLicenceMenu(BuildingsTemplate selected, long quantity,
                                   String menuTitle, EnumSet<BuildingType> categories) {
        ui.keepMenu("showNoLicenceMenu", () -> showNoLicenceMenu(selected, quantity, menuTitle, categories), pool,
                () -> drawNoLicence(selected, quantity, menuTitle, categories));
    }

    /** The no-licence page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. */
    void drawNoLicence(BuildingsTemplate selected, long quantity, String menuTitle, EnumSet<BuildingType> categories) {
        Kept.scope("showNoLicenceMenu", () -> {
            JobType licence = selected.getRequiresLicence();
            double need = ui.game.licencesNeededFor(selected, quantity);
            double have = ui.game.getPopulationManager().spareLicences(licence);
            String what = licence == null ? "licences" : jobLabel(licence);

            Label title = refusalTitle("NOBODY QUALIFIED TO WORK IN IT");

            VBox explanation = Kept.scope("why", () -> reportSection("WHY",
                    quantity + " x " + selected.getName() + " needs "
                            + String.format("%,.0f", Math.ceil(need)) + " " + what
                            + " not already at work.",
                    "The city has " + String.format("%,.0f", Math.floor(have)) + " spare.",
                    "",
                    "A practice opens when it can staff its core and hire the rest.",
                    "Half the licensed posts is the bar - the other half can arrive",
                    "or graduate later.",
                    "",
                    "Two ways to get them: a school that licenses this profession,",
                    "or migration, which brings a few already qualified when the city",
                    "pays over the going rate for them.",
                    "",
                    "This is not a funding problem. A bond would not fix it."));

            HBox toSchools = doorPill("Go to Build · Education", Icons.BUILD, Palette.BUILDING, () -> {
                buildCategory = "Education";
                showBuildMenu();
            });

            Button toPeople = pageButton("Who the city has", () -> ui.peopleScreen.showPopulationInfoMenu());

            Button back = pageButton("Back", () -> handleAllBuildingMenus(menuTitle, categories));

            ui.setPage(title, explanation, toSchools, toPeople, back);
        });
    }

    /** A refusal page's title, kept. */
    private Label refusalTitle(String text) {
        Label title = Kept.label(text);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 10;");
        return title;
    }

    /**
     * The city has the money and nowhere to put the building.
     *
     * Its own separate screen rather than a line on the funding screen, because
     * the two refusals have opposite answers: no cash is solved by borrowing,
     * no land only by annexing, and offering a T-Bill for a land shortage would
     * sell debt that cannot fix the problem. Since 0.7.61 it buys the
     * cheapest bare ground that covers the shortfall (THE BUILD SHORTCUT);
     * its "Buying N costs roughly" line, priced a block at a time, went with
     * the blocks. Its areas in square kilometres since 0.7.64.
     */
    void showNoLandMenu(BuildingsTemplate selected, long quantity,
                                String prevTitle, EnumSet<BuildingType> prevCats) {
        // Kept (KP3): the refusal pages are drawn over last time's nodes on a redraw (a month landing), each in a scope of its own.
        ui.keepMenu("showNoLandMenu", () -> showNoLandMenu(selected, quantity, prevTitle, prevCats), pool,
                () -> drawNoLand(selected, quantity, prevTitle, prevCats));
    }

    /** The no-land page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs. */
    void drawNoLand(BuildingsTemplate selected, long quantity, String prevTitle, EnumSet<BuildingType> prevCats) {
        Kept.scope("showNoLandMenu", () -> {
            LandManager land = ui.game.getLandManager();
            double needed = ui.game.landNeededFor(selected, quantity);
            // A sea terminal ordered for an island no port links takes that island's own room, not the linked pool's (ET5): its figure,
            // and none of the island lines below, which would point the player back at the very terminal that was refused.
            Landmasses lms = land.getLandmasses();
            boolean islandPort = ui.game.isIslandPortOrder(selected);
            double have = islandPort ? ui.game.freeGroundFor(selected) : land.getAvailableSqFt();
            double short_ = Math.max(needed - have, 0);

            Label warning = Kept.label("NOT ENOUGH LAND");
            warning.setStyle("-fx-text-fill: " + Palette.BAD + "; -fx-font-weight: bold; -fx-font-size: 14px;");

            Label details = Kept.label(String.format(
                    "%,d x %s needs %s%n"
                            + "The city has %s free%n"
                            + "Short by %s",
                    quantity, selected.getName(), LandManager.areaWords(needed),
                    LandManager.areaWords(have), LandManager.areaWords(short_)));

            HBox toLand = doorPill("Go to the Land Office", Icons.LAND, Palette.BUILDING, () -> ui.landScreen.showLandMenu());

            Button back = pageButton("Back", () -> handleAllBuildingMenus(prevTitle, prevCats));

            List<javafx.scene.Node> shown = new ArrayList<>(List.of(warning, details));
            // The ground the city owns that no port links (ET5): free, and no room for this, with the door to the port that would link it.
            // ...and (FB13, AL1-W) where the rule would link the island the Build tab's card names by a bridge, the line that says so and its door.
            BuildAdvice.Link advice = islandPort ? null : BuildAdvice.linkShown(ui.game);
            List<String> islands = islandPort ? List.of() : LandmassView.noLandLines(land, advice);
            for (int i = 0; i < islands.size(); i++) {
                String line = islands.get(i);
                shown.add(Kept.scope("island " + i, () -> {
                    Label island = Kept.label(line);
                    island.setWrapText(true);
                    island.setMaxWidth(560);
                    island.setStyle(Palette.words(Palette.SIZE_BODY, Palette.WARN));
                    return island;
                }));
            }
            if (!islands.isEmpty()) {
                // ...to the first of them with shore the city owns: a terminal can stand on no other (the Land office's door below is theirs).
                int first = -1;
                for (int id : lms.unlinkedIds()) {
                    if (lms.shorePlots(id) > 0) {
                        first = id;
                        break;
                    }
                }
                int at = first;
                if (at >= 0) shown.add(Kept.scope("port door", () -> doorPill(LandmassView.PORT_DOOR, Icons.BUILD, Palette.BUILDING, () -> openPortCardFor(at))));
                if (advice != null && advice.bridge() != null) {
                    shown.add(Kept.scope("bridge door", () -> doorPill(LandmassView.BRIDGE_DOOR, Icons.BUILD, Palette.BUILDING, () -> openBridgeCardFor(advice.landmass(), advice))));
                }
            }
            // The Build shortcut (0.7.61, star 14): the cheapest bare ground that covers the shortfall - back to the
            // order once it is covered, this page again (its next best) while it is not. Not for a terminal on an unlinked island (ET5):
            // the shelf's offers are measured on the linked ground and the island's room is its own, so a purchase here could not
            // cover the shortfall and the page would send the player back to the menus with the order refused again; its ground is the Land office's.
            if (islandPort) {
                shown.add(Kept.scope("own", () -> {
                    Label own = Kept.label("This terminal is for the island you chose, and only ground bought on that island is room for it: the Land office has it.");
                    own.setWrapText(true);
                    own.setMaxWidth(560);
                    own.setStyle(Palette.words(Palette.SIZE_BODY, Palette.WARN));
                    return own;
                }));
            }
            LandParcel best = islandPort ? null : ui.game.bestOffer(Game.LandNeed.shortfall(short_));
            if (best != null) {
                shown.add(Kept.scope("buy", () -> bestLandButton(best, noLandWords(best), noLandSub(best, short_), () -> {
                    if (ui.game.landNeededFor(selected, quantity) <= ui.game.getLandManager().getAvailableSqFt()) {
                        handleAllBuildingMenus(prevTitle, prevCats);
                    } else {
                        showNoLandMenu(selected, quantity, prevTitle, prevCats);
                    }
                })));
            }
            shown.add(toLand);
            shown.add(back);
            ui.setPage(shown.toArray(new javafx.scene.Node[0]));
        });
    }

    /** A button on a refusal page, kept: the one the last draw made, its words set and its action set at every draw. */
    private Button pageButton(String text, Runnable go) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText(text);
        Kept.give(b.onActionProperty(), e -> go.run());
        return b;
    }

    /** The no-land page's Buy: "Buy the best: 3.4 km² for US$12.1M" (spec-land 2.8). */
    String noLandWords(LandParcel p) {
        return "Buy the best: " + LandMap.area(p.getKm2()) + " for " + usdPrice(mr().shownUsd(p.getPriceUsd()));
    }

    /** ...and what it is: bare ground that covers the shortfall, the ore left to the deposit's own page (batch J1c) - or, with no bare offer big enough, the best value, and buy again. */
    static String noLandSub(LandParcel p, double shortSqFt) {
        // An offer with ground across the water covers only by what of it is room (ET5), as the search that chose it counted.
        double covers = p.getUnlinkedDryKm2() > 0 ? LandMarket.buildableSqFt(p) : p.getSizeSqFt();
        return covers >= shortSqFt && LandMarket.bareGround(p)
                ? p.where() + ", bare ground with no ore to pay for, covers the " + LandManager.areaWords(shortSqFt) + " short"
                : p.where() + ", the best value: no bare offer covers it all, so buy again after";
    }

    /* =====================================================================
       ONE FUNDING PAGE FOR THE RUN (0.7.40)

       Jerus, playing 0.7.39: "when you click build all and you dont have
       the credit it just builds one not all", and "when you buy land on
       credit a new issuance screen appears, but when you buy buildings on
       credit its still the old one."

       Both were the old page. Every Build press - a card's, the order bar's
       and Enter's (buildPending()), "Build all three" (orderAll()) and a
       suggestion's - placed its orders one at a time, and the first the
       cash could not cover opened INSUFFICIENT FUNDS with a loan sized for
       that order alone; the loan built it and went back to the page, and
       the rest of the run never happened.

       A RUN IS FUNDED WHOLE NOW. A press hands placeRun() the displayed
       offer. The offer gives the orders that pass the checks money cannot
       fix and their total invoice, with each row priced after the earlier
       rows. If cash falls short, the funding page comes first, in the land
       office's shape (LandScreen.showLandFunding()):
       "Build › Funding", the run's price against the cash as a bar with
       what it is short by, and the two offers as cards side by side - the
       Game.BUILD_BOND_YEARS bond first, then the Game.BUILD_NOTE_MONTHS
       note, the old page's offers and calls, each on the gap and each
       button saying the run. The model validates the displayed terms before
       issuing the loan or charging the accepted orders. A change calls for
       confirmation of the replacement offer. An order the city refuses on
       the way shows its own page; a run that will stop at an order short of
       ore, licences or ground is funded only up to the order before it, and
       this page says so - the city is never sold a loan for a building it
       has nowhere to put. If an order still comes up
       short of money after the loan - which the exact invoice should make
       impossible - a card in the same frame says what was built and what
       was not, and never offers a second loan (showBuildFellShort()). An
       order not placed stays on its card.

       SINCE CD2 THE OFFERS ARE AUCTIONS (slice 9, spec-city-debt.md 4.5,
       D30): each card is the auction's preview for the cash the run is short
       of, at the cap automatic building holds (AutoBuilder.getCap()) until
       the player moves the chips on this page - the page's own, which change
       nothing else. A preview whose bids do not reach the gap says so on its
       card (Pieces.coverCash(), its button off: a run is placed on money that
       is there) and under the offers (shortAnswers()): raise the cap or Fill
       it, and both offers are quoted again; or borrow nothing. Automatic
       building's third answer, keeping the ask open, is its own - AutoBuilder
       opens an ask only for the orders it places - so a run the player
       places is paid for now or not placed, and the page says so.
       ===================================================================== */

    /** Where a run came from: the page to come back to, and whether its orders are that page's cards - each taken off its card once placed, the rest left on theirs. */
    record RunFrom(String title, EnumSet<BuildingType> categories, boolean cards) { }

    /** One order as a run of one. */
    static java.util.LinkedHashMap<BuildingsTemplate, Long> runOf(BuildingsTemplate t, long n) {
        java.util.LinkedHashMap<BuildingsTemplate, Long> run = new java.util.LinkedHashMap<>();
        run.put(t, n);
        return run;
    }

    /** The first `n` orders of a run. */
    static java.util.LinkedHashMap<BuildingsTemplate, Long> firstOf(java.util.Map<BuildingsTemplate, Long> run, int n) {
        java.util.LinkedHashMap<BuildingsTemplate, Long> part = new java.util.LinkedHashMap<>();
        for (java.util.Map.Entry<BuildingsTemplate, Long> e : run.entrySet()) {
            if (part.size() >= n) break;
            part.put(e.getKey(), e.getValue());
        }
        return part;
    }

    /** A run's orders in words, the order bar's way: "5 × Walk-in Clinic + 3 × Paved Road". */
    static String runNames(java.util.Map<BuildingsTemplate, Long> run) {
        StringBuilder names = new StringBuilder();
        for (java.util.Map.Entry<BuildingsTemplate, Long> e : run.entrySet()) {
            if (names.length() > 0) names.append(" + ");
            names.append(formatter.format(e.getValue())).append(" × ").append(e.getKey().getName());
        }
        return names.toString();
    }

    /** Price an unquoted run and redraw the originating menu on success. */
    boolean placeRun(java.util.Map<BuildingsTemplate, Long> run, RunFrom from) {
        return placeRun(run, from, () -> handleAllBuildingMenus(from.title(), from.categories()));
    }

    /** Price an unquoted run with a caller-supplied redraw on success. */
    boolean placeRun(java.util.Map<BuildingsTemplate, Long> run, RunFrom from, Runnable then) {
        return placeRun(ui.game.quoteBuildRun(run), from, then);
    }

    private boolean placeRun(Game.BuildRun offer, RunFrom from) {
        return placeRun(offer, from, () -> handleAllBuildingMenus(from.title(), from.categories()));
    }

    /** Submit the displayed offer. Run the supplied redraw after every row succeeds. */
    boolean placeRun(Game.BuildRun offer, RunFrom from, Runnable then) {
        if (offer.requested().isEmpty()) return false;
        startFunding();
        return goAhead(from, null, then, () -> placeInTurn(offer, from, null, null));
    }

    /**
     * Show the outcome of placing the offer. A replacement requires renewed
     * consent. The first refusal has its own page. A cash shortfall opens the
     * funding page, or the fell-short card if a loan has already been issued.
     * The overdraft can wrap the placement callback alone so the outcome is
     * drawn after the normal cash rules are restored.
     *
     * @param paper the name of the issued loan, or null when no loan was issued
     */
    private boolean goAhead(RunFrom from, String paper, Runnable then, java.util.function.Supplier<Placed> placing) {
        Placed p = placing.get();
        if (p == null) {
            handleAllBuildingMenus(from.title(), from.categories());
            return false;
        }
        if (p.replacement() != null) {
            showChangedRun(p.replacement(), from, then);
            return false;
        }
        if (!p.built().isEmpty()) ui.sound.play(Sound.Effect.PLACED);    // (SND1) an order placed, or a run's first ones before a refusal
        if (p.stop() == Game.BuildResult.SUCCESS) {
            then.run();
            return true;
        }
        BuildingsTemplate t = p.left().keySet().iterator().next();
        long n = p.left().get(t);
        switch (p.stop()) {
            case NO_LAND    -> showNoLandMenu(t, n, from.title(), from.categories());
            case NO_DEPOSIT -> showNoDepositMenu(t, n, from.title(), from.categories());
            case NO_COAST   -> showNoCoastMenu(t, n, from.title(), from.categories());
            case NO_RIVER   -> showNoRiverMenu(t, n, from.title(), from.categories());
            case NO_WATER   -> showNoWaterMenu(t, n, from.title(), from.categories());
            case NO_BRIDGE  -> showNoBridgeMenu(t, n, from.title(), from.categories());
            case NO_LICENCE -> showNoLicenceMenu(t, n, from.title(), from.categories());
            case NOT_KNOWN, FAILED -> handleAllBuildingMenus(from.title(), from.categories());
            default -> {
                if (paper == null) showBuildFunding(p.left(), from);
                else showBuildFellShort(p.built(), p.left(), from, paper);
            }
        }
        return false;
    }

    /** What placing the offer did, including any replacement terms and whether funding was issued. */
    record Placed(java.util.LinkedHashMap<BuildingsTemplate, Long> built,
                  java.util.LinkedHashMap<BuildingsTemplate, Long> left, Game.BuildResult stop,
                  Game.BuildRun replacement, boolean issued) { }

    /** Price and place an unquoted run for the build screen probe. */
    Placed placeInTurn(java.util.Map<BuildingsTemplate, Long> run, RunFrom from) {
        return placeInTurn(ui.game.quoteBuildRun(run), from, null, null);
    }

    /** Ask the model to settle the offer, then record each receipt and clear its card quantity. */
    private Placed placeInTurn(Game.BuildRun offer, RunFrom from, GapFunding.Quote funding, Auction.Cap cap) {
        Game.BuildRunResult result = ui.game.placeBuildRun(Kept.press(), offer, funding, cap);
        if (result == null) return null;
        var built = firstOf(offer.requested(), result.placed());
        var left = new java.util.LinkedHashMap<>(offer.requested());
        int serial = ui.game.getReceiptSerial() - result.placed();
        for (BuildingsTemplate t : built.keySet()) {
            Game.BuildQuote quote = offer.rows().get(t);
            noteReceipt(++serial, ui.game.getBuildingManager().getName(t), built.get(t), quote.total, quote);
            if (from.cards()) orderQty.remove(t.getName());
            left.remove(t);
        }
        return new Placed(built, left, result.stop(), result.replacement(), result.issued());
    }

    /**
     * What the funding page says about a run, worked out without drawing it
     * (a probe reads it): the orders that can go ahead, their invoice and
     * the gap, the summary's line, what the treasury holds and the bar's
     * part for it, the gap in money, the offers' button, and - when the run
     * stops at an order the city would refuse - which and why.
     */
    record RunWords(java.util.LinkedHashMap<BuildingsTemplate, Long> funded, double invoice, double gap,
                    String priceLine, String heldWords, double held, String shortBy, String button, String stops) { }

    RunWords runWords(java.util.Map<BuildingsTemplate, Long> run) {
        return runWords(ui.game.quoteBuildRun(run));
    }

    private RunWords runWords(Game.BuildRun offer) {
        Game g = ui.game;
        var run = offer.requested();
        int ahead = offer.ready();
        java.util.LinkedHashMap<BuildingsTemplate, Long> funded = firstOf(run, ahead);
        double invoice = offer.readyInvoice();
        double gap = funded.isEmpty() ? 0 : Math.max(0, invoice - g.getCash());
        double cash = g.getCash();
        // "Build 5 · $X" for one order, "Build 3 orders · $X" for several: the run, at its invoice.
        boolean singleOrder = funded.size() == 1;
        long count = singleOrder ? funded.values().iterator().next() : funded.size();
        String price = paid(invoice, count);
        String button = "Build " + (singleOrder ? formatter.format(count) : count + " orders") + " · " + price;
        String stops = null;
        if (ahead < run.size()) {
            java.util.Map.Entry<BuildingsTemplate, Long> at = null;
            int i = 0;
            for (java.util.Map.Entry<BuildingsTemplate, Long> e : run.entrySet()) {
                if (i++ == ahead) { at = e; break; }
            }
            String why = switch (offer.stop()) {
                case NO_DEPOSIT -> "no " + BuildCard.depositWord(Game.siteOf(at.getKey())) + " deposit is free for it";
                case NO_COAST   -> noCoastWhy(at.getKey(), "the city owns no sea for it");
                case NO_RIVER   -> "the city owns no river with a drop for it";
                case NO_WATER   -> "the city owns no water to cool it";
                case NO_BRIDGE  -> noBridgeWhy(at.getKey(), "the city has no way across the water for it");
                case NO_LICENCE -> "nobody is licensed to work in it";
                default         -> "not enough ground is free for it";
            };
            stops = "Then " + formatter.format(at.getValue()) + " × " + at.getKey().getName() + " cannot go ahead - "
                    + why + " - so the run stops there: this borrows only for the "
                    + (ahead == 1 ? "order" : ahead + " orders") + " before it.";
        }
        return new RunWords(funded, invoice, gap, runNames(funded) + " · " + price + " all in",
                cash < 0 ? "the treasury is overdrawn by " + money(g.cashShortfall()) : "the treasury holds " + money(cash),
                Math.max(0, Math.min(cash, invoice)), unitPrice(gap), button, stops);
    }

    /** One loan the funding page offers, worded - what Pieces.offerCard() draws, as the land office's Offer is: its name, quote, rate's words and colour, ending, button; what booking it does to the model (a probe runs it); and what the button does - books it, then places the run. */
    record RunOffer(String name, DebtQuote quote, String rate, String tone, String ending, Pieces.Press action,
                    Runnable issue, GapFunding.Way way, int term) { }

    /**
     * The two offers, the old page's on the run's gap: the bond first -
     * what the page recommends, since a building outlives either loan and
     * the matching principle pays for a long-lived asset with long-lived
     * debt - then the bill, for a gap the next months' revenue will cover.
     * Each is the auction's preview at fundingCap() and at the term its
     * card's dropdown names (fundBondYears, fundBillMonths: today's 20
     * years and 6 months until the player picks another, UX16), quoted and
     * booked through GapFunding, and each button books exactly its quote
     * (the call quotes it again, at the same cap, identically), then
     * places the whole run.
     */
    List<RunOffer> runOffers(java.util.Map<BuildingsTemplate, Long> run, RunFrom from) {
        return runOffers(ui.game.quoteBuildRun(run), from);
    }

    private List<RunOffer> runOffers(Game.BuildRun offer, RunFrom from) {
        Game g = ui.game;
        RunWords w = runWords(offer);
        double gap = w.gap();
        // Each offer is the auction's preview at the cap the page is set to (CD2, D30): automatic building's, until the chips on this page move it.
        Auction.Cap cap = fundingCap();
        GapFunding.Quote bondQ = GapFunding.paper(g, GapFunding.Way.BOND, gap, fundBondYears, cap);
        GapFunding.Quote noteQ = GapFunding.paper(g, GapFunding.Way.BILL, gap, fundBillMonths, cap);
        DebtQuote bond = bondQ.paper(), note = noteQ.paper();
        String bondName = GapFunding.name(GapFunding.Way.BOND, fundBondYears), noteName = GapFunding.name(GapFunding.Way.BILL, fundBillMonths);
        List<RunOffer> out = new ArrayList<>();
        out.add(new RunOffer(bondName, bond,
                pct2(bond.marketRate()) + " yield  ·  " + pct2(bond.couponRate()) + " coupon  ·  " + money(bondQ.monthly()) + " a month",
                rateColour(bond, g.getDebtManager()),
                String.format("Paid over %d years: the coupon every month, then the whole %s at the end.",
                        bond.duration(), money(bond.faceValue())),
                new Pieces.Press(Pieces.Look.GO, w.button(), "issues the " + bondName + ", then builds"),
                () -> fundRun(offer, from, bondQ, cap), GapFunding.Way.BOND, fundBondYears));
        out.add(new RunOffer(noteName, note,
                pct2(note.marketRate()) + " a year, taken as a discount  ·  " + money(noteQ.monthly()) + " a month, paid when it falls due",
                rateColour(note, g.getDebtManager()),
                String.format(g.getRollover().getMode() == Rollover.Mode.MANUAL
                                ? "Falls due in %d months: the whole %s at once, out of the treasury."
                                : "Falls due in %d months: the whole %s at once, refinanced then by the treasury's rollover.",
                        note.duration(), money(note.faceValue())),
                new Pieces.Press(Pieces.Look.GO, w.button(), "issues the " + noteName + ", then builds"),
                () -> fundRun(offer, from, noteQ, cap), GapFunding.Way.BILL, fundBillMonths));
        return out;
    }

    private void fundRun(Game.BuildRun offer, RunFrom from, GapFunding.Quote quoted, Auction.Cap cap) {
        Placed result = placeInTurn(offer, from, quoted, cap);
        if (result == null) {
            showBuildFunding(new java.util.LinkedHashMap<>(offer.requested()), from);
            return;
        }
        if (result.issued()) ui.sound.play(Sound.Effect.BOND);
        String paper = result.issued() ? GapFunding.name(quoted.way(), quoted.term()) : null;
        goAhead(from, paper, () -> handleAllBuildingMenus(from.title(), from.categories()), () -> result);
    }

    /** The overdraft the funding page offers as its third card (UX16): what the run adds to it, the room left under the central bank's ceiling, its rate and a month's cost, from the model. */
    GapFunding.Quote runOverdraft(java.util.Map<BuildingsTemplate, Long> run) {
        return GapFunding.overdraft(ui.game, runWords(run).invoice());
    }

    /**
     * The run placed on the overdraft (UX16): only the placing goes inside the allowance (Game.onTheOverdraft(), as far under as the card's
     * invoice takes the cash and no further), and the page it then
     * draws - the run's pages, the refusals and the fell-short card - outside it. Nothing is issued, so the overdraft is drawn at the
     * month's turn, as every overdraft is.
     */
    boolean placeOnOverdraft(java.util.Map<BuildingsTemplate, Long> run, RunFrom from) {
        Game.BuildRun offer = ui.game.quoteBuildRun(run);
        return placeOnOverdraft(offer, from, GapFunding.overdraft(ui.game, offer.readyInvoice()));
    }

    private boolean placeOnOverdraft(Game.BuildRun offer, RunFrom from, GapFunding.Quote quoted) {
        Placed placed = placeInTurn(offer, from, quoted, null);
        if (placed == null) {
            showBuildFunding(new java.util.LinkedHashMap<>(offer.requested()), from);
            return false;
        }
        return goAhead(from, null, () -> handleAllBuildingMenus(from.title(), from.categories()),
                () -> placed);
    }

    /** What "Only what the cash covers" says (UX16): "Build 3 of 5 · $X, nothing borrowed" for one order, "Build 2 orders · $X, nothing borrowed" for several; null when the cash covers none of the run. */
    String coveredWords(java.util.Map<BuildingsTemplate, Long> run, java.util.Map<BuildingsTemplate, Long> covered) {
        if (covered.isEmpty()) return null;
        String what;
        if (covered.size() == 1) {
            java.util.Map.Entry<BuildingsTemplate, Long> e = covered.entrySet().iterator().next();
            long asked = run.getOrDefault(e.getKey(), e.getValue());
            what = e.getValue() < asked ? formatter.format(e.getValue()) + " of " + formatter.format(asked) : formatter.format(e.getValue());
        } else {
            what = covered.size() + " orders";
        }
        return "Build " + what + " · " + money(ui.game.buildRunInvoice(covered)) + ", nothing borrowed";
    }

    /**
     * The run cut to what the cash covers, placed with nothing borrowed (UX16): what the cash does not cover stays where it was ordered
     * from - the other orders on their cards, and what is left of a cut order put back on its card.
     */
    boolean placeCovered(java.util.Map<BuildingsTemplate, Long> run, java.util.Map<BuildingsTemplate, Long> covered, RunFrom from) {
        return placeCovered(run, ui.game.quoteBuildRun(covered), from);
    }

    private boolean placeCovered(java.util.Map<BuildingsTemplate, Long> run, Game.BuildRun covered, RunFrom from) {
        Placed placed = placeInTurn(covered, from, null, null);
        if (placed == null) {
            showBuildFunding(new java.util.LinkedHashMap<>(run), from);
            return false;
        }
        return goAhead(from, null, () -> {
            if (from.cards()) {
                for (java.util.Map.Entry<BuildingsTemplate, Long> e : covered.requested().entrySet()) {
                    long left = run.getOrDefault(e.getKey(), e.getValue()) - e.getValue();
                    if (left > 0) orderQty.put(e.getKey().getName(), left);
                }
            }
            handleAllBuildingMenus(from.title(), from.categories());
        }, () -> placed);
    }

    /** The funding page drawn again as it stands, for the term dropdowns as for the cap chips (nothing while no page has been drawn). */
    private void fundAgain() {
        if (fundingAgain != null) fundingAgain.run();
    }

    /**
     * The term dropdown on a paper card (UX16): the card's terms (GapFunding.terms()) in the bill's months or the bond's years, the one
     * quoted lit. A press on it unfolds or folds its row, a press on a term quotes the card at it; both draw the page again through
     * fundingAgain, and which is unfolded and which terms are picked are the screen's (fundTermOpen, fundBillMonths, fundBondYears).
     */
    private javafx.scene.Node termPicker(RunOffer o) {
        GapFunding.Way way = o.way();
        int[] terms = GapFunding.terms(way);
        String[] names = new String[terms.length];
        int picked = 0;
        for (int i = 0; i < terms.length; i++) {
            names[i] = terms[i] + (way == GapFunding.Way.BILL ? " months" : " years");
            if (terms[i] == o.term()) picked = i;
        }
        boolean open = fundTermOpen == way;
        return termDropdown(names, picked, open, () -> {
            fundTermOpen = open ? null : way;
            fundAgain();
        }, i -> {
            if (way == GapFunding.Way.BILL) fundBillMonths = terms[i];
            else fundBondYears = terms[i];
            fundTermOpen = null;
            fundAgain();
        });
    }

    /** The funding page's overdraft card (UX16): what the run adds to it, the room left under the central bank's ceiling, its rate and a month's cost, and its button - the run on the overdraft, or why it cannot go. */
    private VBox overdraftCard(Game.BuildRun offer, RunFrom from, RunWords w, GapFunding.Quote q) {
        boolean covers = q.covers();
        Pieces.Press press = covers ? new Pieces.Press(Pieces.Look.GO, w.button(), "builds on the overdraft")
                : q.room() > 0 ? new Pieces.Press(Pieces.Look.HELD, "Short of room by " + money(q.gap() - q.room()),
                        "the central bank's ceiling leaves " + money(q.room()))
                : new Pieces.Press(Pieces.Look.HELD, "The central bank advances no more", "its ceiling is reached");
        Pieces.ActionButton go = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL, press,
                covers ? () -> placeOnOverdraft(offer, from, q) : null);
        List<String[]> lines = List.of(
                new String[] {"Adds to the overdraft", money(q.gap()), Palette.TEXT_BODY},
                new String[] {"Room left under the central bank's ceiling", money(q.room()), covers ? Palette.TEXT_BODY : Palette.BAD});
        return figuresCard("The overdraft", OVERDRAFT_INFO, pct2(q.rate()) + " a year, the policy rate  ·  " + money(q.monthly()) + " a month",
                Palette.TEXT_BODY, lines, "No term and nothing issued: it stays on the treasury's overdraft until the treasury's cash repays it.", go);
    }

    /** The overdraft card's (i) on the funding page (UX16). */
    static final String OVERDRAFT_INFO = "The central bank's advance: the order is paid past the cash, and the treasury's overdraft is "
            + "advanced at the month's turn at the policy rate, until its cash repays it.";

    /** The cap block's (i) on the funding page (CD2, D30). */
    static final String FUND_CAP_INFO = "The previews above are the auction for the cash this run is short of, at the "
            + "highest yield you will take: automatic building's cap until you move it here, and moving it here changes "
            + "nothing else. Fair plus a point is the default, a yield you name, or Fill it, which names none. The sale "
            + "clears at one yield, the lowest at which the bids cover it, so the limit only costs anything if the bids "
            + "need it. If they do not cover the cash at your limit the offer sells only what was bid, and a run is "
            + "placed on money that is there: that offer cannot be booked. Raise the cap or choose Fill it, and both "
            + "offers are quoted again; or borrow nothing.";

    /**
     * What the funding page says under a preview that does not cover, apart
     * from the nodes (a probe reads it): {the heading, one sentence for each
     * offer that is short, then what can be done}. Empty where every preview
     * covers. The figures are the quote's own: what the bids reach
     * (cashReceived), what the run needs (requested), the highest yield
     * the sale was held to (auction().ceiling()) and whether Fill it was on.
     */
    static List<String> shortWords(List<RunOffer> loans) {
        List<String> w = new ArrayList<>();
        boolean allFilled = true;
        for (RunOffer o : loans) {
            DebtQuote q = o.quote();
            if (!q.isShort()) continue;
            Auction.Result r = q.auction();
            allFilled &= r.cap().fill();
            String atCap = r.cap().mode() == Auction.Mode.YIELD ? CapSetting.words(r.cap())
                    : CapSetting.words(r.cap()) + ", " + String.format("%.3f%%", r.ceiling() * 100) + " at most";
            w.add(String.format(r.cap().fill()
                    ? "The %1$s: even with Fill it the bids reach only %2$s of the %3$s the run is short of - no bidder's rule takes more at any yield."
                    : "The %1$s: the bids reach only %2$s of the %3$s the run is short of, at the highest yield you will take (%4$s).",
                    o.name(), Money.money(q.cashReceived()), Money.money(q.requested()), atCap));
        }
        if (w.isEmpty()) return w;
        w.add(0, "THIS SALE WOULD NOT COVER THE RUN");
        w.add(allFilled
                ? "Fill it is on and still short, so the money is not there at any yield: build less, or borrow nothing "
                        + "and press Cancel."
                : "Raise the highest yield or choose Fill it below and both offers are quoted again at it; or borrow "
                        + "nothing and press Cancel. A short offer cannot be booked, because the run is placed on money "
                        + "that is there. Automatic building, with nobody at the button, keeps a short ask open and "
                        + "offers it again each month; a run you place yourself is paid for now or not placed.");
        return w;
    }

    /**
     * The funding card's answers to a short preview (CD2, D30, §4.5): the red
     * words (shortWords()) and the cap chips, which quote both offers again at
     * the cap they name. "Keep the ask open" is automatic building's own
     * (AutoBuilder opens an ask only for its orders; it has no entry for a
     * player's run), so it is said, not offered. Once the player has moved the
     * chips the block stays, so they can move them back. Null where every
     * preview covers and the chips are untouched.
     */
    javafx.scene.Node shortAnswers(List<RunOffer> loans) {
        List<String> w = shortWords(loans);
        if (w.isEmpty() && fundCap == null) return null;
        // Kept (KP3): the red lines (or the one quiet line) and the chips are a scope each; the chips' nodes are the cap block's own.
        VBox box = Kept.column(8);
        boolean red = !w.isEmpty();
        if (red) {
            box.getChildren().addAll(Kept.scope("red", () -> {
                List<javafx.scene.Node> lines = new ArrayList<>();
                Label head = Kept.label(w.get(0));
                head.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.BAD_TEXT));
                lines.add(head);
                for (int i = 1; i < w.size(); i++) {
                    Label line = Kept.label(w.get(i));
                    line.setWrapText(true);
                    line.setMinWidth(0);
                    line.setStyle(Palette.words(i == w.size() - 1 ? Palette.SIZE_LABEL : Palette.SIZE_BODY,
                            i == w.size() - 1 ? Palette.BAD_SOFT : Palette.BAD_TEXT));
                    lines.add(line);
                }
                return lines;
            }));
        } else {
            box.getChildren().add(Kept.scope("quoted", () -> {
                Label line = Kept.label("Quoted at the highest yield you set here, not automatic building's ("
                        + CapSetting.words(ui.game.getAutoBuilder().getCap()) + ").");
                line.setWrapText(true);
                line.setMinWidth(0);
                line.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                return line;
            }));
        }
        double fair = autoFair();
        for (RunOffer o : loans) {
            Auction.Result r = o.quote().auction();
            if (o.way() == GapFunding.Way.BOND && r != null && !r.isEmpty()) fair = r.ask().fair();
        }
        final double fairNow = fair;
        box.getChildren().addAll(Kept.scope("cap", () -> fundChips.controls("THE HIGHEST YIELD YOU WILL TAKE", FUND_CAP_INFO, fairNow, false)));
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle(FinancesScreen.cardStyle(red ? Palette.BAD : Palette.EDGE));
        return box;
    }

    /** The run's pages' head: "Build › Funding", the title a way back to the page the run came from, and "‹ <that page>" at the right - the land office's head() on Build. */
    HBox runHead(String sub, RunFrom from) {
        String back = from.title() == null ? BuildAdvice.OVERVIEW : from.title();
        Label title = ui.pageTitle("Build");
        title.setStyle(title.getStyle() + " -fx-cursor: hand;");
        Kept.give(title.onMouseClickedProperty(), e -> handleAllBuildingMenus(from.title(), from.categories()));
        Label sep = Kept.label("›");
        sep.setStyle(Palette.words(Palette.SIZE_TITLE, Palette.TEXT_MUTED) + " -fx-padding: 8 0 2 0;");
        Label where = Kept.label(sub);
        where.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0;");
        HBox titled = Kept.row(10, title, sep, where);
        titled.setAlignment(Pos.CENTER_LEFT);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox head = Kept.row(Palette.GAP_LOOSE, titled, gap,
                stepChip("‹ " + back, () -> handleAllBuildingMenus(from.title(), from.categories()), true));
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMaxWidth(Double.MAX_VALUE);
        head.setStyle("-fx-padding: 0 0 4 0;");
        return head;
    }

    static String purchaseWords(Good good, Markets.Draw draw) {
        return good.name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ') + " "
                + formatter.format(draw.local()) + " local, " + formatter.format(draw.imported()) + " imported";
    }

    private void showChangedRun(Game.BuildRun replacement, RunFrom from, Runnable then) {
        ui.keepMenu("showChangedBuildRun", () -> showChangedRun(replacement, from, then), pool, () -> {
            VBox page = widePage();
            page.getChildren().add(runHead("The order changed", from));
            Label summary = Kept.label(runNames(replacement.requested()) + " · " + money(replacement.total()) + " all in");
            summary.setWrapText(true);
            page.getChildren().add(summary);
            for (var row : replacement.rows().entrySet()) {
                BuildingsTemplate template = row.getKey();
                Game.BuildQuote quote = row.getValue();
                String pieces = template.getEquipment().stream().filter(piece -> !quote.fitout().comesWith(piece.getId()))
                        .map(Equipment::getName).collect(java.util.stream.Collectors.joining(", "));
                List<String> deliveries = new ArrayList<>();
                quote.plan().purchases().forEach((good, draw) -> deliveries.add(purchaseWords(good, draw)));
                if (quote.bitumenNeeded > 0) deliveries.add(purchaseWords(Good.BITUMEN,
                        new Markets.Draw(quote.bitumenNeeded, quote.bitumenFromRefiners, quote.bitumenImported, quote.bitumenLocalCost, quote.bitumenImportCost)));
                if (quote.unitsBeyondYard() > 0) deliveries.add("Allowance · " + purchaseWords(Good.MATERIALS,
                        new Markets.Draw(quote.unitsBeyondYard(), quote.materialsFromPlant, quote.materialsImported, quote.plantCost, quote.importCost)));
                Label details = Kept.label(template.getName() + " · " + money(quote.total)
                        + (pieces.isEmpty() ? "" : " · Without " + pieces)
                        + (quote.prepCost > 0 ? " · Site preparation " + money(quote.prepCost) : "")
                        + (deliveries.isEmpty() ? "" : "\n" + String.join(" · ", deliveries)));
                details.setWrapText(true);
                page.getChildren().add(details);
            }
            double[] needs = replacement.needs();
            String jobs = java.util.Arrays.stream(JobType.values())
                    .filter(job -> needs[job.ordinal()] != 0)
                    .map(job -> jobChangeWords(job, Math.round(needs[job.ordinal()])))
                    .collect(java.util.stream.Collectors.joining(" · "));
            if (!jobs.isEmpty()) {
                Label posts = Kept.label(jobs);
                posts.setWrapText(true);
                page.getChildren().add(posts);
            }
            Pieces.Press confirm = new Pieces.Press(Pieces.Look.GO, "Continue with this order", null);
            page.getChildren().add(actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL, confirm,
                    () -> placeRun(replacement, from, then)));
            ui.setPage(page);
        });
    }

    /**
     * The funding page for a run. A redraw - a month landing - re-quotes
     * it; one that finds nothing to fund any more, or nothing that can go
     * ahead, goes back to the page the run came from, its orders still on
     * their cards, rather than quoting a loan of nothing.
     */
    void showBuildFunding(java.util.Map<BuildingsTemplate, Long> run, RunFrom from) {
        RunWords w = runWords(run);
        if (w.funded().isEmpty() || !(w.gap() > 0)) {
            handleAllBuildingMenus(from.title(), from.categories());
            return;
        }
        fundChips.noteFocus();
        fundingAgain = () -> showBuildFunding(run, from);
        // Kept (KP3): drawn over last time's nodes on a redraw (a month landing), as the land office's funding page is.
        ui.keepMenu("showBuildFunding", fundingAgain, pool, () -> drawFunding(run, from));
    }

    /**
     * The funding page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the
     * pool, and what KeptBench runs kept and built new for KeptCheck. `run` is the run to fund and `from` where
     * it came from; the run must have something to fund (showBuildFunding() sends a run with none back to its
     * page). The cap chips (fundChips) redraw through fundingAgain, which the entry sets.
     */
    void drawFunding(java.util.Map<BuildingsTemplate, Long> run, RunFrom from) {
        Kept.scope("showBuildFunding", () -> {
            Game.BuildRun offer = ui.game.quoteBuildRun(run);
            RunWords w = runWords(offer);
            VBox page = widePage();
            page.getChildren().add(Kept.scope("head", () -> runHead("Funding", from)));

            VBox summary = Kept.scope("summary", () -> {
                Label shortChip = tag("short by " + w.shortBy(), Palette.BAD);
                shortChip.setMinWidth(Region.USE_PREF_SIZE);
                Label title = Kept.label(w.priceLine());
                title.setWrapText(true);
                title.setMinWidth(0);
                title.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
                HBox.setHgrow(title, Priority.ALWAYS);
                HBox top = Kept.row(Palette.GAP, title, shortChip);
                top.setAlignment(Pos.CENTER_LEFT);
                SegmentBar bar = segmentBar(List.of(
                        new Segment(w.held(), Palette.MONEY, false, null, null, w.heldWords(), null),
                        new Segment(w.gap(), Palette.BAD, true, null, null, "short " + w.shortBy(), null)), 0, null, 0, 14);
                Label held = Kept.label(w.heldWords());
                held.setWrapText(true);
                held.setMinWidth(0);
                held.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                Label gapWords = Kept.label("short " + w.shortBy());
                gapWords.setMinWidth(Region.USE_PREF_SIZE);
                gapWords.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.BAD));
                Region spread = Kept.region();
                HBox.setHgrow(spread, Priority.ALWAYS);
                HBox under = Kept.row(6, held, spread, gapWords);
                under.setAlignment(Pos.CENTER_LEFT);
                VBox box = Kept.column(8, top, bar, under);
                if (w.stops() != null) {
                    box.getChildren().add(Kept.scope("stops", () -> {
                        Label stops = Kept.label(w.stops());
                        stops.setWrapText(true);
                        stops.setMinWidth(0);
                        stops.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.BAD));
                        return stops;
                    }));
                }
                box.setStyle("-fx-padding: 12 14 12 14;" + Palette.block(Palette.PANEL, Palette.EDGE));
                box.setMaxWidth(Double.MAX_VALUE);
                return box;
            });
            page.getChildren().addAll(summary, Kept.scope("ways head", () -> sectionHead("WAYS TO PAY IT",
                    hint("each is exactly what its card says, then builds"))));

            List<RunOffer> loans = runOffers(offer, from);
            GapFunding.Quote overdraft = GapFunding.overdraft(ui.game, w.invoice());
            // The two papers keyed by their way, not their name, so a term picked keeps the card's nodes (and its dropdown's) as they were.
            javafx.scene.layout.GridPane offers = Kept.scope("offers", () -> {
                javafx.scene.layout.GridPane grid = equalColumns(3, TILE_GAP);
                for (int i = 0; i < loans.size(); i++) {
                    RunOffer o = loans.get(i);
                    grid.add(Kept.scope(o.way(), () -> coverCash(offerCard(o.name(), null, o.quote(), ui.game.askBaseline(o.quote(), o.way() == null ? null : GapFunding.termsInMonths(o.way())), o.rate(), o.tone(), o.ending(),
                            o.action(), Icons.BUILD, Palette.BUILDING, o.issue(), Money::money, termPicker(o)), o.quote())), i, 0);
                }
                grid.add(Kept.scope(GapFunding.Way.OVERDRAFT, () -> overdraftCard(offer, from, w, overdraft)), loans.size(), 0);
                return grid;
            });
            page.getChildren().add(offers);

            // Under the cards, what is not paper: the run cut to what the cash covers, and the borrow screen with the gap filled in (UX16).
            page.getChildren().add(Kept.scope("more", () -> {
                int drawn = ui.game.moneyEpoch();   // the gap is this draw's money (REV-CUR1 delta 4, 3)
                java.util.LinkedHashMap<BuildingsTemplate, Long> covered = ui.game.buildRunCovered(w.funded());
                Game.BuildRun cashPlan = ui.game.quoteBuildRun(covered);
                String words = coveredWords(w.funded(), covered);
                Pieces.Press press = words == null
                        ? new Pieces.Press(Pieces.Look.HELD, "Only what the cash covers", "the cash covers none of it")
                        : new Pieces.Press(Pieces.Look.CHOOSE, words, "only what the cash covers");
                Pieces.ActionButton cashOnly = actionButton(Icons.BUILD, Palette.BUILDING, ACTION_TALL, press,
                        words == null ? null : () -> placeCovered(w.funded(), cashPlan, from));
                HBox.setHgrow(cashOnly, Priority.ALWAYS);
                cashOnly.setMaxWidth(Double.MAX_VALUE);
                HBox more = Kept.row(Palette.GAP_LOOSE, cashOnly, doorPill("More ways to borrow", Icons.FINANCES, Palette.MONEY,
                        () -> ui.openBorrowFor(GapFunding.moreAsk(ui.game, w.gap(), fundBondYears, fundingCap()), drawn)));
                more.setAlignment(Pos.CENTER_LEFT);
                more.setMaxWidth(Double.MAX_VALUE);
                return more;
            }));

            // A preview that does not cover the gap says so and offers its answers (CD2, D30); the chips stay once moved, so the player can move them back.
            javafx.scene.Node answers = Kept.scope("answers", () -> shortAnswers(loans));
            if (answers != null) page.getChildren().add(answers);

            Button cancel = Kept.of(Button.class, Button::new);
            cancel.setText("Cancel");
            Kept.give(cancel.onActionProperty(), e -> handleAllBuildingMenus(from.title(), from.categories()));
            page.getChildren().add(cancel);
            ui.setPage(page);
        });
    }

    /**
     * What the fell-short card says, worked out without drawing it: its
     * heading, then what was built, what was not and what it is still
     * short of - the model's gap for the orders left, as it stands now.
     */
    String[] fellShortWords(java.util.Map<BuildingsTemplate, Long> built, java.util.Map<BuildingsTemplate, Long> left,
                            RunFrom from, String paper) {
        double still = ui.game.buildFundingGap(left);
        // The overdraft is a word of its own, "the overdraft" (UX16): it brings no cash in, so what it says of it is not a loan's.
        boolean overdraft = paper.equals(GapFunding.name(GapFunding.Way.OVERDRAFT, 0));
        StringBuilder s = new StringBuilder(overdraft
                ? "The run was placed on the overdraft, which goes no further than its card showed and the central bank's room allows, and not all of it fitted. "
                : "The " + paper + " was issued and its cash is in the treasury. ");
        if (!built.isEmpty()) s.append("Built: ").append(runNames(built)).append(". ");
        s.append("Not built: ").append(runNames(left)).append(still > 0
                ? (left.size() == 1 ? " - it still costs " : " - they still cost ") + money(still) + " more than the city holds. "
                : " - the cash covers " + (left.size() == 1 ? "it" : "them") + " now. ");
        s.append("Nothing beyond ").append(overdraft ? "" : "the ").append(paper).append(built.isEmpty() ? "" : " and what was built").append(" was spent")
                .append(from.cards() ? "; what was not built is still on its card." : ".");
        return new String[] {
                overdraft ? (built.isEmpty() ? "The overdraft would not carry it" : "The overdraft would not carry it all")
                : built.isEmpty() ? "The money is in, the building is not" : "The money is in, the run is not all built",
                s.toString() };
    }

    /**
     * The loan went through and an order still did not: one red card in
     * Build's frame, as the land office's "Not bought" (0.7.40; it was
     * THE MONEY IS IN, THE BUILDING IS NOT, a page of its own). Should not
     * be reached - the invoice the loan is sized to is what the run is
     * charged - and kept because the state it describes, debt on the books
     * and something not built, is one the player CAN end up in and must be
     * told about.
     */
    void showBuildFellShort(java.util.Map<BuildingsTemplate, Long> built, java.util.Map<BuildingsTemplate, Long> left,
                            RunFrom from, String paper) {
        // Kept (KP3): drawn over last time's nodes on a redraw (a month landing), as the land office's "Not bought" is.
        ui.keepMenu("showBuildFellShort", () -> showBuildFellShort(built, left, from, paper), pool,
                () -> drawFellShort(built, left, from, paper));
    }

    /**
     * The fell-short card itself, put in the window through setPage(): what keepMenu runs as a kept draw from the
     * pool, and what KeptBench runs kept and built new for KeptCheck.
     */
    void drawFellShort(java.util.Map<BuildingsTemplate, Long> built, java.util.Map<BuildingsTemplate, Long> left,
                       RunFrom from, String paper) {
        Kept.scope("showBuildFellShort", () -> {
            String[] w = fellShortWords(built, left, from, paper);
            VBox page = widePage();
            page.getChildren().add(Kept.scope("head", () -> runHead("Not built", from)));
            Button back = Kept.of(Button.class, Button::new);
            back.setText("Back to " + (from.title() == null ? BuildAdvice.OVERVIEW : from.title()));
            Kept.give(back.onActionProperty(), e -> handleAllBuildingMenus(from.title(), from.categories()));
            page.getChildren().addAll(Kept.scope("card", () -> alert(w[0], w[1])), back);
            ui.setPage(page);
        });
    }
}
