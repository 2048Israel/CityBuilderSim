package ham.citybuildersim.ui;

import ham.citybuildersim.Founding;
import ham.citybuildersim.Game;
import ham.citybuildersim.GameFiles;
import ham.citybuildersim.GamePrefs;
import ham.citybuildersim.GapFunding;
import ham.citybuildersim.LongPlaytest;
import ham.citybuildersim.MiniMapFrame;
import ham.citybuildersim.Sector;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * The picture tool (UX1): a copied city's every rail page and sub-page as the real window draws it at
 * 1920x1080, one PNG each, for the interface rework's study and every UI batch's before-and-after.
 *
 * <p>WHY. Until UX1 a picture of a page meant a player at the screen, or a scratch driver written for one
 * screen (the desk chat's CbShot, the central bank's places) and thrown away. The rework changes every page,
 * so each batch of it needs the same pages of the same cities drawn before and after, by one walk of the
 * rail that a harness can share: {@link #pages} is that walk, and UiSteadyCheck redraws the same list.
 *
 * <p>USAGE (Git Bash, from the repository root, after a compile):
 * <pre>
 *   java -Dprism.order=sw -cp "target/classes;$(cat target/classpath.txt)" \
 *        -Dcbs.earth=C:/.../data/earth-2.bin -Dcbs.world=C:/.../data/world-1.bin \
 *        ham.citybuildersim.ui.PagePictures FOLDER SLOT MONTHS OUT [PREFIX...]
 * </pre>
 * FOLDER "playtest" grows the playtest's city to month SLOT instead (openPlaytest), then plays MONTHS more;
 * "founding" (FO2) founds a city through the window and leaves its opening policies up (with SLOT and MONTHS 0).
 * Otherwise FOLDER holds a copy of slot-NN.json, slot-NN-history.json and slot-NN-map.bin (copied there by hand, never
 * the saves folder itself); the tool copies them again into a {@link GameFiles#scratch} folder and loads that,
 * so neither the player's slots nor FOLDER is written. It plays MONTHS months (0 for the city as saved),
 * then writes OUT/NN-page.png for every page of {@link #pages}, and OUT/NN-page-whole.png beside it where the
 * page's own scroller holds more than the window shows. PREFIX limits the walk to pages whose names start with
 * one of them ("bank", "finances-"). -Dpictures.river=true draws Trade's month as the river (UX24).
 * -Dpictures.sector=SimpleName picks the sector whose books are drawn
 * (else the one with the most workers). -Dpictures.cell=KEY opens that cell of Household money ("common": the most common
 * household; none by default, HHS1). Needs a display, or the gate box's Monocle (FollowBench.startJavaFx).
 */
public final class PagePictures {

    private PagePictures() { }

    /** The window's size every picture is drawn at: the full-HD screen most players have (UX1's brief), or the laptop's by -Dpictures.width and -Dpictures.height (UX3). */
    static final int WIDTH = Integer.getInteger("pictures.width", 1920), HEIGHT = Integer.getInteger("pictures.height", 1080);

    /** How long a page is left after it opens before it is drawn: the layout's pulses, and any fade (ms). */
    static final int SETTLE_MS = 400;

    /** ...and a page with the map on it - the city's since UX2, its map the ground - : MapView paints its tiles a few a frame, from the middle out (ms). */
    static final int MAP_SETTLE_MS = 4000;

    /**
     * ...and then, at most, until the map's work is done (ms): its one worker idle and no frame drawn, MAP_STILL_POLLS
     * looks running. WHY (UX2, 2026-11-29): the playtest's city at month 2,400 draws its plans on the worker for longer than
     * MAP_SETTLE_MS, so its map pictures showed holes of bare grid, main's land office map among them.
     */
    static final int MAP_WAIT_MS = 180_000;

    /** How often the map's work is looked at while a picture waits for it (ms). */
    static final int MAP_POLL_MS = 250;

    /** The looks in a row that find the map's worker idle and its frames unmoved before its picture is drawn. */
    static final int MAP_STILL_POLLS = 4;

    /** One page of the walk: its file name and the hand that opens it, run on the FX thread. */
    public record Page(String name, Runnable open) { }

    /**
     * Every rail page and its sub-pages, in rail order: the city as it lands - its map, the ground, since UX2 - the land
     * office's map with its head (over the window until UX2), then
     * each rail tab's home and the sub-pages its chips open. Each opener lands the page as the player's
     * click does (pressRail, then the screen's own open method), so the pages are the window's, not copies.
     */
    public static List<Page> pages(UserInterface ui, Game g) {
        List<Page> out = new ArrayList<>();
        // (UX2) the city opens on its map, no page over it (Frame.showGround()), and the inbox lies over the map; (UX3) the first mark of the alert row opened, and the whole list "+N" opens.
        out.add(new Page("city", () -> ui.frame.showGround()));
        out.add(new Page("city-alert", () -> { ui.frame.showGround(); ui.alertsScreen.openFirst(); }));
        out.add(new Page("city-alerts", () -> { ui.frame.showGround(); ui.alertsScreen.openList(); }));
        // (UX23) the inbox is the Alerts page's Letters tab and its History: pictured where they are.
        out.add(new Page("city-inbox", () -> { ui.frame.showGround(); ui.alertsScreen.openLetters(); }));
        out.add(new Page("city-alerts-history", () -> { ui.frame.showGround(); ui.alertsScreen.openTab(AlertsScreen.HISTORY); }));
        out.add(new Page("map", () -> { ui.openMapOn(MiniMapFrame.frame(g.getCityMap())); }));

        // -Dpictures.pick=NAME (UX18): the category of that kind opened with its tile picked, its card at the foot (BuildScreen.openOnBuilding()); unset, no tile is picked.
        String pick = System.getProperty("pictures.pick", "");
        for (String c : KeptBench.buildPages()) {
            out.add(new Page("build-" + slug(c), () -> {
                ui.pressRail("build");
                ham.citybuildersim.BuildingsTemplate t = pick.isEmpty() ? null : g.getBuildingManager().getTemplateByName(pick);
                if (t != null && ham.citybuildersim.BuildAdvice.categoryOf(t).name().equals(c)) ui.buildScreen.openOnBuilding(c, pick);
                else if (!c.equals("Overview")) ui.buildScreen.openCategory(c);
            }));
        }
        // (UX23) Construction is one page in the panel (020), wide (021), and its Pull down (022): Sites and Timeline are the one list, Demolish is Pull down.
        out.add(new Page("construction", () -> { ui.pressRail("build"); ui.constructionScreen.showTab(ConstructionScreen.LIST); ui.frame.widen(false); }));
        out.add(new Page("construction-wide", () -> { ui.pressRail("build"); ui.constructionScreen.showTab(ConstructionScreen.LIST); ui.frame.widen(true); }));
        out.add(new Page("construction-pull-down", () -> { ui.pressRail("build"); ui.constructionScreen.showTab(ConstructionScreen.PULL_DOWN); ui.frame.widen(false); }));
        // (UX16) Build's funding page for a run the town is short for, at the default terms, and with the bond's dropdown unfolded on the bond at 10 years and the bill moved to 12 months.
        out.add(new Page("build-funding", () -> buildFunding(ui, g, GapFunding.defaultTerm(GapFunding.Way.BILL), GapFunding.defaultTerm(GapFunding.Way.BOND), null)));
        out.add(new Page("build-funding-term", () -> buildFunding(ui, g, 12, 10, GapFunding.Way.BOND)));
        out.add(new Page("land", () -> ui.pressRail("land")));
        // The funding page for the best five (the office itself where the city can pay them) and the page for when the city fell short (UX9).
        out.add(new Page("land-funding", () -> { ui.pressRail("land"); ui.landScreen.showLandFunding(g.nextLandParcels(5)); }));
        // (UX16) ...and the same page for plots the town is short for, the bond's dropdown unfolded on the bond at 10 years and the bill moved to 12 months.
        out.add(new Page("land-funding-term", () -> landFunding(ui, g, 12, 10, GapFunding.Way.BOND)));
        out.add(new Page("land-short", () -> { ui.pressRail("land"); ui.landScreen.showFellShort("bond", 2, 5); }));
        // (UX21) The office's Zoning tab (Policy › Zoning's pages, moved): the ground, and the first zone's own page where the city has one.
        out.add(new Page("land-zoning", () -> { ui.pressRail("land"); ui.landScreen.openZoning(null); }));
        if (!g.getZoning().zones().isEmpty()) {
            String zone = ZoningScreen.zonePage(g.getZoning().zones().get(0).sector());
            out.add(new Page("land-zoning-zone", () -> { ui.pressRail("land"); ui.landScreen.openZoning(zone); }));
        }
        out.add(new Page("people", () -> ui.pressRail("population")));
        out.add(new Page("people-household", () -> { ui.pressRail("population"); openCell(ui, g); ui.peopleScreen.showHouseholdMenu(); }));
        for (String[] sp : KeptBench.servicesPages()) {
            out.add(new Page("services-" + slug(sp[0]) + "-" + slug(sp[1]),
                    () -> { ui.pressRail("services"); ui.servicesScreen.open(sp[0], sp[1]); }));
        }
        for (String p : InfrastructureScreen.INFRA_PAGES) {
            out.add(new Page("infrastructure-" + slug(p), () -> { ui.pressRail("infrastructure"); ui.infrastructureScreen.open(p); }));
        }
        out.add(new Page("sectors", () -> ui.pressRail("sector")));
        // (UX20) Sectors' first chip, what the city makes: it was Government's Output page.
        out.add(new Page("sectors-economy", () -> { ui.pressRail("sector"); ui.sectorScreen.openEconomy(); }));
        // (UX21) ...and its third, the chain.
        out.add(new Page("sectors-chain", () -> {
            ui.pressRail("sector"); ui.sectorScreen.chainView = "Picture";
            ui.sectorScreen.chainState.onlyAbroad = false;
            ui.sectorScreen.openTop(SectorScreen.TOP_PAGES[2]);
        }));
        out.add(new Page("sectors-chain-abroad", () -> {
            ui.pressRail("sector"); ui.sectorScreen.chainView = "Picture";
            ui.sectorScreen.chainState.onlyAbroad = true;
            ui.sectorScreen.openTop(SectorScreen.TOP_PAGES[2]);
        }));
        out.add(new Page("sectors-chain-by-stage", () -> {
            ui.pressRail("sector"); ui.sectorScreen.chainView = "By stage";
            ui.sectorScreen.openTop(SectorScreen.TOP_PAGES[2]);
        }));
        Sector books = booksSector(g);
        if (books != null) {
            for (String p : SectorScreen.SECTOR_PAGES) {
                out.add(new Page("sectors-" + slug(books.getClass().getSimpleName()) + "-" + slug(p),
                        () -> { ui.pressRail("sector"); ui.sectorScreen.openSectorBooks(books, p); }));
            }
        }
        for (String p : GovernmentScreen.GOV_PAGES) {
            out.add(new Page("government-" + slug(p), () -> { ui.pressRail("government"); ui.governmentScreen.open(p, null); }));
        }
        out.add(new Page("finances", () -> ui.pressRail("finances")));
        for (String a : FinancesScreen.AREAS) {
            for (String p : KeptBench.financePages(a)) {
                out.add(new Page("finances-" + slug(a) + "-" + slug(p),
                        () -> { ui.pressRail("finances"); ui.financesScreen.open(a, p, null); }));
            }
        }
        // (UX15) the borrow screen on an ask - a month's spending, its preset pressed - in the panel with its quote docked, with More open, wide, and the ticket over the map.
        out.add(new Page("finances-borrow-asked", () -> { borrowAsked(ui, false); ui.financesScreen.open("Borrow", "At home", null); }));
        out.add(new Page("finances-borrow-more", () -> { borrowAsked(ui, true); ui.financesScreen.open("Borrow", "At home", null); }));
        out.add(new Page("finances-borrow-wide", () -> { borrowAsked(ui, true); ui.financesScreen.open("Borrow", "At home", null); ui.frame.widen(true); }));
        out.add(new Page("finances-borrow-abroad-asked", () -> {
            borrowAsked(ui, false);
            ui.financesScreen.open("Borrow", "Abroad", null);
        }));
        out.add(new Page("finances-borrow-ticket", () -> { borrowAsked(ui, false); ui.openBorrowTicket(); }));
        out.add(new Page("bank", () -> { borrowNothing(ui.financesScreen); ui.pressRail("bank"); }));
        out.add(new Page("bank-commercial", () -> { ui.pressRail("bank"); ui.bankScreen.openOverview(); }));
        for (String p : KeptBench.bankPages()) {
            out.add(new Page("bank-commercial-" + slug(p), () -> { ui.pressRail("bank"); ui.bankScreen.openPage(p); }));
        }
        for (String p : CentralBankScreen.PAGES) {
            out.add(new Page("bank-central-" + slug(p), () -> { ui.pressRail("bank"); ui.bankScreen.openCentral(p); }));
        }
        // (UX22) The bond market, the Bank's third place (it stood in Finances): every issue, and the largest bond's book picked (docked in the panel, in the page's own column wide).
        out.add(new Page("bank-bonds", () -> { ui.pressRail("bank"); ui.bankScreen.openBonds(); }));
        out.add(new Page("bank-bonds-a-bond", () -> {
            ui.pressRail("bank");
            ham.citybuildersim.CorporateBond most = null;
            for (ham.citybuildersim.CorporateBond c : g.getBondMarket().getBonds()) if (most == null || c.face() > most.face()) most = c;
            if (most != null) ui.financesScreen.openBondBook(most.id());
            else ui.bankScreen.openBonds();
        }));
        for (String p : TradeScreen.PAGES) {
            // (UX24) -Dpictures.river=true draws The month as the river rather than the steps; without it the walk is as it was.
            out.add(new Page("trade-" + slug(p), () -> {
                ui.pressRail("trade");
                if (Boolean.getBoolean("pictures.river")) ui.tradeScreen.showRiver = true;
                ui.tradeScreen.open(p);
            }));
        }
        // Each new panel starts in its panel form: Construction's explicit Wide picture must not choose the rest of the walk's view.
        out.add(new Page("policy", () -> { ui.pressRail("policy"); ui.policyScreen.openHub(); ui.frame.widen(false); }));
        // The five areas, then the old doors (Money, Zoning) that draw today's pages until UX22 and UX21 take them.
        List<String> policyAreas = new ArrayList<>(List.of(PolicyScreen.AREAS));
        policyAreas.addAll(List.of(PolicyScreen.OLD_DOORS));
        for (String a : policyAreas) {
            for (String p : policyPages(a)) {
                out.add(new Page("policy-" + slug(a) + "-" + slug(p), () -> {
                    ui.pressRail("policy");
                    if (PolicyScreen.PROMISES.equals(a)) ui.policyScreen.promisesView = PolicyScreen.BY_WHOM;
                    ui.policyScreen.open(a, p);
                    ui.frame.widen(false);
                }));
            }
        }
        // TXS1-T: Taxes with one change staged, the tray at the foot, in the panel and laid wide (the dial a step up, never applied).
        for (boolean wide : new boolean[] {false, true}) {
            out.add(new Page("policy-taxes-staged" + (wide ? "-wide" : ""), () -> {
                ui.pressRail("policy");
                ui.policyScreen.open(PolicyScreen.TAXES, null);
                ui.frame.widen(wide);
                ui.redraw();
                for (PolicyScreen.Lever l : List.copyOf(ui.policyScreen.policyLevers.values())) {
                    if (!(l.step() > 0) || l.current() + l.step() > l.max() + 1e-12) continue;
                    ui.policyScreen.stage(l.key(), l.current() + l.step());
                    break;
                }
                ui.redraw();
            }));
        }
        // TXS1: Who pays on Profit, the top payer's own rate open under its row with two steps down staged (never applied); its wide twin below.
        out.add(new Page("policy-taxes-own-rate", () -> {
            ui.pressRail("policy");
            ui.policyScreen.openWhoPays("Profit");
            ui.frame.widen(false);
            ui.redraw();
            for (PolicyScreen.Payer p : ui.policyScreen.payersOf("Profit", ui.policyScreen.policy())) {
                if (p.lever() == null) continue;
                ui.policyScreen.openLines.add("payer:" + p.key());
                ui.policyScreen.stage(p.lever().key(), Math.max(p.lever().min(), p.lever().current() - 2 * p.lever().step()));
                break;
            }
            ui.redraw();
        }));
        out.add(new Page("policy-promises-money", () -> {
            ui.pressRail("policy");
            ui.policyScreen.open(PolicyScreen.PROMISES, PolicyScreen.PROMISES_HOME);
            ui.policyScreen.chooseView(PolicyScreen.THE_MONEY);
            ui.frame.widen(false);
        }));
        out.add(new Page("history", () -> ui.pressRail("reports")));
        out.add(new Page("rankings", () -> { ui.pressRail("rankings"); ui.frame.widen(false); }));
        // (UX11) What opens under Finances' areas: a line of the book, closing one, a security of the fund. (UX22) A line's page and Close it now are one ticket on the book now: the first is the book with the longest line's ticket open, the second the same ticket with half its face asked (the names stay, so a picture is the same picture before and after).
        out.add(new Page("finances-line", () -> { ui.pressRail("finances"); if (!g.getDebtManager().getDebt().isEmpty()) ui.financesScreen.openLine(longest(g)); }));
        out.add(new Page("finances-close", () -> {
            ui.pressRail("finances");
            if (g.getDebtManager().getDebt().isEmpty()) return;
            ui.financesScreen.openClose(longest(g));
            ui.financesScreen.askHalf(longest(g));
        }));
        out.add(new Page("finances-security", () -> {
            ui.pressRail("finances");
            ui.financesScreen.open(FundScreen.AREA, "Portfolio", null);
            List<FundScreen.Holding> held = FundScreen.holdings(g);
            if (!held.isEmpty()) ui.financesScreen.fundScreen.openSecurity(held.get(0).key());
        }));
        // (UX10) The pages drawn in the panel, again with Wide pressed: both forms are the window's. They stand here so no other page's number moves.
        for (Page p : List.copyOf(out)) {
            if (PANEL_PAGES.stream().anyMatch(t -> p.name().equals(t) || p.name().startsWith(t + "-")) && !p.name().startsWith("finances-borrow")) {
                out.add(new Page(p.name() + "-wide", () -> { p.open().run(); ui.frame.widen(true); }));
            }
        }
        // The map alone, the whole window, as Follow's cinematic mode draws it (no header, rail or legend): the ground the mockups are drawn on.
        out.add(new Page("map-ground", () -> { ui.openMapOn(MiniMapFrame.frame(g.getCityMap())); ui.replayCinematic(true); }));
        // (UX5) The map's hooks: a building's card open on the ground, a business's works lit from its books, and lit beside them in the panel.
        out.add(new Page("map-card", () -> MapBench.pictureCard(ui, g)));
        out.add(new Page("map-lit", () -> MapBench.pictureLit(ui, g)));
        out.add(new Page("map-panel", () -> MapBench.picturePanel(ui, g)));
        // UX27: the bottom console unfolded, folded and each wing's card, on the ground, then the other wings, gauges beside lenses and
        // money beside quick build; before the opening policies, whose popup would stand over it.
        out.add(new Page("console", () -> console(ui, null)));
        out.add(new Page("console-folded", () -> { console(ui, null); ui.frame.console.fold(); }));
        for (String card : List.of("debt", "rollover", "buyback", "settings-left", "settings-right", "lenses")) {
            out.add(new Page("console-" + card, () -> console(ui, card)));
        }
        out.add(new Page("console-gauges", () -> console(ui, null, GamePrefs.ConsoleWing.GAUGES, GamePrefs.ConsoleWing.LENSES)));
        out.add(new Page("console-swapped", () -> console(ui, null, GamePrefs.ConsoleWing.DEBT, GamePrefs.ConsoleWing.QUICK_BUILD)));
        // The opening policies (FO2), a founding's popup, until GLB1-B put them in the founding page's step 2: these two pages keep their numbers, so that no
        // other page's number moves, and draw that step 2 now (REV-GLB1-B round 1, 13): all None, then Lean on all three with Fine-tune open, on a fixed
        // generated world. They found nothing: the next page lets the founding page go and finds the walk's city as it was (leaveFounding()).
        out.add(new Page("opening-the-page", () -> opening(ui, OpeningPolicies.Choice.NONE, false)));
        out.add(new Page("opening-staged", () -> opening(ui, OpeningPolicies.Choice.LEAN, true)));
        // (UXM1) The map's half of UX21: the traffic lens from Roads, and the list's row under the pointer lighting its plants; after the
        // opening policies, so that no other page's number moves.
        out.add(new Page("map-traffic", () -> MapBench.pictureTraffic(ui, g)));
        out.add(new Page("map-list-hover", () -> MapBench.pictureListHover(ui, g)));
        for (int i = 0; i < out.size(); i++) {
            Page p = out.get(i);
            out.set(i, new Page(String.format("%03d-%s", i, p.name()), () -> { leaveFounding(ui); p.open().run(); }));
        }
        return out;
    }

    /** The seed of the generated world the opening pages draw step 2 on: fixed, so the two pictures are the same on every run and on every machine, with or without the Earth's data. */
    public static final long OPENING_SEED = Founding.DEFAULT_WORLD_SEED;

    /** The founding page's step 2, every question answered so, Fine-tune open or shut, over the window as the walk has it: no Earth looked for, nothing founded. */
    private static void opening(UserInterface ui, OpeningPolicies.Choice answer, boolean fine) {
        ui.replayCinematic(false);
        ui.foundingScreen.showPicture(new MenuGlobe(List.of(), (view, city) -> { }), OPENING_SEED, answer, fine);
    }

    /** The page before this one was the founding page: let go, its answers forgotten, and the ground shown, so the walk's city is the next page's as it found it. */
    private static void leaveFounding(UserInterface ui) {
        if (!FoundingScreen.SCREEN.equals(ui.currentScreen)) return;
        ui.openingPolicies.reset();
        ui.frame.showGround();
    }

    /** The ground with the bottom console unfolded and, unless null, one of its cards open (UX27): as the player's clicks leave it. */
    private static void console(UserInterface ui, String card) { console(ui, card, GamePrefs.ConsoleWing.QUICK_BUILD, GamePrefs.ConsoleWing.DEBT); }

    /** ...with these wings, set in the run's scratch preferences (a page after it finds the first two again). */
    private static void console(UserInterface ui, String card, GamePrefs.ConsoleWing left, GamePrefs.ConsoleWing right) {
        ui.prefs.setConsoleWing(true, left);
        ui.prefs.setConsoleWing(false, right);
        BottomConsole c = ui.frame.console;
        ui.replayCinematic(false);
        c.open(null);
        ui.frame.showGround();
        if (c.folded) c.fold();
        if (card != null) c.open(card);
    }

    /** The walk's tabs whose pages have a narrow form for the panel (Frame.NARROW's screens), by the names' first words. */
    static final List<String> PANEL_PAGES = List.of("people", "services", "infrastructure", "land", "sectors", "government", "finances", "bank", "trade", "policy", "rankings");

    /** The line of the city's paper with the longest to run: the one a page of its own says most of. */
    private static ham.citybuildersim.Debt longest(Game g) {
        ham.citybuildersim.Debt longest = null;
        for (ham.citybuildersim.Debt d : g.getDebtManager().getDebt()) if (longest == null || d.getMaturityMonth() > longest.getMaturityMonth()) longest = d;
        return longest;
    }

    /**
     * The land office's funding page for the best plots the city's cash does not cover (UX16), quoted at the terms asked and with the dropdown of
     * `open` unfolded (null for none). The cash is not set from here: from five plots the count grows one at a time until the page would open
     * (the cash is short of them), so the page is the one a short purchase opens. The page is opened once, from the office, which starts it at
     * today's terms, and drawn again as it stands with the terms set.
     */
    private static void landFunding(UserInterface ui, Game g, int billMonths, int bondYears, GapFunding.Way open) {
        ui.pressRail("land");
        List<Integer> ids = g.nextLandParcels(5);
        for (int n = 6; !g.landNeedsFunding(ids) && ids.size() == n - 1 && n <= 60; n++) ids = g.nextLandParcels(n);
        System.out.println("land funding: " + ids.size() + " plots, short by " + g.landCashGap(ids) + " (cash " + g.getCash() + ")");
        ui.landScreen.showLandFunding(ids);
        ui.landScreen.landBillMonths = billMonths;
        ui.landScreen.landBondYears = bondYears;
        ui.landScreen.landTermOpen = open;
        ui.landScreen.showLandFunding(ids);
    }

    /**
     * Build's funding page for a run of homes the city's cash does not cover (UX16), quoted at the terms asked and with the dropdown of
     * `open` unfolded (null for none). The city's cash is not set from here: for each home in turn the count starts at twice the cash over
     * what one costs and is cut by a quarter at a time until the page would open (ground for so many); the first home whose run is then short
     * of cash is the one pictured, so the page is the one a short order opens.
     */
    private static void buildFunding(UserInterface ui, Game g, int billMonths, int bondYears, GapFunding.Way open) {
        ui.pressRail("build");
        for (String name : new String[] {"House", "Duplex", "Terrace", "Compact house", "Large house", "Large apartment block", "Mixed mid-rise", "Studio Apartments"}) {
            ham.citybuildersim.BuildingsTemplate t = g.getBuildingManager().getTemplateByName(name);
            if (t == null) continue;
            double one = Math.max(g.getDenomination().money(1), g.buildRunInvoice(BuildScreen.runOf(t, 1)));
            long n = Math.max(2, (long) Math.ceil(2 * Math.max(0, g.getCash()) / one));
            BuildScreen.RunWords w = ui.buildScreen.runWords(BuildScreen.runOf(t, n));
            while (w.funded().isEmpty() && n > 1) {
                n -= Math.max(1, n / 4);
                w = ui.buildScreen.runWords(BuildScreen.runOf(t, n));
            }
            if (w.funded().isEmpty() || !(w.gap() > 0)) continue;
            ham.citybuildersim.BuildAdvice.Category cat = ham.citybuildersim.BuildAdvice.categoryOf(t);
            BuildScreen.RunFrom from = new BuildScreen.RunFrom(cat == null ? ham.citybuildersim.BuildAdvice.OVERVIEW : cat.name(),
                    cat == null ? java.util.EnumSet.noneOf(ham.citybuildersim.BuildingType.class) : cat.types(), true);
            ui.buildScreen.startFunding();
            ui.buildScreen.fundBillMonths = billMonths;
            ui.buildScreen.fundBondYears = bondYears;
            ui.buildScreen.fundTermOpen = open;
            System.out.println("build funding: " + BuildScreen.runNames(w.funded()) + ", short by " + w.shortBy() + " (cash " + g.getCash() + ")");
            ui.buildScreen.showBuildFunding(BuildScreen.runOf(t, n), from);
            return;
        }
        System.out.println("build funding: no home the city's cash does not cover could be ordered (cash " + g.getCash() + ")");
    }

    /** The borrow screen at its opening choices, nothing asked and More folded. */
    private static void borrowNothing(FinancesScreen fin) {
        fin.borrowScreen.leaveCity();
        fin.borrowMore = false;
    }

    /** The borrow screen at its opening choices but for a month's spending asked, More open or folded. */
    private static void borrowAsked(UserInterface ui, boolean more) {
        ui.pressRail("finances");
        FinancesScreen fin = ui.financesScreen;
        borrowNothing(fin);
        fin.borrowMore = more;
        for (ham.citybuildersim.Borrowing.Preset p : ham.citybuildersim.Borrowing.presets(ui.game, fin.borrowScreen.ask())) {
            if ("month".equals(p.key())) fin.borrowScreen.press(p, ui.game.moneyEpoch());
        }
    }

    /** A Policy area's pages, in its chip strip's order. */
    static String[] policyPages(String area) {
        return switch (area) {
            case PolicyScreen.TAXES -> PolicyScreen.POLICY_TAX_PAGES;
            case PolicyScreen.WAGES -> PolicyScreen.POLICY_WAGE_PAGES;
            case PolicyScreen.CREDIT -> PolicyScreen.POLICY_CREDIT_PAGES;
            // Money's rate and reform left for The dials (UX22): their old names open it there, so their pictures show where they went and keep their names.
            case PolicyScreen.MONEY -> new String[] {PolicyScreen.RATE_PAGE, PolicyScreen.CURRENCY_PAGE, PolicyScreen.REFORM_PAGE};
            case PolicyScreen.PROMISES -> PolicyScreen.POLICY_PROMISE_PAGES;
            case PolicyScreen.ZONING -> ZoningScreen.PAGES;
            case PolicyScreen.RESEARCH -> ResearchScreen.PAGES;
            default -> new String[0];
        };
    }

    /** The sector whose books are drawn: -Dpictures.sector's, else the one with the most workers. */
    static Sector booksSector(Game g) {
        String wanted = System.getProperty("pictures.sector", "");
        Sector best = null;
        for (Sector s : g.getSectors().all()) {
            if (!wanted.isEmpty()) {
                if (s.getClass().getSimpleName().equalsIgnoreCase(wanted)) return s;
                continue;
            }
            if (best == null || s.getWorkers() > best.getWorkers()) best = s;
        }
        return best;
    }

    /**
     * Household money's open cell for the picture (HHS1): -Dpictures.cell's key, "common" for the most common household, none by
     * default; a key with no households in it opens nothing (the page's own closeGone()).
     */
    static void openCell(UserInterface ui, Game g) {
        String wanted = System.getProperty("pictures.cell", "");
        ui.peopleScreen.openCell = !wanted.equals("common") ? wanted
                : ui.peopleScreen.commonCell(g.getHouseholds(), g.getHouseholdBalance(), g.getFamilies());
        ui.peopleScreen.revealOpened = false;
    }

    /** A page's words as a file name: "Home & abroad" is "home-abroad". */
    static String slug(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    /* ----- the run ----- */

    static Game g;
    static UserInterface ui;
    static Stage stage;

    static <T> T fx(Callable<T> c) throws Exception {
        return FollowBench.fx(c);
    }

    /** A private method of the window run, as UiProbe runs anotherCity and openCity. */
    static void call(UserInterface on, String name) throws Exception {
        Method m = UserInterface.class.getDeclaredMethod(name);
        m.setAccessible(true);
        m.invoke(on);
    }

    static Scene scene(UserInterface on) throws Exception {
        Field f = UserInterface.class.getDeclaredField("scene");
        f.setAccessible(true);
        return (Scene) f.get(on);
    }

    /**
     * A copy of a slot loaded from a scratch folder and shown in the real window, at 1920x1080, not
     * full-screen: the city and the window every picture and UiSteadyCheck's walk are drawn on.
     */
    static void openCopy(Path folder, int slot) throws Exception {
        GameFiles files = GameFiles.scratch("pictures");
        Files.createDirectories(files.saveFile(slot).getParent());
        String stem = String.format("slot-%02d", slot);
        Files.copy(folder.resolve(stem + ".json"), files.saveFile(slot), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(folder.resolve(stem + "-history.json"), files.historyFile(slot), StandardCopyOption.REPLACE_EXISTING);
        Path map = folder.resolve(stem + "-map.bin");
        if (Files.exists(map)) Files.copy(map, files.mapFile(slot), StandardCopyOption.REPLACE_EXISTING);
        prefsFor(files);
        fx(() -> {
            g = new Game(files);
            g.loadGame(slot);
            return null;
        });
        openWindow();
    }

    /**
     * ...or, with FOLDER "playtest", the playtest's city (LongPlaytest.probeCity, the city UiProbe and the
     * nightly grow) played to a month: a mid or a big city when no slot of today's format holds one (UX1: his
     * slots 2 and 9 were format 66, and a copy patched to load drew 0 people).
     */
    static void openPlaytest(int toMonth) throws Exception {
        GameFiles files = GameFiles.scratch("pictures");
        prefsFor(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            // On this thread, before the window exists, as LongPlaytest runs: 2,400 months outlast FollowBench.fx's wait.
            g = LongPlaytest.probeCity(files, null);
            LongPlaytest.probePlay(g, toMonth);
        } finally {
            System.setOut(real);
        }
        openWindow();
    }

    /** ...or, with FOLDER "founding" (FO2), no city: the window founds one on the defaults, as Found does, and its opening policies come up. */
    static void openFounding() throws Exception {
        GameFiles files = GameFiles.scratch("pictures");
        prefsFor(files);
        fx(() -> { g = new Game(files); return null; });
        openWindow(false);
        fx(() -> { ui.foundCity(Founding.defaults()); return null; });
    }

    /** The window reads its preferences from the city's folder: not full-screen. */
    private static void prefsFor(GameFiles files) {
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        System.out.println("scratch " + files.getDirectory());
    }

    /** The game's own window on the city {@link #g}, at 1920x1080. */
    private static void openWindow() throws Exception {
        openWindow(true);
    }

    /** ...or at its main menu, with no city open. */
    private static void openWindow(boolean city) throws Exception {
        fx(() -> {
            ui = new UserInterface(g);
            stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);    // the scene, not the window and its frame, is 1920x1080
            ui.start(stage);
            stage.setFullScreen(false);
            stage.setMaximized(false);
            stage.setWidth(WIDTH);
            stage.setHeight(HEIGHT);
            if (city) {
                call(ui, "anotherCity");
                call(ui, "openCity");
            }
            return null;
        });
    }

    /** Waits, up to MAP_WAIT_MS, for the map's work to be done: MapView.WORKER with nothing queued or running, and the map's frame
     *  count unmoved (a plan or a node come back is drawn the frame after), MAP_STILL_POLLS looks in a row. */
    private static void settleMap() throws Exception {
        long until = System.currentTimeMillis() + MAP_WAIT_MS, last = Long.MIN_VALUE;
        int still = 0;
        while (still < MAP_STILL_POLLS && System.currentTimeMillis() < until) {
            Thread.sleep(MAP_POLL_MS);
            long frames = fx(() -> ui.landScreen.mapView() == null ? -1L : ui.landScreen.mapView().framesDrawn());
            boolean idle = MapView.WORKER.getQueue().isEmpty() && MapView.WORKER.getActiveCount() == 0;
            still = idle && frames == last ? still + 1 : 0;
            last = frames;
        }
    }

    /** The window as it shows now, as a PNG; and, where the page's own scroller holds more, its whole content. */
    static void shoot(String name, File dir) throws Exception {
        // The city's pages by the name past its number ("000-city"): UX2's startsWith("city") on the whole name never held, so
        // the ground was drawn SETTLE_MS after the load, a tile or two of its map painted (the desk chat, 2026-11-29).
        String bare = name.substring(name.indexOf('-') + 1);
        boolean map = bare.startsWith("city") || bare.startsWith("console") || bare.contains("map") || bare.contains("land");
        Thread.sleep(map ? MAP_SETTLE_MS : SETTLE_MS);
        if (map) settleMap();
        fx(() -> {
            Scene sc = scene(ui);
            sc.getRoot().applyCss();
            sc.getRoot().layout();
            png(sc.snapshot(null), new File(dir, name + ".png"));
            // UX27: under every console picture, what stands nearer than PAD to an edge (BottomConsole.pastInset), for any city's run.
            if (bare.startsWith("console")) {
                List<String> past = ui.frame.console.pastInset();
                System.out.println("inset " + name + ": " + (past.isEmpty() ? "nothing within " + (int) BottomConsole.PAD + " px of an edge"
                        : past.size() + " within " + (int) BottomConsole.PAD + " px: " + String.join("; ", past.subList(0, Math.min(6, past.size())))));
            }
            ScrollPane page = pageScroller(sc.getRoot());
            if (page != null && page.getContent().getLayoutBounds().getHeight() > page.getHeight() + 40) {
                png(page.getContent().snapshot(null, null), new File(dir, name + "-whole.png"));
            }
            return null;
        });
    }

    /** The largest scroller on show: the page's own. On show is every ancestor shown too (UX2: the sheet hides the page's scroller on the map). */
    static ScrollPane pageScroller(Node root) {
        List<ScrollPane> all = new ArrayList<>();
        collect(root, all);
        ScrollPane best = null;
        double area = 0;
        for (ScrollPane sp : all) {
            if (!shown(sp) || sp.getContent() == null || sp.getScene() == null) continue;
            double a = sp.getWidth() * sp.getHeight();
            if (a > area) { area = a; best = sp; }
        }
        return best;
    }

    /** Whether a node and every node above it are visible: what the window draws. */
    static boolean shown(Node n) {
        for (Node at = n; at != null; at = at.getParent()) if (!at.isVisible()) return false;
        return true;
    }

    static void collect(Node n, List<ScrollPane> out) {
        if (n instanceof ScrollPane sp) out.add(sp);
        if (n instanceof Parent p) for (Node c : p.getChildrenUnmodifiable()) collect(c, out);
    }

    static void png(WritableImage img, File file) throws Exception {
        int w = (int) img.getWidth(), h = (int) img.getHeight();
        BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        PixelReader r = img.getPixelReader();
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) b.setRGB(x, y, r.getArgb(x, y));
        ImageIO.write(b, "png", file);
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 4) {
            System.out.println("PagePictures FOLDER SLOT MONTHS OUT [PREFIX...]; see the class comment.");
            return;
        }
        if (System.getProperty("prism.order") == null) System.setProperty("prism.order", "sw");
        String cannot = FollowBench.startJavaFx();
        if (cannot != null) {
            System.out.println("PagePictures: JavaFX cannot start here (" + cannot + ").");
            System.exit(1);
        }
        boolean playtest = args[0].equals("playtest");
        boolean founding = args[0].equals("founding");
        Path folder = playtest || founding ? null : Path.of(args[0]);
        int slot = playtest || founding ? 0 : Integer.parseInt(args[1]);
        int months = Integer.parseInt(args[2]);
        File dir = new File(args[3]);
        dir.mkdirs();
        List<String> only = List.of(args).subList(4, args.length);
        try {
            if (playtest) openPlaytest(Integer.parseInt(args[1]));
            else if (founding) openFounding();
            else openCopy(folder, slot);
            System.out.println("loaded month " + fx(() -> g.getMonth()));
            for (int i = 0; i < months; i++) fx(() -> { g.toggleNextMonth(); return null; });
            fx(() -> { ui.redraw(); return null; });
            System.out.println("drawn at month " + fx(() -> g.getMonth()));
            List<Page> walk = fx(() -> pages(ui, g));
            int shot = 0, failed = 0;
            for (Page p : walk) {
                String bare = p.name().substring(4);
                if (!only.isEmpty() && only.stream().noneMatch(bare::startsWith)) continue;
                try {
                    fx(() -> { p.open().run(); return null; });
                    shoot(p.name(), dir);
                    shot++;
                } catch (Exception e) {
                    failed++;
                    Throwable t = e.getCause() == null ? e : e.getCause();
                    System.out.println("FAILED " + p.name() + ": " + t);
                }
            }
            System.out.println(shot + " pictures in " + dir + (failed > 0 ? ", " + failed + " pages failed" : "")
                    + ", month " + fx(() -> g.getMonth()));
            fx(() -> { stage.close(); return null; });
            System.exit(failed > 0 ? 1 : 0);
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }
}
