package ham.citybuildersim.ui;

import ham.citybuildersim.Sector;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The window's frame (UX2): the city's map as the ground of every screen, and the page laid over it - in the panel,
 * {@link #PANEL_WIDTH} px beside the rail, or in the wide sheet from the rail to the map's gutter - with the path line
 * across the page's top.
 *
 * <p>WHY. Until UX2 the window's middle was the page and nothing else; the map was a page of its own, the land office's,
 * laid over the whole window and gone again the moment another page came. Jerus, 2026-11-27: "having the map as the main
 * focus and then just clicking stuff to go deeper while the map still visible in the background ... its a different ui
 * that takes into account the map is still on the screen". UX1's study drew it (docs/queue/UX1-notes.md, mockups 1 to 3)
 * and he took its pick P1 A: one panel beside the rail, a path line with Back, and Wide for a page over the dimmed map.
 * Every page here first opens WIDE and unchanged - today's page node in the sheet at today's width, since the sheet ends
 * at the {@link #GUTTER} the construction tab took - so no figure or control is lost or moved; the page rows (UX9 to
 * UX13) give each page its narrow form for the panel and add its screen to {@link #NARROW}.
 *
 * <p>HOW. UserInterface keeps the stage and the page's scroller; this class lays them: {@link #ground} at the bottom of
 * the stage holds the land office's MapView (its canvas moves into the office's hero while the office's page is on show
 * and back after, its place and zoom kept), {@link #sheet} over it holds the path line and the page's scroller, and
 * {@link #zoom} stands in the gutter at the bottom right, where UX14's console can sit beside it. {@link #place()} runs
 * with the rest of the frame at every draw (UserInterface.placeFrame()). The screen with no page is {@link #GROUND}: the
 * city opens on it, Esc and the close button go to it, and a rail button pressed again while its page is open closes
 * onto it. The path line is read from the screens' own fields - the ones UserInterface.resetSection() forgets - and a
 * crumb lands on its level through the screens' own open methods, so no page changed; the page under a crumb keeps its
 * scroll when you come back to it.
 */
final class Frame {

    /** The screen with no page on show: the map alone, under the strip and beside the rail. */
    static final String GROUND = "showGround";

    /** The panel's width (UX1's P1 A): a 560 px column beside the rail, two thirds of a full-HD window left to the map. */
    static final double PANEL_WIDTH = 560;

    /** The map's own strip at the wide sheet's right, where the zoom stands: the construction tab's 44 px until UX2, so the sheet is today's page width. */
    static final double GUTTER = 44;

    /** The path line's height: the back arrow, the crumbs, Wide and close in one row. */
    static final double PATH_HEIGHT = 40;

    /** A zoom button's side: the gutter less 6 px either side. */
    static final double ZOOM_BUTTON = 32;

    /** The screens whose page has a narrow form for the panel: the alerts' page (UX3), Build's Overview and categories (UX7), Sectors and Government (UX10), People, Services, Infrastructure and the Land office (UX9), Finances (UX11), the Bank and Trade (UX12), Rankings and Construction (UX23); every other page opens wide and unchanged since UX2, and each page row adds its screens. */
    static final Set<String> NARROW = Set.of(AlertsScreen.SCREEN, BuildScreen.SCREEN, "showSectorMenu", "showGovernmentMenu",
            "showPopulationInfoMenu", "showHouseholdMenu", "showServicesStatsMenu", "showInfrastructureMenu", "showLandMenu", "showLandFunding",
            "showLandFellShort", "showFinanceMenu", "showBankMenu", "showForeignMenu", "showRankingsMenu", ConstructionScreen.SCREEN);

    private final UserInterface ui;

    /** The map's layer, at the bottom of the stage: the MapView's pane while the map is on the ground, nothing while it is in the office's hero. */
    final StackPane ground = new StackPane();

    /** The map dimmed under the wide sheet: what the gutter shows of it. Never picked, so the gutter's map still takes the wheel. */
    final Region dim = new Region();

    /** The page: the path line over the page's scroller, as the panel or the wide sheet. */
    final VBox sheet;

    /** The path line, drawn kept. */
    final HBox pathLine = new HBox(Palette.GAP_TIGHT);

    /** The zoom and the legend's door, at the gutter's foot. */
    final VBox zoom = new VBox(6);

    /** The alert row (UX3), laid with the rest of the frame at every draw. */
    final AlertRow alerts;

    /** The needs sidebar (UX4): the bar over the map, its circles alone in the gutter under the wide sheet. */
    final NeedsBar needs;

    /** The city's first goal (FG1): a card under the needs sidebar, shown where the bar stands whole. */
    final GoalCard goal;

    /** The borrow screen's quote (UX15), docked over the map at the panel's right while its page is in the panel: laid here, drawn by the page's own draw (BorrowScreen.draw()). */
    final VBox borrowDock = new VBox();
    final Kept.Pool borrowPool = new Kept.Pool();

    /** Every other page's docked cards (UX22): beside the borrow dock, the same place over the map, shown by its own page's draw. */
    final PageDock dock;

    /** The borrow ticket (UX15): the strip over the map the console's Borrow opens, at the stage's foot. */
    final BorrowTicket ticket;

    final Kept.Pool pathPool = new Kept.Pool();
    private final Kept.Pool groundPool = new Kept.Pool();

    /** The screens drawn in the panel: {@link #NARROW}, and any a check adds for its fixture. */
    final Set<String> narrow = new HashSet<>(NARROW);

    /** Whether the page on show has a narrow form: its screen is one of {@link #narrow}, or it is Finances on Borrow (UX15). */
    boolean narrowPage() { return narrow.contains(ui.currentScreen) || borrowing() || policyPanel(); }

    /** Whether the page on show is the borrow screen. */
    boolean borrowing() {
        return "showFinanceMenu".equals(ui.currentScreen) && ui.financesScreen != null && "Borrow".equals(ui.financesScreen.financeArea);
    }

    /** Whether the page on show is Policy's hub or a page of one of its areas (PolicyScreen.AREAS), drawn in the panel (UX23): an old door's page (Money's currency page, PolicyScreen.OLD_DOORS) stays wide, as today, until what draws it lands (PolicyScreen.oldDoorPage). */
    boolean policyPanel() {
        return "showPolicyMenu".equals(ui.currentScreen) && ui.policyScreen != null && !ui.policyScreen.oldDoorPage();
    }

    /** Whether the page on show is drawn in the panel, so in its narrow form: the sheet is laid before the page is drawn. A page with both forms asks through UserInterface.narrowNow() (UX10). */
    boolean inPanel() { return mode == PANEL; }

    /** A page with a narrow form shown wide (its Wide pressed); a page with none is always wide. */
    private boolean wide;

    /** Screen name from the previous place() call: entering Land from another screen opens in panel mode beside the map (REV-LND1-B r2 #3). */
    private String lastScreen;

    private static boolean isLandScreen(String s) {
        return "showLandMenu".equals(s) || "showLandFunding".equals(s);
    }

    /** How the sheet is laid now: one of the four below, set only when it changes. */
    private int mode = -1;
    private static final int ON_GROUND = 0, WIDE = 1, PANEL = 2, MENU = 3;

    /** Cinematic mode (ReplayMode): the zoom is chrome and goes with the rest. */
    private boolean cinematic;

    /** The page's scroll in pixels at each level of the path the player has left, so a crumb comes back to it. */
    private final Map<String, Double> placeOf = new HashMap<>();

    /** The level on show at the last place(): its scroll is filed under it at a press (file()). */
    private String shownKey;

    /**
     * Moved by every change of level and by another city: a crumb's scroll, put back a pulse after its page opens
     * (jump()), is put back only if nothing has moved it since, so it never lands on a page opened after it (REV-UX2).
     */
    private int restoreTicket;

    private final Label legendDoor;
    private final Label layersDoor;
    /** (LND1-B) Bottom-right map layers popover: Resources, Borders, Nations, Trade routes, plus a link to Map lenses. */
    final VBox layersBox = new VBox(8);
    private boolean layersOpen;
    private HBox layerBordersRow, layerNationsRow, layerTradeRow;
    private Region layerResourcesTrack, layerBordersTrack, layerNationsTrack, layerTradeTrack;
    private Region layerResourcesKnob, layerBordersKnob, layerNationsKnob, layerTradeKnob;
    private Tooltip layerTradeTip;

    /** "On the map", clear of the path's last words. */
    private static final Insets LIGHTS_MARGIN = new Insets(0, 0, 0, 10);

    /** What stands over the map on the ground (UX5): the clicked building's card and the lit set's legend. */
    final MapCards cards;
    /** UX14's crowned shell, kept beside the panel and clear of the zoom. */
    final BottomConsole console;
    private final Label quickDoor;

    Frame(UserInterface ui, ScrollPane page) {
        this.ui = ui;
        this.alerts = new AlertRow(ui);
        this.cards = new MapCards(ui);
        this.needs = new NeedsBar(ui);
        this.goal = new GoalCard(ui, needs, zoom);
        this.ticket = new BorrowTicket(ui, this);
        this.console = new BottomConsole(ui, this);
        this.dock = new PageDock(ui);
        // Under the alert row, right of the panel; its own height and no more than the stage has.
        borrowDock.setMinSize(0, 0);
        borrowDock.setPrefWidth(BorrowScreen.QUOTE_WIDTH);
        borrowDock.setMaxSize(BorrowScreen.QUOTE_WIDTH, Region.USE_PREF_SIZE);
        StackPane.setAlignment(borrowDock, Pos.TOP_LEFT);
        StackPane.setMargin(borrowDock, new Insets(AlertRow.TOP + AlertRow.MARK + 10, 0, 12, PANEL_WIDTH + 12));
        Pieces.showIf(borrowDock, false);
        // The map never pushes the window: whatever its canvas measures, the ground takes the stage's size and clips to it.
        ground.setMinSize(0, 0);
        ground.setPrefSize(0, 0);
        ground.setStyle("-fx-background-color: " + Palette.STAGE + ";");
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(ground.widthProperty());
        clip.heightProperty().bind(ground.heightProperty());
        ground.setClip(clip);

        dim.setStyle("-fx-background-color: rgba(4,8,12,0.6);");
        dim.setMouseTransparent(true);
        dim.setVisible(false);

        pathLine.setAlignment(Pos.CENTER_LEFT);
        pathLine.setMinHeight(PATH_HEIGHT);
        pathLine.setPrefHeight(PATH_HEIGHT);
        pathLine.setMaxHeight(PATH_HEIGHT);
        pathLine.setStyle("-fx-padding: 0 10 0 8; -fx-background-color: " + Palette.PANEL + ";"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");

        sheet = new VBox(0, pathLine, page);
        VBox.setVgrow(page, Priority.ALWAYS);
        // The page's scroller asks for no height of its own: the sheet grows it to its foot, so the page's content never reaches
        // the scroller's height, which at 125% snapped one physical pixel short or long as the content changed (UiSteadyCheck 1).
        page.setPrefHeight(0);
        sheet.setMinWidth(0);
        StackPane.setAlignment(sheet, Pos.TOP_LEFT);
        sheet.setVisible(false);

        legendDoor = zoomButton(Icons.MAP, "The map's key: what each colour and mark means");
        Label in = zoomButton(Icons.PLUS, "Zoom in  (+, or the wheel over the map)");
        Label out = zoomButton(Icons.MINUS, "Zoom out  (-, or the wheel over the map)");
        in.setOnMouseClicked(e -> { MapView m = groundMap(); if (m != null) m.zoomStep(1); });
        out.setOnMouseClicked(e -> { MapView m = groundMap(); if (m != null) m.zoomStep(-1); });
        legendDoor.setOnMouseClicked(e -> {
            MapView m = groundMap();
            if (m != null) keyShown(!m.legendShown());
        });
        zoom.getChildren().addAll(in, out, legendDoor);
        layersDoor = zoomButton(Icons.LAYERS, "Map layers: resources, borders, nations, trade routes and lenses");
        layersDoor.setOnMouseClicked(e -> layersShown(!layersOpen));
        zoom.getChildren().add(layersDoor);
        quickDoor = zoomButton(Icons.BUILD, "Quick build");
        quickDoor.setOnMouseClicked(e -> { layersShown(false); console.open("quick"); });
        zoom.getChildren().add(quickDoor);
        zoom.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        zoom.setPickOnBounds(false);
        StackPane.setAlignment(zoom, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(zoom, new Insets(0, (GUTTER - ZOOM_BUTTON) / 2, 12, 0));
        zoom.setVisible(false);

        buildLayersBox();
    }

    /** (LND1-B) Builds the bottom-right "Show on the map" layers popover once. */
    private void buildLayersBox() {
        layersBox.setMinWidth(220);
        layersBox.setPrefWidth(220);
        layersBox.setMaxSize(220, Region.USE_PREF_SIZE);
        layersBox.setStyle("-fx-background-color: #0f1722; -fx-background-radius: 10;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 10; -fx-border-width: 1;"
                + " -fx-padding: 12 14 12 14; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 16, 0, 0, 4);");
        StackPane.setAlignment(layersBox, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(layersBox, new Insets(0, GUTTER + 12, 12, 0));

        Label head = new Label("SHOW ON THE MAP");
        head.setStyle(Palette.Fonts.sansSemiBold() + " -fx-font-size: 10.5px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");

        Region[] resSw = layerSwitch();
        layerResourcesTrack = resSw[0];
        layerResourcesKnob = resSw[1];
        HBox resRow = layerRow("Resources", MapView.RESOURCES_TIP, resSw[2], () -> { MapView m = groundMap(); if (m != null) m.flipResources(); });

        Region[] borSw = layerSwitch();
        layerBordersTrack = borSw[0];
        layerBordersKnob = borSw[1];
        layerBordersRow = layerRow("Borders", MapView.BORDERS_TIP, borSw[2], () -> { MapView m = groundMap(); if (m != null) m.flipBorders(); });

        Region[] natSw = layerSwitch();
        layerNationsTrack = natSw[0];
        layerNationsKnob = natSw[1];
        layerNationsRow = layerRow("Nations", MapView.NATIONS_TIP, natSw[2], () -> { MapView m = groundMap(); if (m != null) m.flipNations(); });

        Region[] trdSw = layerSwitch();
        layerTradeTrack = trdSw[0];
        layerTradeKnob = trdSw[1];
        layerTradeRow = layerRow("Trade routes", "", trdSw[2], () -> { MapView m = groundMap(); if (m != null) m.flipTrade(); });
        layerTradeTip = Kept.tipOf(layerTradeRow);
        if (layerTradeTip != null) {
            layerTradeTip.setOnShowing(e -> {
                MapView m = groundMap();
                if (m != null && ui.game != null) layerTradeTip.setText(m.tradeTip());
            });
        }

        Region rule = new Region();
        rule.setMinHeight(1);
        rule.setPrefHeight(1);
        rule.setMaxHeight(1);
        rule.setStyle("-fx-background-color: " + Palette.EDGE + ";");

        Label more = new Label("Power, water and more");
        more.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        Region moreGap = new Region();
        HBox.setHgrow(moreGap, Priority.ALWAYS);
        Label chev = new Label("›");
        chev.setStyle(Palette.strong(14, Palette.TEXT_MUTED));
        HBox moreRow = new HBox(6, more, moreGap, chev);
        moreRow.setAlignment(Pos.CENTER_LEFT);
        String moreRest = "-fx-padding: 5 6 5 6; -fx-background-radius: 6; -fx-cursor: hand;";
        moreRow.setStyle(moreRest);
        moreRow.setOnMouseEntered(e -> moreRow.setStyle(moreRest + " -fx-background-color: " + Palette.CONTROL + ";"));
        moreRow.setOnMouseExited(e -> moreRow.setStyle(moreRest));
        moreRow.setOnMouseClicked(e -> {
            layersShown(false);
            console.open("lenses");
            e.consume();
        });
        Tooltip moreTip = new Tooltip("Map lenses: power, water, needs, freight and districts");
        moreTip.setShowDelay(javafx.util.Duration.millis(400));
        Tooltip.install(moreRow, moreTip);

        layersBox.getChildren().addAll(head, resRow, layerBordersRow, layerNationsRow, layerTradeRow, rule, moreRow);
        Pieces.showIf(layersBox, false);
    }

    /** Creates one pill toggle switch: {track, knob, wrapper StackPane}. */
    private static Region[] layerSwitch() {
        Region track = new Region();
        track.setMinSize(32, 18);
        track.setPrefSize(32, 18);
        track.setMaxSize(32, 18);
        Region knob = new Region();
        knob.setMinSize(12, 12);
        knob.setPrefSize(12, 12);
        knob.setMaxSize(12, 12);
        knob.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 6;");
        StackPane wrap = new StackPane(track, knob);
        wrap.setMinSize(32, 18);
        wrap.setPrefSize(32, 18);
        wrap.setMaxSize(32, 18);
        StackPane.setAlignment(knob, Pos.CENTER_LEFT);
        return new Region[] { track, knob, wrap };
    }

    private static void styleSwitch(Region track, Region knob, boolean on) {
        track.setStyle("-fx-background-color: " + (on ? Palette.BUILDING : Palette.CONTROL)
                + "; -fx-background-radius: 9; -fx-border-color: " + (on ? Palette.BUILDING : Palette.EDGE)
                + "; -fx-border-radius: 9; -fx-border-width: 1;");
        knob.setTranslateX(on ? 17 : 3);
    }

    private static HBox layerRow(String name, String tip, Region toggle, Runnable flip) {
        Label lbl = new Label(name);
        lbl.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT));
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = new HBox(8, lbl, gap, toggle);
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 4 6 4 6; -fx-background-radius: 6; -fx-cursor: hand;";
        row.setStyle(rest);
        row.setOnMouseEntered(e -> row.setStyle(rest + " -fx-background-color: " + Palette.CONTROL + ";"));
        row.setOnMouseExited(e -> row.setStyle(rest));
        row.setOnMouseClicked(e -> { flip.run(); e.consume(); });
        Kept.tip(row, tip, 400);
        return row;
    }

    /** (LND1-B) Opens or closes the bottom-right layers popover. */
    void layersShown(boolean out) {
        if (layersOpen == out) return;
        layersOpen = out;
        if (out) {
            MapView m = groundMap();
            if (m != null && m.legendShown()) keyShown(false);
        }
        syncLayers();
    }

    boolean layersOpen() { return layersOpen; }

    /** Refreshes the layers popover's visible switches, toggle positions and door highlight. */
    void syncLayers() {
        MapView m = groundMap();
        boolean canShow = m != null && m.grounded() && !cinematic && mode != MENU;
        if (!canShow) layersOpen = false;
        Pieces.showIf(layersBox, layersOpen && canShow);
        lightLayersDoor(layersOpen && canShow);
        if (ui.prefs == null || m == null) return;
        boolean earth = m.hasEarthLayers();
        boolean trade = m.hasTradeRoutes();
        Pieces.showIf(layerBordersRow, earth);
        Pieces.showIf(layerNationsRow, earth);
        Pieces.showIf(layerTradeRow, trade);
        styleSwitch(layerResourcesTrack, layerResourcesKnob, ui.prefs.isResourcesOnMap());
        styleSwitch(layerBordersTrack, layerBordersKnob, ui.prefs.isBordersOnMap());
        styleSwitch(layerNationsTrack, layerNationsKnob, ui.prefs.isNationsOnMap());
        styleSwitch(layerTradeTrack, layerTradeKnob, ui.prefs.isTradeRoutesOnMap());
        if (layerTradeTip != null && m != null && ui.game != null) layerTradeTip.setText(m.tradeTip());
    }

    /* ----- the layers ----- */

    /** The map's key out, or folded to its button by the zoom (UX5: the button, and the key's own head). */
    void keyShown(boolean out) {
        MapView m = groundMap();
        if (m == null) return;
        if (out && layersOpen) layersShown(false);
        m.legendShown(out);
        lightLegendDoor(out);
    }

    /** The map's pane laid on the ground (MapView, as it expands or comes back): the one child the ground has. */
    void layGround(Region pane) {
        pane.setMinSize(0, 0);
        if (ground.getChildren().size() != 1 || ground.getChildren().get(0) != pane) ground.getChildren().setAll(pane);
    }

    /** ...and taken off it, for the office's hero (MapView.collapse()). */
    void liftGround(Region pane) {
        ground.getChildren().remove(pane);
    }

    /** The map the frame last laid, kept so the menu's pages, which make none, can cover it. */
    private MapView seen;

    /** The land office's map, made if it is not yet: the ground's. */
    private MapView groundMap() {
        return ui.game == null ? null : ui.landScreen.mapView();
    }

    /**
     * The frame laid for the screen on show, with the rest of the frame at every draw: the sheet as the panel, wide, over
     * the whole stage for the menu's own pages, or away for the ground; the map on the ground or in the office's hero; the
     * dim, the zoom, the map's keys; and the path line.
     */
    void place() {
        String screen = ui.currentScreen;
        boolean menu = UserInterface.isGameMenu(screen);
        MapView map = menu ? null : groundMap();
        String tab = ui.replayTabOf(screen);

        // (LND1-B) The map stays grounded on every page; opening the Land office's Buy land panel turns buying tools on directly beside it.
        // REV-LND1-B r2 #3: entering Land from another screen (e.g. Wide Build via rail) opens Land in panel mode so buying tools are immediately ready,
        // while an explicit Wide press while already inside Land stays wide across Land tab switches and redraws.
        if (isLandScreen(screen) && !isLandScreen(lastScreen)) wide = false;
        if (map != null && !map.grounded()) map.ground();
        boolean onGround = GROUND.equals(screen);
        int now = menu ? MENU : onGround ? ON_GROUND : narrowPage() && !wide ? PANEL : WIDE;
        if (!narrowPage()) wide = false;
        lastScreen = screen;
        boolean wantTools = map != null && now == PANEL && "showLandMenu".equals(screen) && !ui.landScreen.zoningTab;
        if (map != null) {
            map.setLandTools(wantTools);
            map.besideLeft(now == PANEL ? PANEL_WIDTH : 0);
        } else if (menu && seen != null) {
            // REV-LND1-B #10: menu pages (Settings, Save, Load, Main Menu) shut down buying tools and clear any active pick.
            seen.setLandTools(false);
            seen.besideLeft(0);
        }
        boolean tools = map != null && map.landTools();
        if (now != mode) {
            lay(now);
            if (ui.toastRoom != null) ui.toastRoom.moved();
        }

        boolean grounded = map != null && map.grounded();
        if (map != null) seen = map;
        // Under the wide sheet, and under the menu's own pages, the map draws no frames of its own (MapView.cover()).
        if (seen != null) seen.cover(seen.grounded() && (now == WIDE || now == MENU));
        Pieces.showIf(zoom, grounded && !cinematic && now != MENU);
        if (grounded) lightLegendDoor(map.legendShown());
        syncLayers();
        Pieces.showIf(quickDoor, ui.prefs.getConsoleLeft() != ham.citybuildersim.GamePrefs.ConsoleWing.QUICK_BUILD
                && ui.prefs.getConsoleRight() != ham.citybuildersim.GamePrefs.ConsoleWing.QUICK_BUILD);
        // W, A, S and D and the map's card keys while the map is in front of the page or beside the panel; under the wide sheet the keys are the page's.
        ui.panKeysTo(grounded && (now == ON_GROUND || now == PANEL) ? map : null);
        // ...and the map in sight draws what the redraw brought, a month or a building, though its pump had stopped with
        // nothing to draw (REV-UX2): on the ground no page of its own draws it again, as the land office's did.
        if (grounded && (now == ON_GROUND || now == PANEL)) map.wake();

        String shown = key(path());
        if (!shown.equals(shownKey)) restoreTicket++;
        shownKey = shown;
        Kept.draw(pathPool, this::drawPath);
        // The alert row (UX3): under the strip, past the panel where it is out and under the land office's map head where that is; in the
        // path line over the wide sheet.
        alerts.place(!menu && !cinematic, now == WIDE, now == PANEL ? PANEL_WIDTH : tools ? map.sideRoom() : 0, tools ? map.headRoom() : 0,
                AlertRow.CLOSE_ROOM + (narrowPage() ? AlertRow.FOLD_ROOM : 0));
        needs.place(map, !menu && map != null && !cinematic, now == WIDE);
        goal.place(map, needs, !menu && map != null && !cinematic && now != WIDE);
        Pieces.showIf(borrowDock, now == PANEL && borrowing() && !cinematic);
        dock.place();
        ticket.place(now == ON_GROUND && GROUND.equals(screen) && !tools && !cinematic, now == PANEL || now == WIDE);
        cards.place(modeName());
        console.place(grounded && !cinematic && !tools && (now == ON_GROUND || now == PANEL), now == PANEL);
    }

    /** The sheet laid for a mode, when the mode changes. */
    private void lay(int now) {
        mode = now;
        boolean page = now != ON_GROUND;
        Pieces.showIf(sheet, page);
        dim.setVisible(now == WIDE);
        Pieces.showIf(pathLine, now == WIDE || now == PANEL);
        String edge = "-fx-background-color: " + Palette.STAGE + "; -fx-border-color: " + Palette.EDGE + ";"
                + " -fx-border-width: 0 1 0 0; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 16, 0, 3, 0);";
        if (now == PANEL) {
            StackPane.setMargin(sheet, null);
            sheet.setPrefWidth(PANEL_WIDTH);
            sheet.setMaxWidth(PANEL_WIDTH);
            sheet.setStyle(edge);
        } else if (now == WIDE) {
            StackPane.setMargin(sheet, new Insets(0, GUTTER, 0, 0));
            sheet.setPrefWidth(Region.USE_COMPUTED_SIZE);
            sheet.setMaxWidth(Double.MAX_VALUE);
            sheet.setStyle(edge);
        } else {
            StackPane.setMargin(sheet, null);
            sheet.setPrefWidth(Region.USE_COMPUTED_SIZE);
            sheet.setMaxWidth(Double.MAX_VALUE);
            sheet.setStyle("-fx-background-color: " + Palette.STAGE + ";");
        }
    }

    /** How the sheet is laid now, for the checks (FrameBench): "ground", "wide", "panel", "menu", or "" before the first place(). */
    String modeName() {
        return switch (mode) {
            case ON_GROUND -> "ground";
            case WIDE -> "wide";
            case PANEL -> "panel";
            case MENU -> "menu";
            default -> "";
        };
    }

    /** Whether a replay is filming the map's picture alone. */
    boolean filming() { return cinematic; }

    /** Cinematic mode on or off (UserInterface.replayCinematic()): the zoom goes with the chrome. */
    void cinematic(boolean on) {
        cinematic = on;
        place();
    }

    /* ----- going places ----- */

    /** The page put away: the ground, the map alone. */
    void showGround() {
        ui.keepMenu(GROUND, this::showGround, groundPool, ui::setPage);
    }

    /** Whether a rail button pressed now closes the frame: its page is open (the panel or the sheet, not the map's own head). */
    boolean closes(String tabKey) {
        return (mode == WIDE || mode == PANEL) && tabKey.equals(ui.replayTabOf(ui.currentScreen));
    }

    /** A rail button pressed puts the land office's buying tools away if open. */
    void leaveMapTools() {
        MapView map = ui.game == null ? null : ui.landScreen.mapView();
        if (map != null && map.landTools()) map.plainGround();
    }

    /** The number keys: 1 to 9 and 0 press the first ten rail buttons. True when the key was one. */
    boolean railKey(KeyCode code) {
        int at = switch (code) {
            case DIGIT1, NUMPAD1 -> 0;  case DIGIT2, NUMPAD2 -> 1;  case DIGIT3, NUMPAD3 -> 2;
            case DIGIT4, NUMPAD4 -> 3;  case DIGIT5, NUMPAD5 -> 4;  case DIGIT6, NUMPAD6 -> 5;
            case DIGIT7, NUMPAD7 -> 6;  case DIGIT8, NUMPAD8 -> 7;  case DIGIT9, NUMPAD9 -> 8;
            case DIGIT0, NUMPAD0 -> 9;
            default -> -1;
        };
        if (at < 0) return false;
        List<String> keys = ui.railKeys();
        if (at < keys.size()) ui.railPress(keys.get(at));
        return true;
    }

    /** Whether Esc is the frame's now: closes the layers popover, a mark's card, console card, borrow ticket, folds wide, or steps/closes the panel. */
    boolean escapeTakes() {
        String screen = ui.currentScreen;
        if (UserInterface.isGameMenu(screen)) return false;
        if (layersOpen || mode == WIDE || mode == PANEL || ticket.showing() || console.showingCard() || alerts.cardOpen()) return true;
        MapView map = ui.game == null ? null : ui.landScreen.mapView();
        return map != null && map.landTools();
    }

    /**
     * Esc: closes the layers menu first, then alert card, console card, borrow ticket, wide sheet, or panel.
     */
    boolean escape() {
        if (!escapeTakes()) return false;
        if (layersOpen) {
            layersShown(false);
        } else if (alerts.cardOpen()) {
            alerts.unpoint();   // a mark's card (UX23) goes first, the page and map keep their place
        } else if (console.escape()) {
            // The page and map keep their place while the console's card closes.
        } else if (ticket.showing()) {
            ticket.close();
        } else if (mode == WIDE && narrowPage()) {
            widen(false);
        } else if (mode == WIDE) {
            showGround();
        } else if (mode == PANEL) {
            up();
        } else {
            showGround();
        }
        return true;
    }

    /** A page with a narrow form shown wide (the path line's Wide, and a page's own "Open wide"), or in the panel again. */
    void widen(boolean on) {
        wide = on;
        ui.redraw();
    }

    /** Back: the level above the page on show, or the map when the page is at its top. */
    void up() {
        List<Crumb> path = path();
        Crumb parent = parent(path);
        if (parent == null) showGround();
        else jump(parent);
    }

    /**
     * A crumb's level opened, the page at the scroll it had when it was left: a pulse later, once the page is laid, and
     * only while that level is still the one on show in the same city (another navigation first, Follow's catch-up
     * among them, would have the scroll land on the page it opened).
     */
    void jump(Crumb c) {
        if (c.go() == null) return;
        Double px = placeOf.get(c.key());
        c.go().run();
        if (px == null || px <= 0) return;
        int ticket = ++restoreTicket;
        String level = c.key();
        Object city = ui.game;
        Platform.runLater(() -> {
            if (ticket == restoreTicket && city == ui.game && level.equals(shownKey)) restore(px);
        });
    }

    /** Another city (a load, a founding: UserInterface.anotherCity()): the last one's scrolls, its Wide and any scroll
     *  still to be put back are forgotten, so none lands on the new city's pages; and what its map had open and lit - the borrow
     *  ticket over it too (UX15) - but in a replay's other month of the same one ({@code keepsCards}). */
    void forget(boolean keepsCards) {
        placeOf.clear();
        shownKey = null;
        restoreTicket++;
        wide = false;
        lastScreen = null;
        layersOpen = false;
        Pieces.showIf(layersBox, false);
        alerts.unpoint();
        borrowPool.forget();
        borrowDock.getChildren().clear();
        dock.forget();
        console.forget(keepsCards);
        if (keepsCards) {
            ticket.redrawn();
            cards.redrawn();
        } else {
            ticket.forget();
            cards.forget();
        }
    }

    /**
     * The page's scroll filed under its level. The scene's filters run it at every press and Esc, before the click's hand
     * moves the page: a page's chip may put its scroller at the top before the page changes (FinancesScreen.toTop()).
     */
    void file() {
        if (shownKey == null) return;
        ScrollPane page = scroller();
        if (page != null) placeOf.put(shownKey, scrollPx(page));
    }

    /**
     * The page's own scroller: the largest one on show in the sheet that has a run (an inner one where the page holds a fixed
     * head over its body, as Finances and Government do), else the sheet's.
     */
    ScrollPane scroller() {
        ScrollPane sheetPage = ui.menuScroller;
        if (sheetPage == null) return null;
        ScrollPane[] best = {null};
        double[] area = {0};
        find(sheetPage, best, area);
        return best[0] != null ? best[0] : sheetPage;
    }

    private static void find(Node n, ScrollPane[] best, double[] area) {
        if (!n.isVisible()) return;
        if (n instanceof ScrollPane sp && run(sp) > 0) {
            double a = sp.getWidth() * sp.getHeight();
            if (a > area[0]) {
                area[0] = a;
                best[0] = sp;
            }
        }
        if (n instanceof javafx.scene.Parent p) for (Node k : p.getChildrenUnmodifiable()) find(k, best, area);
    }

    static double run(ScrollPane page) {
        Node content = page.getContent();
        return content == null ? 0 : content.getLayoutBounds().getHeight() - page.getViewportBounds().getHeight();
    }

    static double scrollPx(ScrollPane page) {
        double run = run(page), span = page.getVmax() - page.getVmin();
        return run > 0 && span > 0 ? (page.getVvalue() - page.getVmin()) / span * run : 0;
    }

    private void restore(double px) {
        ScrollPane sheetPage = ui.menuScroller;
        if (sheetPage == null) return;
        sheetPage.applyCss();
        sheetPage.layout();
        ScrollPane page = scroller();
        double run = page == null ? 0 : run(page);
        if (run > 0) page.setVvalue(page.getVmin() + Math.min(1, px / run) * (page.getVmax() - page.getVmin()));
    }

    /* ----- the path ----- */

    /**
     * One level of the path: its words, its key (the state it lands on), and the hand that opens it, or null for the
     * page's own last level where nothing else opens it.
     */
    record Crumb(String words, String key, Runnable go) { }

    /** The parent of the page on show: the nearest level above it that lands somewhere else, or null at the top. */
    static Crumb parent(List<Crumb> path) {
        if (path.isEmpty()) return null;
        String here = path.get(path.size() - 1).key();
        for (int i = path.size() - 2; i >= 0; i--) {
            Crumb c = path.get(i);
            if (c.go() != null && !c.key().equals(here)) return c;
        }
        return null;
    }

    private static String key(List<Crumb> path) {
        return path.isEmpty() ? "" : path.get(path.size() - 1).key();
    }

    /**
     * The path to the page on show, read from the screens' fields: the rail's area, then its levels as the page's own
     * chips name them. Ends with the page on show.
     */
    List<Crumb> path() {
        String screen = ui.currentScreen;
        List<Crumb> p = new ArrayList<>();
        switch (ui.replayTabOf(screen)) {
            case "build" -> {
                BuildScreen b = ui.buildScreen;
                p.add(new Crumb("Build", "build|" + BuildScreen.BUILD_HOME, b::showOverview));
                if (ConstructionScreen.SCREEN.equals(screen)) {
                    ConstructionScreen c = ui.constructionScreen;
                    // The list is the page (UX23); "Pull down" is its one level, and the old names Timeline and Demolish land on them.
                    String first = ConstructionScreen.LIST, tab = ConstructionScreen.homeOf(c.tab);
                    p.add(new Crumb("Construction", "construction|" + first, () -> c.showTab(first)));
                    if (!first.equals(tab)) p.add(new Crumb(tab, "construction|" + tab, () -> c.showTab(tab)));
                } else {
                    String cat = b.buildCategory;
                    if (!BuildScreen.BUILD_HOME.equals(cat)) p.add(new Crumb(cat, "build|" + cat, () -> b.openCategory(cat)));
                    if ("showBuildFunding".equals(screen)) p.add(new Crumb("Funding", "build|" + cat + "|funding", null));
                    else if (!"handleAllBuildingMenus".equals(screen)) p.add(new Crumb("Not built", "build|" + cat + "|" + screen, null));
                }
            }
            case "land" -> {
                p.add(new Crumb("Land office", "land", ui.landScreen::showLandMenu));
                if ("showLandFunding".equals(screen)) p.add(new Crumb("Funding", "land|funding", null));
                else if ("showLandFellShort".equals(screen)) p.add(new Crumb("Not bought", "land|short", null));
            }
            case "population" -> {
                p.add(new Crumb("People", "people", ui.peopleScreen::showPopulationInfoMenu));
                if ("showHouseholdMenu".equals(screen)) p.add(new Crumb("Household money", "people|household", ui.peopleScreen::showHouseholdMenu));
            }
            case "services" -> {
                ServicesScreen s = ui.servicesScreen;
                String home = ServicesScreen.SERVICE_AREA_HOME, top = ServicesScreen.SERVICE_HOME;
                String area = s.serviceArea, page = s.servicePage;
                p.add(new Crumb("Services", "services|" + home + "|" + top, () -> s.open(home, top)));
                p.add(new Crumb(area, "services|" + area + "|" + top, () -> s.open(area, top)));
                if (!top.equals(page)) p.add(new Crumb(page, "services|" + area + "|" + page, () -> s.open(area, page)));
            }
            case "infrastructure" -> {
                InfrastructureScreen s = ui.infrastructureScreen;
                String first = InfrastructureScreen.INFRA_PAGES[0], page = s.infraPage;
                p.add(new Crumb("Infrastructure", "infrastructure|" + first, () -> s.open(first)));
                if (!first.equals(page)) p.add(new Crumb(page, "infrastructure|" + page, () -> s.open(page)));
            }
            case "sector" -> {
                SectorScreen s = ui.sectorScreen;
                Sector open = s.openSector;
                String page = s.sectorPage;
                p.add(new Crumb("Sectors", "sector", () -> s.openTop(SectorScreen.TOP_PAGES[1])));
                if (open == null && s.economy) p.add(new Crumb(SectorScreen.TOP_PAGES[0], "sector|economy", null));
                if (open == null && s.chainOpen()) {
                    p.add(new Crumb("The chain", "sector|chain", null));
                    p.add(new Crumb("Picture".equals(s.chainView) ? "The picture" : "By stage", "sector|chain|" + s.chainView, null));
                }
                if (open != null) {
                    String name = open.label();
                    p.add(new Crumb(name, "sector|" + name + "|" + SectorScreen.SECTOR_HOME,
                            () -> s.openSectorBooks(open, SectorScreen.SECTOR_HOME)));
                    if (!SectorScreen.SECTOR_HOME.equals(page)) p.add(new Crumb(page, "sector|" + name + "|" + page, () -> s.open(page)));
                }
            }
            case "government" -> {
                GovernmentScreen s = ui.governmentScreen;
                String first = GovernmentScreen.GOV_PAGES[0], page = s.govPage;
                p.add(new Crumb("Government", "government|" + first, () -> s.open(first, null)));
                if (!first.equals(page)) p.add(new Crumb(page, "government|" + page, () -> s.open(page, null)));
            }
            case "finances" -> {
                FinancesScreen s = ui.financesScreen;
                String area = s.financeArea, page = s.financePage;
                p.add(new Crumb("Finances", "finances", () -> s.open(null, null, null)));
                // A borrowing's result and a foreign default are pages of their own, after the borrowing.
                if ("showDebtResultMenu".equals(screen)) p.add(new Crumb("The borrowing", "finances|result", null));
                else if ("showForeignDefaultMenu".equals(screen)) p.add(new Crumb("The default", "finances|default", null));
                // The borrow screen is one page at home and abroad (UX15), so its crumb is its own last level.
                else if ("Borrow".equals(area)) p.add(new Crumb(area, "finances|Borrow", () -> s.open(area, page, null)));
                else if (area != null) {
                    p.add(new Crumb(area, "finances|" + area, () -> s.open(area, null, null)));
                    String[] under = s.openCrumb();
                    // The path carries the depth (UX11): a line's page, what closing it is, a security of the fund; an area of one page has no level of its own.
                    if (under != null) for (int i = 0; i < under.length; i++) p.add(new Crumb(under[i], "finances|" + area + "|" + under[i], s.crumbDoor(i)));
                    else if (page != null && !FinancesScreen.FINANCE_HOME.equals(page) && FinancesScreen.pagesOf(area).length > 1
                            && !page.equals(FinancesScreen.pagesOf(area)[0])) {
                        p.add(new Crumb(page, "finances|" + area + "|" + page, () -> s.open(area, page, null)));
                    }
                }
            }
            case "bank" -> {
                BankScreen s = ui.bankScreen;
                p.add(new Crumb("Bank", "bank", s::openOverview));
                if (BankScreen.COMMERCIAL.equals(s.side)) {
                    p.add(new Crumb(BankScreen.COMMERCIAL, "bank|commercial", s::openOverview));
                    String page = s.bankPage;
                    if (s.bankArea != null && page != null) p.add(new Crumb(page, "bank|commercial|" + page, () -> s.openPage(page)));
                } else if (BankScreen.CENTRAL.equals(s.side)) {
                    String top = CentralBankScreen.OVERVIEW, page = s.central.page;
                    p.add(new Crumb(BankScreen.CENTRAL, "bank|central|" + top, () -> s.openCentral(top)));
                    if (page != null && !top.equals(page)) p.add(new Crumb(page, "bank|central|" + page, () -> s.openCentral(page)));
                } else if (BankScreen.BONDS.equals(s.side)) {
                    p.add(new Crumb(BankScreen.BONDS, "bank|bonds", s::openBonds));
                }
            }
            case "trade" -> {
                TradeScreen s = ui.tradeScreen;
                String page = s.tradePage;
                p.add(new Crumb("Trade", "trade|" + TradeScreen.TRADE_HOME, s::openOverview));
                if (page != null && !TradeScreen.TRADE_HOME.equals(page)) p.add(new Crumb(TradeScreen.pageWords(page), "trade|" + page, () -> s.open(page)));
            }
            case "policy" -> {
                PolicyScreen s = ui.policyScreen;
                String area = s.policyArea, page = s.policyPage;
                p.add(new Crumb("Policy", "policy", s::openHub));
                if (area != null) {
                    p.add(new Crumb(area, "policy|" + area, () -> s.open(area, null)));
                    if (page != null && !PolicyScreen.POLICY_HOME.equals(page) && !PolicyScreen.firstPage(area, page)) {
                        String words = page.startsWith("zone:") ? s.zoning.nameOf(page.substring(5)) : page;
                        p.add(new Crumb(words, "policy|" + area + "|" + page, () -> s.open(area, page)));
                    }
                }
            }
            case "alerts" -> {
                AlertsScreen s = ui.alertsScreen;
                p.add(new Crumb("Alerts", "alerts|" + AlertsScreen.ALL, s::openList));
                if (s.kind() != null) {
                    ham.citybuildersim.Alerts.Kind k = s.kind();
                    p.add(new Crumb(s.words(), "alerts|" + k, () -> s.open(k)));
                } else if (!AlertsScreen.ALL.equals(s.tab())) {
                    String tab = s.tab();
                    p.add(new Crumb(tab, "alerts|" + tab, () -> s.openTab(tab)));
                }
            }
            case "reports" -> p.add(new Crumb("History", "reports", ui.historyScreen::showHistoryMenu));
            case "rankings" -> p.add(new Crumb("Rankings", "rankings", ui.rankingsScreen::showRankingsMenu));
            default -> { }
        }
        return p;
    }

    /* ----- the path line, drawn kept ----- */

    private void drawPath() {
        List<Crumb> path = path();
        String screen = ui.currentScreen;
        boolean panel = mode == PANEL, narrowPage = narrowPage();
        List<Node> kids = new ArrayList<>();

        Crumb parent = parent(path);
        kids.add(Kept.scope("back", () -> button(Icons.BACK, null,
                parent == null ? "Back to the map" : "Back to " + parent.words() + (panel ? "  (Esc)" : ""), this::up)));

        String here = key(path);
        for (int i = 0; i < path.size(); i++) {
            Crumb c = path.get(i);
            boolean last = i == path.size() - 1;
            boolean link = !last && c.go() != null && !c.key().equals(here);
            int at = i;
            kids.add(Kept.scope("crumb" + at, () -> crumb(c, at > 0, last, link)));
        }

        // (UX5) A page over the map with buildings of its own: the map comes forward with them lit. In the panel they light beside it.
        // It stands with the path, clear of the alert row at the line's right.
        if (!panel && cards.pageLights()) {
            Node lights = Kept.scope("lights", () -> button(Icons.MAP, "On the map", "The map with this page's buildings lit",
                    () -> cards.showPage(path.isEmpty() ? null : path.get(path.size() - 1))));
            HBox.setMargin(lights, LIGHTS_MARGIN);
            kids.add(lights);
        }
        Region gap = Kept.scope("gap", () -> {
            Region g = Kept.region();
            HBox.setHgrow(g, Priority.ALWAYS);
            return g;
        });
        kids.add(gap);
        // (UX23) Construction's head: Pull down, the list of what may come down, beside Wide; on its own page it is the crumb.
        if (ConstructionScreen.SCREEN.equals(screen) && ui.constructionScreen.docked()) {
            // ...docked beside the panel (slice 18) it reads "× Pull down", and puts it away: the list stands alone.
            kids.add(Kept.scope("pulldown-away", () -> button(Icons.HAMMER, ConstructionScreen.AWAY, "Put Pull down away: the list of sites alone",
                    () -> ui.constructionScreen.showTab(ConstructionScreen.LIST))));
        } else if (ConstructionScreen.SCREEN.equals(screen) && !ConstructionScreen.PULL_DOWN.equals(ConstructionScreen.homeOf(ui.constructionScreen.tab))) {
            kids.add(Kept.scope("pulldown", () -> button(Icons.HAMMER, ConstructionScreen.PULL_DOWN, "The buildings that may come down, by kind",
                    () -> ui.constructionScreen.showTab(ConstructionScreen.PULL_DOWN))));
        }
        if (panel) {
            kids.add(Kept.scope("wide", () -> button(Icons.EXPAND, "Wide", "The page over the whole map", () -> widen(true))));
        } else if (narrowPage) {
            kids.add(Kept.scope("fold", () -> button(Icons.BACK, "Back to the panel", "The page beside the map again  (Esc)", () -> widen(false))));
        }
        kids.add(Kept.scope("close", () -> button(Icons.CLOSE, null,
                "Close: back to the map" + (panel || narrowPage ? "" : "  (Esc)"), this::showGround)));
        Kept.set(pathLine.getChildren(), kids);
    }

    /** One crumb: a separator before it but the first, its words as a link to its level, the page's own in the heading's colour. */
    private HBox crumb(Crumb c, boolean separated, boolean last, boolean link) {
        Label sep = Kept.label("›");
        sep.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.TEXT_MUTED) + " -fx-padding: 0 2 0 2;");
        Kept.give(sep.visibleProperty(), separated);
        Kept.give(sep.managedProperty(), separated);
        Label words = Kept.label(c.words());
        words.setMinWidth(Region.USE_PREF_SIZE);
        String rest = last ? Palette.Fonts.sansSemiBold() + " -fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                : "-fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_LABEL + ";";
        String hover = rest + " -fx-underline: true; -fx-cursor: hand;";
        words.setStyle(link && words.isHover() ? hover : rest + (link ? " -fx-cursor: hand;" : ""));
        if (link) {
            Kept.give(words.onMouseEnteredProperty(), e -> words.setStyle(hover));
            Kept.give(words.onMouseExitedProperty(), e -> words.setStyle(rest + " -fx-cursor: hand;"));
            Kept.give(words.onMouseClickedProperty(), e -> jump(c));
            Kept.tip(words, "Up to " + c.words(), 400);
        }
        HBox box = Kept.row(2, sep, words);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMinWidth(Region.USE_PREF_SIZE);
        return box;
    }

    /** A button of the path line: an outline icon, its words if any, its tip, and what it does. */
    private Label button(String svg, String words, String tip, Runnable go) {
        Label b = Kept.label(words == null ? "" : words, Pieces.icon(svg, Palette.TEXT_LABEL, 14));
        b.setGraphicTextGap(words == null ? 0 : 6);
        b.setMinWidth(Region.USE_PREF_SIZE);
        String rest = "-fx-font-size: 12px; -fx-text-fill: " + Palette.TEXT + "; -fx-background-color: " + Palette.CONTROL + ";"
                + " -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand;"
                + " -fx-padding: " + (words == null ? "5 7 5 7" : "4 10 4 8") + ";";
        b.setStyle(rest + " -fx-border-color: " + (b.isHover() ? Palette.TEXT_LABEL : Palette.EDGE) + ";");
        Kept.give(b.onMouseEnteredProperty(), e -> b.setStyle(rest + " -fx-border-color: " + Palette.TEXT_LABEL + ";"));
        Kept.give(b.onMouseExitedProperty(), e -> b.setStyle(rest + " -fx-border-color: " + Palette.EDGE + ";"));
        Kept.give(b.onMouseClickedProperty(), e -> go.run());
        Kept.tip(b, tip, 400);
        return b;
    }

    /* ----- the zoom, made once ----- */

    private static Label zoomButton(String svg, String tip) {
        Label b = new Label("", Pieces.makeIcon(svg, Palette.TEXT_LABEL, 16, false));
        b.setAlignment(Pos.CENTER);
        b.setMinSize(ZOOM_BUTTON, ZOOM_BUTTON);
        b.setPrefSize(ZOOM_BUTTON, ZOOM_BUTTON);
        b.setMaxSize(ZOOM_BUTTON, ZOOM_BUTTON);
        String rest = "-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6; -fx-border-radius: 6;"
                + " -fx-border-width: 1; -fx-cursor: hand;";
        b.setStyle(rest + " -fx-border-color: " + Palette.EDGE + ";");
        b.setOnMouseEntered(e -> b.setStyle(rest + " -fx-border-color: " + Palette.TEXT_LABEL + ";"));
        b.setOnMouseExited(e -> b.setStyle(rest + " -fx-border-color: " + Palette.EDGE + ";"));
        Tooltip t = new Tooltip(tip);
        t.setShowDelay(javafx.util.Duration.millis(400));
        Tooltip.install(b, t);
        return b;
    }

    /** The legend's door lit while the legend is out. */
    private void lightLegendDoor(boolean out) {
        lightZoomDoor(legendDoor, out);
    }

    /** The layers door lit while the layers popover is out. */
    private void lightLayersDoor(boolean out) {
        lightZoomDoor(layersDoor, out);
    }

    private static void lightZoomDoor(Label door, boolean out) {
        String rest = "-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand;";
        String want = rest + " -fx-background-color: " + (out ? Palette.RAISED : Palette.PANEL) + ";"
                + " -fx-border-color: " + (out ? Palette.TEXT_LABEL : Palette.EDGE) + ";";
        if (!want.equals(door.getStyle())) door.setStyle(want);
    }
}
