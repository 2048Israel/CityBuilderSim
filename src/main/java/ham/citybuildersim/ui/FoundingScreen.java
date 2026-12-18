package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * Found a city: two steps in a panel at the left of the menu's globe - where, its name and its money; then its starting policies - and the
 * dive into the spot that founds it.
 *
 * WHY THIS IS TWO STEPS ON THE GLOBE (GLB1-B, 2026-12-17). It was one page over the dimmed backdrop (0.7.10, the mockups' Found.dc.html), and
 * then the opening policies' popup (FO2) after the city was founded: a 1,200 px panel of two columns with a 560 x 270 globe of its own,
 * which scrolled 160 px at 1280 x 720 with Found below the window's edge, and a second globe - the main menu's - behind it that the page threw
 * away to draw its own. Jerus (GLB1, point 3): founding is the main screen's globe with a panel beside it. Step 1 is Where, Name, Starting
 * money and More options; step 2 is the starting policies (OpeningPolicies, whose promises go on the city as it is founded); a click on the
 * globe picks the spot (MenuGlobe's founding mode), and Start dives into it and founds. Nothing is founded until Start, and nothing here
 * scrolls: the rest of what the old page held - the money's name and sign, the amounts of a custom start, gold, the world and
 * its path - is More options, a second panel beside the first, of two columns where one would not fit a 720 px window.
 *
 * EVERY FIGURE IS THE MODEL'S. The currency's name, code and symbols are Currency.fromCityName() and Currency.typed(); the presets and the
 * bounds on a custom founding are Founding's; and whether the city can be founded, and if not why, is Founding.problem(). The page holds the
 * player's half-made choices between redraws and nothing else. It says how hard a start is and never what the money buys (0.7.20; Jerus:
 * "even the screen shouldnt say what the money could buy").
 *
 * A REDRAW KEEPS THE GLOBE. MenuGlobe stops a flight, lets go of its keys and reads its saves again each time it leaves the scene and
 * returns, so a choice, a step or a panel's opening rebuilds the two panels only (UserInterface.clearMenu()'s keepPage); the page's first
 * draw, on entering, is the one that empties the title layer, and the globe it puts there is the one the main screen handed over, so the
 * camera does not jump. TYPING DOES NOT REDRAW EITHER: a keystroke refreshes the lines that depend on it - the currency, the cards' figures,
 * the custom bounds, whether Next is lit and why not - so the field typed in keeps its focus and its caret.
 *
 * THE EARTH (0.7.121, batch E4; Jerus's answers of 2026-10-10: Earth for new cities, the generated world kept as the other choice). The
 * spot picked is measured on a worker (EarthSite.measure(): the site the snap found, the ground within 5 km, the nearest water, the
 * geology and iron); a refusal (the sea, ice) keeps Next dark, a warning (a desert, no water near) does not. The seed decides the city's
 * detail below the data; Random rolls it and picks a place that passes the site test. A generated world has no spot, and the globe is
 * only to look at.
 *
 * AND THE QUICK START (TOUR1, 2026-12-11; Jerus: "Yes, send it"). On the real Earth, in a player's launch (UserInterface.launched()), the
 * page opens with Random already pressed, on a good first spot, and the city named for its place (FoundingName's rule, so a name the
 * player typed first stays). The tutorial's route (TOUR2) is one step: Start the city founds from step 1 with no promises, and the tour
 * starts on it.
 *
 * THE CITY FOUNDED IS THE ONE SHOWN AT START (REV-GLB1-B round 1, 2026-12-17). Step 2 and the dive lock the place: no click on the globe picks,
 * and Back gives it back; the dive locks the whole panel too. A pending Earth lookup is neither the Earth nor a generated world, so Next
 * waits on it. Text in the search shows its hits or "No place found." with Next off, and any pick empties it. Random empties the spot until its
 * answer. Every answer a worker owes the page (the lookup, Random, the quick start, a card) and the dive's landing is for one visit - raised by
 * show() and by leaving - and is dropped unless that visit, the screen and the globe are still the page's. No city is founded while an exit's
 * question or save is up (UserInterface.exitAsked()): the landing that finds one founds nothing and gives the page back.
 */
public final class FoundingScreen {

    /** This screen's name for clearMenu(), the key filter and isGameMenu(). */
    static final String SCREEN = "showFoundingScreen";

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    private final UserInterface ui;

    FoundingScreen(UserInterface ui) { this.ui = ui; }

    /* ------------------------------------------------ the choices, between redraws */

    /** The name as the field reads, mirrored from `name`, which knows whether a place or the player wrote it (FN1). */
    private String cityName = "";
    private final FoundingName name = new FoundingName();
    private boolean ownCurrency;
    private boolean tableOpen, fillingCurrency;
    private String spotCountry, pinnedCity, rateText;
    private CurrencyTable.Entry model;
    private TextField rateField, moneyField, codeField, signField;
    private Label rateCode;
    private String typedName, typedCode;
    /** The typed money's sign and its place (FM1): "$" before the figure until the player types another or moves it. */
    private String typedSign = Currency.SYMBOL;
    private boolean signAfter;
    private Founding.Preset preset = Founding.Preset.STANDARD;
    /** A custom founding, as typed: millions of the city's money, and millions of US dollars. */
    private String customCash = "", customUsd = "";
    /** The world's seed, as typed or rolled. */
    private String worldSeed = String.valueOf(Founding.DEFAULT_WORLD_SEED);
    /** The path of the world beyond the city (WN1): Historical or Random. */
    private Nations.Path path = Nations.DEFAULT_PATH;
    /** The "start on gold" box beside the money (FB14; GD3-F, spec-gold-money 4.3): off until ticked, kept in the founding (Founding.withGold()). */
    private boolean startOnGold = false;
    /** The path's seed, as typed or rolled: not the ground's (WN1). */
    private String pathSeed = String.valueOf(Nations.DEFAULT_SEED);

    /** The real Earth or the generated world (0.7.121): Earth when its data is here. */
    private boolean earth;
    /** What the game found when it looked for the Earth's data; null while it is looking. */
    private EarthSite.Data earthData;
    /** The spot picked, degrees; NaN until one is. */
    private double spotLat = Double.NaN, spotLon = Double.NaN;
    /** The place it was picked by, from the search or Random; null for a click. */
    private String spotPlace;
    /** The card for the spot, and the key it was measured for; null while it is measured. */
    private EarthSite.Card card;
    private World.Key cardKey;
    /** The search as typed. */
    private String searchText = "";

    /** How many places the search has picked: after one, its Enter is Next's (FirstHourCheck 9). */
    private int picked;
    int picked() { return picked; }

    /* ------------------------------------------------ the page's state (GLB1-B) */

    /** The globe the page is drawn on: the main screen's, handed over by show(). */
    private MenuGlobe globe;
    /** Where the panels are: the one child of the title layer besides the globe, kept across redraws. */
    private HBox host;
    /** The step on show: 1, Where and the money; 2, the starting policies. */
    private int step = 1;
    /** The second panel of step 1 (More options) and of step 2 (Fine-tune) is open. */
    private boolean moreOpen, fineOpen;
    /** The tutorial's route (TOUR2): one step, whose button founds. Read of the window when the page is shown. */
    private boolean tutorial;
    /** Start was pressed and the globe is diving: nothing on the page founds, or goes back, until it lands. */
    private boolean diving;
    /**
     * The visit: raised by show() and by leaving the page, so work for a card that was left (a lookup, Random, the quick start, a measure, the
     * landing) is dropped when it lands unless its visit, the screen and the globe are still the page's (REV-GLB1-B round 1, 7).
     */
    private long visit;

    /* ------------------------------------------------ what a keystroke refreshes */

    private Label currencyLine, customTreasury, whyNot;
    /** The Where line of a generated world, which names its seed: written again as the seed is typed or rolled. */
    private Label whereSeed;
    /** The custom amounts' bounds and the gold box's words, tooltips written in the money being chosen (GLB1-B: no small line under a control). */
    private Tooltip boundsTip, goldTip;
    private Button primary, backButton, beforeChip, afterChip;
    /** The preset cards' figures and tips, written in the money being chosen: refresh() rewrites them on a keystroke, which redraws nothing. */
    private final java.util.Map<Founding.Preset, Label> cardFigures = new java.util.EnumMap<>(Founding.Preset.class);
    private final java.util.Map<Founding.Preset, Tooltip> cardTips = new java.util.EnumMap<>(Founding.Preset.class);
    private TextField nameField, searchField, seedField, pathSeedField;
    private VBox spotBox;
    /** The seed's field is being written by the page, not typed in. */
    private boolean seedWrite;
    /** The seed typed on the Earth measures the spot again once the player stops typing. */
    private PauseTransition seedWait;

    /** Where OpeningBench holds a worker's answer and the dive's landing to land them late; null in play, where an answer is Platform.runLater and the landing runs as it ends. */
    private volatile java.util.function.Consumer<Runnable> held;
    void holding(java.util.function.Consumer<Runnable> to) { held = to; }

    /** A worker's answer on the FX thread. */
    private void later(Runnable answer) {
        java.util.function.Consumer<Runnable> to = held;
        if (to != null) to.accept(answer);
        else Platform.runLater(answer);
    }

    /** The dive's landing, run as the dive ends. */
    private void landing(Runnable landed) {
        java.util.function.Consumer<Runnable> to = held;
        if (to != null) to.accept(landed);
        else landed.run();
    }

    /** The worker the card is measured on, one at a time. */
    private static final ExecutorService CARDS = MapView.Worker.named("founding-card", Thread.NORM_PRIORITY, false);

    /**
     * Which measurement is the latest: a card that comes back for an older one is dropped. Volatile: the quick start's
     * draws read it on the worker and stop once it moves (REV-TOUR1, 2026-12-12); only the FX thread writes it.
     */
    private volatile long cardAsked;
    /** The key being measured and which ask it is, so a redraw does not ask for it twice. */
    private World.Key measuringKey;
    private long measuringAsked;
    /** The ask Random has out, until its answer or a later ask: the spot is empty meanwhile, and says so (REV-GLB1-B round 1, 8). */
    private long seeking;

    /** Whether work begun in this visit, on this globe, is still wanted: the page is on, and no later visit or leaving has come since. */
    private boolean wanted(long mine, MenuGlobe on) {
        return mine == visit && on == globe && SCREEN.equals(ui.currentScreen);
    }

    /** The page left (UserInterface.clearMenu): what it still owes its card is dropped, and a dive that was under way is over. */
    void leaving() {
        visit++;
        cardAsked++;
        diving = false;
        if (seedWait != null) seedWait.stop();
        seedWait = null;
        forgetControls();
        host = null;
        globe = null;
    }

    /* ------------------------------------------------ the page's measures */

    /** A panel's width: its content (OpeningPolicies.PANEL_INNER, 360) and the padding either side. */
    static final double PANEL_PAD = 20;
    static final double PANEL_W = OpeningPolicies.PANEL_INNER + 2 * PANEL_PAD;

    /** The panels' distance from the window's left and top edges. */
    static final double MARGIN_LEFT = 40, MARGIN_TOP = 24;

    /** Between the first panel and the second, and between the second's two columns. */
    static final double PANELS_GAP = 12, COLUMN_GAP = 20;

    /** The tallest the second panel may be in one column: the least window, 720 px high, less the margin above and below; past it More options is two columns. */
    static final double FIT_HEIGHT = 720 - 2 * MARGIN_TOP;

    /** The most hits the search shows in place of the spot's lines. */
    static final int HITS_SHOWN = 4;

    /** The World's field: room for a seed of nineteen digits and a sign in the figures' face at 14 px (0.7.56). */
    static final double SEED_FIELD = 200;

    /** The own amounts' fields (millions): room for the Standard figures as they open, written whole (eighteen digits at 14 px, 126 px) and the field's padding (REV-GLB1-B round 1, 14). */
    static final double AMOUNT_FIELD = 160;

    /** The path's seed field (WN1): room for a rolled seed's nine digits in the figures' face at 14 px, so the row of chips, field and dice fits a panel's 360 px. */
    static final double PATH_SEED_FIELD = 120;

    /* =====================================================================
       SHOWING THE PAGE
       ===================================================================== */

    /** From a bench: a fresh page on a globe of its own, no saves on it. */
    void show() { show(new MenuGlobe(List.of(), (view, city) -> { })); }

    /** From the main menu, on its globe: a fresh page on the defaults, whatever was typed last time. */
    void show(MenuGlobe on) {
        long mine = fresh(on);
        // The Earth, when its data is here (0.7.121): looked for off the screen's thread, the page redrawn when it is known.
        CARDS.submit(() -> {
            EarthSite.Data d = EarthSite.gameData();
            if (d.here()) d.reader().places();
            CurrencyTable.prepare();
            later(() -> {
                if (!wanted(mine, on)) return;
                earthData = d;
                earth = d.here();
                rebuild();
                // THE QUICK START (TOUR1): on the real Earth, in a player's launch, the page opens with Random already pressed, on a good first spot.
                if (earth && ui.launched() && Double.isNaN(spotLat)) quickStart();
            });
        });
        enter();
        // The name is where a player's hands go first; Enter goes on from it.
        if (nameField != null) {
            nameField.requestFocus();
            nameField.selectAll();
        }
    }

    /**
     * From PagePictures (REV-GLB1-B round 1, 13): step 2 as a picture draws it, on the generated world of this seed and path, no Earth looked
     * for, with every question answered so, and Fine-tune open or shut. Nothing is founded, and nothing is owed to a worker.
     */
    void showPicture(MenuGlobe on, long seed, OpeningPolicies.Choice answer, boolean fine) {
        fresh(on);
        name.edited(Founding.DEFAULT_CITY_NAME);
        cityName = name.text();
        worldSeed = String.valueOf(seed);
        pathSeed = String.valueOf(Nations.DEFAULT_SEED);
        earthData = new EarthSite.Data(null, "No Earth in a picture.");
        earth = false;
        for (OpeningPolicies.Question q : OpeningPolicies.QUESTIONS) ui.openingPolicies.choose(q, answer);
        step = 2;
        fineOpen = fine;
        enter();
    }

    /** A new visit on this globe: the page on its defaults, whatever was typed last time, and its answer to the Earth still to come. Its token. */
    private long fresh(MenuGlobe on) {
        globe = on;
        // A new visit: nothing a worker still owes the last one lands on this one (REV-GLB1-B round 1, 7).
        long mine = ++visit;
        cardAsked++;
        if (seedWait != null) seedWait.stop();
        tutorial = ui.tourAfterFounding;
        step = 1;
        moreOpen = false;
        fineOpen = false;
        diving = false;
        ui.openingPolicies.reset();
        name.reset();
        cityName = name.text();
        ownCurrency = false;
        spotCountry = pinnedCity = rateText = typedName = typedCode = null;
        model = null;
        tableOpen = false;
        typedSign = Currency.SYMBOL;
        signAfter = false;
        preset = Founding.Preset.STANDARD;
        // Custom opens on the Standard figures, in millions, for the player to move.
        customCash = customUsd = null;
        // A new world every time the page opens (spec-land, J1a): the dice's first roll.
        worldSeed = String.valueOf(Founding.rollWorldSeed());
        // ...and the path of the world beyond it (WN1): the default (Random since WN3), and a path seed rolled as the ground's is.
        path = Nations.DEFAULT_PATH;
        pathSeed = String.valueOf(Founding.rollWorldSeed());
        startOnGold = false;
        // No spot, and the Earth not known yet: show() looks for it.
        spotLat = spotLon = Double.NaN;
        spotPlace = null;
        card = null;
        cardKey = null;
        measuringKey = null;
        searchText = "";
        earthData = null;
        earth = false;
        return mine;
    }

    /** What the globe asks of the page: a click on land picks the spot, and the view centred on the spot is the spot's own world. */
    private final MenuGlobe.Site site = new MenuGlobe.Site() {
        @Override public void picked(double lat, double lon) {
            if (step != 1 || diving) return;
            spotPlace = null;
            pick(lat, lon, false);
        }

        @Override public World.Key key(double lat, double lon) {
            Long s = seed();
            boolean on = s != null && !Double.isNaN(spotLat) && Math.abs(lat - spotLat) < 1e-7
                    && Math.abs(Math.IEEEremainder(lon - spotLon, 360)) < 1e-7;
            return on ? World.Key.earth(s, spotLat, spotLon, EarthData.EARTH_2) : World.Key.earth(Founding.DEFAULT_WORLD_SEED, lat, lon, EarthData.EARTH_2);
        }
    };

    /** The page's first draw, on a screen change: the title layer is emptied and holds the globe and the panels' host. */
    private void enter() {
        ui.clearMenu(SCREEN, this::draw);
        host = new HBox(PANELS_GAP);
        host.setAlignment(Pos.TOP_LEFT);
        host.setFillHeight(false);
        host.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(host, Pos.TOP_LEFT);
        StackPane.setMargin(host, new Insets(MARGIN_TOP, 0, 0, MARGIN_LEFT));
        ui.titleContent().getChildren().addAll(globe, host);
        globe.found(site);
        panels();
    }

    /** Whether the page's host and the globe stand on the title layer of this screen, as enter() left them. */
    private boolean onTheLayer() {
        return host != null && globe != null && host.getParent() == ui.titleContent() && globe.getParent() == ui.titleContent()
                && SCREEN.equals(ui.currentScreen);
    }

    /**
     * The page built again from nothing, as the page's own changes ask for it (a step, a second panel, a choice that changes what is drawn):
     * every control new, over the title layer's own children, so the globe never leaves the scene.
     */
    void rebuild() {
        if (!onTheLayer()) {
            enter();
            return;
        }
        ui.clearMenu(SCREEN, this::draw, true);
        panels();
    }

    /**
     * Every draw the window asks of the page (UserInterface.redraw): the page as it stands, its figures and lines written again in the nodes on show.
     * A redraw with nothing changed makes, loses and moves no node, and the control that had the focus keeps it (REV-GLB1-B round 1, 16); a page
     * built new is the same page (OpeningPoliciesCheck 7).
     */
    void draw() {
        if (!onTheLayer()) {
            enter();
            return;
        }
        ui.clearMenu(SCREEN, this::draw, true);
        written();
    }

    /** What a page's nodes are told once they are built, or when nothing about the page itself has changed: the lock, the figures, the spot's lines and its measure. */
    private void written() {
        host.setDisable(diving);   // the dive locks the whole panel (REV-GLB1-B round 1, 6)
        refresh();
        fillSpot();
        // A spot's card is the founding's as chosen now: measured again if the seed moved while the page showed the generated world.
        if (step == 1 && earth && !Double.isNaN(spotLat)) measure();
    }

    /** This screen lives on the window. Drop the last page and its listeners on exit and before replacing it. */
    private void forgetControls() {
        cardFigures.clear();
        cardTips.clear();
        currencyLine = customTreasury = rateCode = whyNot = whereSeed = null;
        nameField = searchField = seedField = pathSeedField = null;
        rateField = moneyField = codeField = signField = null;
        boundsTip = goldTip = null;
        beforeChip = afterChip = null;
        primary = backButton = null;
        spotBox = null;
    }

    /** The step's panel and, beside it, the second one if it is open. */
    private void panels() {
        forgetControls();
        host.getChildren().setAll(step == 1 ? stepOne() : stepTwo());
        if (step == 1 && tableOpen) showTable();
        else if (step == 1 && moreOpen) addMoreOptions();
        else if (step == 2 && fineOpen) host.getChildren().add(panelOf(PANEL_W, ui.openingPolicies.fineTune(this::rebuild)));
        written();
    }

    /** A panel of a width: the main menu's ground and edge, its parts one under the next. */
    private static VBox panelOf(double width, Node... parts) {
        VBox panel = new VBox(14, parts);
        panel.setPrefWidth(width);
        panel.setMinWidth(width);
        panel.setMaxWidth(width);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        panel.setStyle("-fx-padding: 18 " + PANEL_PAD + " 18 " + PANEL_PAD + ";"
                + " -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 14;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 14;");
        return panel;
    }

    /** A panel's head: its title and, muted at its right, which step it is. */
    private static HBox head(String title, String of) {
        Label t = new Label(title);
        t.setStyle(Palette.strong(24, Palette.TEXT_HEAD));
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox head = new HBox(8, t, gap);
        head.setAlignment(Pos.BASELINE_LEFT);
        if (of != null) {
            Label n = new Label(of);
            n.setStyle(Palette.words(Palette.SIZE_BODY + 1, Palette.TEXT_MUTED));
            head.getChildren().add(n);
        }
        return head;
    }

    /** A section's caption over its controls, as the main menu's pages set them. */
    private static Label caption(String text) {
        Label caption = new Label(text);
        caption.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_LABEL));
        return caption;
    }

    /** The foot: Back at the left, the step's button at the right, lit only when the page can go on. */
    private HBox foot(Runnable back, String forward, Runnable go) {
        backButton = new Button("‹ Back");
        backButton.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD)
                + " -fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 9 6 9 6; -fx-cursor: hand;");
        backButton.setOnAction(e -> { if (!diving) back.run(); });
        backButton.setDisable(diving);
        primary = new Button(forward);
        primary.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.ON_FILL)
                + " -fx-font-weight: bold; -fx-background-color: " + Palette.GOOD + "; -fx-background-radius: 8;"
                + " -fx-border-color: transparent; -fx-padding: 9 24 9 24; -fx-cursor: hand;");
        primary.setOnAction(e -> go.run());
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox foot = new HBox(10, backButton, gap, primary);
        foot.setAlignment(Pos.CENTER_LEFT);
        return foot;
    }

    /** A field's style: the main menu's raised ground, its edge, the size of its words. */
    private static String fieldStyle(int size) {
        return "-fx-font-size: " + size + "px; -fx-background-color: " + Palette.FIELD + ";"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-padding: 0 12 0 12; -fx-text-fill: " + Palette.TEXT_HEAD + "; -fx-prompt-text-fill: " + Palette.TEXT_MUTED + ";";
    }

    /** A line of the panel's words: wrapped in its width, at a size, in a colour. */
    private static Label line(String words, String colour) {
        Label l = new Label(words);
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.setMaxWidth(OpeningPolicies.PANEL_INNER);
        l.setStyle(Palette.words(Palette.SIZE_HEADING, colour));
        return l;
    }

    /* =====================================================================
       STEP 1: WHERE, NAME, STARTING MONEY
       ===================================================================== */

    private VBox stepOne() {
        Hyperlink more = new Hyperlink(moreOpen ? "Fewer options" : "More options");
        more.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.ACCENT) + " -fx-padding: 0;");
        more.setOnAction(e -> { moreOpen = !moreOpen; tableOpen = false; rebuild(); });

        whyNot = Kept.newLabel();
        whyNot.setWrapText(true);
        whyNot.setMinHeight(Region.USE_PREF_SIZE);
        whyNot.setMaxWidth(OpeningPolicies.PANEL_INNER);
        whyNot.setStyle(Palette.words(Palette.SIZE_LABEL + 1, Palette.WARN));

        HBox foot = tutorial ? foot(ui::showMainMenu, "Start the city", this::start) : foot(ui::showMainMenu, "Next", this::next);
        VBox panel = panelOf(PANEL_W, head("New city", tutorial ? null : "1 of 2"), whereBlock(), nameBlock(),
                currencyRow(), startingMoney(), more, whyNot, foot);
        panel.setSpacing(8);
        return panel;
    }

    /** Where: the search and Random over the spot's lines on the Earth; on a generated world one line naming the world by its seed. */
    private VBox whereBlock() {
        VBox block = new VBox(6, caption("Where"));
        if (earthData == null) {
            block.getChildren().add(line("Looking for the Earth's data…", Palette.TEXT_MUTED));
            return block;
        }
        if (!earth) {
            whereSeed = line(generatedWords(), Palette.TEXT_BODY);
            // Not seedWords: on a generated world the seed is the whole world, not the detail below the Earth's data (GLB1-B); written again as it is typed or rolled.
            block.getChildren().add(whereSeed);
            return block;
        }
        searchField = new TextField(searchText);
        searchField.setPromptText("Search a place");
        searchField.setPrefHeight(34);
        searchField.setStyle(fieldStyle(Palette.SIZE_SECTION));
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((o, was, now) -> { searchText = now; fillSpot(); refresh(); });
        Button random = new Button("Random");
        random.setPrefHeight(34);
        random.setStyle(Palette.strong(Palette.SIZE_SECTION - 1, Palette.TEXT_HEAD) + " -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8; -fx-padding: 0 14 0 14; -fx-cursor: hand;");
        random.setTooltip(new Tooltip("Rolls the seed, and the seed picks a place: one of the data's towns and cities with dry ground"
                + " to found on and no ice. The same seed picks the same place."));
        random.setOnAction(e -> randomSpot());
        HBox row = new HBox(Palette.GAP, searchField, random);
        row.setAlignment(Pos.CENTER_LEFT);
        spotBox = new VBox(3);
        block.getChildren().addAll(row, spotBox);
        return block;
    }

    /** The Where line of a generated world: it is named by its seed, as the field holds it. */
    private String generatedWords() {
        Long s = seed();
        return String.format("A generated world, seed %,d.", s == null ? 0 : s);
    }

    /** Name: the field, as it has always been. */
    private VBox nameBlock() {
        nameField = new TextField(cityName);
        nameField.setPromptText("Name the city");
        nameField.setPrefHeight(38);
        nameField.setStyle(fieldStyle(Palette.SIZE_SECTION + 2));
        nameField.textProperty().addListener((o, was, now) -> { name.edited(now); cityName = name.text(); refresh(); });
        nameField.setTooltip(new Tooltip(String.format("Up to %d characters. It names the window, the save"
                + " slot and - unless you name it yourself - the city's money.", Founding.MAX_CITY_NAME_LENGTH)));
        return new VBox(6, caption("Name"), nameField);
    }

    /** Starting money: the four presets as a grid of two by two, the one chosen in the accent. */
    private VBox startingMoney() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(50);
            grid.getColumnConstraints().add(column);
        }
        int at = 0;
        for (Founding.Preset p : Founding.Preset.values()) {
            if (p == Founding.Preset.CUSTOM) continue;
            VBox card = presetCard(p);
            grid.add(card, at % 2, at / 2);
            at++;
        }
        if (preset != Founding.Preset.CUSTOM) return new VBox(6, caption("Starting money"), grid);
        HBox header = new HBox(Palette.GAP, caption("Starting money"));
        header.setAlignment(Pos.CENTER_LEFT);
        customTreasury = new Label();
        customTreasury.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.TEXT_HEAD));
        header.getChildren().add(customTreasury);
        return new VBox(6, header, grid);
    }

    /** Next: step 2, if the page can go on. */
    private void next() {
        if (diving || problem() != null) return;
        if (choices().problem() != null) {
            refresh();
            return;
        }
        step = 2;
        tableOpen = false;
        fineOpen = false;
        rebuild();
    }

    /* =====================================================================
       STEP 2: THE STARTING POLICIES
       ===================================================================== */

    private VBox stepTwo() {
        Runnable toStepOne = () -> {
            step = 1;
            fineOpen = false;
            rebuild();
        };
        return panelOf(PANEL_W, head("Starting policies", "2 of 2"),
                ui.openingPolicies.policies(this::rebuild, this::toggleFineTune, fineOpen),
                foot(toStepOne, "Start the city", this::start));
    }

    private void toggleFineTune() {
        fineOpen = !fineOpen;
        rebuild();
    }

    /* =====================================================================
       THE KEYS
       ===================================================================== */

    /**
     * Enter, and what UserInterface's key filter asks of the page: Next on step 1 when it is lit (Start the city on the tutorial's), Start on
     * step 2. True when it acted - or (0.7.121) when Enter in the search picked its first hit instead - so the key is consumed; false leaves
     * it to the focused control. Nothing acts during the dive. The Enter that moved the page to step 2 has repeats that act on nothing it opened, and the
     * window's input fence (InputFence, TOUR2) alone holds them, while it is up: the page keeps no fence of its own (REV-GLB1-B round 1, 20).
     */
    boolean foundIfReady() {
        if (diving) return true;
        // The search's own Enter where it has the focus in its window (the owner, as a window not in front has it too).
        if (step == 1 && earth && searchField != null && searchField.getScene() != null && searchField.getScene().getFocusOwner() == searchField
                && !searchText.isBlank()) {
            List<EarthData.Place> hits = hits();
            if (!hits.isEmpty()) pickPlace(hits.get(0));
            return true;
        }
        if (step == 1 && tableOpen) {
            // Let the table search take Enter itself. A focused row, link or paging button acts once.
            if (host.getScene().getFocusOwner() instanceof ButtonBase button) {
                button.fire();
                return true;
            }
            return false;
        }
        if (step == 1 && !tutorial) {
            if (problem() != null) return false;
            if (choices().problem() != null) {
                refresh();
                return false;
            }
            next();
            return true;
        }
        return start();
    }

    /**
     * P on the founding page: the main screen's on step 1, as it is everywhere, and nothing on step 2 or in the dive - a stray key discards no
     * starting policy and aborts no dive (REV-GLB1-B round 1, 11; UserInterface's key filter).
     */
    boolean ignoresP() { return step == 2 || diving; }

    /**
     * Esc, before the main screen's: an open second panel closes, else step 2 goes back to step 1. False on step 1 with nothing open, and the
     * general Esc shows the main screen. True and nothing done during the dive.
     */
    boolean back() {
        if (diving) return true;
        if (step == 1 && tableOpen) {
            tableOpen = false;
            rebuild();
            return true;
        }
        if (step == 1 ? moreOpen : fineOpen) {
            if (step == 1) moreOpen = false;
            else fineOpen = false;
            rebuild();
            return true;
        }
        if (step == 2) {
            step = 1;
            rebuild();
            return true;
        }
        return false;
    }

    /**
     * Start: both foot buttons off, the globe dives into the spot - at once on a generated world - and landing founds the city with the
     * promises of step 2 (the tutorial's, none). True when it began or is under way, false when something stops the founding.
     */
    private boolean start() {
        if (diving) return true;
        // No founding while an exit's question or save is up (REV-GLB1-B round 1, 9): its save would cover the city before, and then close the new one unsaved.
        if (problem() != null || ui.exitAsked()) return false;
        Founding f = choices();
        if (f.problem() != null) {
            refresh();
            return false;
        }
        Map<String, Double> promises = ui.openingPolicies.promises();
        boolean tour = tutorial;
        long mine = visit;
        MenuGlobe on = globe;
        diving = true;
        // The dive locks the whole panel and the globe (6): what is shown at Start is what is founded.
        if (host != null) host.setDisable(true);
        syncGlobe();
        Runnable landed = () -> {
            if (!wanted(mine, on) || !diving) return;
            if (ui.exitAsked()) {   // a question came up in the dive: nothing is founded, and the page is the player's again
                unlock();
                return;
            }
            if (tour) ui.foundCity(f);
            else ui.foundCity(f, promises);
        };
        Runnable lost = () -> { if (wanted(mine, on) && diving) unlock(); };
        if (earth && !Double.isNaN(spotLat)) globe.dive(spotLat, spotLon, () -> landing(landed), lost);
        else landed.run();
        return true;
    }

    /** A dive that ended without a city: the panel and the globe are the player's again. */
    private void unlock() {
        diving = false;
        rebuild();
    }

    /* =====================================================================
       THE GLOBE'S MARKS
       ===================================================================== */

    /** The globe told what the page holds: a click picks only on the Earth, and the spot and its site's ring are marked once there is a spot. */
    private void syncGlobe() {
        if (globe == null) return;
        globe.pickable(earth);
        // Step 2 and the dive lock the place: the globe is to look at, its marks stay, and Back gives the click back (REV-GLB1-B round 1, 1 and 6).
        globe.lock(step != 1 || diving);
        EarthSite.Card c = card;
        if (!earth || Double.isNaN(spotLat)) {
            globe.marks(Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, false);
            return;
        }
        boolean sited = c != null && c.hasSite();
        globe.marks(spotLat, spotLon, sited ? c.siteLat() : Double.NaN, sited ? c.siteLon() : Double.NaN,
                sited ? EarthSite.CARD_PLOTS * World.PLOT_M / 1000.0 : Double.NaN, sited && c.foundable());
    }

    /* =====================================================================
       THE SPOT: THE SEARCH, RANDOM, A CLICK, AND ITS CARD
       ===================================================================== */

    /** The spot's lines, written in the box: those the box already shows are left on show, so a redraw with nothing changed makes no node (REV-GLB1-B round 1, 16). */
    private void fillSpot() {
        syncGlobe();
        if (spotBox == null) return;
        List<Node> now = spotLines();
        if (!sameLines(spotBox.getChildren(), now)) spotBox.getChildren().setAll(now);
    }

    /** The key under which a line holds the words of its tooltip, for sameLines() to read. */
    private static final String LINE_TIP = "founding.lineTip";

    /** Whether the lines made are the lines on show: each of a class, words, style and tooltip with its own. */
    private static boolean sameLines(List<Node> shown, List<Node> now) {
        if (shown.size() != now.size()) return false;
        for (int i = 0; i < now.size(); i++) {
            Node a = shown.get(i), b = now.get(i);
            if (a.getClass() != b.getClass() || !java.util.Objects.equals(a.getStyle(), b.getStyle())
                    || !java.util.Objects.equals(a.getProperties().get(LINE_TIP), b.getProperties().get(LINE_TIP))
                    || !java.util.Objects.equals(((Labeled) a).getText(), ((Labeled) b).getText())) return false;
        }
        return true;
    }

    /** The spot's lines while the search is empty: what is picked and measured, or where the card is not here yet. While text is typed, its hits take their place. */
    private List<Node> spotLines() {
        List<Node> lines = new ArrayList<>();
        if (!searchText.isBlank()) {
            List<EarthData.Place> hits = hits();
            for (EarthData.Place p : hits) {
                Hyperlink h = new Hyperlink(p.name().trim() + "  ·  " + EarthSite.latLonWords(p.lat(), p.lon()));
                h.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.TEXT_HEAD) + " -fx-padding: 2 0 2 0;");
                h.setOnAction(e -> pickPlace(p));
                lines.add(h);
            }
            if (hits.isEmpty() && earthData != null && earthData.here()) {
                lines.add(line(NO_PLACE_WORDS, Palette.TEXT_MUTED));
            }
            return lines;
        }
        if (Double.isNaN(spotLat)) {
            lines.add(line(seeking == cardAsked ? SEEKING_WORDS : NO_SPOT_WORDS, Palette.TEXT_MUTED));
            return lines;
        }
        EarthSite.Card c = card;
        String where = (spotPlace != null ? spotPlace + " · " : "") + EarthSite.latLonWords(spotLat, spotLon);
        if (c == null || cardKey == null) {
            lines.addAll(List.of(line(where, Palette.TEXT_HEAD), line("Measuring the ground within 5 km…", Palette.TEXT_MUTED)));
            return lines;
        }
        if (!c.hasSite()) {
            lines.addAll(List.of(line(where, Palette.TEXT_HEAD), line(c.refusal(), Palette.BAD_SOFT)));
            return lines;
        }
        // The card's other lines - the ground, the geology, the iron, the relief and the sea, the landmass and the seed - are a tooltip on these.
        // A water warning says what the water line says: the warning alone when it shows, the line in the tooltip (desk-chat, GLB1-B).
        boolean waterWarned = c.refusal() == null
                && (c.warnings().contains(EarthSite.NO_WATER_WORDS) || c.warnings().contains(EarthSite.NO_FRESH_WORDS));
        StringBuilder rest = new StringBuilder(waterWarned ? waterWords(c) + "\n" : "").append(groundWords(c));
        rest.append('\n').append(geologyWords(c)).append('\n').append(ironWords(c));
        // ET1 (D21): the ground by relief, the shallow water and the sea's depth, and the landmass, the words EarthSite writes.
        rest.append('\n').append(EarthSite.reliefWords(c)).append('\n').append(EarthSite.shallowWords(c));
        String landmass = EarthSite.landmassWords(c);
        if (landmass != null) rest.append('\n').append(landmass);
        Long seed = seed();
        rest.append('\n').append(seedWords(seed == null ? 0 : seed));
        Tooltip more = new Tooltip(rest.toString());
        more.setWrapText(true);
        more.setMaxWidth(460);
        Label siteLine = line(siteWords(c), Palette.TEXT_HEAD);
        siteLine.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        lines.add(siteLine);
        if (!waterWarned) lines.add(line(waterWords(c), Palette.TEXT_BODY));
        if (c.refusal() != null) lines.add(line(c.refusal(), Palette.BAD_SOFT));
        else for (String w : c.warnings()) lines.add(line(w, Palette.WARN));
        for (Node n : lines) {
            Tooltip.install(n, more);
            n.getProperties().put(LINE_TIP, more.getText());
        }
        return lines;
    }

    /** The card's line before a spot is picked; how the page is used. */
    static final String NO_SPOT_WORDS = "Click land on the globe, search, or press Random.";

    /** The search's line when nothing is named like its text, and the spot's while Random has its place out. */
    static final String NO_PLACE_WORDS = "No place found.", SEEKING_WORDS = "Choosing a place…";

    private List<EarthData.Place> hits() {
        if (earthData == null || !earthData.here() || searchText.isBlank()) return List.of();
        return EarthSite.search(earthData.reader(), searchText, HITS_SHOWN);
    }

    /** A place picked from the search: the spot, the view on it, the search cleared, the card measured, and (FN1) the city named for it unless the player has named it. */
    private void pickPlace(EarthData.Place p) {
        if (step != 1 || diving) return;
        picked++;
        spotCountry = p.country();
        spotPlace = p.name().trim();
        namedFor(spotPlace);
        pick(p.lat(), p.lon(), true);
    }

    /** The search emptied, in its field too: any pick (a hit, Random, the globe) does it, so the spot's lines are what shows (REV-GLB1-B round 1, 3). */
    private void clearSearch() {
        searchText = "";
        if (searchField != null && !searchField.getText().isEmpty()) searchField.setText("");
    }

    /** The city named for a place picked (FN1; TOUR1's Random too): the field shows the place's name unless the player has named the city themselves. */
    private void namedFor(String place) {
        if (!name.placePicked(place)) return;
        cityName = name.text();
        if (nameField != null) nameField.setText(cityName);
        refresh();
    }

    /** The world's seed set by the page, and shown in its field if More options has one open. */
    private void seedIs(String seed) {
        worldSeed = seed;
        if (seedField != null && !seedField.getText().equals(seed)) {
            seedWrite = true;
            try {
                seedField.setText(seed);
            } finally {
                seedWrite = false;
            }
        }
    }

    /** No spot: nothing picked, measured or asked of the ground. */
    private void emptySpot() {
        spotLat = spotLon = Double.NaN;
        spotPlace = spotCountry = null;
        followPlace();
        card = null;
        cardKey = null;
        measuringKey = null;
    }

    /** Random: a new seed, and the place it picks, which names the city as a search's pick does (the quick start's one click, TOUR1). */
    private void randomSpot() {
        if (step != 1 || diving || earthData == null || !earthData.here()) return;
        long seed = Founding.rollWorldSeed();
        seedIs(String.valueOf(seed));
        EarthData d = earthData.reader();
        long asked = ++cardAsked, mine = visit;
        MenuGlobe on = globe;
        // The spot is empty until Random's answer (REV-GLB1-B round 1, 8): a redraw or a seed measured meanwhile asks for no site, so the answer is never
        // dropped for one, and the search is emptied as any pick empties it (3).
        emptySpot();
        seeking = asked;
        clearSearch();
        fillSpot();
        refresh();
        CARDS.submit(() -> {
            EarthData.Place p = EarthSite.randomPlace(d, EarthData.EARTH_2, seed);
            later(() -> {
                if (!wanted(mine, on) || asked != cardAsked) return;
                if (p == null) {
                    seeking = 0;
                    fillSpot();
                    return;
                }
                spotCountry = p.country();
                spotPlace = p.name().trim();
                namedFor(spotPlace);
                pick(p.lat(), p.lon(), true);
            });
        });
    }

    /** How many places the quick start draws at most for a good first spot (goodStart): past them it takes the last a city may be founded on. */
    static final int QUICK_TRIES = 8;

    /**
     * Whether a spot's card makes a good first city: a city may be founded there, not on ice or in a desert, with a river or lake
     * within the card's reach for its first water plant (EarthSite.NO_FRESH_WORDS, NO_WATER_WORDS: Random spot can land where the
     * city has nowhere near to draw its water from).
     */
    static boolean goodStart(EarthSite.Card c) {
        return c != null && c.hasSite() && c.refusal() == null && !c.ice() && !c.desert() && !Double.isNaN(c.freshKm());
    }
    /**
     * The quick start's spot (TOUR1): Random spot's draw - a new seed and the place it picks, the city named for it - made again
     * until the place's card is goodStart(), at most QUICK_TRIES times, the cards measured on the worker; the last card measured
     * is the one shown, so the page does not measure it again. A player's own Random spot draws once, as it always has.
     * The draws stop once anything else asks for a card (cardAsked moves: a spot picked, Random spot, Generated), so the
     * player's own click is not kept waiting behind them on the one worker; and what comes back is dropped off the Earth or
     * once the player typed or rolled a seed of their own (REV-TOUR1, 2026-12-12).
     */
    void quickStart() {
        if (earthData == null || !earthData.here()) return;
        EarthData d = earthData.reader();
        String seedBefore = worldSeed;
        long asked = ++cardAsked, mine = visit;
        MenuGlobe on = globe;
        seeking = asked;
        card = null;
        fillSpot();
        refresh();
        CARDS.submit(() -> {
            EarthData.Place chosen = null;
            EarthSite.Card chosenCard = null;
            long chosenSeed = 0;
            for (int i = 0; i < QUICK_TRIES && !goodStart(chosenCard) && asked == cardAsked; i++) {
                long seed = Founding.rollWorldSeed();
                EarthData.Place p = EarthSite.randomPlace(d, EarthData.EARTH_2, seed);
                if (p == null) continue;
                EarthSite.Card c;
                try {
                    c = EarthSite.measure(World.Key.earth(seed, p.lat(), EarthProj.normaliseLon(p.lon()), EarthData.EARTH_2));
                } catch (RuntimeException e) {
                    c = null;
                }
                if (c == null || !c.hasSite() || c.refusal() != null) continue;
                chosen = p;
                chosenCard = c;
                chosenSeed = seed;
            }
            EarthData.Place p = chosen;
            EarthSite.Card c = chosenCard;
            long seed = chosenSeed;
            later(() -> {
                if (!wanted(mine, on) || step != 1 || diving || asked != cardAsked || !earth || !java.util.Objects.equals(seedBefore, worldSeed)) return;
                if (p == null) { randomSpot(); return; }
                seedIs(String.valueOf(seed));
                spotCountry = p.country();
                spotPlace = p.name().trim();
                namedFor(spotPlace);
                spotLat = p.lat();
                spotLon = EarthProj.normaliseLon(p.lon());
                followPlace();
                cardKey = c.key();
                card = c;
                globe.centre(spotLat, spotLon, true);
                fillSpot();
                refresh();
            });
        });
    }

    /**
     * A spot picked - by a click, the search or Random: the search emptied, the view centred on it (and closer, `closer`), its card measured. Only on
     * step 1 and out of the dive: step 2 and the dive have the place locked (REV-GLB1-B round 1, 1 and 6).
     */
    void pick(double lat, double lon, boolean closer) {
        if (step != 1 || diving) return;
        clearSearch();
        spotLat = lat;
        spotLon = EarthProj.normaliseLon(lon);
        if (spotPlace == null) spotCountry = null;
        // An edit before naming borrows the first name only, even when later places rename the city.
        if (pinnedCity != null && pinnedCity.isBlank() && !cityName.isBlank()) pinnedCity = cityName;
        followPlace();
        globe.centre(spotLat, spotLon, closer);
        measure();
    }

    /** The card for the spot as chosen now, measured on the worker; the lines show the measuring until it comes back. */
    private void measure() {
        Long seed = seed();
        if (Double.isNaN(spotLat) || seed == null || earthData == null || !earthData.here()) {
            card = null;
            cardKey = null;
            fillSpot();
            refresh();
            return;
        }
        World.Key key = World.Key.earth(seed, spotLat, spotLon, EarthData.EARTH_2);
        if (key.equals(cardKey) && (card != null || key.equals(measuringKey) && measuringAsked == cardAsked)) {
            fillSpot();
            refresh();
            return;
        }
        long asked = ++cardAsked, mine = visit;
        MenuGlobe on = globe;
        card = null;
        cardKey = key;
        measuringKey = key;
        measuringAsked = asked;
        fillSpot();
        refresh();
        CARDS.submit(() -> {
            EarthSite.Card c;
            try {
                c = EarthSite.measure(key);
            } catch (RuntimeException e) {
                System.out.println("The founding card could not be measured at " + EarthSite.latLonWords(key.lat(), key.lon()) + ": " + e);
                c = null;
            }
            EarthSite.Card done = c;
            later(() -> {
                if (!wanted(mine, on) || asked != cardAsked) return;
                measuringKey = null;
                card = done;
                fillSpot();
                refresh();
            });
        });
    }

    /* =====================================================================
       MORE OPTIONS: THE REST OF WHAT THE PAGE HELD, IN A SECOND PANEL
       ===================================================================== */

    private static Hyperlink link(String words, Runnable go) {
        Hyperlink link = new Hyperlink(words);
        link.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.ACCENT) + " -fx-padding: 0;");
        link.setOnAction(e -> go.run());
        return link;
    }

    private VBox currencyRow() {
        currencyLine = new Label();
        currencyLine.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        currencyLine.setWrapText(true);
        currencyLine.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(currencyLine, Priority.ALWAYS);
        Hyperlink reset = link("Dollar 1:1", () -> chooseCurrency(null));
        reset.setTooltip(wrapped("Use the city's dollar at one per US dollar."));
        HBox title = new HBox(10, currencyLine, reset);
        title.setAlignment(Pos.CENTER_LEFT);

        rateField = new TextField();
        rateField.setId("currencyRate");
        rateField.setPrefWidth(132);
        rateField.setPrefHeight(30);
        rateField.setStyle(fieldStyle(Palette.SIZE_SECTION));
        rateField.textProperty().addListener((o, was, now) -> {
            if (fillingCurrency) return;
            pin();
            rateText = now;
            refresh();
        });
        rateCode = line("", Palette.TEXT_HEAD);
        HBox quote = new HBox(8, line("US$1 =", Palette.TEXT_BODY), rateField, rateCode);
        quote.setAlignment(Pos.CENTER_LEFT);
        return new VBox(5, title, quote);
    }

    private void showTable() {
        CurrencyTable table = new CurrencyTable(this::chooseCurrency);
        host.getChildren().add(panelOf(610, head("Currency table", null), table.body(),
                link("‹ More options", () -> { tableOpen = false; rebuild(); })));
    }

    private void chooseCurrency(CurrencyTable.Entry entry) {
        model = entry;
        pinnedCity = cityName;
        typedName = rateText = null;
        tableOpen = ownCurrency = signAfter = false;
        rebuild();
    }

    private void followPlace() {
        if (pinnedCity == null) model = earth ? CurrencyTable.at(spotCountry, spotLat, spotLon) : null;
    }

    /** The first edit keeps all four fields together, including a quote the player never retyped. */
    private void pin() {
        if (pinnedCity == null) pinnedCity = cityName;
    }

    private void editMoney() {
        pin();
        if (typedName != null) return;
        Currency c = currency();
        typedName = c.name().trim();
        typedCode = c.code();
        typedSign = c.symbol();
        signAfter = c.signAfter();
    }

    private double rate() {
        if (rateText == null) return model == null ? ForeignAccounts.OPENING_RATE : model.quote().rate();
        String text = rateText.trim();
        if (text.matches("[0-9]{1,3}(?:,[0-9]{3})+(?:\\.[0-9]*)?")) text = text.replace(",", "");
        if (!text.matches("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) return Double.NaN;
        return Double.parseDouble(text);
    }

    private void writeCurrency() {
        Currency c = currency();
        boolean unnamed = typedName == null && cityName.isBlank();
        currencyLine.setText(c == null || unnamed ? "Currency" : c.name().trim() + "  ·  " + c.qualifiedSymbol());
        rateCode.setText(c == null || unnamed ? "" : c.code());
        fillingCurrency = true;
        try {
            String quote = rateText == null ? CurrencyTable.decimal(rate()) : rateText;
            if (!quote.equals(rateField.getText())) rateField.setText(quote);
            String tip = model == null || rateText != null ? "Local units per US dollar."
                    : model.quote().country() + "  ·  " + model.quote().code() + "  ·  " + Nations.HISTORY_LAST_YEAR;
            if (rateField.getTooltip() == null) rateField.setTooltip(wrapped(tip));
            else rateField.getTooltip().setText(tip);
            if (moneyField != null) {
                if (typedName == null) typedSign = c.symbol();
                showText(moneyField, typedName == null ? c.name().trim() : typedName);
                showText(codeField, typedName == null ? c.code() : typedCode);
                showText(signField, typedSign);
            }
        } finally {
            fillingCurrency = false;
        }
    }

    private static void showText(TextField field, String text) {
        if (!field.getText().equals(text)) field.setText(text);
    }

    /**
     * The second panel beside step 1: the money's name, the custom amounts, gold, the world and its path, in one column of
     * the panel's width - or, when that is taller than a 720 px window holds (FIT_HEIGHT; an own money and custom amounts open make it so),
     * in two columns, with the money on the left and the world on the right. It never scrolls.
     */
    private void addMoreOptions() {
        VBox one = panelOf(PANEL_W, moneyBlock(), amountsBlock(), goldBlock(), worldBlock(), pathBlock());
        host.getChildren().add(one);
        host.applyCss();
        if (one.prefHeight(PANEL_W) <= FIT_HEIGHT) return;
        VBox left = new VBox(14, moneyBlock(), amountsBlock(), goldBlock());
        VBox right = new VBox(14, worldBlock(), pathBlock());
        for (VBox column : List.of(left, right)) {
            column.setPrefWidth(OpeningPolicies.PANEL_INNER);
            column.setMinWidth(OpeningPolicies.PANEL_INNER);
            column.setMaxWidth(OpeningPolicies.PANEL_INNER);
        }
        host.getChildren().set(host.getChildren().size() - 1,
                panelOf(2 * OpeningPolicies.PANEL_INNER + COLUMN_GAP + 2 * PANEL_PAD, new HBox(COLUMN_GAP, left, right)));
    }

    /** The money's name - the city's by default, or typed with its code and sign (FM1) - opened in place by its link. */
    private VBox moneyBlock() {
        double wide = OpeningPolicies.PANEL_INNER;
        Hyperlink own = link(ownCurrency ? "Name it after the city" : "Name it yourself", () -> {
            ownCurrency = !ownCurrency;
            if (!ownCurrency) {
                typedName = null;
                signAfter = false;
                pinnedCity = pinnedCity == null ? null : cityName;
            }
            rebuild();
        });
        Hyperlink table = link("Currency table", () -> { tableOpen = true; rebuild(); });
        table.setDisable(FoundingMoney.countries().isEmpty());
        VBox block = new VBox(6, new FlowPane(18, 2, table, own));
        if (ownCurrency) {
            // Today's currency fields, opened in place by the link.
            TextField money = moneyField = new TextField();
            money.setId("currencyName");
            money.setPromptText("What it is called - crown, mark, thaler");
            money.setPrefWidth(wide - 90 - Palette.GAP);
            money.textProperty().addListener((o, was, now) -> { if (!fillingCurrency) { editMoney(); typedName = now; refresh(); } });
            TextField code = codeField = new TextField();
            code.setId("currencyCode");
            code.setTooltip(wrapped("Three letters. A code in use takes the next free letters of the city name."));
            code.setTextFormatter(new TextFormatter<String>(change -> {
                if (fillingCurrency || !change.isContentChange()) return change;
                String t = change.getControlNewText();
                String cityCode = Currency.cityCode(cityName, t);
                if (!t.trim().equalsIgnoreCase(cityCode)) {
                    // A reserved code can resolve to the text already there, without firing the listener.
                    editMoney();
                    change.setRange(0, change.getControlText().length());
                    change.setText(cityCode);
                    change.selectRange(0, cityCode.length());
                }
                return change;
            }));
            code.setPromptText("ABC");
            code.setPrefWidth(90);
            code.textProperty().addListener((o, was, now) -> { if (!fillingCurrency) { editMoney(); typedCode = now; refresh(); } });
            HBox pair = new HBox(Palette.GAP, money, code);
            pair.setAlignment(Pos.CENTER_LEFT);
            block.getChildren().add(pair);

            // The sign (FM1): typed, or picked from the signs the interface's font draws; and where it goes.
            TextField sign = signField = new TextField();
            sign.setId("currencySign");
            sign.setPromptText("$");
            sign.setPrefWidth(70);
            sign.setTextFormatter(new TextFormatter<String>(change -> {
                String t = change.getControlNewText();
                return t.codePointCount(0, t.length()) > Currency.MAX_SIGN_LENGTH ? null : change;
            }));
            sign.setTooltip(new Tooltip(String.format("The sign the money is written with, up to %d characters:"
                    + " the interface's font must draw it.", Currency.MAX_SIGN_LENGTH)));
            sign.textProperty().addListener((o, was, now) -> { if (!fillingCurrency) { editMoney(); typedSign = now; refresh(); } });
            beforeChip = kindChip("", !signAfter, true, true);
            beforeChip.setOnAction(x -> { if (signAfter) { editMoney(); signAfter = false; rebuild(); } });
            afterChip = kindChip("", signAfter, false, true);
            afterChip.setOnAction(x -> { if (!signAfter) { editMoney(); signAfter = true; rebuild(); } });
            HBox place = new HBox(0, beforeChip, afterChip);
            HBox signRow = new HBox(Palette.GAP, sign, place);
            signRow.setAlignment(Pos.CENTER_LEFT);
            FlowPane offered = new FlowPane(6, 6);
            offered.setPrefWrapLength(wide);
            for (String s : SignFont.offered()) offered.getChildren().add(signChip(s, sign));
            block.getChildren().addAll(signRow, offered);
        }
        return block;
    }

    /** A tooltip for words longer than a line: wrapped at the width the card's tooltip is (GLB1-B: what a small line under a control said is one of these). */
    private static Tooltip wrapped(String words) {
        Tooltip tip = new Tooltip(words);
        tip.setWrapText(true);
        tip.setMaxWidth(460);
        return tip;
    }


    /** Your own amounts (Custom): its link, and under it, once chosen, the two fields in millions, the bounds the model sets them their tooltip. */
    private VBox amountsBlock() {
        Hyperlink custom = new Hyperlink("Set your own amounts");
        custom.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.ACCENT) + " -fx-padding: 0;");
        custom.setOnAction(e -> { preset = Founding.Preset.CUSTOM; rebuild(); });
        VBox block = new VBox(6, custom);
        if (preset == Founding.Preset.CUSTOM) {
            // Today's Custom fields, opened in place by the link.
            TextField cash = new TextField(customCash == null ? millionsText(Founding.Preset.STANDARD.cash()) : customCash);
            cash.setPromptText("treasury, US$ millions");
            cash.setPrefWidth(AMOUNT_FIELD);
            cash.textProperty().addListener((o, was, now) -> { customCash = now; refresh(); });
            TextField usd = new TextField(customUsd == null ? millionsText(Founding.Preset.STANDARD.reserveUsd()) : customUsd);
            usd.setPromptText("vault, US$ millions");
            usd.setPrefWidth(AMOUNT_FIELD);
            usd.textProperty().addListener((o, was, now) -> { customUsd = now; refresh(); });
            Label inCash = new Label("Treasury, US$ millions");
            inCash.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            Label inUsd = new Label("Vault, US$ millions");
            inUsd.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            HBox cashRow = new HBox(Palette.GAP, cash, inCash);
            cashRow.setAlignment(Pos.CENTER_LEFT);
            HBox usdRow = new HBox(Palette.GAP, usd, inUsd);
            usdRow.setAlignment(Pos.CENTER_LEFT);
            // The bounds that stood under the fields are both fields' tooltip, written again as the money is typed (refresh()).
            boundsTip = wrapped(boundsWords());
            cash.setTooltip(boundsTip);
            usd.setTooltip(boundsTip);
            block.getChildren().addAll(cashRow, usdRow);
        }
        return block;
    }

    /** The "start on gold" box beside the money (FB14), its words the founding's own figure (Founding.goldUsd()) in the box's tooltip. */
    private VBox goldBlock() {
        CheckBox onGold = new CheckBox("Start on gold");
        onGold.setSelected(startOnGold);
        onGold.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.TEXT));
        onGold.setOnAction(e -> { startOnGold = onGold.isSelected(); refresh(); });
        goldTip = wrapped(goldWords());
        onGold.setTooltip(goldTip);
        return new VBox(6, onGold);
    }

    /** The world: the two chips, Earth | Generated, and the seed and its dice; where the Earth's data is not here, why is the Earth chip's tooltip. */
    private VBox worldBlock() {
        seedField = new TextField(worldSeed);
        seedField.setPrefWidth(SEED_FIELD);
        seedField.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 14px;");
        seedField.textProperty().addListener((o, was, now) -> {
            if (seedWrite) return;
            worldSeed = now;
            // No spot yet: cancel the pending choice as well as its progress line.
            if (earth && Double.isNaN(spotLat) && seeking == cardAsked) {
                cardAsked++;
                fillSpot();
            }
            // A seed typed on the Earth makes the spot's card another: dropped at once, measured again when the typing stops.
            if (earth && !Double.isNaN(spotLat)) {
                cardAsked++;
                card = null;
                fillSpot();
                if (seedWait == null) {
                    seedWait = new PauseTransition(Duration.millis(300));
                    seedWait.setOnFinished(e -> { if (earth && !Double.isNaN(spotLat)) measure(); });
                }
                seedWait.playFromStart();
            }
            refresh();
            // The globe's ground is drawn on the world this seed names (REV-GLB1-B round 1, 5), on a generated world as on the Earth.
            if (globe != null) globe.rekey();
        });
        seedField.setTooltip(new Tooltip("The seed of the city's ground: its coast, lakes, river and ore."
                + " The same number is the same world."));
        Button dice = diceButton("Roll another world", () -> seedField.setText(String.valueOf(Founding.rollWorldSeed())));
        HBox seedRow = new HBox(Palette.GAP, seedField, dice);
        seedRow.setAlignment(Pos.CENTER_LEFT);
        // No line under the chips or the seed (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned"): the Earth's data words
        // that stood there are the Earth chip's tooltip (kindChips()), the seed's the seed field's.
        return new VBox(8, caption("The world"), kindChips(), seedRow);
    }

    /** The two joined chips, Earth | Generated: Earth greyed while its data is being looked for or is not here. */
    private HBox kindChips() {
        boolean here = earthData != null && earthData.here();
        Button e = kindChip(earthData == null ? "Earth …" : "Earth", earth, true, here);
        e.setOnAction(x -> { if (here && !earth) { earth = true; followPlace(); rebuild(); } });
        if (!here) e.setTooltip(new Tooltip(earthData == null ? "Looking for the Earth's data." : earthData.words()));
        else e.setTooltip(new Tooltip("The real Earth: pick a spot on the globe, search for a place, or let the seed pick one."
                + " The coasts, lakes, rivers and rocks are the real ones; the seed draws the detail below the data and the fields."));
        Button g = kindChip("Generated", earthData != null && !earth, false, true);
        // Leaving the Earth drops what its worker still owes: the quick start's spot and seed would land on the generated page (REV-TOUR1).
        g.setOnAction(x -> { if (earth) { earth = false; cardAsked++; followPlace(); rebuild(); } });
        g.setTooltip(new Tooltip("A world made from the seed: its own coast, lakes, river and ore."));
        HBox row = new HBox(0, e, g);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A section's caption with its (i) after it: the words a small line under the section's controls said. */
    private static HBox captionWithInfo(String text, String whole) {
        HBox head = new HBox(Palette.GAP_TIGHT, caption(text), infoButton(whole, false));
        head.setAlignment(Pos.CENTER_LEFT);
        return head;
    }

    /** The two path chips and its seed, and by the caption an (i) with the words for the path chosen. */
    private VBox pathBlock() {
        Button historical = kindChip("Historical", path == Nations.Path.HISTORICAL, true, true);
        historical.setOnAction(e -> { if (path != Nations.Path.HISTORICAL) { path = Nations.Path.HISTORICAL; rebuild(); } });
        historical.setTooltip(new Tooltip(pathWords(Nations.Path.HISTORICAL)[1]));
        Button random = kindChip("Random", path == Nations.Path.RANDOM, false, true);
        random.setOnAction(e -> { if (path != Nations.Path.RANDOM) { path = Nations.Path.RANDOM; rebuild(); } });
        random.setTooltip(new Tooltip(pathWords(Nations.Path.RANDOM)[1]));
        HBox chips = new HBox(0, historical, random);
        chips.setAlignment(Pos.CENTER_LEFT);

        pathSeedField = new TextField(pathSeed);
        pathSeedField.setPrefWidth(PATH_SEED_FIELD);
        pathSeedField.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 14px;");
        pathSeedField.textProperty().addListener((o, was, now) -> { pathSeed = now; refresh(); });
        pathSeedField.setTooltip(new Tooltip("The seed of the world's path: the same number draws the same years."
                + " It is not the ground's seed."));
        Button dice = diceButton("Roll another path", () -> pathSeedField.setText(String.valueOf(Founding.rollWorldSeed())));
        HBox row = new HBox(Palette.GAP, chips, pathSeedField, dice);
        row.setAlignment(Pos.CENTER_LEFT);

        // The words of the path chosen are the (i)'s alone, not a paragraph under the row (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned").
        return new VBox(8, captionWithInfo("The world beyond your city", pathWords(path)[0]), row);
    }

    /**
     * One of the four starts, as a card: its name and its money, and nothing under them (GLB1-B, Jerus 2026-12-17: "small text below buttons is
     * basically banned"). How hard it is - "Tight. Borrow early." - never what the money buys (Jerus: "even the screen shouldnt say what the
     * money could buy"), the figures in full, and an Insane city's debt, are its tooltip. Standard carries "default". The four are a grid of
     * two by two (GLB1-B), the one chosen in the accent.
     */
    private VBox presetCard(Founding.Preset p) {
        boolean on = p == preset;
        Label title = new Label(p.label());
        title.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        // The title has its row to itself and is never ellipsized (PT1, 2026-10-23).
        title.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = new HBox(6, title);
        top.setAlignment(Pos.CENTER_LEFT);
        if (p == Founding.Preset.STANDARD) {
            Label chip = new Label("default");
            chip.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.ACCENT)
                    + " -fx-border-color: " + Palette.ACCENT + "; -fx-border-radius: 8;"
                    + " -fx-padding: 0 5 0 5;");
            chip.setMinWidth(Region.USE_PREF_SIZE);
            top.getChildren().add(chip);
        }

        Label figures = new Label(p == Founding.Preset.INSANE ? "nothing" : cardWords(p));
        if (p != Founding.Preset.INSANE) cardFigures.put(p, figures);
        figures.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 13px;"
                + " -fx-text-fill: " + Palette.TEXT_HEAD + ";");
        figures.setWrapText(true);
        figures.setMinHeight(Region.USE_PREF_SIZE);

        VBox card = new VBox(4, top, figures);
        card.setPrefWidth(0);
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-padding: 9 10 9 10; -fx-background-radius: 10; -fx-border-radius: 10; -fx-border-width: 2;"
                + " -fx-cursor: hand; -fx-background-color: " + (on ? Palette.PINNED : Palette.RAISED) + ";"
                + " -fx-border-color: " + (on ? Palette.ACCENT : Palette.EDGE) + ";");
        Tooltip tip = new Tooltip(p == Founding.Preset.INSANE ? "Nothing in hand." : tipWords(p));
        if (p != Founding.Preset.INSANE) cardTips.put(p, tip);
        // Insane's bond is the plots the world's centre holds (0.7.106): priced on the seed as typed when the
        // tip opens, not on every keystroke - drawing a new world's centre takes a moment.
        if (p == Founding.Preset.INSANE) tip.setOnShowing(e -> tip.setText(Currency.using(chosenMoney(), this::insaneWords)));
        Tooltip.install(card, tip);
        card.setOnMouseClicked(e -> { preset = p; rebuild(); });
        return card;
    }

    /** One of the signs the font draws, as a small button that types itself into the sign's field. */
    private static Button signChip(String sign, TextField into) {
        Button b = new Button(sign);
        b.setStyle("-fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                + " -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6; -fx-padding: 4 10 4 10; -fx-cursor: hand;");
        b.setOnAction(e -> into.setText(sign));
        return b;
    }

    private static Button kindChip(String words, boolean on, boolean first, boolean usable) {
        Button b = new Button(words);
        String radius = first ? "8 0 0 8" : "0 8 8 0";
        b.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;"
                + " -fx-text-fill: " + (on ? Palette.ON_FILL : usable ? Palette.TEXT_LABEL : Palette.TEXT_SPENT) + ";"
                + " -fx-background-color: " + (on ? Palette.MONEY : Palette.RAISED) + ";"
                + " -fx-background-radius: " + radius + "; -fx-border-radius: " + radius + ";"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-padding: 7 14 7 14; -fx-cursor: " + (usable ? "hand" : "default") + ";");
        return b;
    }
    private Button diceButton(String tip, Runnable roll) {
        Button dice = new Button();
        dice.setGraphic(icon(Icons.DICE, Palette.TEXT_LABEL, 18));
        dice.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8; -fx-padding: 6 10 6 10; -fx-cursor: hand;");
        dice.setTooltip(new Tooltip(tip));
        dice.setOnAction(e -> roll.run());
        return dice;
    }
    /** The card's last line: what the seed decides on Earth. */
    public static String seedWords(long seed) {
        return String.format("World seed %,d: the detail below the data, the fields and the streets.", seed);
    }

    /** The card's geology line: the province and its class, and the multiplier of each resource in fields. */
    public static String geologyWords(EarthSite.Card c) {
        StringBuilder geo = new StringBuilder(c.provinceName() != null ? "Geology: " + c.provinceName() + ", " + kindWords(c.kind()) : "Geology: no province mapped here");
        String sep = " · deposits ";
        for (Resource r : Resource.values()) {
            if (!r.inFields()) continue;
            geo.append(sep).append(r.label().toLowerCase(java.util.Locale.ROOT)).append(String.format(" ×%.2f", c.multiplier(r)));
            sep = ", ";
        }
        return geo.toString();
    }

    /** The card's first line: where the site is, from the nearest place, and how far the snap moved it. */
    public static String siteWords(EarthSite.Card c) {
        return (c.near() != null ? c.near() + " · " : "") + EarthSite.latLonWords(c.siteLat(), c.siteLon())
                + (c.snappedM() >= 50 ? String.format(" · the site %s from the spot", distance(c.snappedM() / 1000)) : "");
    }

    /** The card's ground line; ice's share after the sea's where there is any (0.7.127). */
    public static String groundWords(EarthSite.Card c) {
        return String.format("Within 5 km: %s dry · %s rivers and lakes · %s sea", share(c.dryShare()), share(c.freshShare()), share(c.seaShare()))
                + (c.icePlots() > 0 ? " · " + share(c.iceShare()) + " ice" : "");
    }

    /** The card's water line. */
    public static String waterWords(EarthSite.Card c) {
        return (Double.isNaN(c.freshKm()) ? "No river or lake within 5 km" : "Fresh water " + distance(c.freshKm()) + " away")
                + " · " + (Double.isNaN(c.seaKm()) ? "no sea within 5 km" : "the sea " + distance(c.seaKm()) + " away");
    }

    /** The card's iron line. */
    public static String ironWords(EarthSite.Card c) {
        return Double.isNaN(c.ironKm())
                ? String.format("No iron field within %,.0f km", EarthSite.IRON_RINGS * World.CELL * World.PLOT_M / 1000.0)
                : "The nearest iron field: " + distance(c.ironKm()) + " " + c.ironWay();
    }
    /** A geologic class in the card's words, as the map's hover writes it. */
    static String kindWords(Geology.Kind k) {
        return switch (k) {
            case OCEAN -> "oceanic";
            case SHIELD -> "a shield";
            case FOLD_BELT -> "a fold belt";
            case RIFT -> "a rift";
            case SHELF -> "a shelf";
            case BASIN -> "a basin";
            default -> "unclassed";
        };
    }

    /** A share as the card writes it: a whole per cent, and "under 1%" for a little. */
    static String share(double s) {
        if (s <= 0) return "0%";
        if (s < 0.005) return "under 1%";
        return String.format("%.0f%%", 100 * s);
    }

    /** A distance as the card writes it: a tenth of a km under ten, whole km from there. */
    static String distance(double km) {
        return km < 10 ? String.format("%.1f km", km) : String.format("%,.0f km", km);
    }
    /** Insane's card's tip: the advances, and the land bond on the plots this world's centre holds (Founding.landBondUsd(), 0.7.106) - the default world's while the seed will not parse; on Earth (0.7.121) the spot's, once its card has found a site, and none named till then. */
    private String insaneWords() {
        Long typed = seed();
        String head = String.format("Nothing in hand: it runs on the central bank's advances and borrows to build."
                        + " Its ground - the plots it is founded on, its lake with them - is owed abroad on a"
                        + " %d-year US-dollar bond at %.0f%%", Founding.INSANE_LAND_YEARS, Founding.INSANE_LAND_COUPON * 100);
        if (earth) {
            if (card == null || !card.foundable() || cardKey == null) return head + ", priced once a spot is picked.";
            return head + ": " + usd(Founding.landBondUsd(cardKey)) + ".";
        }
        return head + ": " + usd(Founding.landBondUsd(typed == null ? Founding.DEFAULT_WORLD_SEED : typed)) + ".";
    }

    /** The money the page is choosing now: the typed one, the city's derived one, or the "$" before while a typed pair does not pass yet. */
    private Currency chosenMoney() {
        Currency c = currency();
        return c != null ? c : new Currency("money", "money", "XXX", Currency.SYMBOL, Currency.SYMBOL);
    }

    /** A card's figures, the treasury and the vault, written in the money being chosen. */
    private String cardWords(Founding.Preset p) {
        Currency c = chosenMoney();
        return Currency.using(c, () -> "Treasury " + compact(localCash(c, p.cash())) + "\nVault " + compact(usd(p.reserveUsd())));
    }

    private String localCash(Currency c, double cash) {
        double r = rate();
        if (!Double.isFinite(cash) || Founding.rateProblem(r) != null) return "—";
        return c.markedIn(c.qualifiedSymbol(), money(cash * r));
    }

    /** A card's tip: the same figures in full, and the words that stood under them on the card (Insane's are in its own tip, insaneWords()). */
    private String tipWords(Founding.Preset p) {
        Currency c = chosenMoney();
        String hard = switch (p) {
            case LEAN -> " Tight. Borrow early.";
            case STANDARD -> " The usual start.";
            case WEALTHY -> " Plenty to spare.";
            default -> "";
        };
        return Currency.using(c, () -> "In the treasury " + localCash(c, p.cash()) + ", in the vault " + usd(p.reserveUsd()) + "." + hard);
    }

    /**
     * The "start on gold" box's line (FB14): what the founding puts into gold, in the money being chosen - Founding.goldUsd() at the
     * opening rate, the law's 40% of the treasury and never more than the vault, which is all of it in every preset. Its figures are
     * Founding's (dollarsUsd(), goldShareOfTreasury(), goldCoversTheLaw()), so a vault short of the 40% says what it covers (REV-FB14).
     */
    private String goldWords() {
        if (!startOnGold) return "Off: the vault opens in US dollars, and the money is not tied to gold.";
        double cash = cash(), usd = reserveUsd();
        if (!Double.isFinite(cash) || !Double.isFinite(usd)) return "On: type the treasury and the vault to see how much goes into gold.";
        double rate = ForeignAccounts.OPENING_RATE;
        double gold = Founding.goldUsd(cash, usd, rate), rest = Founding.dollarsUsd(cash, usd, rate);
        if (!(gold > 0)) return "On, but the vault is empty: there is no gold to start on, and the city opens on dollars.";
        return Currency.using(chosenMoney(), () -> {
            String law = PolicyScreen.pct0(ForeignAccounts.COVER_RATIO);
            String held = Founding.goldCoversTheLaw(cash, usd, rate)
                ? (rest > 1e-6 ? usd(gold) + " of the vault is held in gold, enough to cover " + law + " of the treasury. The other " + usd(rest) + " stays in dollars."
                               : "the whole vault, " + usd(gold) + ", is held in gold, enough to cover " + law + " of the treasury.")
                : "the whole vault, " + usd(gold) + ", is held in gold, enough to cover " + PolicyScreen.pct0(Founding.goldShareOfTreasury(cash, usd, rate))
                        + " of the treasury: short of the " + law + " a deeper vault would hold.";
            return "On: the money is tied to an ounce of gold from the first month, and " + held + " Without the world's price of gold the city opens on dollars.";
        });
    }

    /** The Custom fields' bounds, in the money being chosen. */
    private String boundsWords() {
        return Currency.using(chosenMoney(), () -> String.format(
                "Between %s and %s in the treasury, and between %s and %s in the vault - "
                + "room to try a city poorer or richer than any preset, not advice.",
                usd(Founding.MIN_CASH), usd(Founding.MAX_CASH),
                usd(Founding.MIN_RESERVE_USD), usd(Founding.MAX_RESERVE_USD)));
    }

    /** A whole amount without its ".0": "D$100.0M" is "D$100M", and "2.0B kr" "2B kr", on a card, where the room is a card's. */
    private static String compact(String amount) {
        return amount.replaceAll("\\.0([kMBT])(?!\\d)", "$1");
    }
    /* =====================================================================
       THE WORLD BEYOND THE CITY: HISTORICAL OR RANDOM (WN1; spec-nations 7, board 4)

       Two joined chips, Historical | Random, the path's seed in its field and
       the dice that roll another, and the words of the path chosen, by the caption,
       behind an (i). A click on a chip redraws the page; a keystroke in the
       seed only refreshes, so the caret stays. Chosen once, like the ground.
       ===================================================================== */

    /** The path's two texts: the (i)'s whole words, which carry what the line under the row said (GLB1-B), and the chip's tooltip, the whole words' first sentence. */
    private static String[] pathWords(Nations.Path p) {
        String first, rest;
        // The years are the model's (EP1): the calendar's first, the world file's first and the year its real history ends.
        int start = CityCalendar.EPOCH_YEAR, fileFirst = WorldData.FILE_FIRST_YEAR, last = Nations.HISTORY_LAST_YEAR;
        if (p == Nations.Path.RANDOM) {
            first = "The same world in January " + start + ", then a path of its own, drawn from the seed: booms, slumps,"
                    + " a crisis now and then, at the sizes the real world has had them.";
            rest = "The same seed gives the same world. Chosen once: it can't be changed later.";
        } else {
            first = "From January " + start + " the world stands as it did in " + fileFirst + ", at the US's prices of each year;"
                    + " from January " + fileFirst + " it is the real world: each nation's growth, its people, its money and the prices"
                    + " of what it makes, year by year to " + last + ".";
            rest = "Then the UN's projected people and the game's own rule for output, with small shocks drawn"
                    + " from the seed. The same seed gives the same world. Chosen once: it can't be changed later.";
        }
        String whole = first + " " + rest + " Where the world's file is here, the nations trade with the city:"
                + " the path sets what its imports cost and its exports fetch. The US dollar's prices follow the US's path.";
        return new String[] { whole, first };
    }

    /* =====================================================================
       WHAT A KEYSTROKE CHANGES
       ===================================================================== */
    private void refresh() {
        if (currencyLine != null) writeCurrency();
        if (customTreasury != null) {
            Currency c = chosenMoney();
            customTreasury.setText(Currency.using(c, () -> "Treasury " + compact(localCash(c, cash()))));
        }

        for (java.util.Map.Entry<Founding.Preset, Label> e : cardFigures.entrySet()) e.getValue().setText(cardWords(e.getKey()));
        for (java.util.Map.Entry<Founding.Preset, Tooltip> e : cardTips.entrySet()) e.getValue().setText(tipWords(e.getKey()));
        if (boundsTip != null) boundsTip.setText(boundsWords());
        if (goldTip != null) goldTip.setText(goldWords());
        if (whereSeed != null) whereSeed.setText(generatedWords());
        if (beforeChip != null && afterChip != null) {
            beforeChip.setText("before: " + signedAs(false).write(SIGN_EXAMPLE));
            afterChip.setText("after: " + signedAs(true).write(SIGN_EXAMPLE));
        }

        if (primary != null) primary.setDisable(diving || problem() != null);
        if (backButton != null) backButton.setDisable(diving);
        if (whyNot != null) {
            String why = otherProblem();
            whyNot.setText(why == null ? "" : why);
            whyNot.setManaged(why != null);
            whyNot.setVisible(why != null);
        }
    }

    /* =====================================================================
       THE CHOICES, AS THE MODEL READS THEM
       ===================================================================== */

    /** The money as chosen, or null when a typed name, code or sign does not pass. */
    private Currency currency() {
        String city = pinnedCity == null || pinnedCity.isBlank() ? cityName : pinnedCity;
        if (typedName == null) return model == null ? Currency.fromCityName(city) : model.forCity(city);
        Currency typed = Currency.typed(typedName, typedCode, typedSign, signAfter);
        if (typed == null || model == null) return typed;
        Currency original = model.forCity(city);
        if (!typed.name().equals(original.name())) return typed;
        return new Currency(typed.name(), original.plural(), typed.code(), typed.symbol(), typed.qualifiedSymbol(), signAfter);
    }

    /** The figure the place chips show the sign beside. */
    private static final String SIGN_EXAMPLE = "2.6M";

    /** A money that is only the typed sign, in the given place, for the place chips' captions: the "$" where the sign does not pass yet. */
    private Currency signedAs(boolean after) {
        String s = typedSign == null ? "" : typedSign.trim();
        if (Currency.signProblem(s) != null) s = Currency.SYMBOL;
        return new Currency("money", "money", "XXX", s, s, after);
    }
    /** The treasury in thousands, or NaN when a custom figure will not parse. */
    private double cash() {
        if (preset != Founding.Preset.CUSTOM) return preset.cash();
        return customCash == null ? Founding.Preset.STANDARD.cash() : millions(customCash);
    }

    /** The vault in thousands of US dollars, or NaN. */
    private double reserveUsd() {
        if (preset != Founding.Preset.CUSTOM) return preset.reserveUsd();
        return customUsd == null ? Founding.Preset.STANDARD.reserveUsd() : millions(customUsd);
    }

    /** The world's seed as typed, or null when it is not a whole number. */
    private Long seed() {
        return Founding.parseWorldSeed(worldSeed);
    }

    /** The path's seed as typed (WN1), or null when it is not a whole number. */
    private Long pathSeed() {
        return Founding.parseWorldSeed(pathSeed);
    }

    /**
     * Why Next (or Start the city) is not lit, or null: the model's reason, or the screen's when a field will not parse - and on Earth
     * (0.7.121) no spot yet, the card still being measured, or its refusal. The Earth's part is read off the card, which is the model's
     * (EarthSite.measure()), so a keystroke never waits on the ground; the founding asks Founding.problem() whole once more.
     */
    private String problem() {
        String p = otherProblem();
        return p != null ? p : spotProblem();
    }

    /** What stops the founding that is not the spot: the money's words, the amounts, the seeds, the name - the line above the foot. */
    private String otherProblem() {
        if (Founding.rateProblem(rate()) != null) return Founding.rateProblem(rate());
        if (typedName != null) {
            String p = Currency.nameProblem(typedName);
            if (p != null) return p;
            p = Currency.codeProblem(typedCode);
            if (p != null) return p;
            p = Currency.signProblem(typedSign);
            if (p != null) return p;
            if (!SignFont.draws(typedSign.trim())) return "The interface's font cannot draw " + typedSign.trim() + ".";
        }
        if (preset == Founding.Preset.CUSTOM) {
            if (!Double.isFinite(cash())) return "Enter the treasury in millions of US dollars.";
            if (!Double.isFinite(reserveUsd())) return "Enter the vault in millions of US dollars.";
            if (Founding.cashProblem(cash()) != null)
                return "Treasury range " + usd(Founding.MIN_CASH) + " to " + usd(Founding.MAX_CASH) + ".";
        }
        if (seed() == null) return "Type the world as a whole number, like " + Founding.DEFAULT_WORLD_SEED + ", or roll the dice.";
        if (pathSeed() == null) return "Type the path's seed as a whole number, like " + Nations.DEFAULT_SEED + ", or roll the dice.";
        return generatedChoices().problem();
    }

    /** What stops the founding about the spot, on the Earth: none picked, its card not measured, or its refusal. The Where lines say so themselves. */
    private String spotProblem() {
        if (earthData == null) return "Looking for the Earth's data…";   // neither world until the lookup lands (REV-GLB1-B round 1, 2)
        if (!earth) return null;
        if (!searchText.isBlank()) return "Pick a place from the search.";   // the search shows its hits in place of the spot, so Next waits (3)
        if (Double.isNaN(spotLat)) return "Pick a spot on the globe, search for a place, or press Random.";
        if (card == null) return "Measuring the spot…";
        return card.refusal();
    }

    /** The player's 1900 founding on its generated world, also used for the city's choices before choosing an Earth site. */
    private Founding generatedChoices() {
        Long seed = seed();
        Long pathSeed = pathSeed();
        Founding f = Founding.custom(cityName, cash(), reserveUsd(), WorldEconomy.DEFAULT_MEAN_INFLATION)
                .withWorldSeed(seed != null ? seed : Founding.DEFAULT_WORLD_SEED)
                .withPath(path, pathSeed != null ? pathSeed : Nations.DEFAULT_SEED)
                .withUnfitted(true)
                .withGold(startOnGold);
        return f.withCurrency(currency()).withRate(rate());
    }

    /** The founding as chosen: on Earth (0.7.121) round the spot picked. */
    Founding choices() {
        Founding f = generatedChoices();
        return earth && !Double.isNaN(spotLat) ? f.onEarth(spotLat, spotLon) : f;
    }

    /** Whether Next would go on now: nothing typed wrong, the site measured (FirstHourCheck 9's founding search). */
    boolean readyToFound() { return problem() == null && choices().problem() == null; }

    private static double millions(String typed) {
        try {
            double m = Double.parseDouble(typed == null ? "" : typed.replace(",", "").trim());
            return Double.isFinite(m) ? m * 1000 : Double.NaN;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private static String millionsText(double thousands) {
        return java.math.BigDecimal.valueOf(thousands / 1000).round(new java.math.MathContext(3)).stripTrailingZeros().toPlainString();
    }
}
