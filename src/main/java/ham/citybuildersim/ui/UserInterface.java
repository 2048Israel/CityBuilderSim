package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.ui.Palette.Fonts;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Levers.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import javafx.scene.control.TextField;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * The window: the stage and its theme, the header - the clock and the speed,
 * the money block, five headline tiles, the rating and the inbox - the rail
 * down the left, the alert row (UX3; AlertRow) and the
 * construction panel with its tab (0.7.24), the main menu over its backdrop,
 * the save and settings dialogs, the time-skip dialog, and the scroller every
 * screen draws into. Everything a tab SHOWS is a class of
 * its own in this package since 2026-09-18 - one screen per class, listed
 * below in rail order - and this is what is left once they are out: what the
 * screens share, and the shell that holds them.
 *
 * WHY. This file was 25,000 lines, every screen in one class, and a session
 * working on the bank had to carry the policy tab's text in the same window.
 * The split is mechanical and the screens' text is verbatim; see the
 * project's splitting-the-interface.md for how it was done and what moved
 * where. A screen reaches the window through the ui it is constructed with
 * (ui.game, ui.rootMenu, ui.clearMenu()), and the window reaches a screen
 * through its field (policyScreen.showPolicyMenu()). Nothing in the model
 * imports this package.
 *
 * @author Jerus
 */
public class UserInterface extends Application {

    Game game;   // package-private since the split: the screens read it as ui.game

    /* ---------------------------------------------------------------------
       THE SCREENS, one class each since 2026-09-18, in the order the rail
       lists them. Each is given this window and reaches its game, its root
       and clearMenu() through it; what every screen shares stays here. The
       banner sections each class carries are named in its own header, and the
       block below says where each one sat in this file.
       --------------------------------------------------------------------- */
    final BuildScreen      buildScreen      = new BuildScreen(this);
    final LandScreen       landScreen       = new LandScreen(this);
    final PeopleScreen     peopleScreen     = new PeopleScreen(this);
    final ServicesScreen   servicesScreen   = new ServicesScreen(this);
    final InfrastructureScreen infrastructureScreen = new InfrastructureScreen(this);  // the Infrastructure tab (0.7.28; ServicesScreen's until then)
    final SectorScreen     sectorScreen     = new SectorScreen(this);
    final GovernmentScreen governmentScreen = new GovernmentScreen(this);
    final FinancesScreen   financesScreen   = new FinancesScreen(this);
    final BankScreen       bankScreen       = new BankScreen(this);
    final TradeScreen      tradeScreen      = new TradeScreen(this);
    /** The alerts' page (UX3): what a mark of the alert row opens, beside the map. */
    final AlertsScreen     alertsScreen     = new AlertsScreen(this);
    final PolicyScreen     policyScreen     = new PolicyScreen(this);
    final HistoryScreen    historyScreen    = new HistoryScreen(this);
    final RankingsScreen   rankingsScreen   = new RankingsScreen(this);   // the Rankings tab (LB2), after History
    final SummaryScreen    summaryScreen    = new SummaryScreen(this);   // the left panel's content, not a tab
    final FoundingScreen   foundingScreen   = new FoundingScreen(this);  // New city's screen (0.7.10; Start New Game's until 0.7.21)
    final OpeningPolicies  openingPolicies  = new OpeningPolicies(this); // ...and its step 2, the starting policies (GLB1-B; a popup after founding, FO2, until then)
    final LaunchNoteScreen launchNoteScreen = new LaunchNoteScreen(this); // the launch note (LN1): a player's window opens on it while LaunchNote.SHOWN
    final FeedbackScreen   feedbackScreen   = new FeedbackScreen(this);   // Send feedback's box (LN1), from the note and the main menu
    final DemoEndScreen    demoEndScreen    = new DemoEndScreen(this);    // the demo's closing screen (CAP1): its clock stopped at January 1950
    final Tour             tour             = new Tour(this);             // the tutorial over the window (TOUR1): the offer at a founding, the eight cards (TOUR2), the menu's Tutorial
    final ConstructionScreen constructionScreen = new ConstructionScreen(this);  // the construction page (0.7.22), the Build tab's

    /* ---------------------------------------------------------------------
       WHERE THE SCREENS WENT. Each line is a run of this file's banner
       sections, in the order they sat here, and the class that holds them now,
       verbatim (the count is of top-level banners):

         BUILD: THE CATEGORY SCREEN IS GONE TOO. / THE HALF OF THE CATALOGUE      BuildScreen
         THE LAND OFFICE. / THE STATEMENT.                                       LandScreen
         THE GOODS ROW                                                           HistoryScreen
         THE POLICY TAB ... PROMISES - the standing subsidies (18)               PolicyScreen
         TRADE & THE WORLD ... THE THREE QUIET GAUGES (7)                        TradeScreen
         THE BANK ... ITS HISTORY (10)                                           BankScreen
         FINANCES ... BORROW (11), and THE DEBT RESULT                           FinancesScreen
         THE BUILD MENU ... THE STAT CARD (3)                                    BuildScreen
         THE SECTOR ECONOMY. ... A STATEMENT LINE THAT OPENS (3)                 SectorScreen
         SERVICES - WHAT THE CITY PROVIDES ... THE BOOKS. (8)                    ServicesScreen
         PEOPLE. ... THE TIER TABLE, AS A TABLE. (6)                             PeopleScreen
         HEADROOM, NOT SATISFACTION                                              SummaryScreen
         THE GOVERNMENT. ... WHAT THE DEBT COSTS, BY THE PAPER IT IS OWED ON (4) GovernmentScreen
         THE HISTORY SCREEN / THE RECORD                                         HistoryScreen
         CITY OVERVIEW PANEL / THE LEFT PANEL / SUMMARY, OR DASHBOARD            SummaryScreen
         THE SUMMARY IS A PROBLEM LIST NOW. / SEATS AGAINST WHO WOULD COME.      SummaryScreen

       BankScreen was rebuilt in 0.7.9 and redrawn in 0.7.33, and holds none
       of those ten now: its sections run THE BANK (0.7.33): THE FRAME ...
       HISTORY (10).
       LandScreen was redrawn in 0.7.26 and holds neither of its two now:
       its sections run THE LAND OFFICE (0.7.26) ... WHEN THE CITY IS
       SHORT (4).
       PeopleScreen was redrawn in 0.7.27 and holds two of its six as they
       were, THE MONEY BLOCKS BOTH PANELS SHARE and THE TIER TABLE, AS A
       TABLE (a third is HOUSEHOLD MONEY: CAN THE PEOPLE OF THIS CITY AFFORD
       TO LIVE IN IT? now): its sections run PEOPLE (0.7.27) ... THE TIER
       TABLE, AS A TABLE. (8).
       ServicesScreen was redrawn in 0.7.28 and holds seven of its eight
       under their old titles, each grown or rewritten; the eighth,
       INFRASTRUCTURE, moved whole to InfrastructureScreen. Its sections
       run SERVICES - WHAT THE CITY PROVIDES ... THE BOOKS. (9).
       InfrastructureScreen was redrawn in 0.7.29 and holds INFRASTRUCTURE
       under its old title, rewritten: its sections run INFRASTRUCTURE ...
       FREIGHT (5).
       SectorScreen was redrawn in 0.7.30 and holds its three under their
       old titles, the first two grown or rewritten and A STATEMENT LINE THAT
       OPENS as it was, followed now by a banner for each of the five pages:
       its sections run THE SECTOR ECONOMY. ... OPERATIONS (8).
       GovernmentScreen was redrawn in 0.7.31 and holds three of its four
       under their old titles, rewritten - THE GOVERNMENT., THE TWO LISTS
       (0.7.31: ranked bars). and WHAT THE DEBT COSTS, BY THE PAPER IT IS
       OWED ON, which changed only where principal repaid is shown; THE
       SCREEN went, and a banner came for the Overview, for Revenue and
       Spending and for the Output: its sections run THE GOVERNMENT. ...
       THE OUTPUT (0.7.31) (6).
       FinancesScreen was redrawn in 0.7.32 and holds seven of its eleven
       under their old titles, rewritten - FINANCES, THE POSITION, DEBT
       SERVICE, HOME AND ABROAD, YOUR RATE, TAKEN APART, THE BOOK and
       BORROW; THE LANDING became THE HUB (0.7.32), and ONE SUBJECT, ITS
       OWN STRIP, THE LADDER and BUY BACK went into FINANCES, the hub and
       THE BOOK: its sections run FINANCES ... THE DEBT RESULT (12).
       TradeScreen was redrawn in 0.7.35 and holds four of its seven under
       their old titles, rewritten - TRADE & THE WORLD (the frame), WHAT WE
       TRADE, THE CURRENCY and THE RESERVES; THE MONTH, AS A RIVER became THE
       MONTH, ONE SUBJECT, ITS OWN STRIP went into the frame, and THE THREE
       QUIET GAUGES into THE OVERVIEW (their band meter to Pieces): its
       sections run TRADE & THE WORLD (0.7.35): THE FRAME ... THE RESERVES (6).
       PolicyScreen was redrawn in 0.7.36 and holds ten under their old
       titles - THE STAGED SET., THE LADDER, WAGES - the floor, the two
       MONEY and the five PROMISES; THE POLICY TAB became POLICY (0.7.36):
       THE FRAME, THE LANDING became THE HUB and THE FOUR TAXES became TAXES,
       and the rest went in: WHAT THE WHOLE BATCH WOULD DO into PolicyPreview
       and the tray, ONE SUBJECT, ITS OWN STRIP into the frame, THE PIECES A
       LEVER IS MADE OF into THE STAGED SET and Levers' dial card, and the
       three TAXES pages into TAXES: its sections run POLICY (0.7.36): THE
       FRAME ... PROMISES - the standing subsidies (13).
       HistoryScreen was redrawn in 0.7.37 and holds THE HISTORY SCREEN and
       THE RECORD under their old titles; THE GOODS ROW became PRICES THIS
       MONTH: its sections run THE HISTORY SCREEN ... PRICES THIS MONTH
       (0.7.37) (12).
       RankingsScreen was written in LB2 (2026-10-31) and took nothing from
       here: its sections run THE RANKINGS TAB (LB2): THE STATE ... THE
       CARD AND THE DRAWER (9).

       What stayed is in the sections below. The figures, the statement rows,
       the shared pieces and the lever pieces went to Money, Statement, Pieces
       and Levers the same day, in two passes, as public statics behind an
       import static - no call site changed for them.
       --------------------------------------------------------------------- */

    /**
     * JavaFX needs the no-arg one; a harness needs one bound to a city.
     *
     * The info card quotes live figures - today's wages, today's materials
     * price, today's ore price - which is the whole point of deriving it rather
     * than writing it down, and it means the card cannot be checked without a
     * game behind it. Rather than a setter that exists only for the test, the
     * dependency is stated: this window shows THAT city.
     */
    // The window's money, for the presses its controls take (Kept, THE PRESS; REV-CUR1 delta 5): this window, handed to Kept as it is made
    // and at each draw, so the presses read the window on show; Kept holds it weakly, so a window closed is let go.
    {
        Kept.money(this);
    }

    public UserInterface() {
        this.launched = true;       // JavaFX's own, at a player's launch (CityBuilderSim.main): the one that opens on the launch note (LN1)
    }

    public UserInterface(Game game) {
        this(game, false);
    }

    /** A window on this city, made as a player's launch makes it if launched: LaunchNoteBench's, to see the note on a scratch city (LN1). */
    UserInterface(Game game, boolean launched) {
        this.game = game;
        this.launched = launched;
        if (game != null) {
            bindMoney();
            draftUnits = unitsOf(game);   // (REV-CUR1 13) the units the first draft is typed in
        }
    }

    /** The window's static renderers use this city's sign and denomination. */
    private void bindMoney() {
        Currency.use(game.getCurrency());
        Money.use(game.getDenomination());
    }

    /**
     * Whether JavaFX made this window at a player's launch (LN1). Only that window opens on the launch note:
     * every harness, bench and PagePictures makes its own with its city, so none of them ever sees the note.
     */
    private final boolean launched;

    /** Whether this window is a player's launch (TOUR1): the founding screen's quick start opens its Random spot only in one, so no bench waits on a globe measure it did not ask for. */
    boolean launched() { return launched; }

    /**
     * The tutorial offered (TOUR1), as a city just founded opens: only in a player's window (launched()) and
     * only while FirstHour.OFFERED, never in a replay. A loaded save, Continue, a save's card and every harness's window never reach it:
     * nothing but a founding calls it.
     */
    void offerTour() {
        if (launched && FirstHour.OFFERED && !replayOn()) tour.offer();
    }

    private Stage stage;

    /** The window's input fence (TOUR2, InputFence): raised by every change of what the window shows, so no press begun before it acts after. */
    final InputFence fence = new InputFence();

    VBox rootMenu;

    /** The navigation rail down the window's left edge (0.7.21; it was the panel's right edge); see start(). */
    VBox tabRail;
    /** The middle of the window, with the construction panel (0.7.24), the inbox's list and the toasts on top of it. */
    private StackPane stagePane;
    /** The frame (UX2): the map as the stage's ground, the page over it in the panel or the wide sheet, the path line, the zoom (Frame). */
    Frame frame;
    /** The toasts, stacked at the stage's bottom right (0.7.20); see TOASTS. */
    VBox toastStack;
    /** What gives the toasts' corner up on the page while one shows (TS1); see ToastRoom. */
    ToastRoom toastRoom;
    /** The whole window, with a dialog laid over it when one is open (0.7.20). Not private: KeptBench gives the chart's full screen a stack to go in. */
    StackPane windowStack;
    /** The dialog that is up - Quit's, or since 0.7.22 a confirmation (confirm()) - or null. */
    private StackPane quitDialog;
    private List<Button> dialogButtons = List.of();
    private javafx.scene.Node focusBeforeDialog;
    /**
     * Whether a city has been founded or loaded this session (0.7.20;
     * anotherCity()). Not Game.isRunning(): the world the game builds at
     * start-up already says it is running, so on a cold start Resume opened
     * that empty world instead of loading the autosave - and the empty world,
     * once played, autosaved over the city the player meant to resume.
     */
    private boolean cityOpen;
    /** The middle column's scroller. A field, so clearMenu can put it back. */
    javafx.scene.control.ScrollPane menuScroller;
    /** The construction panel: over the stage's right edge while open, folded to constructionTab otherwise (0.7.24). */
    VBox constructionPanel;
    /** The slim tab on the stage's right edge the construction panel folds to (0.7.24); made once, its parts kept since UP7 (tabPool). */
    HBox constructionTab;
    /** The City overview's content, drawn by SummaryScreen: on no window since UX3 took its drawer out, made by KeptBench until UX4's sidebar takes its rows. */
    VBox cityPanel;

    /* =====================================================================
       THE RECEIPT INDICATOR

       Jerus: "the screen is so occupied you dont get to see the last
       transaction receipt". The receipt used to be appended to the BOTTOM of
       the build menu, which is fine for a menu three buttons long and useless
       for healthcare's fourteen buttons under five headings - the confirmation
       that a purchase went through landed off the bottom of the screen, so the
       one message that answers "did that work?" was the one you could not see.

       It is now a dot in the top-right corner of the menu, which flashes while
       there is a purchase you have not looked at and opens the receipt when
       clicked. Two fields, because "have you looked at it" is a question about
       this window and not about the game: the serial the player last opened,
       and whether the card is currently showing. Since 0.7.20 the card is a
       popover over the page with the last five purchases (BuildScreen,
       receiptCorner()), so opening it moves nothing.
       ===================================================================== */
    int receiptSeen = 0;
    boolean receiptOpen = false;

    /**
     * The pulse, held so it can be stopped.
     *
     * A FadeTransition goes on running after its node leaves the scene graph,
     * and this menu rebuilds itself on every click - so starting one per build
     * and forgetting it would leave a new animation ticking on a detached node
     * every time the player pressed anything. clearMenu() stops whichever one is
     * running, which is the single point every screen change already goes
     * through.
     */
    FadeTransition receiptPulse;

    /* =====================================================================
       THE THEME

       Every colour in this file was picked to be read against light grey,
       because until now the middle of the window was light grey. Jerus:
       "make the main screen blackish blue... make the Eye get Orgasms".

       TWO HALVES, AND THE SECOND IS THE ONE THAT MATTERS.

       The first is mechanical - every -fx-text-fill in the file was remapped
       from its light-background value to a dark-background one. A hundred and
       eighty edits and no judgement in any of them.

       The second is this stylesheet, and without it the remap would have been
       useless: most of the buttons and labels in the game set no colour at all
       and were relying on JavaFX's defaults, which are black text on light
       grey. There are a hundred screens of them. Styling each by hand is not a
       project, it is a decade - so the defaults themselves are replaced, once,
       here, and every inline style in the file still wins over it wherever a
       colour was deliberately chosen.

       Loaded as a data URI rather than a .css on the classpath because a
       resource is one more thing that can fail to reach the jar, and a theme
       that silently does not load leaves the game unreadable rather than merely
       unstyled.

       THE MOCKUPS' PALETTE AND IBM PLEX (0.7.21). Every colour below is a
       Palette constant now - the sheet carried its own copies of the old
       greys - and the root names the words' face (Fonts.sans(), read after
       Fonts.load() in start()), so every label that names no family of its
       own is in Plex Sans. The axes' tick labels are figures, so Plex Mono.
       ===================================================================== */

    /** The middle of the window: the blackish blue everything else sits on (Palette.STAGE since 0.7.21). */
    private static final String STAGE = Palette.STAGE;

    void applyTheme(Scene target) {

        String css =
            ".root {"
          + "  -fx-font-family: " + Fonts.sans() + ";"
          + "  -fx-base: " + Palette.CONTROL + ";"
          + "  -fx-background: " + Palette.STAGE + ";"
          + "  -fx-control-inner-background: " + Palette.FIELD + ";"
          + "  -fx-text-background-color: " + Palette.TEXT_HEAD + ";"
          + "  -fx-accent: " + Palette.ACCENT_FILL + ";"
          + "  -fx-focus-color: " + Palette.ACCENT + ";"
          + "  -fx-faint-focus-color: rgba(90,169,255,0.15);"
          + "}"
          + ".label { -fx-text-fill: " + Palette.TEXT_BODY + "; }"

          + ".button {"
          + "  -fx-background-color: " + Palette.CONTROL + ";"
          + "  -fx-text-fill: " + Palette.TEXT_HEAD + ";"
          + "  -fx-background-radius: 4;"
          + "  -fx-border-color: " + Palette.EDGE + ";"
          + "  -fx-border-radius: 4;"
          + "  -fx-padding: 6 14 6 14;"
          + "  -fx-cursor: hand;"
          + "}"
          + ".button:hover    { -fx-background-color: " + Palette.HOVER + "; -fx-border-color: " + Palette.ACCENT + "; }"
          + ".button:pressed  { -fx-background-color: " + Palette.RAISED + "; }"
          + ".button:disabled { -fx-opacity: 0.4; }"

          + ".text-field {"
          + "  -fx-background-color: " + Palette.FIELD + ";"
          + "  -fx-text-fill: " + Palette.TEXT_HEAD + ";"
          + "  -fx-prompt-text-fill: " + Palette.TEXT_SPENT + ";"
          + "  -fx-border-color: " + Palette.EDGE + ";"
          + "  -fx-border-radius: 3;"
          + "  -fx-background-radius: 3;"
          + "}"
          + ".text-field:focused { -fx-border-color: " + Palette.ACCENT + "; }"

          // A link that reads as one - the founding screen's two (0.7.21).
          + ".hyperlink, .hyperlink:visited { -fx-text-fill: " + Palette.ACCENT + ";"
          + "  -fx-border-color: transparent; -fx-padding: 0; -fx-underline: false; }"
          + ".hyperlink:hover { -fx-underline: true; }"

          + ".scroll-pane { -fx-background-color: transparent; -fx-background: transparent; }"
          + ".scroll-pane > .viewport { -fx-background-color: transparent; }"
          + ".scroll-bar { -fx-background-color: transparent; }"
          + ".scroll-bar > .thumb { -fx-background-color: " + Palette.CONTROL_EDGE + "; -fx-background-radius: 6; }"
          + ".scroll-bar > .thumb:hover { -fx-background-color: " + Palette.TEXT_SPENT + "; }"
          + ".scroll-bar > .increment-button,"
          + ".scroll-bar > .decrement-button { -fx-opacity: 0; -fx-padding: 0; }"

          // The construction panel's sites, in the building colour (0.7.21).
          + ".progress-bar > .track { -fx-background-color: " + Palette.FIELD + "; }"
          + ".progress-bar > .bar   { -fx-background-color: " + Palette.BUILDING + "; }"

          // The Policy tab's levers. A default Slider is a pale track and a
          // pale thumb, which on this ground reads as a disabled control.
          + ".slider > .track {"
          + "  -fx-background-color: " + Palette.FIELD + ";"
          + "  -fx-border-color: " + Palette.EDGE + ";"
          + "  -fx-border-radius: 4;"
          + "  -fx-background-radius: 4;"
          + "  -fx-pref-height: 8;"
          + "}"
          + ".slider > .thumb {"
          + "  -fx-background-color: " + Palette.ACCENT + ";"
          + "  -fx-background-radius: 9;"
          + "  -fx-padding: 8;"
          + "  -fx-effect: null;"
          + "}"
          + ".slider > .thumb:hover   { -fx-background-color: " + Palette.ACCENT_LIGHT + "; }"
          + ".slider > .thumb:pressed { -fx-background-color: " + Palette.TEXT_MAX + "; }"

          /*
           * ONE TOOLTIP, EVERYWHERE (0.7.20). This line made every tooltip
           * transparent, so the header's price tooltip was drawn straight over
           * the cards under it and the receipt's ran into the right panel. A
           * dark panel, an edge, padding and wrapped text; the width every
           * tooltip wraps at is TIP_WIDTH (dressTooltips()). On the raised
           * ground since 0.7.21, the popovers' (Pieces.infoButton()).
           */
          + ".tooltip {"
          + "  -fx-background-color: " + Palette.PINNED + ";"
          + "  -fx-background-radius: " + Palette.RADIUS + ";"
          + "  -fx-border-color: " + Palette.CONTROL_EDGE + ";"
          + "  -fx-border-radius: " + Palette.RADIUS + ";"
          + "  -fx-border-width: 1;"
          + "  -fx-padding: 7 10 7 10;"
          + "  -fx-text-fill: " + Palette.TEXT_HEAD + ";"
          + "  -fx-font-family: " + Fonts.sans() + ";"
          + "  -fx-font-size: 12px;"
          + "  -fx-wrap-text: true;"
          + "  -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 10, 0, 0, 2);"
          + "}"

          + ".chart { -fx-background-color: transparent; -fx-padding: 4; }"
          + ".chart-plot-background { -fx-background-color: " + Palette.PANEL + "; }"
          + ".chart-title { -fx-text-fill: " + Palette.TEXT_HEAD + "; }"
          + ".chart-legend { -fx-background-color: transparent; }"
          + ".chart-vertical-grid-lines, .chart-horizontal-grid-lines { -fx-stroke: " + Palette.EDGE + "; }"
          + ".chart-alternative-row-fill { -fx-fill: transparent; -fx-stroke: transparent; }"
          + ".chart-pie-label { -fx-fill: " + Palette.TEXT_LABEL + "; }"
          + ".chart-pie-label-line { -fx-stroke: " + Palette.CONTROL_EDGE + "; }"
          + ".axis {"
          + "  -fx-tick-label-fill: " + Palette.TEXT_MUTED + ";"
          + "  -fx-tick-label-font: 10px " + Palette.mono() + ";"
          + "  -fx-tick-mark-stroke: " + Palette.CONTROL_EDGE + ";"
          + "  -fx-minor-tick-mark-stroke: " + Palette.EDGE + ";"
          + "}"
          + ".axis-label { -fx-text-fill: " + Palette.TEXT_MUTED + "; }";

        target.getStylesheets().add("data:text/css;base64,"
                + java.util.Base64.getEncoder().encodeToString(
                        css.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }

    /** The always-visible strip on the BorderPane's top edge: the header (0.7.21; the date bar until then). The debt bar on the bottom edge went to the Finances hub in 0.7.24. */
    HBox header;
    private Scene scene;

    /**
     * The chrome kept between redraws (UP2, study UP4): the header's nodes and the rail's, made once
     * and handed back to the code that draws them at every redraw, so a month that lands sets their
     * figures and does not throw them away. The envelope has a pool of its own because it is drawn
     * on its own as well as in the header (a notice read elsewhere). All three are forgotten when
     * another city opens (anotherCity()), so nothing of the last city is handed to the next.
     * Not final: KeptBench swaps them for empty pools to draw a chrome built new beside the kept one.
     */
    Kept.Pool headerPool = new Kept.Pool();
    Kept.Pool inboxPool = new Kept.Pool();
    Kept.Pool railPool = new Kept.Pool();
    /** The city panel's nodes (SummaryScreen.refreshCityPanel(); KeptBench's since UX3) and the construction panel's. */
    Kept.Pool cityPool = new Kept.Pool();
    Kept.Pool sitesPool = new Kept.Pool();
    /** The construction tab's parts (constructionTab), kept since UP7: placeFrame() draws them at every redraw. */
    Kept.Pool tabPool = new Kept.Pool();

    /** Every kept node of the chrome let go: the next draw of the header, the envelope and the rail makes them all new. */
    void forgetChrome() {
        headerPool.forget();
        inboxPool.forget();
        railPool.forget();
        cityPool.forget();
        sitesPool.forget();
        tabPool.forget();
    }

    /* =====================================================================
       THE CLOCK

       Jerus, 2026-09-14: "instead of being next month, make it so that its just
       play/pause, aka every 5 seconds is a month, and you can increase it to
       10x speed or 0.1x speed or pause, and have it show days so that you know
       whats happening even tho everything still only updates monthly".

       THE FIRST CONTINUOUS THING IN THE GAME. Every other control here is a
       click that makes something happen and stops; this one runs on its own,
       which means for the first time the simulation can move while the player
       is reading a screen. That is the whole point and it is also the whole
       risk, so two rules fall out of it:

       THE MONTH IS STILL THE ONLY UNIT. The clock does not advance anything by
       a day, because there is nothing in this game that happens in a day. It
       accumulates a FRACTION of a month and calls the same nextMonth() the
       button called when the fraction reaches one. Days are drawn from that
       fraction and are read by nothing - see CityCalendar.dayOf().

       AND IT IS CHEAP ENOUGH TO DO ON THE FX THREAD. Measured before building
       it: a month costs a median of 0.5-0.8ms in a city of 100-200,000 and
       1.5ms in a young one, against a 16ms frame. Ten times speed is a month
       every half second, so the simulation is under one percent of the budget
       and a background thread would be complexity bought for nothing.
       ===================================================================== */

    /** Real seconds a month takes at 1x. */
    public static final double SECONDS_PER_MONTH = 5.0;

    /** The clock's top speed, the ladder's last rung: 50x, a month in a fiftieth of SECONDS_PER_MONTH (SL1, 2026-10-28: what a month's new routes must be found within, MapCheck's ROUTES_MONTH_MS). A constant, so a harness reads it without loading the screen. */
    public static final double SPEED_TOP = 50;

    /**
     * The ladder the speed steps along: a rung a click on the clock's two
     * arrows since 0.7.21, and the stops the speed slider stuck to before.
     *
     * A slider that snaps rather than a row of buttons or a free drag - Jerus's
     * call: "a slider that sticks if you get what i mean, aka the discrete one,
     * but its a sticky ladder". Dragging is the natural gesture for a speed and
     * landing between two stops is not a speed anybody meant to pick. The
     * header's arrows (0.7.21) keep the stops and have no drag.
     */
    static final double[] SPEEDS = {0.1, 0.25, 0.5, 1, 2, 5, 10, 20, SPEED_TOP};
    static final int NORMAL_SPEED = 3;              // 1x (package-private since TOUR1: FirstHourBench starts a clock at another speed)

    int speedIndex = NORMAL_SPEED;

    /**
     * The fastest speed a figure still counts up at when a month lands (Jerus, 2026-10-23, the study's
     * UP4 star 4: "Count up at 1x-10x only"); above it the figure is set at once. At 50x a month lands
     * every 100 ms and the 600 ms count-up never stops, relaying the label and the bars every frame.
     */
    static final double COUNT_UP_TOP = 10;

    /** Whether a figure counts up to a month that lands now: the clock is paused (a month stepped by hand still counts), or runs no faster than COUNT_UP_TOP. */
    boolean countsUp() {
        return !clockRunning || SPEEDS[speedIndex] <= COUNT_UP_TOP;
    }

    boolean clockRunning;
    private long lastFrame;

    /**
     * The first hour's steps whose page the player opened in this window for this city (TOUR1): Build's screen, Policy's, the Finances
     * tab's Borrow area, however each was reached. FirstHour.next() reads it for the advice box's next step; emptied when the player
     * opens another city (leaveTheLastCity()), never saved.
     */
    final EnumSet<FirstHour.Step> seenSteps = EnumSet.noneOf(FirstHour.Step.class);

    /**
     * The clock's arithmetic (UP2): the share of the month run, the months a
     * frame may take, how long a redraw has to wait and the speed achieved. The
     * timer below calls it; ClockPace says what it does and why.
     * Not final, and not private (UP7): KeptBench swaps it for a pace on a clock it moves by hand,
     * to put the header's speed reading in a known state (at pace, or short of the rung).
     */
    ClockPace pace = new ClockPace();

    /*
     * HOW OFTEN THE SCREEN MAY BE REBUILT WHILE TIME RUNS.
     *
     * The clock redraws the open screen at most once per ClockPace.REDRAW_EVERY
     * (120ms), which was free at 10x: a month arrives every 500ms there, so the
     * limit never bound. At 50x one lands every 100ms, and a heavy page - the
     * property tax screen is a ten-row grid and ten dials - rebuilt ten times a
     * second is a page that stutters and fights the pointer. So the SIMULATION
     * runs free and the REDRAW is capped - since UP2 by what the last redraw
     * cost as well (ClockPace.REDRAW_SPACING), so a page that takes 55 ms to
     * build and lay out is drawn every 165 ms and not every 120. A redraw that
     * is wanted waits here (redrawPending) until its gap has passed.
     */
    private boolean redrawPending;
    private javafx.animation.AnimationTimer clock;

    /*
     * A PRESS IS NEVER REBUILT AWAY (0.7.40). Jerus: "when your going at 20x
     * speed you have to click buttons several times in order to actually
     * click go through". A button here fires on MOUSE_CLICKED, which needs
     * the press and the release on the same node; at 20x a month lands every
     * 250 ms and the open screen is rebuilt for it, so a rebuild between the
     * two put a new node under the release and the click was nobody's.
     *
     * So while any mouse button is down anywhere in the window (a filter on
     * the scene, holdPresses()) the clock runs the months and only marks the
     * redraw pending, and the first frame after the release draws it, month
     * or no month. A slider's drag and a chart's are held still the same way,
     * and a TimeChart's settle waits for the release too (PRESS_HELD).
     */
    private boolean pressHeld;
    /** The buttons down, each counted from its press to its release, so one let go while another is held still holds. */
    private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown =
            java.util.EnumSet.noneOf(javafx.scene.input.MouseButton.class);
    /** Set when a release has been delivered, and spent by the next frame: the first frame after a release. */
    private boolean letGo;
    /** The scene property that says a button is down (0.7.40), for what waits on a timer outside this class (TimeChart's settle). */
    static final String PRESS_HELD = "UserInterface.pressHeld";
    /** Whether the button that is down went down on something the clock waits for (HOLDS_CLOCK): no month lands until it comes up. */
    private boolean clockHeld;
    /**
     * The property on a node whose press books the figures on it (UX15: Borrow): no month lands between the press and the release, as none
     * does under a confirmation (0.7.22). A month turned under one press of Borrow in four at 10x, and under every one at 50x.
     */
    static final String HOLDS_CLOCK = "UserInterface.holdsClock";

    /** The date line, kept so a day can be repainted without a whole redraw. */
    private Label dayLabel;

    /** Why the clock stopped itself, shown until it is started again. */
    String pausedBecause;

    /** The notice that last stopped it, so one condition interrupts once. */
    private String pausedOnKey = "";

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        if (game == null) {
            // (SVS1) One copy of the game on the saved cities (see THE ONE COPY); a bench hands in its own game and never asks.
            // (SVS1 REV #20) The launcher claimed before its log opened: the window takes that result, and claims only when no launcher did.
            SaveFolderClaim.Outcome claim = SaveFolderClaim.atLaunch();
            if (claim == null) claim = SaveFolderClaim.claim(launchFiles != null ? launchFiles.getDirectory() : GameFiles.defaultDirectory());
            if (claim == SaveFolderClaim.Outcome.IN_USE) {
                showAlreadyRunning(primaryStage);
                return;
            }
            game = launchFiles != null ? new Game(launchFiles) : new Game();
        }
        bindMoney();

        // IBM Plex, before anything is styled (0.7.21): every style built from
        // here on reads the families it loaded. See Fonts.
        Fonts.load();

        //Initialize the core UI once
        this.rootMenu = new VBox(10);
        /*
         * TOP-ALIGNED (0.7.20), on every screen. The column was centred
         * vertically, so a short page jumped whenever its height changed -
         * switching build tabs, the hint line appearing under the grid, the
         * receipt opening, a tab row wrapping differently - and a click aimed
         * at a card landed on the tab row that had moved under it. A page
         * that starts at the top stays where it was put.
         */
        this.rootMenu.setAlignment(Pos.TOP_CENTER);
        // A little air top and bottom. Nothing floats over the foot of the
        // stage since 0.7.21 - the clock is in the header - so nothing has to
        // be left clear for it.
        this.rootMenu.setPadding(new javafx.geometry.Insets(8, 0, 14, 0));
        // A page torn down hears nothing (0.7.50; see clearMenu): while it is emptied, the pointer's
        // exits from what it removes stop here, before any handler on the old page runs.
        this.rootMenu.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_EXITED_TARGET, e -> {
            if (tearingDown) e.consume();
        });

        // Persistent construction panel down the right-hand side. The menu system
        // swaps the contents of rootMenu constantly, so the panel lives outside it
        // and survives every screen change. Since 0.7.24 it is folded to a tab
        // on the stage's right edge and opens over the stage (THE FRAME FOLDS AWAY).
        this.constructionPanel = constructionPanelBox();

        /*
         * The header across the top - the clock, the money block, five
         * headline tiles, the rating and the inbox
         * (0.7.21, 0.7.24; see THE HEADER). The next debt maturities ran
         * across the bottom until 0.7.24; they are NEXT DUE, beside the
         * ladder at the top of the Finances hub, now
         * (FinancesScreen.nextDueCard(); a card of its own until 0.7.32).
         *
         * It lives outside rootMenu for exactly the reason the side panels
         * do: the menu system clears its own children on every screen change,
         * so anything meant to be always-visible has to hang off the
         * BorderPane instead.
         */
        this.header = headerBox();


        /* =====================================================================
           THE MIDDLE COLUMN SCROLLS NOW, and it should have from the start.

           rootMenu was the BorderPane's centre directly, so a menu taller than
           the window simply had its bottom cut off - and the bottom of a menu
           is where the Back button lives. Healthcare came close at fourteen
           buttons under five headings; Education went over, and Jerus lost the
           only way out of the screen.

           WHY THE MIN-HEIGHT BINDING. A ScrollPane top-aligns its content,
           which would have un-centred every menu in the game - forty screens
           changed to fix one. Pinning the VBox to at least the viewport height
           kept it centred while it fitted and let it grow past that when it
           did not. Since 0.7.20 the column is top-aligned (see rootMenu), and
           the binding stays: it is what the redraw holds the page's height
           against (clearMenu). Four pixels of slack, or the binding fights the
           scrollbar it just caused.
           ===================================================================== */
        menuScroller = new javafx.scene.control.ScrollPane(rootMenu);
        menuScroller.setFitToWidth(true);
        menuScroller.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        menuScroller.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        menuScroller.setVbarPolicy(
                javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        rootMenu.minHeightProperty().bind(menuScroller.heightProperty().subtract(4));

        /*
         * A FILTER ON THE SCROLLER ITSELF, so the page steps the same whether
         * the pointer is over it or not.
         *
         * wheelToPage() catches what nothing else wanted, which is the pointer
         * ANYWHERE BUT the page. Over the page the ScrollPane handles the wheel
         * itself, with the accelerating ramp above - so the two halves of the
         * window scrolled at different speeds and only one of them was ours. A
         * filter runs before the control, which is the only way to get in front
         * of a skin's own handler.
         */
        menuScroller.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, e -> {
            if (e.getDeltaY() == 0) return;
            // A wheel over a chart that zooms is the chart's (0.7.23; TimeChart.WHEEL_OWNER).
            if (overAChart(e.getTarget())) return;
            javafx.scene.Node page = menuScroller.getContent();
            if (page == null) return;
            double span = pageSpan(page);
            if (span <= 1) return;      // nothing to scroll; let it through
            scrollPageBy(e.getDeltaY(), span);
            e.consume();
        });

        /* =====================================================================
           WHERE THE PAGE IS SCROLLED TO IS A FACT, NOT SOMETHING RECAPTURED.

           Jerus, having watched three fixes miss: "i need it so that when
           scrolling, it must remember exactly where youre at and stay there
           unless you continue scrolling regardless if the month passes."

           It used to read the position off the scroller at the top of
           clearMenu and put that same number back a pulse later. Two holes in
           that, and both of them are what he kept seeing. A ScrollPane CLAMPS
           against content it has not laid out, so the number read back could
           already be wrong; and a wheel turn between the read and the write was
           simply overwritten - every month, for as long as the clock ran.

           Now the player's own scrolling is the only thing that writes this
           field, the rebuild is fenced off with settlingScroll so a clamp
           cannot pretend to be a player, and the restore reads the field rather
           than a number captured before the screen was thrown away. Continue
           scrolling and the newest value is what the next month restores.
           ===================================================================== */
        menuScroller.vvalueProperty().addListener((o, was, now) -> {
            /*
             * PUT BACK AT ONCE, IN THIS PULSE - which is the whole of the
             * glitch.
             *
             * The trace caught it exactly: a rebuild clamps vvalue to zero, and
             * the settle a pulse later puts it back. One frame gets painted at
             * the top in between, and that frame is what Jerus saw - "the
             * system reverts back to top, but then UI kicks in and goes like
             * no, and it reverts where you were, all very fast".
             *
             * Holding the page's height was meant to stop the clamp happening
             * and does not: the trace shows minH pinned at 2115.2 and vvalue
             * going to zero regardless. So instead of preventing it, undo it
             * immediately - synchronously, inside the listener, before anything
             * is rendered. The value never spends a frame wrong.
             *
             * correcting guards the re-entry, since setting vvalue here fires
             * this listener again.
             */
            if (settlingScroll) {
                if (!correcting && pageScrollAt > 0
                        && Math.abs(now.doubleValue() - pageScrollAt) > 1e-9) {
                    correcting = true;
                    try { menuScroller.setVvalue(pageScrollAt); }
                    finally { correcting = false; }
                }
            } else {
                pageScrollAt = now.doubleValue();
            }
        });

        /* =====================================================================
           THE RAIL, AND WHY IT WAS PART OF THE PANEL.

           Jerus: "right where that city overview section ends and the blue box
           starts, add a sort of tab list, which will be the buttons we already
           have in the center, that way for easier navigation."

           Every top-level screen in this game used to be reached from ONE place
           - a column of buttons on a main screen you had to go back to first.
           Land was two clicks from the bank; the graphs were three from
           anywhere. The rail is the same list of destinations, on screen from
           every screen, so the cost of looking at something is one click from
           wherever you are.

           It is painted on the PANEL's ground and not the stage's, deliberately:
           it is the panel's right-hand edge, so the eye reads one instrument
           cluster with a spine down it rather than a floating strip of icons in
           the middle of the window. The panel got wider to pay for it - the
           numbers keep the 290 they already needed, and the rail's 46 is
           additional rather than taken.

           AT THE WINDOW'S EDGE SINCE 0.7.21, as the mockups draw it: 76 wide,
           each button an icon over its name, the selected one in its area's
           colour (see THE RAIL). A rail of names reads on its own, and the
           window's edge is where a player's eye goes for the way round.
           ===================================================================== */
        this.tabRail = railBox();

        // The rail alone at the left since 0.7.24: the City overview panel is a
        // drawer over the stage (THE FRAME FOLDS AWAY).

        /* =====================================================================
           THE STAGE IS A STACK NOW.

           Three things had to float over the middle rather than sit in the
           column with the menus: the inbox in the top right, the time controls
           in the bottom right, and the income dome at the bottom. All three are
           true of the CITY rather than of whatever screen is open, so putting
           them in rootMenu would mean every one of fifty screens drawing them,
           and a screen that forgot would silently lose the player's ability to
           advance a month. Since 0.7.21 the clock and the month's income are
           in the header and the envelope is the header's; what floats is the
           inbox's list and the toasts - and since 0.7.24 the City overview's
           drawer and the construction panel (THE FRAME FOLDS AWAY).

           Each overlay is pinned to USE_PREF_SIZE. A StackPane stretches its
           children to fill by default, and a stretched transparent overlay would
           swallow every click meant for the menu underneath it.
           ===================================================================== */
        this.stagePane = new StackPane();
        this.stagePane.setStyle("-fx-background-color: " + STAGE + ";");
        // THE MAP IS THE GROUND (UX2; Frame): the land office's map at the bottom of the stage, the map dimmed under the
        // wide sheet, the sheet - the path line over the page's scroller - the zoom in the map's gutter and the needs
        // sidebar (UX4) at its right; the overlays
        // below go over all of it, as they went over the page.
        this.frame = new Frame(this, menuScroller);
        this.stagePane.getChildren().addAll(frame.ground, frame.dim, frame.sheet, frame.zoom, frame.alerts.row, frame.needs.box,
                frame.goal.box, frame.borrowDock, frame.dock.scroller, frame.console.box, frame.ticket.box);
        // The docked cards scroll where the window leaves them less room than they need (PageDock): it is told the stage it stands in.
        frame.dock.standOn(stagePane);

        /*
         * THE PANEL, over the stage (0.7.24): the construction panel at the
         * right, opened by its tab. It takes the stage's height and no more
         * width than its own; under the toasts. (The City
         * overview's drawer stood at the left until UX3.)
         */
        StackPane.setAlignment(constructionPanel, Pos.TOP_RIGHT);
        constructionPanel.setMaxHeight(Double.MAX_VALUE);
        showIf(constructionPanel, false);
        this.stagePane.getChildren().add(constructionPanel);
        this.constructionTab = constructionTabBox();

        // The toasts, at the stage's bottom right, clear of the strips and the
        // inbox (0.7.20) - the corner the clock sat over until 0.7.21. Not
        // picked on its bounds, so the gaps between toasts are the page's.
        this.toastStack = new VBox(6);
        this.toastStack.setAlignment(Pos.BOTTOM_RIGHT);
        this.toastStack.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        this.toastStack.setPickOnBounds(false);
        StackPane.setAlignment(toastStack, Pos.BOTTOM_RIGHT);
        // Left of the map's zoom since UX2, which stands in the gutter at the stage's bottom right (Frame).
        StackPane.setMargin(toastStack, new javafx.geometry.Insets(0, TOAST_RIGHT, TOAST_FOOT, 0));
        this.stagePane.getChildren().add(toastStack);
        // The card under a mark the pointer is on (UX3), over all of it.
        this.stagePane.getChildren().add(frame.alerts.tip);
        // ...and the page gives the corner up while a toast stands in it (TS1; see ToastRoom). It is told where
        // the page will be, which the rebuild restores the player's place from (pageScrollAt), and while one is in
        // flight (settlingScroll) it holds no place of its own.
        this.toastRoom = new ToastRoom(menuScroller, rootMenu, toastStack, at -> pageScrollAt = at, () -> settlingScroll);
        // The panel's page ends at the map's left edge, and the toasts stand over the map (UX9).
        this.toastRoom.beside(this::narrowNow);

        /* =====================================================================
           AND THE TIME CONTROLS DID NOT FLOAT, WHICH WAS A CORRECTION.

           They were overlaid on the stage with the dome, and play-testing the
           healthcare build menu showed exactly what that costs: the dome sat on
           top of the Memorial Cemetery row and hid its price. They moved to a
           strip of their own below the scroller, and since 0.7.21 they are in
           the header with the date (see THE HEADER): the play button, the
           month and the speed, and the dome's figure on the TREASURY tile
           (the money block's since 0.7.24). So the stage is the scroller
           alone, to the window's foot.
           ===================================================================== */
        VBox stageColumn = new VBox(stagePane);
        VBox.setVgrow(stagePane, Priority.ALWAYS);
        // The stage asks for no height of its own (UX2): the column grows it to the window's foot,
        // so a page's height no longer reaches the stage, which at 125% snapped one physical pixel
        // short or long as the page changed (FrameCheck 11).
        stagePane.setPrefHeight(0);
        stageColumn.setStyle("-fx-background-color: " + STAGE + ";");

        /* =====================================================================
           THE WHEEL WORKS WHERE THE POINTER ALREADY IS.

           Jerus: "in the buildings section, if you scroll, and then click next
           month, and then try to scroll it doesn't let you, it locks."

           It was not locked. Clicking Next Month leaves the pointer ON the Next
           Month button, and that button lived in the bottom strip, which was a
           SIBLING of the scroller rather than inside it - so the wheel event
           went to the button, bubbled up to a parent with nothing to say about
           it, and died. Moving the pointer back over the page fixed it, which
           is why clicking another window and coming back looked like the cure:
           the mouse travelled.

           The player's model is that the wheel scrolls the page, and the page
           is the whole middle of the window. So the middle of the window listens
           for what nothing else wanted. A HANDLER, not a filter, and on the
           column rather than the scroller: it runs on the way back UP, after the
           real target and any inner scroller have had their turn and consumed
           what they used, so a wheel over a sector statement still scrolls the
           statement and only the leftovers land here.
           ===================================================================== */
        stageColumn.addEventHandler(javafx.scene.input.ScrollEvent.SCROLL, this::wheelToPage);

        BorderPane root = new CityPane();
        StackPane.setAlignment(root, Pos.TOP_LEFT);
        // The stage, and deliberately DARKER than the strips around it (the
        // header, the rail and the construction tab; four, with the debt bar
        // along the foot, until 0.7.24).
        // Chrome frames content; the same colour on both would make the window
        // one flat field with things floating in it.
        root.setStyle("-fx-background-color: " + STAGE + ";");
        menuScroller.setStyle("-fx-background-color: " + STAGE + ";"
                + " -fx-background: " + STAGE + ";");
        root.setCenter(stageColumn);
        root.setLeft(tabRail);
        root.setTop(header);
        // A stack over the whole window, so a dialog can be laid over all of it
        // and take every click while it is up (0.7.20; see showQuitDialog) -
        // and, since 0.7.21, the main menu and the founding screen over their
        // backdrop (see THE MAIN MENU).
        this.windowStack = new StackPane(root);
        this.scene = new Scene(windowStack);
        applyTheme(scene);
        dressTooltips();


        // The window title is the cheapest possible bug report: whatever a
        // player screenshots now says which build produced it. It is invisible
        // full screen, which is the other reason the version is in the log too.
        stage.setTitle(GameVersion.title());
        // The icon on the title bar, the taskbar and Alt+Tab (BR1); the exe's own is Build EXE.bat's.
        Branding.dress(stage);
        stage.setMaximized(true);
        // The least the window shrinks to, or the screen where that is smaller, on whichever screen it is (TOUR2): below it the tour's cards and the pages had no room.
        LeastWindow.keep(stage);

        /* =================================================================
           FULL SCREEN, AND THE TWO THINGS JAVAFX DOES ABOUT IT THAT WE DO NOT
           WANT.

           Jerus: "when you play the game its full scren, like not top white
           bar with game name and not bottom windows bar." setFullScreen(true)
           gives exactly that - JavaFX takes the whole display, the decorations
           and the taskbar included. Both of the lines under it are corrections.

           ESCAPE IS THE PAUSE MENU IN THIS GAME. JavaFX's default full-screen
           exit key is also Escape, so left alone the two fight: the first press
           drops the window out of full screen instead of opening the menu, and
           a player who wanted the menu gets a title bar back. NO_MATCH takes
           Escape away from the platform and leaves it to the filter below. F11
           is the way out instead, which is what every other game uses.

           AND THE HINT IS AN OVERLAY. JavaFX paints "Press ESC to exit full
           screen" across the top of the window for a few seconds on entry -
           over the header (the date bar then), saying the wrong key, on every
           single launch.
           ================================================================= */
        prefs = GamePrefs.load(game.getGameFiles());
        sound.levels(prefs);    // (SND1) the volumes and the mute the player left
        stage.setFullScreenExitKeyCombination(
                javafx.scene.input.KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(prefs.isFullScreen());

        /*
         * COMING BACK OUT LANDS MAXIMISED, and this has to be a listener.
         *
         * Play-tested: setMaximized(true) on the line after setFullScreen(false)
         * did nothing, and F11 dropped the game into a 600px window in the
         * corner. JavaFX restores the window's pre-full-screen bounds when it
         * leaves, and it does that AFTER the call returns - so the restore
         * lands on top of the maximise rather than the other way round. Worse,
         * the bounds it restores are the ones the window had before it was ever
         * maximised, because this game goes full screen during start().
         *
         * The listener fires once the state has actually changed, and runLater
         * puts the maximise after the restore that follows it.
         */
        stage.fullScreenProperty().addListener((o, was, now) -> {
            if (!now) javafx.application.Platform.runLater(() -> stage.setMaximized(true));
        });

        stage.setScene(scene);
        stage.setOnCloseRequest(this::closeRequested);      // (SVS1) the close saves first, and stays open when that could not be done
        stage.show();
        startClock();

        // Esc is the pause menu, from anywhere. See the Menu button at the foot
        // of the rail for the half of this a new player can find on their own -
        // a shortcut nothing announces is a shortcut for people who already
        // know the game.
        /*
         * A FILTER, NOT A HANDLER, and the difference is the whole fix.
         *
         * setOnKeyPressed is the bubbling phase: the event reaches the focus
         * owner first and only travels up to the Scene if nothing swallowed it.
         * Something does - clicking any button in this game leaves focus inside
         * the menu column, and Escape never arrived. Play-tested: pressing it
         * did nothing at all.
         *
         * An event FILTER runs on the way DOWN, before any control can consume
         * it, so Escape means the same thing on every screen no matter what was
         * last clicked.
         */
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {

            /*
             * NOT WHILE SOMEBODY IS TYPING. A filter runs before the control
             * that has focus, so a single-letter shortcut would eat the P out
             * of a save name. Escape and F11 are safe anywhere; P is not, and
             * the guard costs one line.
             */
            boolean typing = scene.getFocusOwner() instanceof javafx.scene.control.TextInputControl;

            /*
             * AN OPEN DIALOG KEEPS ESCAPE FOR CLOSING ITSELF (0.7.20), and
             * the shortcuts wait until it is gone: every other key goes to the
             * dialog's own buttons, as on any dialog.
             */
            if (quitDialog != null) {
                if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    closeQuitDialog();
                    e.consume();
                } else {
                    int focused = scene.getFocusOwner() instanceof Button b ? dialogButtons.indexOf(b) : -1;
                    if (e.getCode() == javafx.scene.input.KeyCode.TAB) {
                        int next = focused < 0 ? 0 : Math.floorMod(focused + (e.isShiftDown() ? -1 : 1), dialogButtons.size());
                        dialogButtons.get(next).requestFocus();
                        e.consume();
                    } else if (focused < 0) {
                        dialogButtons.getFirst().requestFocus();
                        e.consume();
                    }
                }
                return;
            }

            // THE TUTORIAL (TOUR1) takes every key while it is up: Enter or Right is Next, Esc is Skip tour, and the rest are swallowed (Space runs no
            // clock, a letter reaches no field). F11 stays the window's own.
            if (tour.up() && e.getCode() != javafx.scene.input.KeyCode.F11) { tour.key(e.getCode()); e.consume(); return; }

            // A replay's keys (TR1; ReplayMode.key()): taken, and consumed, before the clock's Space and the ladder's arrows.
            if (replayKey(e, typing)) { e.consume(); return; }

            /*
             * THE MAP'S CARD TAKES ESC, ENTER AND CTRL+A (0.7.137, batch M6;
             * docs/studies/spec-earth.md 3): while the land office's map is
             * over the window (panKeys, as W, A, S and D) and only then, the
             * first Esc closes the card on it before the one below closes
             * the map, Enter buys what the card shows, and Ctrl+A picks
             * every offer - wherever the focus is in the pane, as a chip on
             * the card takes it. MapView.cardKey() says when it took one.
             */
            if (!typing && panKeys != null && panKeys.cardKey(e)) {
                e.consume();
                return;
            }

            /*
             * THE CHART'S FULL SCREEN KEEPS ESCAPE FOR LEAVING IT (0.7.23):
             * the first Esc comes back to City History, the next opens the
             * menu as everywhere. P leaves it and opens the menu, since the
             * menu is drawn over the window too. F11 is not this - it is the
             * window's own full screen, and passes through untouched.
             */
            if (chartFull != null) {
                if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    leaveChartFullScreen(true);
                    e.consume();
                    return;
                }
                if (!typing && e.getCode() == javafx.scene.input.KeyCode.P) leaveChartFullScreen(false);
            }

            /*
             * ...THEN THE FRAME'S (UX2; Frame.escape()): the wide sheet folds, the panel steps up a level and at its
             * top closes onto the map, the land office's map head goes back to the office. On the map alone it is the
             * menu's, as it always was.
             */
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE && frame != null && frame.escape()) {
                hideTooltips();
                e.consume();
                return;
            }

            /*
             * 1 TO 9 AND 0 PRESS THE FIRST TEN RAIL BUTTONS (UX2), in the city and not while typing - except 0 while
             * the land office's map head is up, where it is still the map's Fit (MapView).
             */
            if (!typing && frame != null && cityOpen && !isGameMenu(currentScreen) && !e.isShortcutDown() && !e.isAltDown()
                    && !((e.getCode() == javafx.scene.input.KeyCode.DIGIT0 || e.getCode() == javafx.scene.input.KeyCode.NUMPAD0)
                        && panKeys != null && panKeys.landTools())
                    && frame.railKey(e.getCode())) {
                e.consume();
                return;
            }

            if (FoundingScreen.SCREEN.equals(currentScreen) && e.getCode() == javafx.scene.input.KeyCode.ESCAPE
                    && foundingScreen.back()) {
                // ESC ON THE FOUNDING PAGE (GLB1-B) closes its second panel, or goes back from step 2 to step 1, or does nothing during the dive;
                // from step 1 with nothing open it is the general Esc below, the main screen.
                e.consume();
            } else if (FoundingScreen.SCREEN.equals(currentScreen) && !typing && e.getCode() == javafx.scene.input.KeyCode.P
                    && foundingScreen.ignoresP()) {
                // P ON THE FOUNDING PAGE (REV-GLB1-B round 1, 11) is the main screen's on step 1, as everywhere; on step 2 and in the dive it
                // does nothing, so a stray key discards no starting policy and aborts no dive.
                e.consume();
            } else if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE
                    || (!typing && e.getCode() == javafx.scene.input.KeyCode.P)) {
                // A tooltip still up would hang over the menu.
                hideTooltips();
                if (pausedCity != null && "showMainMenu".equals(currentScreen)) resumeCity();
                else showMainMenu();
                e.consume();
            } else if (e.getCode() == javafx.scene.input.KeyCode.F11) {
                toggleFullScreen();
                e.consume();
            } else if (FoundingScreen.SCREEN.equals(currentScreen)
                    && e.getCode() == javafx.scene.input.KeyCode.ENTER) {
                /*
                 * ENTER GOES ON, on the founding screen (0.7.10) - from the
                 * name field too, which is where a player's hands are - and
                 * only when Next is lit (Start the city, on step 2 and on the
                 * tutorial's one step); otherwise it falls through to the
                 * focused control. Esc goes back a step first (above) and is
                 * the main screen from step 1 (GLB1-B).
                 */
                if (foundingScreen.foundIfReady()) e.consume();    // this Enter, still down, acts on nothing it opened: the fence (TOUR2)
            } else if (!typing && e.getCode() == javafx.scene.input.KeyCode.SPACE
                    && !isGameMenu(currentScreen)) {
                /*
                 * SPACE IS PLAY/PAUSE, and it HAS to be consumed here.
                 *
                 * Space is also how JavaFX activates a focused button, and in
                 * this game something is always focused - clicking anything at
                 * all leaves focus on it. Without the consume, space would
                 * toggle the clock AND press whatever was last clicked, which
                 * on a build screen means buying a second one of something.
                 *
                 * Only in the city, and passed through on the menus, where
                 * there is no clock to toggle and space activating the button
                 * under the cursor is the behaviour a player expects.
                 */
                setClockRunning(!clockRunning);
                redrawScreen.run();
                e.consume();
            } else if (!typing && !isGameMenu(currentScreen)
                    && (e.getCode() == javafx.scene.input.KeyCode.LEFT
                     || e.getCode() == javafx.scene.input.KeyCode.RIGHT)) {
                /*
                 * LEFT AND RIGHT ARE THE LADDER, one rung a press. Jerus: "when
                 * you press the right and left keys the speed decreases /
                 * increases."
                 *
                 * Consumed for the same reason SPACE is, and more so: an arrow
                 * key is how JavaFX moves focus between controls and how it
                 * drags a focused Slider. Unconsumed, a right-arrow on the
                 * policy screen would move the speed AND the tax dial under the
                 * pointer.
                 */
                int pick = Math.max(0, Math.min(SPEEDS.length - 1, speedIndex
                        + (e.getCode() == javafx.scene.input.KeyCode.RIGHT ? 1 : -1)));
                if (pick != speedIndex) {
                    speedIndex = pick;
                    pace.restart();     // the speed's window starts again (UP2)
                    redrawScreen.run();
                }
                e.consume();
            } else if (!typing && "handleAllBuildingMenus".equals(currentScreen)
                    && (e.getCode() == javafx.scene.input.KeyCode.ENTER
                     || e.getCode() == javafx.scene.input.KeyCode.BACK_SPACE
                     || e.getCode() == javafx.scene.input.KeyCode.DELETE)) {
                /*
                 * ENTER BUILDS, BACKSPACE CLEARS, on the build page. Jerus: "in
                 * the building rail, when you have lets say 3 ready to build, i
                 * want to be able to press enter to build, instead of having to
                 * click the green button, you can still click it, but just a
                 * short cut, and backspace/delete to reset it."
                 *
                 * Only on the category page itself, not the refusal screens the
                 * build tab also owns (tabFor): there the orders are not on
                 * the screen to be built or cleared.
                 *
                 * Consumed only when it did something, the other way round
                 * from SPACE: with nothing pending, Enter on a focused button
                 * should still press it, and Backspace means nothing here.
                 * With orders pending it is consumed, so Enter does not also
                 * press whatever was last clicked. What the two keys do is
                 * BuildScreen's (buildPending, clearPending); the page says
                 * them in a caption under the grid and the Build button's
                 * tooltip, for the reason Escape's comment gives above.
                 */
                boolean acted = e.getCode() == javafx.scene.input.KeyCode.ENTER
                        ? buildScreen.buildPending()
                        : buildScreen.clearPending();
                if (acted) e.consume();
            } else if (!typing && panKeys != null && panKeys.panKey(e.getCode(), true)) {
                /*
                 * W, A, S AND D PAN THE MAP (0.7.135, batch E9; spec-globe
                 * 3.11). Jerus: "yes but add to that that the wasd or up down
                 * side keys span the map as well", then "ya arros only for
                 * speed". Held, while the land office's map is over the
                 * window (MapView sets itself here, panKeysTo()); the map's
                 * frame pump moves it until the key comes up - the filter
                 * below hears that whatever has the focus. Bound to nothing
                 * else; the arrows stay the ladder's.
                 */
                e.consume();
            }
        });

        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_RELEASED, e -> {
            // A pan key let go (0.7.135): heard even while typing, so none is left held.
            if (panKeys != null && panKeys.panKey(e.getCode(), false)) e.consume();
        });

        // THE SCROLL UNDER A CRUMB (UX2; Frame.file()): the page's place filed at every press and Esc, before the click's hand
        // moves the page - some pages' chips put theirs at the top before the page changes (FinancesScreen.toTop()).
        scene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> { if (frame != null) frame.file(); });
        // THE CLICK (SND1): a primary press on anything pressable - a button, or what the game marks with the hand - clicks.
        scene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> {
            if (sound.audible() && e.getButton() == javafx.scene.input.MouseButton.PRIMARY && e.getTarget() instanceof javafx.scene.Node n && Sound.pressable(n))
                sound.play(Sound.Effect.CLICK);
        });
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            if (frame != null && e.getCode() == javafx.scene.input.KeyCode.ESCAPE) frame.file();
        });
        holdPresses();
        /* ===== THE INPUT FENCE (TOUR2, 2026-12-13; REV-TOUR2 deltas 4 and 5, 12-14) =====
         * The window's dispatcher, before its popups and the scene's filters above: Enter,
         * Esc and Space act on their first press only, and a double-click's second click
         * only on what its first press landed on, as it was then (InputFence). It names no
         * screen; inputMeaning() below is read only for a held arrow and a second click on
         * a button that stayed put. The tour's held keys, the opening policies' held Enter
         * and the card switch's click count were each a guard of one control.
         */
        fence.install(stage, this::inputMeaning);

        // button actions
        opening(LaunchNote.SHOWN);
        startReplayAndRecording();      // (TR1) the replay's mode and the input recorder, on this scene
        sound.music();                  // (SND1) the music, on shuffle, in a player's window; none in a silent one


    }

    /**
     * The window's first screen: the launch note when the switch is on and a player's launch made this
     * window (LaunchNote.shows), else the main menu (LN1). The switch is given, not read, so
     * LaunchNoteCheck can open a window both ways in one build.
     */
    void opening(boolean noteOn) {
        if (LaunchNote.shows(noteOn, launched)) launchNoteScreen.show(); else showMainMenu();
    }

    /**
     * Clears the menu area and refreshes the construction panel, for a screen
     * that is built afresh at every draw: since KP7 only the menu's own screens
     * (isGameMenu(): the main menu, Save, Load, Settings, Credits, the founding screen,
     * the replay list), which the clock never redraws, and the two simulate-
     * months pages, which nothing has opened since 2026-09-18. Every screen in
     * a city draws through keepMenu() instead.
     */
    void clearMenu(String screen, Runnable again) {
        clearMenu(screen, again, false);
    }

    /* =====================================================================
       A KEPT SCREEN (study UP4, 0.8.26; docs/studies/spec-screens-in-place.md).

       Every screen above is drawn by emptying the page and building it again,
       which at month 4,000 cost People 57 ms a redraw - most of it the new
       nodes' CSS, layout and sync, and making them. A kept screen draws
       through keepMenu() instead: the first time it is shown its page is
       built as any other, and each redraw of it after that runs the same
       drawing code over the nodes it made last time (Kept), so what changes
       is set on the page on show and nothing is torn down. The scroll stays
       where it was because the content was never replaced, and since UX2 (F3)
       to the pixel: every scroller on the page is held in pixels across the
       draw (Kept.Places), not as the fraction its vvalue is. The hold, the
       settle and the clamp below are for the pages that are replaced.
       ===================================================================== */

    /**
     * Draws a kept screen: its page code run as a Kept draw from the screen's pool - over last
     * time's nodes when the same screen is redrawn, afresh on arrival (the rail's own tab, pressed,
     * arrives afresh: it goes to the top). The page reaches the window through setPage(). A kept
     * draw puts every scroller on the page back at the pixel it stood at (Kept.Places, UX2's F3).
     */
    void keepMenu(String screen, Runnable again, Kept.Pool pool, Runnable page) {
        boolean kept = pool.holds() && screen.equals(currentScreen) && !railJump;
        if (!kept) pool.forget();
        Kept.Places places = kept ? Kept.Places.of(menuScroller, rootMenu) : null;
        if (!kept) Kept.Places.letGo();
        // A node on the page that had the focus loses it, as it did when the page was rebuilt under
        // it: a chip clicked keeps no focus ring, and the keys go where they went (the window's).
        // Kept (KP2): except a field the player is typing in - a kept field keeps its focus, and its
        // text, across a month (Kept.text).
        if (kept && scene != null && !(scene.getFocusOwner() instanceof javafx.scene.control.TextInputControl)) {
            for (javafx.scene.Node n = scene.getFocusOwner(); n != null; n = n.getParent()) {
                if (n == rootMenu) {
                    scene.getRoot().requestFocus();
                    break;
                }
            }
        }
        clearMenu(screen, again, kept);
        // A node a kept draw takes off the page tells nobody the pointer left it, as a page torn down does not (0.7.50).
        tearingDown = true;
        try {
            Kept.draw(pool, page);
        } finally {
            tearingDown = false;
        }
        if (places != null) places.hold(scene);
    }

    /** The page's top nodes put in the menu column: left alone when they are already the ones there (a kept redraw). */
    void setPage(javafx.scene.Node... nodes) {
        List<javafx.scene.Node> now = rootMenu.getChildren();
        boolean same = now.size() == nodes.length;
        for (int i = 0; same && i < nodes.length; i++) same = now.get(i) == nodes[i];
        if (!same) rootMenu.getChildren().setAll(nodes);
    }

    /**
     * clearMenu, and for a kept screen's redraw (keepPage, the same screen again) everything but
     * the page: the chrome is refreshed and the screen's bookkeeping kept, but nothing is emptied,
     * held or settled, since the page is not replaced.
     */
    void clearMenu(String screen, Runnable again, boolean keepPage) {
        // Every draw reads the units first (REV-CUR1 delta 3, A): a page drawn after a reform by any other way than the clock's left
        // the drafts' units stale, and the next redraw dropped a draft typed in the new money.
        dropDraftsIfUnitsMoved();
        // See receiptPulse: an animation on a node that is about to be thrown
        // away keeps running forever otherwise.
        if (receiptPulse != null) {
            receiptPulse.stop();
            receiptPulse = null;
        }
        // The receipt is a popover on the build page (0.7.20); it goes when the page does.
        if (buildScreen != null && !"handleAllBuildingMenus".equals(screen)) buildScreen.closeReceipt();

        /* =================================================================
           AND THE SCROLL STAYS WHERE YOU PUT IT.

           Jerus: "when you click next month or press some button and you had
           something half scrolled it reset, which is well annoying."

           It reset because every screen in this game is drawn by throwing its
           contents away and building them again, and a ScrollPane whose content
           changes goes back to the top. That is right when the content is a
           DIFFERENT screen and wrong when it is the same one redrawn - and
           until now nothing here knew the difference, because nothing recorded
           which screen was on show.

           So the screen names itself. Every caller passes the method it is in,
           which costs one argument and buys the only distinction that matters:
           the same screen redrawn keeps its position, a new screen starts at the
           top. Pressing Next Month, buying a building, opening a section - all
           of those redraw the screen you are already on, and all of them now
           leave the view alone.

           innerScrollAt is cleared on a real screen change for the same reason:
           the scrollers INSIDE a screen (the land listing, the tax dials, a
           sector report) are keyed by screen name and would otherwise restore a
           position from the last time you visited, which is not what "go to the
           top of a new screen" means.
           ================================================================= */
        // The chart's full screen is City History's, and goes when another screen comes (0.7.23) -
        // without History redrawing itself in the middle of this one's drawing. Since 0.7.61 the pane is
        // the screen's that laid it (the land office's map too), and its own redraws on the clock keep it.
        if (chartFull != null && !screen.equals(chartFullOwner)) leaveChartFullScreen(false);
        // ...and City History, left, lets go of its chart's drag and its pending redraw (after the docs pass).
        if ("showHistoryMenu".equals(currentScreen) && !"showHistoryMenu".equals(screen)) historyScreen.leaving();
        // ...and the founding page, left, drops the work it still owes its card (a visit's token, GLB1-B REV round 1).
        if (FoundingScreen.SCREEN.equals(currentScreen) && !FoundingScreen.SCREEN.equals(screen)) foundingScreen.leaving();
        boolean sameScreen = screen.equals(currentScreen) && !railJump;
        railJump = false;
        if (!keepPage && sameScreen) rebuiltInPlace++;
        // Anything vvalue does from here until the settle below is the rebuild
        // clamping, not the player. (A kept page is not rebuilt, so nothing clamps.)
        if (!keepPage) settlingScroll = true;
        if (!sameScreen) pageScrollAt = 0;
        // The page's position is no longer read off the scroller here - see
        // pageScrollAt, which the player alone writes.
        if (!sameScreen) innerScrollAt.clear();
        // An (i)'s popover belongs to the page it was opened on (0.7.21).
        if (!sameScreen) Pieces.closePopover();
        currentScreen = screen;
        noteSeen(screen);
        if (!sameScreen) landScreen.officeLeft();

        /*
         * HOW TO DRAW THIS SCREEN AGAIN.
         *
         * The clock advances a month from wherever the player happens to be
         * (the header's play button, since 0.7.21), so after the month has run it has to redraw
         * whatever was on show - and a string cannot be called. Every screen
         * hands over a lambda that calls itself with the arguments it was given,
         * which is why the call reads clearMenu("showSectorMenu", () ->
         * showSectorMenu()) rather than something cleverer: the screen that
         * knows its own arguments is the only thing that can supply them.
         */
        redrawScreen = again;

        /* =================================================================
           HOLD THE PAGE'S HEIGHT WHILE IT IS REBUILT, so the position is
           never lost and never has to be put back.

           Jerus, on the glitch: "when something requires scrolling, and the
           next month passes, the system reverts back to top, but then UI kicks
           in and goes like no, and it reverts where you were, all very fast, so
           you just see the screen glitch."

           That is exactly what was happening, and it is one line below.
           getChildren().clear() empties the page; rootMenu's minHeight is bound
           to the viewport, so the page shrinks to the viewport; a ScrollPane
           with nothing to scroll CLAMPS vvalue to zero; a frame gets painted at
           the top; and the settle below then puts the position back. Revert,
           repaint, revert - every month, on every screen with more content than
           fits.

           No amount of restoring it faster fixes that, because restoring is the
           problem. So the height is PINNED to what it already was for the
           length of the rebuild: the scrollable range does not collapse, vvalue
           is never clamped, and the position simply never moves. The settle
           releases it once the new content is in.

           ONLY ON A REDRAW OF THE SAME SCREEN. A real screen change is supposed
           to go to the top, and holding a short new screen at a tall old one's
           height would leave the player looking at blank space.

           AND SINCE KP7 NEVER ON THE CLOCK. Every rail screen is kept, so a
           month redraws it over its own nodes (keepPage) and none of this
           runs: the hold, the settle and the scrollers' three attempts are left
           to the menu's own screens redrawn by a click, and to a kept screen's
           new page under the same name (Build's categories). rebuiltInPlace
           counts them; KeptCheck holds the clock to none.
           ================================================================= */
        boolean heldPage = false;
        // Guarded on the scroller too: the release lives inside its block, so a
        // hold taken without one would never come off.
        if (!keepPage && sameScreen && menuScroller != null && rootMenu.getHeight() > 0) {
            rootMenu.minHeightProperty().unbind();
            rootMenu.setMinHeight(rootMenu.getHeight());
            heldPage = true;
        }
        final boolean releasePage = heldPage;

        /* =================================================================
           A PAGE TORN DOWN HEARS NOTHING (0.7.50).

           Removing a node the pointer is over makes JavaFX tell it the
           pointer left - from INSIDE the children list's change, child by
           child: each child before it has already been taken off the scene,
           and the list is emptied only after the last. Jerus's game, 0.7.49:
           a chart on Government redrew on that exit from data the month had
           moved under it and threw, the change stopped half way, and the
           children it had taken off stayed in the list with no scene. Picking
           threw on every move of the mouse after that, and a Parent whose
           books disagree with its list is the likeliest cause of the freeze
           that came later.

           The page is being thrown away, so nothing on it needs telling:
           while the flag is up, rootMenu's filter (start()) swallows every
           exit from what is being removed, before any handler on the old page
           runs, whatever that handler would have done. The charts guard
           their own drawing as well (TimeChart.draw()).
           ================================================================= */
        if (!keepPage) {
            tearingDown = true;
            try {
                rootMenu.getChildren().clear();
            } finally {
                tearingDown = false;
            }
        }
        // The main menu and the founding screen are drawn over the whole window
        // (0.7.21); every other screen takes the layer away. See THE MAIN MENU.
        // ...and so are the menu's own Settings, Load and Save while no city
        // is open (0.7.22): on a cold start there is nothing of a city to
        // show around them. See menuPage().
        boolean overBackdrop = !cityOpen && coldMenu(screen);
        boolean founding = FoundingScreen.SCREEN.equals(screen);
        showTitleLayer("showMainMenu".equals(screen) || founding || overBackdrop, founding || overBackdrop, keepPage);
        refreshConstructionPanel();
        refreshHeader();
        refreshTabRail();
        refreshInbox();
        placeFrame();

        if (menuScroller != null && !keepPage) {
            if (!sameScreen) menuScroller.setVvalue(0);
            /*
             * LAID OUT ALWAYS, AND PUT BACK FROM THE FIELD - which is the
             * newest thing the player did, not a number read before the screen
             * was torn down. settlingScroll comes off at the end so the clamps
             * this pass causes cannot be mistaken for somebody scrolling.
             */
            javafx.application.Platform.runLater(() -> {
                menuScroller.applyCss();
                menuScroller.layout();
                if (pageScrollAt > 0) menuScroller.setVvalue(pageScrollAt);
                /*
                 * ...AND THE HOLD COMES OFF LAST, after the new content is in
                 * and measured. Released any earlier and the page would shrink
                 * to the viewport for a frame, which is the collapse this was
                 * put in to prevent.
                 */
                if (releasePage) {
                    rootMenu.minHeightProperty().bind(
                            menuScroller.heightProperty().subtract(4));
                }
                settlingScroll = false;
            });
        }
    }

    /**
     * How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied,
     * the hold and the settle above (KP7): a menu screen's redraw, a kept screen's new page under one name. Never
     * the clock's: KeptCheck reads it across months on every rail screen.
     */
    int rebuiltInPlace;

    /** Where the player has scrolled the page to. Written only by them. */
    private double pageScrollAt;

    /** True while a rebuild is in flight, so its clamps are not mistaken for a hand. */
    private boolean settlingScroll;

    /** Guards the re-entry when the listener corrects a clamp of its own. */
    private boolean correcting;

    /* =====================================================================
       A WHEEL NOTCH IS WORTH THE SAME EVERY TIME

       The trace, on one unbroken scroll of the healthcare list:

           0.0004  0.0016  0.0048  0.0027  0.0050  0.0064  0.0091
           0.0126  0.0141  0.0175  0.0183  0.0209  0.0596

       That is JavaFX's own smooth-scroll ramp, and against a page of 2,115
       pixels the first notch is worth about six of them. Keep turning and it
       accelerates a hundred and fifty fold. Jerus: "the top is a magnetic, if
       you touch it, you can seperate but it requires force lol" - and it is not
       the top. Every gesture starts that slowly; the top is simply where a
       gesture usually starts.

       So the wheel is taken over outright. A floor under the distance, not a
       cap: small platform deltas get raised to something a person can feel, and
       a genuine fling still travels as far as it asked to.
       ===================================================================== */

    /**
     * The least the first wheel event of a gesture may move the page, in pixels
     * (since 2026-09-18 the first only; see scrollPageBy).
     *
     * Seventy-two first, which Jerus called "very sensitive" - fair, since the
     * platform was sending six-pixel deltas and that is a twelvefold lift.
     * Forty-eight is the three lines a wheel notch conventionally means, and
     * still eight times what a first notch was worth before.
     */
    private static final double WHEEL_STEP = 48;

    /** Which show*Menu drew what is on screen; see clearMenu. */
    String currentScreen = "";

    /** True while clearMenu empties the page: rootMenu swallows the pointer's exits from what it removes (0.7.50). */
    private boolean tearingDown;

    /** How to draw it again after a month passes; see clearMenu. */
    private Runnable redrawScreen = () -> { };

    /**
     * Draw the screen that is showing, again, in place - the same call the
     * clock makes after a month. For a screen piece that lives on more than
     * one tab (the staged-lever slider is on Policy and on Services) and
     * cannot know which screen to redraw by name.
     */
    void redraw() {
        Kept.money(this);
        dropDraftsIfUnitsMoved();
        redrawScreen.run();
    }

    /** The units the drafts were typed in: the city money's unit and the zeros of the eight moneys it deals in (another nation's drop moves no draft); null until a game has been seen. */
    private String draftUnits;

    private static String unitsOf(Game g) { return g.getDenomination().getUnit() + "|" + MoneyReform.dealtIn(g.getMoneyReform().zeros()); }

    /** Money typed and not yet sent (Borrow, Trade, Policy, the fund's transfer, ticket and loans, a buyback's face) is cleared when a reform has moved the units under it, never to be sent in the new one (REV-CUR1 13, delta 2 4); true when it was. A reform aborts all input in flight first (Kept, THE REFORM; delta 6, A), and one line says what was reset; true after any reform too. */
    boolean dropDraftsIfUnitsMoved() {
        // Every draw passes here: the presses read this window's city from now on, not the last window made (another city's
        // epoch stamped this one's drafts, and the next draw dropped them: KeptCheck's benches, delta 7).
        Kept.money(this);
        if (game == null) return false;
        boolean reformed = Kept.reformed();
        String units = unitsOf(game);
        boolean moved = draftUnits != null && !units.equals(draftUnits);
        draftUnits = units;
        if (!moved) {   // a reform always moves the units: the city's unit, or a dealt-in money's zeros (MoneyReform.touchesTheCity())
            dropStaleDrafts();
            return reformed;
        }
        FinancesScreen f = financesScreen;
        boolean typed = f.borrowAsk.amount() != 0 || f.askTyped != null && !f.askTyped.isBlank() || f.fundAsk.amount() != 0 || !f.closeFace.text().isBlank()
                || !f.closeMaxText.isBlank() || f.fundScreen.amount.amount() != 0 || f.fundScreen.loansAmount.amount() != 0 || tradeScreen.tradeExchange.amount() != 0
                || policyScreen.policyStaged.keySet().stream().anyMatch(k -> !"reform".equals(k));   // Policy's proposal, its review in the tray, goes with them: the reform's own factor aside
        financesScreen.borrowAsk = ham.citybuildersim.MoneyDraft.NONE;
        financesScreen.askTyped = null;
        financesScreen.askRefused = null;
        financesScreen.fundAsk = ham.citybuildersim.MoneyDraft.NONE;
        financesScreen.closeFace = FinancesScreen.FaceDraft.NONE;
        financesScreen.closeMaxText = "";
        financesScreen.fundScreen.amount = ham.citybuildersim.MoneyDraft.NONE;
        financesScreen.fundScreen.review = false;   // the order it reviewed is gone with it (REV-CUR1 delta 4, 5)
        financesScreen.fundScreen.loansAmount = ham.citybuildersim.MoneyDraft.NONE;
        tradeScreen.tradeExchange = ham.citybuildersim.MoneyDraft.NONE;
        policyScreen.dropProposal();
        Kept.unitsMoved();   // ...and the boxes showing them, focused ones too (REV-CUR1 delta 3, A)
        // One line says the amounts were reset, where any were typed or under the hand.
        if (reformed && (typed || Kept.foundInFlight())) game.moneyRefused();
        return true;
    }

    /**
     * A sum put back after the units moved - by a press held across the reform and let go on the page drawn before it, a preset, a step,
     * a door or a toggle (REV-CUR1 delta 4, 3 and 4) - is of the old money (MoneyDraft): dropped, with the inbox's one line, before a page
     * shows it or a press sends it.
     */
    private void dropStaleDrafts() {
        FinancesScreen f = financesScreen;
        if (!game.current(f.borrowAsk)) {
            f.borrowAsk = ham.citybuildersim.MoneyDraft.NONE;
            f.askTyped = null;
            f.askRefused = null;
        }
        if (!game.current(f.fundAsk)) f.fundAsk = ham.citybuildersim.MoneyDraft.NONE;
        if (!game.current(new ham.citybuildersim.MoneyDraft(f.closeFace.text().isBlank() ? 0 : 1, f.closeFace.epoch()))) f.closeFace = FinancesScreen.FaceDraft.NONE;
        if (!game.current(f.fundScreen.amount)) {
            f.fundScreen.amount = ham.citybuildersim.MoneyDraft.NONE;
            f.fundScreen.review = false;
        }
        if (!game.current(f.fundScreen.loansAmount)) f.fundScreen.loansAmount = ham.citybuildersim.MoneyDraft.NONE;
        if (!game.current(tradeScreen.tradeExchange)) tradeScreen.tradeExchange = ham.citybuildersim.MoneyDraft.NONE;
        policyScreen.dropStale();
    }

    /** How the screen on show is drawn again (clearMenu's `again`): what the tour puts back when it ends (TOUR1), as Continue puts back the screen Esc was pressed on. */
    Runnable screenAgain() { return redrawScreen; }

    /** The screen Esc was pressed on, so Continue (Resume until 0.7.21) can go back to it. */
    private Runnable resumeTo;

    /**
     * The screens that are ABOUT the game rather than in it.
     *
     * The rail, the inbox and the time controls are all statements about a city
     * - which one you are looking at, what it has to say, and how to move it
     * forward. On the title screen and the save menus there is no city being
     * looked at, and a Next Month button on a title screen is a button that
     * advances a game the player has not opened yet.
     */
    static boolean isGameMenu(String screen) {   // package-private since TR2: FollowRules asks it of the logged screen too
        return screen != null && GAME_MENUS.contains(screen);
    }

    /** The screens isGameMenu() names, in one list so a check can walk them (TR2's review: ReplayCheck kept a copy of it). */
    static final List<String> GAME_MENUS = List.of("showMainMenu", "showSavingMenu", "showSaveSlotConfirm",
            "showLoadMenu", "loadSlot", "showSaveResult", "showSettingsMenu", "showCreditsMenu", FoundingScreen.SCREEN, ReplayMode.LIST,
            LaunchNoteScreen.SCREEN, FeedbackScreen.SCREEN, DemoEndScreen.SCREEN);

    /**
     * Where a scroller inside the CURRENT screen was left, by name.
     *
     * Emptied whenever the screen actually changes, so a position is only ever
     * restored to the screen that produced it.
     */
    final java.util.Map<String, Double> innerScrollAt = new java.util.HashMap<>();

    /**
     * The same, for the two side panels - and this one is NEVER emptied.
     *
     * The panels are not screens. They are on show the whole game, they rebuild
     * on every single click because they carry live figures, and a player who
     * has scrolled the city panel down to the buildings list means to keep
     * looking at the buildings list.
     */
    private final java.util.Map<String, Double> panelScrollAt = new java.util.HashMap<>();

    /** A scroller inside a screen, which remembers where it was while you stay. */
    private javafx.scene.control.ScrollPane keptScroller(String key, javafx.scene.Node content) {
        return remembering(innerScrollAt, key, content, false);
    }

    /**
     * The same, remembering the distance from the BOTTOM rather than the
     * fraction - for a page whose top half changes height under the player.
     *
     * City History is the case (Jerus, 2026-09-18: "when you click some
     * buttons it sometimes moves"). Its legend sits under the chart and grows
     * a block for every line picked, and the picker that picks them sits
     * below the legend - so ticking a line inserted a block ABOVE the pointer,
     * and a position kept as a fraction of a taller page put the picker
     * somewhere else. Everything under the picker keeps its height, so
     * measured from the bottom the picker does not move at all. Kept as the
     * fraction too, for the first restore before the page has a height.
     */
    private javafx.scene.control.ScrollPane keptScrollerFromBottom(String key, javafx.scene.Node content) {
        return remembering(innerScrollAt, key, content, true);
    }

    /** A scroller in one of the side panels, which always remembers. */
    javafx.scene.control.ScrollPane keptPanelScroller(String key, javafx.scene.Node content) {
        // Inside a panel's kept draw (UP2) the scroller is the one the last draw made.
        return keptScroller(panelScrollAt, key, content);
    }

    /**
     * A ScrollPane that files its own position under a name and comes back to it.
     *
     * The position is read into a local BEFORE the listener goes on, because
     * laying the new content out fires the listener with a clamped zero - so
     * reading the map later would read the value the layout just destroyed.
     */
    private javafx.scene.control.ScrollPane remembering(
            java.util.Map<String, Double> where, String key, javafx.scene.Node content,
            boolean fromBottom) {

        javafx.scene.control.ScrollPane scroller =
                new javafx.scene.control.ScrollPane(content);
        remember(scroller, where, key, fromBottom);
        return scroller;
    }

    /**
     * A scroller in a panel that is drawn kept (UP2): the one the last draw made, given its content - which
     * is the same node when its box is kept too, so it keeps its position by itself - and the position of
     * the map put on only a scroller that is new, as remembering() puts it on every one.
     */
    javafx.scene.control.ScrollPane keptScroller(
            java.util.Map<String, Double> where, String key, javafx.scene.Node content) {
        return keptScroller(where, key, content, false);
    }

    /**
     * ...and, with `fromBottom`, the kept form of keptScrollerFromBottom(): City History's page (KP1),
     * whose position is the distance from the bottom, put on a scroller that is new only.
     */
    javafx.scene.control.ScrollPane keptScroller(
            java.util.Map<String, Double> where, String key, javafx.scene.Node content, boolean fromBottom) {
        if (!Kept.drawing()) return remembering(where, key, content, fromBottom);
        javafx.scene.control.ScrollPane scroller =
                Kept.of(javafx.scene.control.ScrollPane.class, javafx.scene.control.ScrollPane::new);
        boolean fresh = Kept.isNew(scroller);
        // A new scroller has its content before its position is asked for, as remembering() has it.
        if (scroller.getContent() != content) scroller.setContent(content);
        if (fresh) remember(scroller, where, key, fromBottom);
        return scroller;
    }

    /** The position under a name: written as the scroller moves, and put back on a new one. */
    private void remember(javafx.scene.control.ScrollPane scroller, java.util.Map<String, Double> where,
                          String key, boolean fromBottom) {
        double was = where.getOrDefault(key, 0.0);
        // ...and the same position in pixels up from the bottom, read now for the
        // same reason: the layout below writes a clamped value over it
        double bottom = where.getOrDefault(key + ":bottom", -1.0);
        scroller.vvalueProperty().addListener((o, from, to) -> {
            where.put(key, to.doubleValue());
            double span = scrollSpan(scroller);
            if (span > 1) where.put(key + ":bottom", (1 - to.doubleValue()) * span);
        });
        if (fromBottom && was > 0 && bottom >= 0) {
            // at the top stays at the top; anywhere else the distance from the
            // bottom is turned into a fraction of whatever height the page has
            // by the time each attempt runs
            restoreScroll(scroller, () -> {
                double span = scrollSpan(scroller);
                return span > 1 ? Math.max(0, Math.min(1, 1 - bottom / span)) : was;
            });
        } else {
            restoreScroll(scroller, was);
        }
    }

    /** How far a scroller's content can travel, in pixels, as laid out right now. */
    private static double scrollSpan(javafx.scene.control.ScrollPane scroller) {
        javafx.scene.Node content = scroller.getContent();
        javafx.geometry.Bounds view = scroller.getViewportBounds();
        if (content == null || view == null || view.getHeight() <= 0) return 0;
        return content.getLayoutBounds().getHeight() - view.getHeight();
    }

    /**
     * Put it back, and put it back BEFORE anything is painted.
     *
     * A ScrollPane clamps vvalue against its content, and at the moment new
     * content is handed over that content has not been laid out - so setting
     * the value now can set it against a height of zero and land at the top
     * anyway. The old answer was runLater, and it worked, but runLater is a
     * whole pulse late: the frame in between got drawn, so picking another line
     * on the graph screen flashed to the top and snapped back.
     *
     * Jerus: "if you scroll down and click for another thing it works and it
     * doesn't scroll up but for a few milliseconds it scrolls up and then back
     * where it should be at."
     *
     * Three attempts, cheapest first, and they cost nothing when an earlier one
     * has already worked because setting a property to the value it holds is
     * not a change:
     *
     *   1. If the scroller is already measured - which every scroller that
     *      stays on screen is, menuScroller included - set it now, inside this
     *      pulse. Nothing has been drawn yet, so there is nothing to flash.
     *   2. A brand new scroller has no viewport until it is laid out. Catch the
     *      layout pass that gives it one and set it there, ONE SHOT, removing
     *      the listener the moment it fires. It has to be one shot: a listener
     *      left on would drag the view back every time the window resized.
     *   3. runLater as the backstop, for whatever the first two miss. This is
     *      the old behaviour and the old flicker, now only in the cases that
     *      would have flickered anyway.
     */
    private static void restoreScroll(javafx.scene.control.ScrollPane scroller, double to) {
        restoreScroll(scroller, () -> to);
    }

    /**
     * The same, with the position asked for afresh at each of the three
     * attempts - so a caller keeping pixels rather than a fraction can turn
     * them into a fraction of the height the page actually has by then.
     */
    private static void restoreScroll(javafx.scene.control.ScrollPane scroller,
                                      java.util.function.DoubleSupplier target) {

        /*
         * IT LAYS THE SCROLLER OUT EVEN WHEN to IS ZERO, and that is not a
         * detail - it is the whole of the dead wheel.
         *
         * This used to open `if (to <= 0) return;`. So a screen arriving at the
         * TOP - a new screen, or the same one redrawn while the player had not
         * scrolled - got no layout pass at all, and a ScrollPane that has not
         * been laid out against its new content does not yet know the content
         * is taller than the viewport. Nothing to scroll, as far as it is
         * concerned, so the wheel did nothing: not over the list, not over the
         * bottom strip, not anywhere. wheelToPage's own `if (span <= 1) return`
         * read the same stale measurement and agreed.
         *
         * Dragging the scrollbar forces the layout, which is why one drag fixed
         * it for the rest of the session, and why it only ever bit on arrival.
         * And it is why scrolling once made it work for ever after: from then on
         * to was positive, so the pass below ran on every rebuild.
         *
         * Jerus, twice, and the second description is the one that solved it:
         * "in the buildings menu ... you cant scroll for a few seconds then it
         * lets you scroll", then "scroll is locked, unless you use the manual
         * scroll then it unlocks itself" - dead everywhere, from the moment the
         * menu opens. Everywhere ruled out event routing; from the moment it
         * opens ruled out anything the month does.
         */
        /*
         * ALL THREE, EVERY TIME, AND THE THIRD IS NOT OPTIONAL (2026-09-14).
         *
         * This was "fixed" on the reading that the runLater was a backstop that
         * only needed to fire when the first two missed, because applyCss() and
         * layout() are not free and setVvalue() a pulse late can overrule a
         * player who has since scrolled. Both of those observations are true
         * and the conclusion was wrong: the third attempt is doing REAL WORK in
         * the ordinary case, not standing by.
         *
         * A ScrollPane clamps vvalue against its content. Attempts 1 and 2 fire
         * while the new content is measured but NOT yet laid out, so the value
         * they set is clamped against a height that is not the real one and
         * lands at or near the top. The runLater's applyCss() + layout() is
         * what gives the clamp something true to work against, and its
         * setVvalue() is the one that sticks.
         *
         * Measured by shipping it: with the runLater made conditional, the
         * build menu went to the top on every month. Jerus: "i cant scroll in
         * the buildings menu and it goes immediately to the top when the next
         * month passes."
         *
         * So it stays. The flicker it costs is real and is the lesser problem;
         * fixing it means not needing three attempts, which means laying the
         * content out before the value is set rather than after - a bigger
         * change than a guard.
         */
        /*
         * WHAT WE LAST PUT THERE OURSELVES, so the pass below can tell its own
         * handiwork from the player's. NaN means we have not set anything yet.
         */
        final double[] ours = { Double.NaN };

        if (target.getAsDouble() > 0) {
            javafx.geometry.Bounds view = scroller.getViewportBounds();
            if (view != null && view.getHeight() > 0) {
                scroller.setVvalue(target.getAsDouble());
                ours[0] = scroller.getVvalue();
            } else {
                scroller.viewportBoundsProperty().addListener(
                        new javafx.beans.value.ChangeListener<javafx.geometry.Bounds>() {
                    @Override
                    public void changed(
                            javafx.beans.value.ObservableValue<? extends javafx.geometry.Bounds> o,
                            javafx.geometry.Bounds was, javafx.geometry.Bounds now) {
                        if (now == null || now.getHeight() <= 0) return;
                        scroller.viewportBoundsProperty().removeListener(this);
                        scroller.setVvalue(target.getAsDouble());
                        ours[0] = scroller.getVvalue();
                    }
                });
            }
        }

        /*
         * THE LAYOUT ALWAYS; THE POSITION ONLY IF THE PLAYER HAS NOT MOVED IT.
         *
         * Reading the value back after setting it is the whole trick, because a
         * ScrollPane CLAMPS: ask for 0.8 against content it has not laid out
         * yet and it keeps 0.3. So `ours` is what actually landed, not what was
         * asked for, and anything different a pulse later was somebody's hand.
         *
         * Without this the month clobbers the player. The clock redraws the
         * screen every few seconds, each redraw captures the position at the
         * TOP of clearMenu and re-applies it here a pulse later, and a wheel
         * turn in that window is simply undone - over and over, for as long as
         * time is running. Jerus: "say healthcare tab in the building rail, if
         * months are playing... you cant scroll... unless you put the mouse in
         * the scrolling thing and then it does scroll". Inside the scroll area
         * he could hold the bar and keep winning the argument; anywhere else the
         * wheel lost it every month.
         *
         * The layout stays unconditional. That half is load-bearing - see the
         * note above on what happens to a scroller that never gets laid out.
         */
        javafx.application.Platform.runLater(() -> {
            scroller.applyCss();
            scroller.layout();
            double to = target.getAsDouble();   // after the layout, so pixels convert against the real height
            if (to <= 0) return;
            boolean playerMoved = !Double.isNaN(ours[0])
                    && Math.abs(scroller.getVvalue() - ours[0]) > 1e-6;
            if (!playerMoved) scroller.setVvalue(to);
        });
    }

    /**
     * How far the page can travel: what the content WANTS to be, less the
     * viewport.
     *
     * ASKED, NOT MEASURED, and that is the fix rather than a refinement.
     *
     * getBoundsInLocal() reports the last layout, and rootMenu's minHeight is
     * BOUND to the scroller's height less four - so a page that has not been
     * laid out against its new content reports the viewport height and this
     * comes out at MINUS FOUR. The wheel then refused, every time, and the
     * previous attempt at this tried to cure it by forcing a layout first.
     * That did not work either: layout() is a no-op on a node the toolkit does
     * not currently consider dirty, so there was no guarantee the pass ever
     * reached rootMenu.
     *
     * prefHeight() needs no layout and no dirty flag. A VBox computes it from
     * its children on the spot, which is precisely the question being asked -
     * "is there more content here than fits" - and it is right on the first
     * frame a screen exists.
     *
     * It correlated with being at the top because that is when you have just
     * arrived, and arriving from a shorter screen is what leaves the stale
     * reading behind. Jerus: "there is still an issue where if its at the top
     * then it locks, and since you start at the top its locked."
     */
    private double pageSpan(javafx.scene.Node page) {

        javafx.geometry.Bounds view = menuScroller.getViewportBounds();
        if (view == null || view.getHeight() <= 0) return 0;

        /*
         * THE REAL HEIGHT FIRST, AND IF IT IS USABLE THAT IS THE ANSWER.
         *
         * The previous version took max(bounds, pref) every time, and the
         * arithmetic below divides a wheel notch BY the span - so an inflated
         * span makes every notch tiny. That is what the magnet was: at the top
         * the span came out far too large, each turn moved a hair, and it took
         * a dozen of them to get clear. Once the page had been laid out for
         * real the two agreed and it behaved. Jerus: "the top is a magnetic, if
         * you touch it, you can seperate but it requires force lol".
         *
         * The inflation comes from asking prefHeight() at a width that is not
         * the real one - a viewport reporting zero width wraps every line of
         * text to nothing and returns an enormous height - so the width is
         * guarded too.
         *
         * Pref is now only consulted in the one case it was ever needed for:
         * when the laid-out bounds claim there is nothing to scroll. That is
         * the stale reading that locked the wheel, and it is the only time a
         * second opinion is worth having.
         */
        double span = page.getBoundsInLocal().getHeight() - view.getHeight();
        if (span > 1) return span;

        if (page instanceof javafx.scene.layout.Region region) {
            double width = view.getWidth() > 0 ? view.getWidth() : menuScroller.getWidth();
            if (width > 0) return region.prefHeight(width) - view.getHeight();
        }
        return span;
    }

    /**
     * A wheel turn nothing else wanted, spent on the page.
     *
     * The arithmetic is the one a ScrollPane does for itself: vvalue is a
     * fraction of the distance the content can travel, so a wheel notch is
     * worth its pixels divided by that distance. Doing it by hand rather than
     * forwarding the event is deliberate - a copied event re-enters the same
     * bubble and comes straight back here.
     */
    private void wheelToPage(javafx.scene.input.ScrollEvent wheel) {

        if (menuScroller == null || wheel.getDeltaY() == 0) return;

        javafx.scene.Node page = menuScroller.getContent();
        if (page == null) return;

        double span = pageSpan(page);

        if (span <= 1) return;   // genuinely nothing to scroll; leave the event alone

        scrollPageBy(wheel.getDeltaY(), span);
        wheel.consume();
    }

    /**
     * Move the page by one wheel event's worth, with a floor under the FIRST
     * event of a gesture and the rest taken as they come.
     *
     * The floor used to go under every event, and that is what made the build
     * tab "way too fast" (Jerus, 2026-09-18): a wheel or a touchpad that sends
     * its notch as a burst of a dozen small, accelerating deltas had each of
     * the dozen raised to forty-eight pixels, so one gesture travelled twice
     * what it asked for. The build tab is the one screen whose content sits
     * straight in the page rather than inside a scrolled() column, so it was
     * the one screen this arithmetic ran on; every other tab was scrolling its
     * inner ScrollPane with the platform's own deltas, and the two speeds
     * disagreed. The magnet at the top was only ever the first event or two
     * being tiny, so the floor is applied to the first event after a pause and
     * to nothing else: the page moves the moment the wheel is touched, and a
     * gesture then travels exactly the distance the device sent.
     *
     * @param deltaY the event's own distance, in pixels; positive is upward
     * @param span   how far the page can travel, in pixels
     */
    private void scrollPageBy(double deltaY, double span) {
        if (span <= 1 || deltaY == 0) return;
        long now = System.nanoTime();
        boolean firstOfGesture = now - lastWheelNanos > WHEEL_GESTURE_GAP_NANOS;
        lastWheelNanos = now;
        double pixels = firstOfGesture
                ? Math.signum(deltaY) * Math.max(WHEEL_STEP, Math.abs(deltaY))
                : deltaY;
        double at = menuScroller.getVvalue() - pixels / span;
        menuScroller.setVvalue(Math.max(0, Math.min(1, at)));
    }

    /** A wheel event this long after the last one starts a new gesture; a burst is closer than this. */
    private static final long WHEEL_GESTURE_GAP_NANOS = 150_000_000L;

    /** When the last wheel event moved the page; see scrollPageBy. */
    private long lastWheelNanos;

    /* =====================================================================
       THE HEADER (0.7.21)

       Jerus, on the play-through of 0.7.19, asked for GDP always in view, and
       the plan he agreed (the project's playing-0-7-19-ui-notes.md, section
       6) put five or six headline numbers across the top - each with this
       month's value, its change and a ten-year sparkline - and docked the
       clock beside them. The mockups drew it (section 7, Main.dc.html) and
       he said "that is damn pretty, go for it".

       So the date bar is a header: the clock at the left - the play button,
       the date, the month and the speed - then six tiles, then the credit
       rating and the inbox. It replaces three things: the date bar, the
       floating time controls at the stage's foot, and the net-income dome,
       which is the TREASURY tile's change line now. With nothing floating
       over the foot of the stage, the room every page kept for it
       (PAGE_FOOT) is a margin again.

       EVERY FIGURE IS A GETTER, EVERY LINE A SERIES THE MODEL KEEPS. A
       tile's sparkline is the line City History draws for it -
       HistoryScreen.historyValues(), the history's own series and YearBook's
       definitions - over the last SPARK_MONTHS, or everything recorded if
       less; the header recomputes nothing. A click opens City History with
       that line picked, its big chart on the same ten years (openHistory(),
       since 0.7.23's chart rebuild).

       WHERE THE DATE BAR'S CONTENTS WENT:
         the date and the month number    the clock
         the treasury and its trend       TREASURY and its change line
         Pop and its four flow chips      POPULATION and the month's net; born, died, in, out on its tooltip
         the outbreak and "% sick" chips  POPULATION's tooltip
         prices: the index and the rate   INFLATION; the index on its tooltip, the bands behind its (i)
         the rate both ways, and parity   RATE: the dollar rate as its change line, both ways and parity behind its (i)
         central, bank and city rates     RATE: the central bank's is its figure, all three behind its (i)
         the rating                       the chip at the right
       and from the stage's foot: the play button and the speed slider (the
       clock's button and "< 10x >"), the dome's earned and banked (TREASURY's
       change line, and its (i)), why the clock stopped itself (a line under
       the date), and the year's twelve pips, which went nowhere: the date is
       beside the button now, and the month's figure pops as a month lands.

       IT FITS A 1366-PIXEL WINDOW. The tiles share what the clock and the
       right-hand block leave, equally, except that a tile never gets less
       than its figure needs (HeadlineRow): a number is never cut. A tile with
       less room than its figure, a gap and SPARK_WIDTH shrinks its sparkline,
       and draws none under SPARK_MIN; the label and the change line end in an
       ellipsis before the figure is touched.

       ...AND SINCE 0.7.24 NOTHING ENDS IN AN ELLIPSIS. Jerus's window is
       1,389 points wide, and the walkthrough read "TREA...", "OUT OF W...",
       "RATE ·..." and "5,119 this m...". TREASURY is its own block by the
       clock (THE MONEY BLOCK) and the five tiles keep their label and a
       sparkline on one row, the figure under them and the change line
       across the tile: a tile's least width is its label, its figure or its
       change line in its shortest wording, whichever is widest, and a change
       line too long for its tile is shown in a shorter wording - each tile's
       wordings are written beside it in headlines(), longest first - rather
       than cut. Laid out for 1,280, 1,389 and 1,920 px: the sparklines come
       and go with the room, as they always did; nothing else does.
       ===================================================================== */

    /*
     * WHERE THE HEADER'S PRICES AND RATE CHANGE COLOUR (2026-09-21; verdicts
     * since 0.7.21). Inflation reads good near the player's target, amber
     * when it drifts and red when it has gone; the currency's rate is
     * secondary grey when nothing needs saying, amber when it is drifting and
     * red when it has gone.
     */

    /** Inflation within this many points of the player's target (DebtManager.getInflationTarget()), either side, reads as on target. */
    static final double STRIP_INFLATION_QUIET = .03;

    /** Inflation more than this many points over the player's target reads red: prices running away from what the player asked for. Jerus's number (0.7.15, round 3: "Red at target + 5 points"), in place of red above 10% flat. */
    static final double STRIP_INFLATION_OVER_TARGET = .05;

    /** Deflation past this reads red, whatever the target: prices collapsing. The lower half of the 10% alarm the strip had until 0.7.15; Jerus ruled on the upper half only. */
    static final double STRIP_DEFLATION_ALARM = Alerts.DEFLATION;

    /*
     * The rate line's colour has no thresholds of its own since 0.7.35: it
     * takes ForeignAccounts.parityLevel(), the one parity rule the Trade tab
     * and the drawer's THE CURRENCY read too (PARITY_WATCH, PARITY_FAR). It
     * was grey within 5% of parity or stronger by any amount, amber weaker
     * past 5% and red past 25% - three verdicts for one rate (the Trade
     * spec's B9).
     */

    /** How wide the clock's date is held, so the tiles do not move as the day's name changes width: "28 September 2151" at the date's size, and a little over (0.7.24: at 17 px, so the money block and five tiles fit a 1,280 window; it was 182 at 19). */
    static final double DATE_WIDTH = 164;

    /** The date's size in the clock (0.7.24; it was 19). */
    static final double DATE_SIZE = 17;

    /** How many months a tile's sparkline draws: ten years, or everything recorded if less. */
    public static final int SPARK_MONTHS = 120;

    /** A tile's sparkline at full size: on the label's row since 0.7.24, as the mockups draw it (it was 84 by 30, beside the words). */
    static final double SPARK_WIDTH = 72;
    /** ...and its height, the label's row (0.7.24; it was 30). */
    static final double SPARK_HEIGHT = 16;

    /** The size of a tile's figure (0.7.24: 15, so the money block and five tiles fit a 1,280 window whole; it was 17). */
    static final double TILE_FIGURE = 15;
    /** The size of a tile's label, and of the money block's. */
    static final double TILE_LABEL = 10.5;
    /** The size of a tile's change line (0.7.24; it was 11). */
    static final double TILE_CHANGE = 10.5;
    /** The gap between a figure and its change line beside it, in the strip (UX2). */
    static final double TILE_GAP = 6;

    /** The month's figure in the clock, kept so it pops when a month lands. */
    private Label monthFigure;

    /** The speed's reading between its two arrows, kept so a click changes it in place (package-private: KeptBench reads it, UP7). */
    Label speedReading;

    /** The month the clock last showed, so the month's figure pops only when it moves. */
    private int clockAt = -1;

    /** Where the inbox's envelope is drawn in the header, so a notice read elsewhere can redraw its count. */
    StackPane inboxHolder;

    /**
     * The construction panel's box, empty and styled.
     *
     * The right-hand strip, dressed to match the left: same ground, same border weight, mirrored - so
     * the two read as one frame around the stage rather than as two unrelated sidebars. Jerus: "the
     * right tab make it match the other two".
     */
    static VBox constructionPanelBox() {
        VBox box = new VBox(8);
        box.setPrefWidth(280);
        box.setMaxWidth(Region.USE_PREF_SIZE);
        box.setStyle(
                "-fx-padding: 12 12 12 10; -fx-background-color: " + Palette.PANEL + ";"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 0 1;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 16, 0, -3, 0);");
        return box;
    }

    /**
     * The city panel's box, empty and styled.
     *
     * WIDER THAN IT WAS, because health went in it: 250 was set when every row here was a label and a
     * short number, and at 250 health's rows wrapped or got cut by shorten(). DARK, and the same dark as
     * the top strip: it is an instrument cluster (a drawer the header's chip opened from 0.7.24 to UX3), and
     * the thing it most needs to do is let a figure that has gone wrong catch the eye of somebody who is
     * looking at something else.
     */
    static VBox cityPanelBox() {
        VBox box = new VBox(8);
        box.setPrefWidth(290);
        box.setStyle(
                "-fx-padding: 4 10 12 12; -fx-background-color: " + Palette.PANEL + ";");
        VBox.setVgrow(box, Priority.ALWAYS);
        return box;
    }

    /**
     * Leave room for a panel, the console and the map controls beside it. On short screens
     * only the rail sets the height needed here. Keep scrolling within the actual height of
     * a wide window. The tour and dialogs stay at scene size. Figures changing in the header
     * must never change the map's scale.
     */
    private static final class CityPane extends BorderPane {
        private final javafx.scene.transform.Scale fit = new javafx.scene.transform.Scale();

        CityPane() {
            setMinSize(0, 0);
            getTransforms().add(fit);
        }

        @Override public void resize(double w, double h) {
            boolean city = getLeft() != null && getLeft().isManaged();
            double scale = 1;
            if (city && w > 0 && h > 0) {
                double rail = Math.ceil(getLeft().minHeight(-1)) + Palette.HEADER;
                scale = Math.min(1, Math.min(w / 1280, h / rail));
            }
            fit.setX(scale);
            fit.setY(scale);
            super.resize(w / scale, h / scale);
        }
    }

    /** When the order count or the treasury grows, fit the strip alone. Its minimum used
     * to push both the clock and the right side of the map outside the scene (WRD1-A1). */
    private static final class CityHeader extends HBox {
        private final javafx.scene.transform.Scale fit = new javafx.scene.transform.Scale();

        CityHeader() {
            super(10);
            setMinWidth(0);
            getTransforms().add(fit);
        }

        @Override public void resize(double w, double h) {
            double needed = Math.ceil(super.computeMinWidth(h));
            double scale = w > 0 && w < needed ? w / needed : 1;
            fit.setX(scale);
            fit.setY(scale);
            super.resize(w / scale, h / scale);
        }
    }

    /** The header's box, empty and styled: start() puts it across the window's top and KeptBench in a scene of its own. */
    static HBox headerBox() {
        HBox box = new CityHeader();
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPrefHeight(Palette.HEADER);
        box.setMinHeight(Palette.HEADER);
        box.setStyle(
                "-fx-padding: 5 12 5 12; -fx-background-color: " + Palette.PANEL + ";"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");
        return box;
    }

    /** The rail's box, empty and styled: start() puts it at the window's left and KeptBench in a scene of its own. */
    static VBox railBox() {
        VBox box = new VBox(0);
        box.setPrefWidth(RAIL_WIDTH);
        box.setMinWidth(RAIL_WIDTH);
        box.setMaxWidth(RAIL_WIDTH);
        box.setAlignment(Pos.TOP_CENTER);
        box.setStyle(
                "-fx-padding: 6 0 0 0; -fx-background-color: " + Palette.PANEL + ";"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 1 0 0;");
        box.setId(FirstHour.RAIL_CONTROL);      // the rail whole: what the tour's rail card points at (TOUR2)
        return box;
    }

    /**
     * A node of the chrome that had the focus loses it, as it did when the chrome was rebuilt under
     * it: a play button, a speed arrow or a tile clicked keeps no focus ring now that its node
     * survives the redraw, and the keys go where they went (the window's).
     */
    static void dropFocusIn(javafx.scene.Node container) {
        javafx.scene.Scene s = container == null ? null : container.getScene();
        if (s == null) return;
        for (javafx.scene.Node n = s.getFocusOwner(); n != null; n = n.getParent()) {
            if (n == container) {
                s.getRoot().requestFocus();
                return;
            }
        }
    }

    /**
     * The header, drawn kept (UP2): the clock, the money block, the five tiles, the
     * rating and the inbox.
     * Every redraw calls it, so it reads the month that has just landed; its nodes are the
     * ones the last draw made, with this month's figures set on them (headerPool).
     */
    void refreshHeader() {
        if (headerPool.holds()) dropFocusIn(header);
        Kept.draw(headerPool, this::drawHeader);
    }

    private void drawHeader() {
        boolean inCity = !isGameMenu(currentScreen);

        HeadlineRow tiles = Kept.scope("tiles", () -> {
            HeadlineRow row = Kept.of(HeadlineRow.class, HeadlineRow::new);
            row.setGap(Palette.GAP);
            List<javafx.scene.Node> made = new ArrayList<>();
            for (Headline h : headlines()) made.add(headlineTile(h));
            Kept.set(row.getChildren(), made);
            HBox.setHgrow(row, Priority.ALWAYS);
            return row;
        });

        HBox clock = Kept.scope("clock", () -> clockBlock(inCity));
        clock.getProperties().put(FollowRules.DROP, Boolean.TRUE);      // (TR2) the play button and the speed are the viewer's, not the ghost's
        // TREASURY left the tile row in 0.7.24: its own block, by the clock (THE MONEY BLOCK).
        Region money = Kept.scope("money", this::moneyBlock);
        HBox right = Kept.scope("right", () -> ratingAndInbox(inCity));
        Kept.set(header.getChildren(), List.of(clock, money, tiles, right));
    }

    /**
     * The GDP tile's line in real 2015 US$ (D29, WN6), where the city has the world market and so nations to compare with. The market is
     * asked, not getNations(), which opens the world file whenever it holds no nations, and this runs on every refresh of the header.
     */
    private String realGdpLine() {
        if (game.getWorldMarket() == null) return "";
        double year = game.realGdp2015UsdYear();
        return Double.isFinite(year) ? "\nIn real 2015 US$, to compare with the nations: " + NationsMap.usd(year) + " a year" : "";
    }

    /**
     * One tile, as the header draws it.
     *
     * @param area   its area's colour: the label (and its sparkline, until UX2)
     * @param tip    what the tooltip says, short; the long text is `more`
     * @param more   the (i)'s popover, or null for a tile with none
     * @param keys   the lines City History draws when the tile is clicked
     * @param foot   the colour of the 2 px foot an open alert about the tile's figure gives it (UX23; HeadlineTile.footOf), "" for none
     * @param shorter the figure in fewer words, drawn where the tile has not the room for `value` with its shortest line (TOUR1;
     *                HeadlineTile): `value` itself for every tile but the INFLATION tile before its first rate
     */
    record Headline(String label, String area, String value, String valueTone,
                            String[] change, String changeTone,
                            String tip, String more, String[] keys, String foot, String shorter) {

        Headline(String label, String area, String value, String valueTone, String[] change, String changeTone,
                 String tip, String more, String[] keys) {
            this(label, area, value, valueTone, change, changeTone, tip, more, keys, "", value);
        }

        /** The same tile with the foot an alert gives it. */
        Headline footed(String colour) {
            return new Headline(label, area, value, valueTone, change, changeTone, tip, more, keys, colour, shorter);
        }

        /** The same tile with its figure's shorter wording. */
        Headline shortened(String words) {
            return new Headline(label, area, value, valueTone, change, changeTone, tip, more, keys, foot, words);
        }
    }

    /**
     * A change line, longest wording first: the tile shows the longest that
     * fits its width (HeadlineTile), so a line is shortened and never cut
     * (0.7.24). The shortenings are written beside each tile's line below.
     */
    private static String[] words(String... longestFirst) { return longestFirst; }

    /**
     * The series a header tile's sparkline draws (UP2): the last SPARK_MONTHS months of the
     * line City History draws for the tile's key, and no more of the history than that.
     * Unemployment is YearBook's one definition and the rest are the stored series, as
     * HistoryScreen.historyValues() reads them for these five keys - keep the two in step if a
     * key there is ever given a case of its own (ClockCheck asserts the header's five against
     * the whole read).
     *
     * @return the last min(SPARK_MONTHS, months recorded) entries, the front padding NaN
     */
    public static double[] sparkSeries(HistorySave h, String key) {
        return "unemployment".equals(key) ? YearBook.unemploymentTail(h, SPARK_MONTHS) : h.alignedTail(key, SPARK_MONTHS);
    }

    /** What the INFLATION tile's figure says ahead of the months before the first rate (TOUR1: it said "rate in ~37 mo"): "first rate in ~37 months". */
    static final String FIRST_RATE = "first rate in ";

    /** ...and the same in fewer words, drawn where the tile has not the room for the longer beside its shortest line (Headline.shorter): "in ~37 months". */
    static final String FIRST_RATE_NARROW = "in ";

    /** The INFLATION tile's figure before the first rate: FIRST_RATE (FIRST_RATE_NARROW where asked) and the months, with a ~ while the basket is not yet fixed (a month with no shopping does not count). */
    static String firstRateFigure(boolean based, int months, boolean narrow) {
        return (narrow ? FIRST_RATE_NARROW : FIRST_RATE) + (based ? "" : "~") + months + (months == 1 ? " month" : " months");
    }

    /** What the OUT OF WORK tile's line says where the jobs have no one left to fill them, in its narrow form (TOUR1: "none spare"); the wide form is CityNeeds.NO_WORKERS_FREE. */
    static final String NONE_FREE = "none free";

    /** What the OUT OF WORK tile's line says where the share out of work is between the two lines (TOUR1: "healthy slack" and "slack"). */
    static final String JOBLESS_NORMAL = "normal";

    /** What the GDP tile's line says in the year after the first, until two years of output give a growth to read (TOUR1: "growth from month 24"). */
    static final String GROWTH_AT_24 = "growth at month 24";

    /** ...and the same in the narrow form (TOUR1: "growth from m24"). */
    static final String GROWTH_AT_24_NARROW = "growth at m24";

    /** The five, in the mockups' order: people, output, prices, work, the price of money - TREASURY is its own block since 0.7.24 (moneyBlock()). */
    private List<Headline> headlines() {
        List<Headline> out = new ArrayList<>();
        HistorySave h = game.getHistorySave();
        String click = "Click for its line in City History.";

        /* ---------------- POPULATION, and the month's net ---------------- */
        PopulationManager pm = game.getPopulationManager();
        PopulationCohorts pyramid = game.getCohorts();
        Migration flows = game.getMigration();
        Health illness = game.getHealth();
        long population = pm.getPopulation();
        double born = pyramid.getLastBirths(), died = pyramid.getLastDeaths();
        double in = flows.getLastArrivals(), left = flows.getLastDepartures();
        double net = in - left + born - died;
        long whole = Math.round(Math.abs(net));
        String[] netLine;
        String netTone;
        if (whole == 0) {
            netLine = words("no change this month", "no change");
            netTone = Palette.TEXT_MUTED;
        } else if (net > 0) {
            netLine = words("▲ " + formatter.format(whole) + " this month", "▲ " + formatter.format(whole) + " this mo",
                    "▲ " + formatter.format(whole));
            netTone = Palette.GOOD;
        } else {
            netLine = words("▼ " + formatter.format(whole) + " this month", "▼ " + formatter.format(whole) + " this mo",
                    "▼ " + formatter.format(whole));
            // The left panel's PEOPLE watch: amber when the city shrinks, red
            // past half a percent a month (SummaryScreen.citySymptoms()).
            netTone = net < -Math.max(1, population * .005) ? Palette.BAD : Palette.WARN;
        }
        StringBuilder peopleTip = new StringBuilder(String.format(
                "%s people live in the city.%nThis month: %s born, %s died, %s moved in, %s moved out.",
                formatter.format(population), flowText(born), flowText(died),
                flowText(in), flowText(left)));
        if (illness.isOutbreak()) {
            peopleTip.append(String.format("%nAn outbreak is running - month %d of it.",
                    Math.max(1, game.getMonth() - illness.getOutbreakStarted() + 1)));
        }
        if (illness.getSickRate() > Health.WELL_SERVED_RATE + 1e-9) {
            peopleTip.append(String.format("%n%.0f%% of the city is off sick.", illness.getSickRate() * 100));
        }
        peopleTip.append("\n").append(click);
        out.add(new Headline("POPULATION", Palette.PEOPLE, formatter.format(population), Palette.TEXT_HEAD,
                netLine, netTone,
                peopleTip.toString(), null, new String[] {"population"}));

        /* ------------- GDP, annualised from month 1, and real growth ------------- */
        NationalAccounts na = game.getEconomyManager().getNationalAccounts();
        int recorded = na.getMonthsRecorded();
        // Only the last month of the growth is read (UP2): the months it leans on, not the history.
        double[] growth = YearBook.realGrowthTail(h, 1);
        double grew = growth.length == 0 ? Double.NaN : growth[growth.length - 1];
        String[] gdpLine;
        String gdpTone = Palette.TEXT_MUTED;
        if (recorded < 12) {
            gdpLine = words("annualised · first year", "first year");
        } else if (Double.isNaN(grew)) {
            // A year recorded but not two: growth needs a year to compare with.
            gdpLine = words(GROWTH_AT_24, GROWTH_AT_24_NARROW);
        } else if (Math.abs(grew) < .0005) {
            gdpLine = words("flat, real, 12 mo", "flat, real", "flat");
        } else {
            String arrow = grew > 0 ? "▲" : "▼";
            // "a year" is the line's first words (UX23), not the figure's: a figure is never cut, and the strip is as wide as the window at 1536.
            String real = Formats.INSTANCE.change(grew, 0, "%.1f%%").replaceFirst("^-", "");
            gdpLine = words("a year \u00b7 " + arrow + " " + real + " real", arrow + " " + real + " real", arrow + " " + real);
            gdpTone = grew > 0 ? Palette.GOOD : Palette.BAD;
        }
        out.add(new Headline(GDP, Palette.BUSINESS, money(annualGdp(na)), Palette.TEXT_HEAD,
                gdpLine, gdpTone,
                String.format("What the city made in a year: the last twelve months of output%s.%n"
                        + "Under it, real growth: the last twelve months against the twelve before,"
                        + " with prices taken out%s.%nClick for what it is made of: Sectors' economy page.%s",
                        recorded > 0 && recorded < 12
                                ? ", scaled up from the " + recorded + " month" + (recorded == 1 ? "" : "s")
                                  + " recorded so far, since the city has not lived a year"
                                : "",
                        Double.isNaN(grew) ? " - it needs two years of output" : "",
                        // D29 (WN6): the same output in the real 2015 US$ the nations' are counted in, where the city has nations to compare with.
                        realGdpLine()),
                null, new String[] {"gdp"}));

        /* ---------------- INFLATION, against the player's target ---------------- */
        PriceIndex prices = game.getPriceIndex();
        double target = game.getDebtManager().getInflationTarget();
        String inflValue, inflTone;
        String[] inflLine;
        if (prices.hasRate()) {
            double inflation = prices.inflation();
            double off = inflation - target;
            inflValue = Formats.INSTANCE.percentage(unsigned0(inflation * 100, 1) / 100, "%.1f%%");
            String side = off > 0 ? "over" : "under";
            inflLine = Math.abs(off) < .0005
                    ? words("on the " + DebtManager.targetWords(target) + " target", "on target")
                    : words(String.format("%.1f points %s the target", Math.abs(off) * 100, side),
                            String.format("%.1f pts %s target", Math.abs(off) * 100, side),
                            String.format("%.1f %s target", Math.abs(off) * 100, side),
                            String.format("%s%.1f pts", off > 0 ? "+" : "−", Math.abs(off) * 100));
            inflTone = inflationColour(inflation, target);
        } else {
            /*
             * WHEN THE FIRST RATE COMES (0.7.20; Jerus kept the countdown for
             * 0.7.21). The basket is fixed only after PriceIndex.SETTLING_MONTHS
             * of real shopping, and the twelve-month rate follows a year of
             * readings after that; until then every screen reads it as zero,
             * so the tile shows no figure of its own. Exact once the basket is
             * fixed; before that the least it can be, since a month with no
             * shopping does not count towards it.
             */
            inflValue = firstRateFigure(prices.isBased(), prices.monthsUntilRate(), false);
            inflLine = words("target " + DebtManager.targetWords(target));
            inflTone = Palette.TEXT_MUTED;
        }
        /*
         * THE ANCHOR ON THE LINE (0.7.45; the UI spec's D1). The figure takes
         * the verdict the line carried - the year's rate against the target,
         * Jerus's 3 and 5 points - and the line says what people expect and
         * how far they believe the bank, in NEEDS YOU's PRICES colour: the
         * figure is where prices were, the line where they are going, since
         * expected inflation is what the wages and every money constant move
         * on next month. "N points over the target" is in the tooltip.
         */
        // The figure is never cut, so the first rate's longer wording is its shorter's where the tile has not the room (HeadlineTile).
        out.add(new Headline("INFLATION", Palette.MONEY, inflValue,
                prices.hasRate() ? inflTone : Palette.TEXT_HEAD, yearly(prices.hasRate(), anchorLine(game)), anchorTone(game),
                inflationTip(game, prices.hasRate() ? inflLine[0] : null),
                inflationMore(game),
                new String[] {"inflation", "priceIndex"})
                .shortened(prices.hasRate() ? inflValue : firstRateFigure(prices.isBased(), prices.monthsUntilRate(), true)));

        /* -------------- OUT OF WORK, with a shortage read as watch -------------- */
        double jobless = pm.getUnemploymentRate();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += Math.max(0, v);
        String workTone = PeopleScreen.outOfWorkTone(jobless);
        // The line says how many people (UX23: the number out of work, in place of "high" and "far too many idle": the figure's colour says how bad).
        String[] workLine = jobless > PeopleScreen.OUT_OF_WORK_HIGH ? words(people(pm.getUnemployed()) + " people", people(pm.getUnemployed()))
                : jobless < PeopleScreen.OUT_OF_WORK_SHORT
                        ? (unfilled > 0 ? words("jobs going unfilled", "jobs unfilled", "unfilled")
                                        : words(CityNeeds.NO_WORKERS_FREE, NONE_FREE))
                : words(JOBLESS_NORMAL);
        out.add(new Headline("OUT OF WORK", Palette.PEOPLE,
                String.format("%.1f%%", unsigned0(jobless * 100, 1)), workTone, workLine, workTone,
                String.format("%s people out of work%s.%nGreen from %.0f%% to %.0f%%; amber under %.0f%% - %s,"
                        + " so new jobs go unfilled - and over %.0f%%; red over %.0f%%.%nPast %.0f%% out of"
                        + " work fewer people move here for work, past %.0f%% nobody does, and the jobless over"
                        + " %.0f%% drift away, once the city is %d years old.%nBig cities in rich countries: Tokyo 2.4%%, New York 5.0%%,"
                        + " London 5.5%%, Halifax 5.5%%, Toronto 8.0%%, Madrid 9.0%%. 20%% is a city in crisis:"
                        + " Madrid 19.8%% and Spain 26.1%% in 2013.%n%s",
                        people(pm.getUnemployed()),
                        unfilled > 0 ? ", and " + formatter.format(unfilled) + " posts going unfilled" : "",
                        PeopleScreen.OUT_OF_WORK_SHORT * 100, PeopleScreen.OUT_OF_WORK_HIGH * 100,
                        PeopleScreen.OUT_OF_WORK_SHORT * 100, CityNeeds.NO_WORKERS_FREE, PeopleScreen.OUT_OF_WORK_HIGH * 100,
                        PeopleScreen.OUT_OF_WORK_FAR * 100,
                        Migration.HEALTHY_OUT_OF_WORK * 100, Migration.ARRIVALS_STOP_OUT_OF_WORK * 100,
                        Migration.HEALTHY_OUT_OF_WORK * 100, Migration.BRAKE_FROM_MONTH / 12, click),
                null, new String[] {"unemployment"}));

        /* TREASURY is its own block by the clock since 0.7.24: see moneyBlock(). */

        /* --------------- RATE and the currency: the price of money --------------- */
        DebtManager market = game.getDebtManager();
        ForeignAccounts fx = game.getForeignAccounts();
        double rate = game.getMoneyReform().shownLocalPerUsd(fx.getRate());
        String here = game.getCurrency().symbol();
        String perDollar = MoneyText.localRate(rate, game.getCurrency());
        out.add(new Headline("POLICY RATE · " + here, Palette.MONEY, pct2(market.getPolicyRate()), Palette.TEXT_HEAD,
                words(perDollar + " per " + Currency.FOREIGN_SYMBOL, perDollar + "/" + Currency.FOREIGN_SYMBOL),
                rateColour(fx),
                String.format("The central bank's policy rate - your dial on the Policy tab - and what a"
                        + " US dollar costs in %s.%n%s, and the city borrows at %s.%n"
                        + "Click for both lines in City History.",
                        game.getCurrency().plural(),
                        game.getBank().getBranches() <= 0 ? (game.getBankBranchesStanding() > 0
                                        ? "The bank opens with the first month" : "There is no bank yet")
                                : game.getBank().isInsolvent() ? "The bank has failed"
                                : "The bank lends at " + pct2(game.getBank().lendingRate(market.getPolicyRate()))
                                        + " (its prime)",
                        pct2(market.getRate())),
                moneyWhy(market, fx),
                new String[] {"policyRate", "fxRate"}));
        // An open alert about a tile's figure gives it a foot in the alert's colour (UX23): the five in the order they were made.
        HeadlineTile.Tile[] about = {HeadlineTile.Tile.POPULATION, HeadlineTile.Tile.GDP, HeadlineTile.Tile.INFLATION,
                HeadlineTile.Tile.OUT_OF_WORK, HeadlineTile.Tile.POLICY_RATE};
        Alerts.View alerts = game.getAlerts().view(game);
        for (int i = 0; i < about.length; i++) out.set(i, out.get(i).footed(HeadlineTile.footOf(alerts, about[i])));
        return out;
    }

    /**
     * The money block's (i) - the TREASURY tile's until 0.7.24: the three
     * figures, EARNED, SURPLUS and BANKED (0.7.31's names, the same on the
     * Government tab), and why they differ. Jerus: "show how much was the
     * actual month change ... sometimes cause of land buybacks or sales it was
     * actually more or less." What the month EARNED (the tax take less the
     * running programmes, at today's tax rates) is not the budget's SURPLUS,
     * which adds land, buildings and the smaller lines (Game.getEarnedToBudget(),
     * each step by name - it named three of the eleven until 0.7.31, and the
     * fares were a step of their own until 0.7.49), and neither is what the treasury BANKED,
     * which counts its borrowing and the player's own moves too.
     */
    private String treasuryWhy(double income, double moved) {
        StringBuilder why = new StringBuilder(String.format(
                "EARNED %s: the month's taxes and fees less the running programmes - interest, pensions, EI,"
                + " the grants, care, schools, the police and transit - plus the utilities' net, read at today's tax"
                + " rates.", signedTight(income, false)));
        java.util.List<String> adds = new java.util.ArrayList<>();
        for (TreasuryJournal.Entry e : game.getEarnedToBudget()) {
            if (Money.something(e.amount())) adds.add(e.label().toLowerCase() + " " + signedTight(e.amount(), false));
        }
        double dials = game.getEarnedResidual();
        why.append(String.format("%n%nSURPLUS %s: the budget. %s.%s",
                signedTight(game.getEconomyManager().getNationalAccounts().getBalance(), false),
                adds.isEmpty() ? "It has nothing EARNED leaves out this month"
                        : "It adds what EARNED leaves out - " + String.join(", ", adds),
                Money.something(dials) ? String.format(" A dial moved since the last press moves EARNED and not"
                        + " the budget: %s.", signedTight(dials, false)) : ""));
        if (!Double.isNaN(moved)) {
            why.append(String.format("%n%nBANKED %s: what the balance actually did this month - your land,"
                    + " your buildings and your borrowing included. On top of the budget, paper issued raised"
                    + " %s - borrowed, not earned - and %s went back to lenders as principal, which shrinks a"
                    + " debt rather than buying anything.",
                    signedTight(moved, false), money(game.getTreasuryRaised()), money(game.getTreasuryRepaid())));
        }
        why.append(String.format("%n%nGovernment's Overview walks from one to the next, step by step."));
        return why.toString();
    }

    /* ---------------------------------------------------------------------
       THE MONEY BLOCK (0.7.24)

       Jerus, on 0.7.23: "the money one has is barely visible to see as well
       as ones income, it should really be visible (a T if trillion)" - the
       tile read "TREA..." and "+$1.5B thi...". He chose "Own block by the
       clock". TREASURY left the tile row: an icon, its label in the money
       colour, the cash in 28 px mono in the compact form (Money.money(), which
       has had the T since 0.7.20) - red only when overdrawn, as the tile was
       - and under it the month's income as "+$1.5B a month", green, red
       when it is negative and grey at nothing. A click opens Finances.

       THE LINE UNDER IT IS THE TILE'S LINE: Game.getIncome(), what the month
       EARNED (its "net income" until 0.7.31) - the tax take less the running
       programmes (interest, pensions, EI, the grants, care, schools and the
       police) plus the utilities' net, at today's tax rates. It is not the
       budget's SURPLUS, and not the change in the cash (Game.
       getTreasuryChange(), what Finances' TREASURY cell reads), which counts
       the city's buildings and land, its borrowing raised and repaid, and
       the rest of what the treasury did: in Jerus's city the tile said +$1.5B
       while Finances said the cash grew $2.3B. The figure is unchanged; the
       tooltip names it in a line, and the (i) had the two side by side
       (treasuryWhy()). Since 0.7.31 the line says what it is - "+$1.5B
       earned a month" - and the (i) names all three, EARNED, SURPLUS and
       BANKED, as the Government tab does.
       --------------------------------------------------------------------- */

    /** The cash at its own size, what the month EARNED under it (not how far the month moved the cash: see above), and a door to Finances. */
    private Region moneyBlock() {
        double cash = game.getCash();
        double income = game.getIncome();
        boolean banked = game.hasTreasuryMonth();
        double moved = banked ? game.getTreasuryChange() : Double.NaN;

        Region coin = iconSquare(Icons.COIN, Palette.MONEY, 30, 17);

        Label label = Kept.label("TREASURY");
        label.setStyle(Fonts.sansSemiBold() + " -fx-font-size: " + TILE_LABEL + "px; -fx-text-fill: " + Palette.MONEY + ";");
        label.setMinWidth(Region.USE_PREF_SIZE);
        HBox labelRow = Kept.row(4, label, infoButton(treasuryWhy(income, moved), false));
        labelRow.setAlignment(Pos.CENTER_LEFT);

        Label figure = Kept.label(money(cash));
        figure.setStyle(Fonts.monoSemiBold() + " -fx-font-size: " + MONEY_FIGURE + "px;"
                + " -fx-text-fill: " + (cash < 0 ? Palette.BAD : Palette.TEXT_HEAD) + ";");
        figure.setMinWidth(Region.USE_PREF_SIZE);

        Label month = Kept.label(signedTight(income, false) + " a month");
        month.setStyle(Fonts.sansSemiBold() + " -fx-font-size: " + TILE_CHANGE + "px; -fx-text-fill: "
                + (Money.nothing(income) ? Palette.TEXT_MUTED : income > 0 ? Palette.GOOD : Palette.BAD) + ";");
        month.setMinWidth(Region.USE_PREF_SIZE);

        // An open alert about the treasury gives it its state word, "idle cash", in the alert's colour, and a foot of it (UX23).
        Alerts.View alerts = game.getAlerts().view(game);
        String foot = HeadlineTile.footOf(alerts, HeadlineTile.Tile.TREASURY), state = HeadlineTile.stateOf(alerts, HeadlineTile.Tile.TREASURY);
        List<javafx.scene.Node> beside = new ArrayList<>(List.of(figure, month));
        if (!state.isEmpty()) {
            Label said = Kept.label("· " + state);
            said.setStyle(Fonts.sansSemiBold() + " -fx-font-size: " + TILE_CHANGE + "px; -fx-text-fill: " + foot + ";");
            said.setMinWidth(Region.USE_PREF_SIZE);
            beside.add(said);
        }

        // Two rows in the strip (UX2): the label, then the cash with the month's earnings beside it, as the tiles have it.
        HBox cashRow = Kept.row(TILE_GAP);
        Kept.set(cashRow.getChildren(), beside);
        cashRow.setAlignment(Pos.BASELINE_LEFT);
        VBox words = Kept.column(-1, labelRow, cashRow);
        words.setAlignment(Pos.CENTER_LEFT);
        words.setMinWidth(Region.USE_PREF_SIZE);

        HBox block = Kept.row(10, coin, words);
        block.setAlignment(Pos.CENTER_LEFT);
        block.setMinWidth(Region.USE_PREF_SIZE);
        String rest = "-fx-padding: 1 14 " + (foot.isEmpty() ? 1 : 0) + " 10; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1 1 " + (foot.isEmpty() ? 1 : 3) + " 1; -fx-cursor: hand;";
        // The look the pointer calls for (a kept block is not entered afresh when it is drawn again under the pointer).
        block.setStyle(rest + " -fx-border-color: " + HeadlineTile.edge(block.isHover() ? Palette.MONEY : Palette.EDGE, foot) + ";");
        Kept.give(block.onMouseEnteredProperty(), e -> block.setStyle(rest + " -fx-border-color: " + HeadlineTile.edge(Palette.MONEY, foot) + ";"));
        Kept.give(block.onMouseExitedProperty(), e -> block.setStyle(rest + " -fx-border-color: " + HeadlineTile.edge(Palette.EDGE, foot) + ";"));
        block.getProperties().put(HeadlineTile.FOOT, foot);
        Kept.tip(block, String.format("The city's cash%s.%n"
                        + "Under it: what the month EARNED, at today's tax rates - not the budget's surplus, nor the change in the cash%s.%n"
                        + "Click for Finances.",
                cash < 0 ? " - overdrawn: the central bank advances it at the policy rate" : "",
                banked ? ", which was " + signedTight(moved, false) : ""), 300);
        Kept.give(block.onMouseClickedProperty(), e -> {
            resetSection("finances");
            railJump = true;            // clearMenu: arriving, not redrawing
            financesScreen.showFinanceMenu();
        });
        return block;
    }

    /** The cash in the money block: 17 px in the 52 px strip (UX2; the mockups' 28 px in the 84 px header until then), a size over the tiles' figures. */
    static final double MONEY_FIGURE = 17;

    // The icon in a tinted square beside a heading is Pieces.iconSquare() since 0.7.26.

    /**
     * The rate tile's (i): the price of money three ways (0.7.4) - Jerus: "the
     * bank rate, the central bank rate, both should be shown, as well as the
     * rate you borrow in" - and the currency both ways, against its parity.
     * Every figure a public getter, formatted here and not recomputed.
     */
    private String moneyWhy(DebtManager market, ForeignAccounts fx) {
        Currency city = game.getCurrency();
        Bank lender = game.getBank();
        double policy = market.getPolicyRate();
        boolean noBank = lender.getBranches() <= 0;
        boolean unopened = noBank && game.getBankBranchesStanding() > 0; // PT1: standing, not yet opened by a month
        boolean bankFailed = !noBank && lender.isInsolvent();
        double oneLocal = game.getMoneyReform().shownUsd(fx.toUsd(1));
        double rate = game.getMoneyReform().shownLocalPerUsd(fx.getRate());
        return String.format(
                "Central bank %s - the policy rate: your dial, and the floor under every rate in the city.%n"
                + "Bank %s - its prime, what it lends a business at before that business's own spread.%n"
                + "City %s - what the treasury pays to borrow short: the dial plus what the city's own"
                + " debt costs it.%s%n%n"
                + "%s1 = %s, and %s. Parity - where a basket costs the same here and abroad - is"
                + " %s; the rate is %s.",
                pct2(policy),
                unopened ? "opens next month" : noBank ? "none yet" : bankFailed ? "failed" : pct2(lender.lendingRate(policy)),
                pct2(market.getRate()),
                unopened ? String.format("%nThe bank opens with the first month: until then what the city"
                        + " borrows is lent from outside it, priced as the central bank's window money.")
                : noBank ? String.format("%nThere is no bank in this city yet: what it borrows is lent from"
                        + " outside it, priced as the central bank's window money.")
                : bankFailed ? String.format("%nThe bank has failed: it may lend nothing until it is"
                        + " recapitalised or earns its way back.") : "",
                Currency.FOREIGN_SYMBOL, MoneyText.localRate(rate, city),
                oneLocal >= 1
                        ? MoneyText.dollars(1, city) + " = " + Currency.FOREIGN_SYMBOL + String.format("%,.2f", oneLocal)
                        : oneLocal * 100 >= .01
                        ? MoneyText.dollars(1, city) + " = " + Currency.FOREIGN_CENT_SYMBOL + String.format("%.2f", oneLocal * 100)
                        : Currency.FOREIGN_CENT_SYMBOL + "1 = " + MoneyText.localRate(rate / 100, city),
                MoneyText.localRate(game.getMoneyReform().shownLocalPerUsd(fx.getParity()), city),
                Math.abs(fx.deviationFromParity()) * 100 < .5 ? "at parity"
                        : String.format("%.0f%% %s than it", Math.abs(fx.deviationFromParity()) * 100,
                                fx.deviationFromParity() > 0 ? "weaker" : "stronger"));
    }

    /**
     * One tile (0.7.24, the mockups' shape): its label in its area's colour
     * and a small sparkline on the top row, the figure under them, and the
     * change line across the tile's whole width - in the longest of its
     * wordings that fits (HeadlineTile). No label, figure or change line is
     * ever cut: each is held at its own width, and the tile's least width is
     * the widest of them, its change line in its shortest wording.
     */
    private Region headlineTile(Headline t) {
        return Kept.scope(t.label(), () -> {
            HeadlineTile tile = Kept.of(HeadlineTile.class, HeadlineTile::new);
            // The (i) is made through Kept, in a scope of its own: a tile with none leaves its nodes out of the pool.
            javafx.scene.Node info = t.more() == null ? null : Kept.scope("info", () -> infoButton(t.more(), false));
            tile.set(t, info);
            // 3 and 10 (UX2; 6 and 10 from 0.7.24, 8 and 12 until then): two rows in the 52 px strip.
            // A foot in an alert's colour (UX23) is 2 px more of the bottom edge, taken from the padding: the tile keeps its height.
            String rest = "-fx-padding: 3 10 " + (t.foot().isEmpty() ? 3 : 1) + " 10; -fx-background-color: " + Palette.RAISED + ";"
                    + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1 1 " + (t.foot().isEmpty() ? 1 : 3) + " 1; -fx-cursor: hand;";
            // The look the pointer calls for: a kept tile is not entered afresh when it is drawn again under the pointer.
            tile.setStyle(rest + " -fx-border-color: " + HeadlineTile.edge(tile.isHover() ? t.area() : Palette.EDGE, t.foot()) + ";");
            Kept.give(tile.onMouseEnteredProperty(), e -> tile.setStyle(rest + " -fx-border-color: " + HeadlineTile.edge(t.area(), t.foot()) + ";"));
            Kept.give(tile.onMouseExitedProperty(), e -> tile.setStyle(rest + " -fx-border-color: " + HeadlineTile.edge(Palette.EDGE, t.foot()) + ";"));
            tile.getProperties().put(HeadlineTile.FOOT, t.foot());
            // The line opens the tooltip (UX2): a row too narrow for every line leaves some out (HeadlineRow), and its words are here.
            Kept.tip(tile, t.change().length == 0 ? t.tip() : t.change()[0] + "\n" + t.tip(), 300);
            Kept.give(tile.onMouseClickedProperty(), e -> openHeadline(t));
            return tile;
        });
    }

    /** What a tile's click opens: GDP its own page, Sectors' The economy (UX20; it was Government's Output) - which has its door to the line in City History - and the others their line in City History. */
    private void openHeadline(Headline t) {
        if (!GDP.equals(t.label())) {
            openHistory(t.keys());
            return;
        }
        railJump = true;            // clearMenu: arriving, not redrawing - the page opens at its top
        sectorScreen.openEconomy();
    }

    /** The tile of the city's output. */
    static final String GDP = "GDP";

    /**
     * Opens City History with these lines picked: the tiles' click. The
     * page's picks are replaced by the tile's line (and its seed spent, so
     * the first visit's preset does not come back over them), every line
     * shown, and since 0.7.23 the big chart on its last ten years - the
     * sparkline the tile was showing, drawn large - at the top of the page.
     * Since 0.7.37 that is HistoryScreen.openOn(), the one door into History,
     * with the arrival marked here; on History itself it lands at the chart.
     */
    private void openHistory(String[] keys) {
        railJump = true;            // clearMenu: arriving, not redrawing - the page opens at its top
        historyScreen.openOn(keys);
    }

    /**
     * A tile's sparkline: the last SPARK_MONTHS of its series, a month a
     * point, the months recorded as nothing (NaN) left out; a faint fill
     * under the line and a dot on the latest month, in its area's colour.
     * Drawn again only when its size changes. Since 0.7.23 each point sits
     * at its month - a stretch with nothing recorded keeps its width, the
     * line crossing it straight, rather than being squeezed out - and a short
     * mark at the foot is each January: the ten years, counted.
     */
    static final class Sparkline extends Region {
        private double[] points = new double[0];
        private int[] at = new int[0];
        private javafx.scene.paint.Color colour;
        private javafx.scene.canvas.Canvas canvas = new javafx.scene.canvas.Canvas();
        private double drawnW = -1, drawnH = -1;
        private int firstMonth, lastMonth;
        /** Whether set() has been told a series yet: the first one always draws. */
        private boolean told;

        /** A sparkline with no series yet, told its figures by set() (the header's tiles keep theirs, UP2). */
        Sparkline() {
            getChildren().add(canvas);
            setMinSize(0, 0);
            Pieces.prefSize(this, SPARK_WIDTH, SPARK_HEIGHT);
            setMaxSize(SPARK_WIDTH, SPARK_HEIGHT);
            Kept.give(mouseTransparentProperty(), true);
        }

        Sparkline(double[] series, List<Integer> months, String colour) {
            this();
            set(series, months, colour);
        }

        /**
         * The line told its figures: the points, the months they sit at and the colour. A series the
         * line already draws is left alone; otherwise the canvas is drawn again at once, at the size it
         * was last laid out at (no layout is asked for: the size has not moved), or at its first layout.
         */
        void set(double[] series, List<Integer> months, String colour) {
            // A header tile owns one, and Pieces.sparkline pools one directly: each retell gives this state in either case.
            Kept.give(mouseTransparentProperty(), true);
            List<Double> finite = new ArrayList<>();
            List<Integer> when = new ArrayList<>();
            int first = 0, last = 0;
            if (series != null) {
                int from = Math.max(0, series.length - SPARK_MONTHS);
                boolean dated = months != null && months.size() == series.length;
                first = dated && series.length > 0 ? months.get(from) : from;
                last = dated && series.length > 0 ? months.get(series.length - 1) : series.length - 1;
                for (int i = from; i < series.length; i++) {
                    if (!Double.isFinite(series[i])) continue;
                    finite.add(series[i]);
                    when.add(dated ? months.get(i) : i);
                }
            }
            double[] p = new double[finite.size()];
            int[] a = new int[finite.size()];
            for (int i = 0; i < p.length; i++) { p[i] = finite.get(i); a[i] = when.get(i); }
            javafx.scene.paint.Color c = javafx.scene.paint.Color.web(colour);
            if (told && first == firstMonth && last == lastMonth && c.equals(this.colour)
                    && java.util.Arrays.equals(p, points) && java.util.Arrays.equals(a, at)) return;
            told = true;
            points = p;
            at = a;
            firstMonth = first;
            lastMonth = last;
            this.colour = c;
            if (drawnW >= 0) paint(drawnW, drawnH);
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight();
            if (w == drawnW && h == drawnH) return;
            paint(w, h);
        }

        private void paint(double w, double h) {
            drawnW = w;
            drawnH = h;
            // A new canvas when the size moves (UP2): a kept canvas resized keeps the texture it had, and a
            // narrower line then showed its last pixel column whole where a canvas made at that width shows
            // it cut (the renders against 0.8.26: 4-5 pixels of a header, by up to 21 levels).
            if (canvas.getWidth() > 0 && (canvas.getWidth() != w || canvas.getHeight() != h)) {
                canvas = new javafx.scene.canvas.Canvas();
                getChildren().setAll(canvas);
            }
            canvas.setWidth(w);
            canvas.setHeight(h);
            javafx.scene.canvas.GraphicsContext g = canvas.getGraphicsContext2D();
            // To the next whole pixel (UP2): a kept line is drawn over what it drew last, and a clear to a
            // fractional width left the edge column half of last month's (9 pixels in a header, by up to 21 levels).
            g.clearRect(0, 0, Math.ceil(w) + 1, Math.ceil(h) + 1);
            int n = points.length;
            if (n < 2 || w < 4) return;
            double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
            for (double v : points) { lo = Math.min(lo, v); hi = Math.max(hi, v); }
            double span = hi - lo;
            double[] xs = new double[n], ys = new double[n];
            double months = Math.max(1, lastMonth - firstMonth);
            for (int i = 0; i < n; i++) {
                xs[i] = 1 + (w - 2) * (at[i] - firstMonth) / months;
                ys[i] = span <= 0 ? h / 2 : 2 + (h - 4) - (h - 4) * (points[i] - lo) / span;
            }
            // Each January, a short mark at the foot (0.7.23).
            g.setStroke(javafx.scene.paint.Color.web(Palette.TEXT_3, .6));
            g.setLineWidth(1);
            for (int m = firstMonth; m <= lastMonth; m++) {
                if (m < 1 || CityCalendar.monthOfYear(m) != 1) continue;
                double x = Math.floor(1 + (w - 2) * (m - firstMonth) / months) + .5;
                g.strokeLine(x, h - 3, x, h);
            }
            g.setFill(colour.deriveColor(0, 1, 1, .12));
            g.beginPath();
            g.moveTo(xs[0], ys[0]);
            for (int i = 1; i < n; i++) g.lineTo(xs[i], ys[i]);
            g.lineTo(w - 1, h);
            g.lineTo(1, h);
            g.closePath();
            g.fill();
            g.setStroke(colour);
            g.setLineWidth(1.6);
            g.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
            g.beginPath();
            g.moveTo(xs[0], ys[0]);
            for (int i = 1; i < n; i++) g.lineTo(xs[i], ys[i]);
            g.stroke();
            g.setFill(colour);
            g.fillOval(xs[n - 1] - 2.4, ys[n - 1] - 2.4, 4.8, 4.8);
        }
    }

    /**
     * The clock, docked at the header's left (0.7.21): the play button, the
     * date, the month's figure and the speed - and why the clock stopped
     * itself, when it did. The button and the speed are there only in the
     * city; on the menus there is no clock to run.
     */
    private HBox clockBlock(boolean inCity) {
        int month = game.getMonth();

        javafx.scene.shape.SVGPath glyph = Kept.of(javafx.scene.shape.SVGPath.class, javafx.scene.shape.SVGPath::new);
        glyph.setContent(clockRunning ? "M8 5h3v14H8z M13 5h3v14h-3z" : "M8 5v14l11-7z");
        glyph.setFill(javafx.scene.paint.Color.web(Palette.ON_FILL));
        Button play = Kept.of(Button.class, Button::new);
        play.setGraphic(glyph);
        // 36 in the 52 px strip (UX2; 44 in the 84 px header until then).
        play.setMinSize(36, 36);
        Pieces.prefSize(play, 36, 36);
        play.setMaxSize(36, 36);
        play.setPadding(javafx.geometry.Insets.EMPTY);
        play.setStyle("-fx-background-color: " + Palette.GOOD + "; -fx-background-radius: 18;"
                + " -fx-border-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
        // Its tooltip through Kept, installed once and its words set at each draw (they follow the clock).
        Kept.tip(play, clockRunning ? "Pause  (Space)" : atTheCap() ? DemoCap.clockWords() : "Run the clock  (Space)", 250);
        Kept.give(play.onActionProperty(), e -> {
            setClockRunning(!clockRunning);
            redrawScreen.run();
        });
        Kept.give(play.visibleProperty(), inCity);
        Kept.give(play.idProperty(), FirstHour.PLAY_CONTROL);       // the tour's last card falls back to it, its goal off show (TOUR1, TOUR2)

        /*
         * THE DAY, which is the only thing in the header that moves between
         * months. Kept in a field because the clock repaints it every frame and
         * must not rebuild the screen to do it - see paintDay(). Held at
         * DATE_WIDTH so the tiles beside it do not shift as the day changes.
         */
        Label date = Kept.label(CityCalendar.formatDay(month, pace.progress()));
        date.setStyle(Fonts.sansSemiBold() + " -fx-font-size: " + DATE_SIZE + "px; -fx-text-fill: " + Palette.TEXT_MAX + ";");
        date.setMinWidth(DATE_WIDTH);
        date.setPrefWidth(DATE_WIDTH);
        dayLabel = date;

        /*
         * THE MONTH NUMBER STAYS, under the date rather than instead of it.
         * Every save, log entry, bond maturity and report in this game is
         * keyed to the integer month, so a player cross-referencing anything -
         * "the demolition log says 14 months ago", "this bond matures in month
         * 340" - needs the number the game actually counts in.
         */
        monthFigure = Kept.label("month " + formatter.format(month));
        monthFigure.setStyle("-fx-font-size: 11px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");

        // The reading is the rung, or the speed reached alone, in amber, when the months fall short of it
        // (UP2, UP7); one width for ever (speedWidth()), so nothing beside it moves when it changes.
        String reached = speedReached();
        speedReading = Kept.label(reached != null ? reached : speedLabel(speedIndex));
        speedReading.setAlignment(Pos.CENTER);
        double width = speedWidth();
        speedReading.setMinWidth(width);
        speedReading.setPrefWidth(width);
        speedReading.setMaxWidth(width);
        speedReading.setStyle(speedStyle(reached != null));
        HBox speed = Kept.row(0, speedArrow("‹", -1), speedReading, speedArrow("›", 1));
        speed.setAlignment(Pos.CENTER_LEFT);
        Kept.tip(speed, "How fast a month passes: " + (int) SECONDS_PER_MONTH
                + " seconds a month at 1×. ← and → change it too. In amber: the speed the city is reaching,"
                + " when it cannot keep up with the one asked for.", 1000);
        Kept.give(speed.visibleProperty(), inCity);

        HBox second = Kept.row(8, monthFigure, speed);
        second.setAlignment(Pos.CENTER_LEFT);
        VBox words = Kept.column(0, date, second);
        words.setAlignment(Pos.CENTER_LEFT);

        /*
         * AND WHY IT STOPPED, when it stopped itself. A clock that halts with
         * no explanation is a bug as far as the player is concerned - they did
         * not press anything and time stopped. One line, under the date,
         * beside the button they are about to press to start it again.
         */
        // (CAP1) The demo's cap says so first, a loaded city at the cap too, whatever else stopped it.
        final boolean capped = atTheCap();
        if (inCity && (pausedBecause != null || capped) && !clockRunning) {
            final String because = capped ? DemoCap.clockWords() : pausedBecause;
            // In a scope of its own: a line that comes and goes does not shift the nodes after it.
            // Beside the month and the speed since UX2: the strip has two rows, not three.
            second.getChildren().add(Kept.scope("why", () -> {
                Label why = Kept.label(because);
                why.setStyle("-fx-font-size: 11px; -fx-text-fill: " + Palette.WARN + ";");
                why.setMaxWidth(DATE_WIDTH + 40);
                Kept.tip(why, capped ? DemoCap.storeLine() : "The clock stopped itself: " + because
                        + "\nSettings, \"Stop for anything important\", turns this off.", 1000);
                return why;
            }));
        }

        HBox clock = Kept.row(12, play, words);
        clock.setAlignment(Pos.CENTER_LEFT);
        clock.setMinWidth(Region.USE_PREF_SIZE);
        clock.setStyle("-fx-padding: 0 16 0 0; -fx-border-color: " + Palette.EDGE + ";"
                + " -fx-border-width: 0 1 0 0;");

        // The month landing, under the date: a quarter second of "that
        // happened" where the pips used to pop (TWELVE PIPS, below).
        if (clockAt >= 0 && clockAt != month) popPip(monthFigure);
        clockAt = month;
        return clock;
    }

    /** One of the speed's two arrows: a rung down or up the ladder, the reading changed in place. */
    private Label speedArrow(String glyph, int step) {
        Label arrow = Kept.label(glyph);
        String rest = "-fx-font-size: 14px; -fx-padding: 0 4 0 4; -fx-cursor: hand; -fx-text-fill: ";
        // The look the pointer calls for: a kept arrow is not entered afresh when it is drawn again under the pointer.
        arrow.setStyle(rest + (arrow.isHover() ? Palette.TEXT_HEAD : Palette.TEXT_LABEL) + ";");
        Kept.give(arrow.onMouseEnteredProperty(), e -> arrow.setStyle(rest + Palette.TEXT_HEAD + ";"));
        Kept.give(arrow.onMouseExitedProperty(), e -> arrow.setStyle(rest + Palette.TEXT_LABEL + ";"));
        Kept.give(arrow.onMouseClickedProperty(), e -> {
            int pick = Math.max(0, Math.min(SPEEDS.length - 1, speedIndex + step));
            if (pick == speedIndex) return;
            speedIndex = pick;
            pace.restart();     // months at the old rung say nothing of the new (UP2)
            paintSpeed();
        });
        return arrow;
    }

    /** The credit rating's chip and the inbox's envelope, at the header's right ("Needs you" stood by them from 0.7.24 until the alert row, UX3). */
    private HBox ratingAndInbox(boolean inCity) {
        // The rating, which the rate curve already knew; a letter is how a
        // borrower actually experiences its own credit.
        String rating = game.getCreditRating();
        Label chip = Kept.label(rating);
        chip.setStyle(Fonts.monoSemiBold() + " -fx-font-size: 12px; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + ratingColour(rating) + "; -fx-background-radius: 4;"
                + " -fx-padding: 3 6 3 6;");
        chip.setMinWidth(Region.USE_PREF_SIZE);
        Kept.tip(chip, "The city's credit rating, " + rating
                + ": what lenders make of its debt, and part of what it pays to borrow.", 1000);

        inboxHolder = Kept.stack();
        refreshInboxButton();
        Kept.give(inboxHolder.visibleProperty(), inCity);

        // BUILDING (UX2): the construction panel's door, the stage's right-edge tab until then - the box made once
        // (constructionTabBox()), drawn by refreshConstructionTab(). A bench that draws it on a scene of its own keeps it there.
        List<javafx.scene.Node> kids = new ArrayList<>();
        if (constructionTab != null && !(constructionTab.getScene() != null && constructionTab.getScene().getRoot() == constructionTab)) {
            kids.add(constructionTab);
        }
        kids.add(chip);
        kids.add(inboxHolder);
        // MENU, at the strip's end since UX2 (the rail's foot from 0.7.21): it leaves the city rather than moving round in it.
        Label menu = Kept.scope("menu", () -> menuButton());
        kids.add(menu);

        HBox box = Kept.row(10);
        Kept.set(box.getChildren(), kids);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMinWidth(Region.USE_PREF_SIZE);
        box.setStyle("-fx-padding: 0 0 0 14; -fx-border-color: " + Palette.EDGE + ";"
                + " -fx-border-width: 0 0 0 1;");
        return box;
    }

    /**
     * The strip's Menu (UX2; the rail's foot from 0.7.21, where it replaced the gear): the game menu, lit while it is open. Marked
     * for Follow (TR2): Menu leaves the city, and the ghost never clicks it.
     */
    private Label menuButton() {
        Label b = Kept.label("Menu", Pieces.icon(Icons.MENU, Palette.TEXT_HEAD, 16));
        b.setGraphicTextGap(6);
        b.setMinWidth(Region.USE_PREF_SIZE);
        boolean on = "showMainMenu".equals(currentScreen);
        String rest = Fonts.sansSemiBold() + " -fx-font-size: 12px; -fx-text-fill: " + Palette.TEXT + ";"
                + " -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1; -fx-border-color: " + Palette.EDGE + ";"
                + " -fx-padding: 4 10 4 8; -fx-cursor: hand; -fx-background-color: ";
        b.setStyle(rest + (on || b.isHover() ? Palette.RAISED : Palette.CONTROL) + ";");
        Kept.give(b.onMouseEnteredProperty(), e -> b.setStyle(rest + Palette.RAISED + ";"));
        Kept.give(b.onMouseExitedProperty(), e -> b.setStyle(rest + (on ? Palette.RAISED : Palette.CONTROL) + ";"));
        Kept.tip(b, "The game menu: save, load, settings, quit  (P, or Esc on the map)", 300);
        Kept.give(b.onMouseClickedProperty(), e -> showMainMenu());
        b.getProperties().put(FollowRules.DROP, Boolean.TRUE);
        return b;
    }

    /** A rating's verdict: investment grade is good, BB and B a watch, below that bad. */
    static String ratingColour(String rating) {
        return switch (rating) {
            case "AAA", "AA", "A", "BBB" -> Palette.GOOD;
            case "BB", "B"               -> Palette.WARN;
            default                      -> Palette.BAD;
        };
    }

    /* ----------------- THE INFLATION TILE'S WORDS (0.7.45), pure for the probe ----------------- */

    /**
     * The INFLATION tile's line, longest first: what people expect inflation
     * to be and how far they believe the bank - "expect 2.2% · trust 82%",
     * "exp 2.2% · 82%", "exp 2.2%" - and before the basket is based, when
     * everyone expects the target, "expect 2.0% (the target) · trust 80%".
     */
    static String[] anchorLine(Game g) {
        Expectations e = g.getExpectations();
        String expect = rate1(e.getExpectedInflation());
        String trust = trust(e.getCredibility());
        if (!g.getPriceIndex().isBased()) {
            return words("expected " + expect + " (the target) · trust " + trust, "exp " + expect + " · " + trust,
                    "exp " + expect);
        }
        return words("expected " + expect + " · trust " + trust, "exp " + expect + " · " + trust, "exp " + expect);
    }

    /** "a year" ahead of the longest wording where the rate is a year's (UX23): said in the line, which gives way when the strip is tight, not in the figure, which never does. */
    private static String[] yearly(boolean rate, String[] line) {
        if (!rate || line.length == 0) return line;
        String[] out = new String[line.length + 1];
        out[0] = "a year \u00b7 " + line[0];
        System.arraycopy(line, 0, out, 1, line.length);
        return out;
    }

    /** ...its tone: NEEDS YOU's PRICES row - plain at rest, amber in a month trust fell, red when it fell under half. */
    static String anchorTone(Game g) {
        int level = CityNeeds.prices(g).level();
        return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.TEXT_MUTED;
    }

    /** ...its tooltip: the year's rate, how far off the target (`off`, the old line, or null with no rate yet), what people expect and why, and the level. */
    static String inflationTip(Game g, String off) {
        PriceIndex prices = g.getPriceIndex();
        Expectations e = g.getExpectations();
        double target = g.getDebtManager().getInflationTarget();
        double index = prices.isBased() ? prices.getIndex() : 1;
        StringBuilder s = new StringBuilder(String.format("Inflation: what a household's month costs against twelve"
                + " months before. The target is %s a year - yours, on the Policy tab's money page.",
                DebtManager.targetWords(target)));
        if (off != null) s.append("\n").append(Character.toUpperCase(off.charAt(0))).append(off.substring(1)).append('.');
        s.append(String.format("%nPeople expect prices to rise %s a year. They believe the bank %s: expected inflation"
                        + " is that share the target, the rest recent prices.",
                rate1(e.getExpectedInflation()), trust(e.getCredibility())));
        s.append(String.format("%nPrices are %s the city's first basket, chained; the sparkline is that price level.",
                Formats.factor(index)));
        s.append("\nClick for both lines in City History.");
        return s.toString();
    }

    /** ...and its (i): the figure's colours, the trust paragraph, and before the first rate when it comes. */
    static String inflationMore(Game g) {
        PriceIndex prices = g.getPriceIndex();
        return String.format("Good within %.0f points of your target, amber further off, red more than"
                        + " %.0f points over it or with prices falling more than %.0f%% a year.%n%n"
                        + "The line under it is what people expect inflation to be, and how far they trust the"
                        + " central bank: from %s at the least to %s at the most. Trust grows a %s of the way"
                        + " to %s each month inflation, smoothed over a year, stays within %.0f point of the"
                        + " target, and falls while it misses by more, up to a %s of the way to %s a month at"
                        + " %.0f points off - unless the policy"
                        + " rate leans against the miss: set at the rule's advice - the Standard rule's, however"
                        + " strict the bank - it costs no trust at all."
                        + " The line is amber in a month trust fell, red when it fell under %s.%s",
                STRIP_INFLATION_QUIET * 100, STRIP_INFLATION_OVER_TARGET * 100,
                STRIP_DEFLATION_ALARM * 100,
                trust(Expectations.KMIN), trust(Expectations.KMAX), ordinal(Expectations.GAIN_MONTHS),
                trust(Expectations.KMAX), Expectations.TOLERANCE * 100, ordinal(Expectations.LOSS_MONTHS),
                trust(Expectations.KMIN), (Expectations.TOLERANCE + Expectations.MISS_SCALE) * 100,
                trust(CityNeeds.TRUST_RED),
                prices.hasRate() ? ""
                : String.format("%n%nNo rate yet. The basket is fixed after %d months of the"
                        + " households' real shopping, so its mix is a"
                        + " settled city's; the first rate comes a year of readings after"
                        + " that, about %d months from now. The index reads ×1.00 until"
                        + " the basket is fixed, and inflation is taken as zero everywhere"
                        + " in the game until the first rate.",
                        PriceIndex.SETTLING_MONTHS, prices.monthsUntilRate()));
    }

    /** "sixtieth", "twenty-fourth": a month's share of the way, as the (i) says it. */
    static String ordinal(int n) {
        return switch (n) {
            case 12 -> "twelfth";
            case 24 -> "twenty-fourth";
            case 60 -> "sixtieth";
            default -> n + "th";
        };
    }

    /**
     * Good near the player's target, amber off it, red once prices run past
     * it or collapse. Since 0.7.15, every colour is read from the target:
     *   - within STRIP_INFLATION_QUIET of it, either side: good;
     *   - over it by more than that, up to STRIP_INFLATION_OVER_TARGET:
     *     amber; past that: red (Jerus's "Red at target + 5 points");
     *   - under it by more than the quiet band: amber, and red once prices
     *     fall faster than STRIP_DEFLATION_ALARM a year, whatever the target.
     *
     * NEAR THE TARGET IS FIRST (0.7.15). Until then the red test came first,
     * against 10% flat, and a city on a target past 10% - which the dial now
     * allows - would have read red for doing what it was told. Near the
     * target read the strip's quiet grey until 0.7.21, and reads good now,
     * as the mockups' "on the 2% target" does.
     */
    static String inflationColour(double inflation, double target) {
        if (Math.abs(inflation - target) <= STRIP_INFLATION_QUIET) return Palette.GOOD;
        if (inflation - target > STRIP_INFLATION_OVER_TARGET) return Palette.BAD;
        if (inflation < -STRIP_DEFLATION_ALARM) return Palette.BAD;
        return Palette.WARN;
    }

    /** Secondary grey near parity, amber past ForeignAccounts.PARITY_WATCH either side, red past PARITY_FAR (0.7.35: the one parity rule; a pinned rate is grey). */
    private static String rateColour(ForeignAccounts fx) {
        if (fx.isPinned()) return Palette.TEXT_LABEL;
        int level = ForeignAccounts.parityLevel(fx.deviationFromParity());
        return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.TEXT_LABEL;
    }

    /*
     * THE NEXT FIVE CITY DEBTS TO COME DUE ran across the window's foot from
     * the debt bar's beginning until 0.7.24, on every screen. Jerus chose
     * "panels fold away", and the strip became a card at the top of the
     * Finances hub, and since 0.7.32 is NEXT DUE beside the hub's ladder, the
     * same five: FinancesScreen.nextDueCard(). Its red
     * maturity - three months or less - is NEEDS YOU's FALLS DUE row
     * (CityNeeds.fallsDue()).
     */

    /* =====================================================================
       THE MAIN MENU (0.7.21)

       Jerus: the main menu was "bland as hell" - "thats the first thing
       players see". It was six grey buttons at the top of the middle column,
       with the rail hidden and the panels, the strips and an empty city's
       "Needs you: the bank - there is none" around them, before any game.

       So the menu is drawn OVER THE WHOLE WINDOW, as the mockups have it
       (Menu.dc.html): the game's name and a line under it at the left, the
       buttons under them, the cities saved last at the bottom right, the
       version at the bottom left - over a backdrop the game draws itself, a
       skyline of flat blocks with a few windows lit in the four area colours
       and the city's line rising behind it (drawBackdrop()). It is still, on
       purpose: a menu that moves is a menu that asks to be watched.

       ONE LAYER, TWO SCREENS. The layer (titleLayer) sits in windowStack over
       the whole window - the rail, the panels and the header under it - and
       clearMenu() shows it for this screen, the founding screen
       (FoundingScreen, over the menu's globe since GLB1-B) and takes it away for every other - but for
       the menu's own Load, Save and Settings only in a city: with no city
       open they draw on it too since 0.7.22, a panel over the dimmed
       backdrop (COLD-START SETTINGS, LOAD AND SAVE GO OVER THE BACKDROP).
       In a city they are drawn in the middle column as before, with the
       header and the panels around them. Esc and P still open this from
       anywhere, so the in-game menu is this one, over the city: Continue is
       the way back to it.
       ===================================================================== */

    /** The layer the main menu and the founding screen draw on - and, with no city open, Settings, Load and Save (0.7.22): the backdrop, a dimmer, and what the screen puts on it. */
    private StackPane titleLayer;
    private javafx.scene.canvas.Canvas backdrop;
    private Region titleDim;
    private StackPane titleContent;

    /** The building blocks' fill and edge, and an unlit window, on the backdrop: the skyline's own darks, under the panels' ground. */
    static final String BACKDROP_BLOCK = "#121c28";
    static final String BACKDROP_EDGE = "#1d2b3c";
    static final String BACKDROP_WINDOW = "#22344a";

    /** How dark the founding screen dims the backdrop under its panel: the mockups' 0.72. The cold-start Settings, Load and Save are dimmed by it too (0.7.22). */
    static final double FOUNDING_DIM = .72;

    /**
     * The title layer shown or taken away, and emptied for the screen about
     * to draw on it. Called by clearMenu() on every screen change.
     */
    private void showTitleLayer(boolean show, boolean dim, boolean keep) {
        if (windowStack == null) return;
        if (!keep) placeMenu = null;
        if (!show) {
            if (titleContent != null) titleContent.getChildren().clear();
            if (titleLayer != null) windowStack.getChildren().remove(titleLayer);
            return;
        }
        if (titleLayer == null) {
            backdrop = new javafx.scene.canvas.Canvas();
            javafx.scene.layout.Pane canvasHost = new javafx.scene.layout.Pane(backdrop) {
                private double drawnW = -1, drawnH = -1;
                @Override protected void layoutChildren() {
                    double w = getWidth(), h = getHeight();
                    if (w == drawnW && h == drawnH) return;
                    drawnW = w;
                    drawnH = h;
                    backdrop.setWidth(w);
                    backdrop.setHeight(h);
                    drawBackdrop(backdrop.getGraphicsContext2D(), w, h);
                }
            };
            titleDim = new Region();
            titleDim.setStyle("-fx-background-color: " + Palette.STAGE + ";");
            Kept.give(titleDim.opacityProperty(), FOUNDING_DIM);
            titleContent = new StackPane();
            // One listener for the life of the window: the menu's column is
            // placed again when the window's height changes under it.
            titleContent.heightProperty().addListener((o, was, now) -> {
                if (placeMenu != null && "showMainMenu".equals(currentScreen)) placeMenu.run();
            });
            titleContent.widthProperty().addListener((o, was, now) -> {
                if (placeMenu != null && "showMainMenu".equals(currentScreen)) placeMenu.run();
            });
            titleLayer = new StackPane(canvasHost, titleDim, titleContent);
            titleLayer.setStyle("-fx-background-color: " + Palette.STAGE + ";");
        }
        Kept.give(titleDim.visibleProperty(), dim);
        // A kept screen's redraw (the founding page's, GLB1-B) sets its nodes on the ones on show.
        if (!keep) titleContent.getChildren().clear();
        if (!windowStack.getChildren().contains(titleLayer)) {
            // Over the window, under a dialog that might already be up.
            windowStack.getChildren().add(1, titleLayer);
        }
    }

    /** Where the main menu and the founding screen put what they draw, and menuPage() its panel (0.7.22). */
    StackPane titleContent() { return titleContent; }

    /*
     * COLD-START SETTINGS, LOAD AND SAVE GO OVER THE BACKDROP (0.7.22), as
     * the main menu has since 0.7.21. Before a city is founded or loaded
     * they drew in the middle column with the empty start-up world's header
     * and panels around them - an empty city's "Needs you" and a header of
     * zeros, before any game. On a cold start they are a panel on the dimmed
     * backdrop, the founding screen's ground; in a city they stay where they
     * were, with the city around them.
     */

    /** The menu's own screens, which draw over the backdrop while no city is open. */
    private static boolean coldMenu(String screen) {
        switch (screen) {
            case "showSettingsMenu": case "showCreditsMenu": case "showLoadMenu": case "loadSlot":
            case "showSavingMenu": case "showSaveSlotConfirm": case "showSaveResult": case ReplayMode.LIST:
            case LaunchNoteScreen.SCREEN: case FeedbackScreen.SCREEN:
                return true;
            default:
                return false;
        }
    }

    /** Where one of those screens draws: the middle column in a city; a panel over the backdrop, centred and scrolling if it must, when none is open. */
    VBox menuPage() {     // package-private since LN1: the launch note and the feedback box draw on it
        if (cityOpen || titleContent == null || titleLayer == null
                || !windowStack.getChildren().contains(titleLayer)) {
            return rootMenu;
        }
        VBox panel = new VBox(10);
        panel.setAlignment(Pos.TOP_LEFT);
        panel.setMinWidth(420);
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        panel.setStyle("-fx-padding: 26 30 26 30; -fx-background-color: " + Palette.PANEL + ";"
                + " -fx-background-radius: 14; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 14;");
        StackPane page = new StackPane(panel);
        page.setStyle("-fx-padding: 16;");
        javafx.scene.control.ScrollPane scroller = new javafx.scene.control.ScrollPane(page);
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        page.minHeightProperty().bind(scroller.heightProperty().subtract(2));
        titleContent.getChildren().add(scroller);
        return panel;
    }

    /** How the menu's column is placed for the window's height; run again when it changes. */
    private Runnable placeMenu;

    /**
     * The backdrop: the city's line rising behind a skyline of flat blocks,
     * a few of their windows lit in the four area colours. The mockups'
     * recipe (gen_menu.py, backdrop()), drawn to the window's size: the line
     * a long climb with a ripple and two dips across the right seven tenths,
     * the blocks from a fixed seed so it is the same skyline every time,
     * scaled to the window's height.
     */
    static void drawBackdrop(javafx.scene.canvas.GraphicsContext g, double w, double h) {
        g.setFill(javafx.scene.paint.Color.web(Palette.STAGE));
        g.fillRect(0, 0, w, h);
        if (w < 2 || h < 2) return;

        // The line: 160 points, a logistic climb with a ripple and two dips.
        int n = 160;
        double[] v = new double[n];
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            double t = i / (double) (n - 1);
            v[i] = .15 + .7 / (1 + Math.exp(-7 * (t - .5))) + .03 * Math.sin(i / 5.0)
                    - .05 * Math.exp(-Math.pow(i - 70, 2) / 40) - .06 * Math.exp(-Math.pow(i - 112, 2) / 30);
            lo = Math.min(lo, v[i]);
            hi = Math.max(hi, v[i]);
        }
        double x0 = w * .30, y0 = h * .12, lw = w * .70, lh = h * .48;
        javafx.scene.paint.Color money = javafx.scene.paint.Color.web(Palette.MONEY);
        g.setStroke(money.deriveColor(0, 1, 1, .75));
        g.setLineWidth(2.5);
        g.beginPath();
        for (int i = 0; i < n; i++) {
            double x = x0 + lw * i / (n - 1), y = y0 + lh - lh * (v[i] - lo) / (hi - lo);
            if (i == 0) g.moveTo(x, y); else g.lineTo(x, y);
        }
        g.stroke();
        g.setLineWidth(2);
        g.setStroke(money);
        g.setFill(javafx.scene.paint.Color.web(Palette.STAGE));
        for (int k : new int[] {40, 70, 112, 150}) {
            double x = x0 + lw * k / (n - 1), y = y0 + lh - lh * (v[k] - lo) / (hi - lo);
            g.fillOval(x - 5, y - 5, 10, 10);
            g.strokeOval(x - 5, y - 5, 10, 10);
        }

        // The skyline, from a fixed seed, at the mockups' sizes for a 900-high window.
        java.util.Random pick = new java.util.Random(7);
        double s = h / 900;
        int[] widths = {46, 58, 70, 84, 104};
        int[] heights = {120, 170, 210, 260, 320, 380};
        javafx.scene.paint.Color[] lit = {
            javafx.scene.paint.Color.web(Palette.PEOPLE, .75), javafx.scene.paint.Color.web(Palette.MONEY, .75),
            javafx.scene.paint.Color.web(Palette.BUSINESS, .75), javafx.scene.paint.Color.web(Palette.BUILDING, .75)
        };
        javafx.scene.paint.Color block = javafx.scene.paint.Color.web(BACKDROP_BLOCK);
        javafx.scene.paint.Color edge = javafx.scene.paint.Color.web(BACKDROP_EDGE);
        javafx.scene.paint.Color dark = javafx.scene.paint.Color.web(BACKDROP_WINDOW);
        g.setLineWidth(1);
        double x = w * .28;
        int[] gaps = {0, 4, 10};
        while (x < w) {
            double bw = widths[pick.nextInt(widths.length)] * s;
            double bh = heights[pick.nextInt(heights.length)] * s;
            g.setFill(block);
            g.fillRect(x, h - bh, bw, bh);
            g.setStroke(edge);
            g.strokeRect(x + .5, h - bh + .5, bw - 1, bh - 1);
            for (double wy = h - bh + 14 * s; wy < h - 10 * s; wy += 18 * s) {
                for (double wx = x + 8 * s; wx < x + bw - 10 * s; wx += 14 * s) {
                    double r = pick.nextDouble();
                    if (r < .18) {
                        g.setFill(lit[pick.nextInt(lit.length)]);
                        g.fillRect(wx, wy, 6 * s, 8 * s);
                    } else if (r < .5) {
                        g.setFill(dark);
                        g.fillRect(wx, wy, 6 * s, 8 * s);
                    }
                }
            }
            x += bw + gaps[pick.nextInt(gaps.length)] * s;
        }
    }

    /** A save's header, kept while its file is unchanged, so the menu can read eleven slots without parsing eleven files every time it opens. */
    private record KnownSave(long modified, long size, SaveHeader header) { }
    private final java.util.Map<Integer, KnownSave> knownSaves = new java.util.HashMap<>();

    /** A slot's header, read again only when its file has changed; null for an empty or unreadable slot. */
    SaveHeader headerOf(int slot) {
        try {
            java.nio.file.Path file = game.getGameFiles().saveFile(slot);
            if (!java.nio.file.Files.isRegularFile(file)) { knownSaves.remove(slot); return null; }
            long modified = java.nio.file.Files.getLastModifiedTime(file).toMillis();
            long size = java.nio.file.Files.size(file);
            KnownSave known = knownSaves.get(slot);
            if (known != null && known.modified() == modified && known.size() == size) return known.header();
            SaveHeader header = game.getGameFiles().readHeader(slot);
            knownSaves.put(slot, new KnownSave(modified, size, header));
            return header;
        } catch (java.io.IOException | RuntimeException e) {
            return game.getGameFiles().readHeader(slot);
        }
    }

    /* ===== ONE EARTH, AND A SEPARATE PAUSE BOX (GLB1-A) ===== */

    /** Only while in the pause box or one of its pages. The city chrome itself is put away by clearMenu as before. */
    private javafx.scene.image.WritableImage pausedCity;

    void showMainMenu() {
        tourAfterFounding = false;
        boolean overCity = !currentScreen.isEmpty() && !isGameMenu(currentScreen);
        if (overCity) resumeTo = redrawScreen;
        if (replayMenu()) return;
        if (cityOpen && overCity) pausedCity = stage.getScene().snapshot(null);
        drawMainMenu();
    }

    /** Leave the replay or the pause box directly, without taking the outgoing page for a city. */
    void returnToGlobe() {
        endPictures();
        pausedCity = null;
        tourAfterFounding = false;
        drawMainMenu();
    }

    private void drawMainMenu() {
        clearMenu("showMainMenu", this::showMainMenu);
        if (pausedCity != null) pauseBox();
        else globeMenu();
    }

    private void resumeCity() {
        if (pausedCity == null) beginPictures();
        pausedCity = null;
        game.resumeGame();
        if (resumeTo != null) resumeTo.run(); else openCity();
    }

    private void pauseBox() {
        StackPane layer = titleContent();
        javafx.scene.image.ImageView city = new javafx.scene.image.ImageView(pausedCity);
        city.setManaged(false);
        city.fitWidthProperty().bind(layer.widthProperty());
        city.fitHeightProperty().bind(layer.heightProperty());
        Region dim = new Region();
        dim.setStyle("-fx-background-color: rgba(11,17,24,.62);");
        Label title = new Label("Paused");
        title.setStyle(Fonts.sansSemiBold() + "-fx-font-size: 29px; -fx-text-fill: " + Palette.TEXT + ";");
        Label name = new Label(game.getCityName());
        name.setStyle("-fx-font-size: 14px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
        VBox heading = new VBox(title, name);
        HBox.setHgrow(heading, Priority.ALWAYS);
        HBox top = new HBox(8, heading, replayMode().recordButton());
        top.setAlignment(Pos.TOP_LEFT);
        Button resume = menuButton("Resume", null, true);
        Label esc = new Label("Esc");
        esc.setStyle(Fonts.sansSemiBold() + "-fx-font-size: 13px; -fx-text-fill: " + Palette.ON_FILL
                + "; -fx-border-color: #264a70; -fx-border-radius: 4; -fx-padding: 0 6;");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox row = new HBox(resume.getGraphic(), space, esc);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPrefWidth(MENU_BUTTON - 44);
        resume.setGraphic(row);
        resume.setOnAction(e -> resumeCity());
        Button save = menuButton("Save", null, false);
        save.setOnAction(e -> showSavingMenu());
        Button load = menuButton("Load", null, false);
        load.setOnAction(e -> showLoadMenu());
        Button settings = menuButton("Settings", null, false);
        settings.setOnAction(e -> showSettingsMenu());
        Button tutorial = menuButton(FirstHour.MENU, null, false);
        tutorial.setOnAction(e -> { resumeCity(); tour.start(); });
        Button home = menuButton("Main menu", null, false);
        home.setOnAction(e -> {
            // The same autosave and wait as Quit. Keep the live city for Continue, including after a failed save.
            saveForGlobe();
            returnToGlobe();
        });
        Button quit = menuButton("Quit to desktop", null, false);
        quit.setOnAction(e -> showQuitDialog());
        VBox box = new VBox(4, top, resume, save, load, settings, tutorial, home, quit);
        VBox.setMargin(top, new javafx.geometry.Insets(0, 0, 10, 0));
        VBox.setMargin(resume, new javafx.geometry.Insets(0, 0, 6, 0));
        for (Button b : List.of(save, load, settings, tutorial, home, quit)) {
            b.setMinHeight(42);
            ((MenuButton) b).setVerticalPadding(7);
        }
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 14; -fx-padding: 21 24 13 24;"
                + "-fx-border-radius: 14; -fx-border-color: " + Palette.CONTROL_EDGE + ";"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,.55), 44, .1, 0, 14);");
        layer.getChildren().addAll(city, dim, box);
        resume.requestFocus();
    }

    private void globeMenu() {
        StackPane layer = titleContent();
        List<SavedPlaces.Slot> slots = new ArrayList<>();
        for (int i = GameFiles.AUTOSAVE_SLOT; i <= GameFiles.SLOT_COUNT; i++) {
            SaveHeader h = headerOf(i);
            if (h != null && h.isReadableHere()) slots.add(new SavedPlaces.Slot(i, h));
        }
        // Continue still takes the autosave alone on a cold launch. Even an unreadable file means a returning player.
        boolean continued = cityOpen || !slots.isEmpty() && slots.getFirst().number() == GameFiles.AUTOSAVE_SLOT;
        boolean newPlayer = !cityOpen && !anySaveFile();
        javafx.scene.layout.Pane name = Branding.title(GameVersion.NAME, 54);
        Label line = new Label("A city, its money, and everyone in it.");
        line.setStyle("-fx-font-size: 17px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
        VBox column = new VBox(MENU_GAP, name, line);
        Button found = menuButton("New city", newPlayer ? FirstHour.MENU_OWN_UNDER : null, !newPlayer && !continued);
        Button tutorial = newPlayer ? menuButton(FirstHour.MENU_FIRST, FirstHour.MENU_FIRST_UNDER, true, true)
                : menuButton(FirstHour.MENU, FirstHour.MENU_NEW_UNDER, false);
        Button first = newPlayer ? tutorial : found;
        if (continued) {
            String where;
            if (cityOpen) where = game.getCityName() + " · " + CityCalendar.format(game.getMonth());
            else {
                SaveHeader h = slots.getFirst().header();
                where = h.getCityName() + " · " + CityCalendar.format(h.getMonth());
            }
            first = menuButton("Continue", where, true, true);
            first.setOnAction(e -> { if (cityOpen) resumeCity(); else loadSlot(GameFiles.AUTOSAVE_SLOT); });
            column.getChildren().add(first);
        }
        if (newPlayer) column.getChildren().addAll(tutorial, found);
        else {
            Button load = menuButton("Load a city", null, false);
            load.setOnAction(e -> showLoadMenu());
            column.getChildren().addAll(found, load, tutorial);
        }
        Button settings = menuButton("Settings", null, false);
        settings.setOnAction(e -> showSettingsMenu());
        Button quit = menuButton("Quit", null, false);
        quit.setOnAction(e -> showQuitDialog());
        column.getChildren().addAll(settings, quit);

        Label version = new Label(GameVersion.VERSION);
        version.setStyle("-fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
        Tooltip.install(version, new Tooltip(GameVersion.title() + "\n" + (GameLog.file() == null
                ? "Logging is not running." : "Its log: " + GameLog.file())));
        HBox foot = new HBox(18, version, footLink("Credits", this::showCreditsMenu));
        foot.setAlignment(Pos.CENTER_LEFT);
        if (!Recording.all(game.getGameFiles().recordingsDirectory()).isEmpty())
            foot.getChildren().add(footLink("Recordings", this::showReplayList));
        foot.getChildren().add(footLink("Send feedback", feedbackScreen::show));
        foot.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(foot, Pos.BOTTOM_LEFT);
        MenuGlobe globe = new MenuGlobe(slots, (view, city) -> {
            column.setVisible(false);
            foot.setVisible(false);
            view.fly(city, () -> cityMenu(city, view));
        });
        // New city and Tutorial hand this globe to the founding page, so the camera does not jump (GLB1-B); Tutorial's ask is set before the page reads it (TOUR2).
        found.setOnAction(e -> beforeAnotherCity(() -> foundingScreen.show(globe)));   // (SVS1) asks first if the autosave is the only copy of a city
        tutorial.setOnAction(e -> beforeAnotherCity(() -> {   // (SVS1) the same
            tourAfterFounding = true;
            foundingScreen.show(globe);
        }));
        layer.getChildren().addAll(globe, column, foot);
        placeColumn(column, line, foot);
        first.requestFocus();
    }

    private static Button footLink(String words, Runnable action) {
        Button b = new Button(words);
        b.setOnAction(e -> action.run());
        Runnable draw = () -> b.setStyle("-fx-padding: 6 2; -fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand;"
                + "-fx-font-size: 14px; -fx-text-fill: " + (b.isHover() || b.isFocused() ? Palette.MONEY : Palette.TEXT_LABEL) + ";");
        b.hoverProperty().addListener(o -> draw.run());
        b.focusedProperty().addListener(o -> draw.run());
        draw.run();
        return b;
    }

    /** The globe remains behind a city without a picture, including every save made before GLB1. */
    private void cityMenu(SavedPlaces.City city, MenuGlobe globe) {
        StackPane layer = titleContent();
        if (globe.getScene() == null || !layer.getChildren().contains(globe)) return;
        SaveHeader h = city.header();
        Label title = new Label(h.getCityName());
        title.setStyle(Fonts.sansSemiBold() + "-fx-font-size: 37px; -fx-text-fill: " + Palette.TEXT + ";");
        title.setMaxWidth(MENU_BUTTON);
        Label people = new Label(formatter.format(h.getPopulation()) + " people");
        people.setStyle("-fx-font-size: 16px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
        Button play = menuButton("Play", CityCalendar.format(h.getMonth()), true, true);
        play.setOnAction(e -> loadSlot(city.latest().number()));
        VBox column = new VBox(MENU_GAP, title, people, play);
        if (city.saves().size() > 1) {
            Label older = new Label("Older saves");
            older.setStyle("-fx-font-size: 14px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
            VBox list = new VBox(3);
            for (SavedPlaces.Slot slot : city.saves().subList(1, city.saves().size())) {
                Button b = footLink(CityCalendar.format(slot.header().getMonth()) + "   ·   " + GameFiles.slotLabel(slot.number()),
                        () -> loadSlot(slot.number()));
                b.setTooltip(new Tooltip(slotSummary(slot.number(), slot.header())));
                list.getChildren().add(b);
            }
            javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(list);
            scroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
            scroll.setFitToWidth(true);
            scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
            scroll.setPrefViewportHeight(Math.min(152, list.getChildren().size() * 38));
            scroll.setMaxWidth(MENU_BUTTON);
            column.getChildren().addAll(older, scroll);
        }
        Button back = menuButton("‹ Back to the globe", null, false);
        back.setOnAction(e -> showMainMenu());
        column.getChildren().add(back);
        Region dark = new Region();
        dark.setStyle("-fx-background-color: linear-gradient(to right, #0b1118 0%, rgba(11,17,24,.92) 32%, transparent 80%);");
        layer.getChildren().remove(1, layer.getChildren().size());
        layer.getChildren().addAll(dark, column);
        NightPictures.open(game.getGameFiles(), city, image -> {
            if (globe.getScene() == null || !layer.getChildren().contains(dark)) return;
            javafx.scene.image.ImageView night = new javafx.scene.image.ImageView(image);
            night.setManaged(false);
            night.fitWidthProperty().bind(layer.widthProperty());
            night.fitHeightProperty().bind(layer.heightProperty());
            layer.getChildren().add(layer.getChildren().indexOf(dark), night);
            FadeTransition lights = new FadeTransition(Duration.millis(440), night);
            lights.setFromValue(0);
            lights.setToValue(1);
            lights.play();
        });
        placeColumn(column, people, null);
        FadeTransition fade = new FadeTransition(Duration.millis(360), dark);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
        play.requestFocus();
    }

    private void placeColumn(VBox column, Label line, HBox foot) {
        StackPane layer = titleContent();
        column.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(column, Pos.TOP_LEFT);
        placeMenu = () -> {
            double tall = layer.getHeight() > 0 ? layer.getHeight() : stage.getHeight();
            double left = Math.max(32, Math.min(MENU_LEFT, (layer.getWidth() - MENU_BUTTON) * .065));
            column.applyCss();
            double bottom = tall - (foot == null ? 12 : tall < 690 ? 52 : 74);
            tightenMenu(column, line, 0, 0);
            if (column.prefHeight(-1) + MENU_TOP_LEAST > bottom) tightenMenu(column, line, 1, 1);
            double top = Math.max(8, Math.min(tall * .15, (bottom - column.prefHeight(-1)) * .46));
            StackPane.setMargin(column, new javafx.geometry.Insets(top, 0, 0, left));
            if (foot != null)
                StackPane.setMargin(foot, new javafx.geometry.Insets(0, 0, tall < 690 ? 10 : MENU_FOOT, left));
        };
        placeMenu.run();
    }

    /**
     * Set by the start screen's Tutorial with no city open (TOUR2): the city the founding page founds next opens as founded, its
     * starting policies at None (the founding page has no step 2 for it), and the tour starts on it with no offer first. The menu drawn again clears it,
     * and so does any city opening (anotherCity).
     */
    boolean tourAfterFounding;

    /** Whether the save folder holds a save file in any slot, the autosave included, readable here or not (TOUR2): a player with one, even one too old to load, is not new. */
    boolean anySaveFile() {
        for (int slot = GameFiles.AUTOSAVE_SLOT; slot <= GameFiles.SLOT_COUNT; slot++)
            if (java.nio.file.Files.isRegularFile(game.getGameFiles().saveFile(slot))) return true;
        return false;
    }

    /** How far in from the window's left the menu's column and version sit. */
    static final double MENU_LEFT = 96;

    /** How far above the window's foot the menu's version line sits. */
    static final double MENU_FOOT = 36;

    /** The least distance from the window's top to the menu's column, on a short window. */
    static final double MENU_TOP_LEAST = 24;

    /** The gap between the menu column's rows where the window has room: the mockups' 12. */
    static final double MENU_GAP = 12;

    /** The least that gap closes to on a short window, so the column clears the version line (SCW1, MFT1). */
    static final double MENU_GAP_LEAST = 4;

    /** The room under the strapline, over Continue, where the window has room: the mockups' 30. */
    static final double MENU_HEAD_FOOT = 30;

    /** The least that room closes to on a short window (SCW1, MFT1). */
    static final double MENU_HEAD_FOOT_LEAST = 8;

    /** A menu button's least height where the window has room, the mockups' 56. */
    static final double MENU_FACE = 56;

    /** The vertical padding on a menu button where the window has room. */
    static final double MENU_BUTTON_PAD = 12;

    /** The least vertical padding on the button when the column needs to shrink (SCW1, MFT1). */
    static final double MENU_BUTTON_PAD_LEAST = 7;

    /**
     * The menu's column at two shares of closed, each from 0 (the mockups') to 1 (the least): its gaps and the
     * strapline's foot, then its buttons' height and padding (SCW1, MFT1). Each placing starts from 0, 0.
     */
    static void tightenMenu(VBox column, Label line, double gaps, double faces) {
        column.setSpacing(MENU_GAP - (MENU_GAP - MENU_GAP_LEAST) * gaps);
        VBox.setMargin(line, new javafx.geometry.Insets(0, 0, MENU_HEAD_FOOT - (MENU_HEAD_FOOT - MENU_HEAD_FOOT_LEAST) * gaps, 0));
        double padding = MENU_BUTTON_PAD - (MENU_BUTTON_PAD - MENU_BUTTON_PAD_LEAST) * faces;
        for (javafx.scene.Node n : column.getChildren()) {
            if (n instanceof MenuButton b) {
                b.setMinHeight(b.face * (1 - faces));
                b.setVerticalPadding(padding);
            }
        }
    }

    /** The menu's buttons' width, as the mockups draw them. */
    static final double MENU_BUTTON = 360;

    /** A new player's first button (TOUR2): its least height where the window has room, as start-screen-new.png draws it, and its words' size and the line's under them. */
    static final double MENU_FACE_BIG = 96, MENU_WORD_BIG = 22, MENU_UNDER_BIG = 13;

    /** One of the menu's buttons: a word, and under the primary one what it goes back to. */
    private Button menuButton(String text, String under, boolean primary) { return menuButton(text, under, primary, false); }

    /** ...or, big, a new player's first button: the tutorial's, really visible (TOUR2). */
    private Button menuButton(String text, String under, boolean primary, boolean big) {
        Label word = new Label(text);
        word.setStyle(Fonts.sansSemiBold() + " -fx-font-size: " + (big ? MENU_WORD_BIG : 17) + "px; -fx-text-fill: "
                + (primary ? Palette.ON_FILL : Palette.TEXT_HEAD) + ";");
        VBox face = new VBox(big ? 4 : 2, word);
        if (under != null) {
            Label sub = new Label(under);
            sub.setStyle(Fonts.sansMedium() + " -fx-font-size: " + (big ? MENU_UNDER_BIG : 12) + "px; -fx-text-fill: "
                    + (primary ? Palette.ON_FILL : Palette.TEXT_MUTED) + ";");
            Kept.give(sub.opacityProperty(), primary ? .8 : 1);
            face.getChildren().add(sub);
        }
        MenuButton button = new MenuButton(primary, big ? MENU_FACE_BIG : MENU_FACE);
        if (primary && big) {
            javafx.scene.shape.Polygon arrow = new javafx.scene.shape.Polygon(0., 0., 15., 9., 0., 18.);
            arrow.setFill(javafx.scene.paint.Color.web(Palette.ON_FILL));
            HBox withArrow = new HBox(15, arrow, face);
            withArrow.setAlignment(Pos.CENTER_LEFT);
            button.setGraphic(withArrow);
        } else button.setGraphic(face);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPrefWidth(MENU_BUTTON);
        button.setMinWidth(MENU_BUTTON);
        button.setMinHeight(button.face);
        return button;
    }

    /** The menu's face keeps its fitted padding when the pointer changes its colour. */
    private static final class MenuButton extends Button {
        private final boolean primary;
        private double padding = MENU_BUTTON_PAD;

        /** Its least height where the window has room: MENU_FACE, or MENU_FACE_BIG for a new player's first button. */
        final double face;

        MenuButton(boolean primary, double face) {
            this.primary = primary;
            this.face = face;
            paint();
            hoverProperty().addListener((o, was, now) -> paint());
            focusedProperty().addListener((o, was, now) -> paint());
        }

        void setVerticalPadding(double value) {
            if (padding == value) return;
            padding = value;
            paint();
            applyCss();
        }

        private void paint() {
            String background = isHover() ? (primary ? Palette.ACCENT_LIGHT : Palette.PINNED)
                    : (primary ? Palette.MONEY : isFocused() ? Palette.PINNED : "transparent");
            setStyle("-fx-padding: " + padding + "px 20px " + padding + "px 20px;"
                    + " -fx-background-radius: 10; -fx-border-radius: 10; -fx-cursor: hand;"
                    + " -fx-border-color: " + (primary ? Palette.MONEY : isFocused() ? Palette.CONTROL_EDGE : "transparent") + ";"
                    + (primary ? "-fx-effect: dropshadow(gaussian, rgba(90,169,255,.24), 22, .05, 0, 5);" : "")
                    + " -fx-background-color: " + background + ";");
        }
    }

    /* =========================================================================
       THE SAVE SYSTEM

       Ten numbered slots and an autosave. Every slot is labelled from the city
       inside it - month, people, money, when it was written - because that is
       what a player actually recognises a save by. A name is optional on top,
       for the ones worth remembering ("before the steel mill").

       The autosave appears on the load list and not the save list. That is the
       point of it: it cannot be spent on the city you were about to abandon.
       ========================================================================= */

    private static final java.time.format.DateTimeFormatter SAVED_AT =
            java.time.format.DateTimeFormatter.ofPattern("d MMM HH:mm");

    /** One line describing what is in a slot, or that it is empty. */
    private String slotSummary(int slot) {
        return slotSummary(slot, game.getGameFiles().readHeader(slot));
    }

    private String slotSummary(int slot, SaveHeader header) {

        GameFiles files = game.getGameFiles();

        // Empty and unreadable are different things, and saying "Empty" for
        // both was the bug: the button stayed enabled because the FILE existed,
        // so clicking Load on a slot labelled Empty did nothing at all.
        if (files.slotIsEmpty(slot)) return "Empty";

        if (header == null) return "Damaged - this file cannot be read";

        if (header.isFromNewerBuild()) {
            return "From a newer version (" + header.getGameVersion() + ")";
        }
        // ...and one older than this build loads (0.7.108; GameVersion.OLDEST_LOADABLE_FORMAT):
        // the load's own words, the build that saved it and still opens it, here - its button
        // is off, so this line is all the load screen says (slotRow() wraps it).
        if (header.isNoLongerReadable()) {
            return GameVersion.noLongerReadable(header.getGameVersion());
        }

        String when = java.time.Instant.ofEpochMilli(header.getSavedAt())
                .atZone(java.time.ZoneId.systemDefault())
                .format(SAVED_AT);

        // The city's name first (0.7.10) - Danzik on a save from before it.
        return String.format("%s  -  Month %d  -  %s people  -  %s  -  %s",
                header.getCityName(),
                header.getMonth(),
                formatter.format(header.getPopulation()),
                money(header.getCash()),
                when);
    }

    private String slotTitle(int slot) {
        return slotTitle(slot, game.getGameFiles().readHeader(slot));
    }

    private String slotTitle(int slot, SaveHeader header) {
        String base = GameFiles.slotLabel(slot);
        if (header == null || !header.hasName()) return base;
        /*
         * "Autosave · month 13", not "Autosave - Autosave - month 13"
         * (0.7.20): the autosave names itself "Autosave - <why>"
         * (Game.autosave()), and the label was put in front of it again.
         */
        String name = header.getSlotName();
        if (name.startsWith(base + " - ")) name = name.substring(base.length() + 3);
        return base + " \u00b7 " + name;
    }

    /** A slot row: the label on the button, the city underneath it. */
    private VBox slotRow(int slot, java.util.function.IntConsumer onPick, boolean disableEmpty) {

        VBox row = new VBox(1);
        row.setAlignment(Pos.CENTER);

        GameFiles files = game.getGameFiles();
        boolean empty = files.slotIsEmpty(slot);
        SaveHeader header = files.readHeader(slot);
        boolean broken = !empty && header == null;
        boolean loadable = header != null && header.isReadableHere();

        Button pick = new Button(slotTitle(slot, header));
        pick.setMaxWidth(300);

        // On the LOAD list, a slot is clickable only if it can actually be
        // loaded. A damaged file is not an empty slot and must not offer a
        // button that silently does nothing.
        Kept.give(pick.disableProperty(), disableEmpty && !loadable);
        Kept.give(pick.onActionProperty(), e -> onPick.accept(slot));

        Label detail = new Label(slotSummary(slot, header));
        detail.setStyle("-fx-font-size: 10px; -fx-text-fill: "
                + (broken ? Palette.BAD : empty ? Palette.TEXT_FAINT : Palette.TEXT_MUTED) + ";");
        // A refused save's line is a sentence or two (0.7.108): wrapped to the column.
        if (!empty && !broken && !loadable) {
            detail.setWrapText(true);
            detail.setMaxWidth(320);
        }

        row.getChildren().addAll(pick, detail);
        return row;
    }

    void showSavingMenu() {
        // UP6: the slots as on disk, the player's last Save included, as the Load menu waits; so a Save asked for again waits for the one before.
        game.awaitSaves();
        clearMenu("showSavingMenu", () -> showSavingMenu());
        VBox page = menuPage();

        Label heading = new Label("SAVE GAME");
        heading.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        Label hint = new Label("Choose a slot. The autosave is not in this list "
                + "on purpose - it is written for you.");
        hint.setStyle("-fx-font-size: 10px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
        hint.setWrapText(true);
        hint.setMaxWidth(320);

        page.getChildren().addAll(heading, hint);

        for (int slot = 1; slot <= GameFiles.SLOT_COUNT; slot++) {
            page.getChildren().add(slotRow(slot, this::showSaveSlotConfirm, false));
        }

        Button cancel = new Button("Cancel");
        Kept.give(cancel.onActionProperty(), e -> showMainMenu());
        page.getChildren().add(cancel);
    }

    /**
     * Confirms one slot, and takes the optional name.
     *
     * The name field is prefilled with whatever the slot already carried, so
     * overwriting a save keeps its name unless the player chooses otherwise.
     */
    private void showSaveSlotConfirm(int slot) {
        clearMenu("showSaveSlotConfirm", () -> showSaveSlotConfirm(slot));
        VBox page = menuPage();

        boolean occupied = !game.getGameFiles().slotIsEmpty(slot);
        SaveHeader header = game.getGameFiles().readHeader(slot);

        Label heading = new Label("SAVE TO " + GameFiles.slotLabel(slot).toUpperCase());
        heading.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        Label current = new Label(slotSummary(slot));
        current.setStyle("-fx-font-size: 10px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
        current.setWrapText(true);
        current.setMaxWidth(320);

        TextField name = new TextField(
                (header != null && header.hasName()) ? header.getSlotName() : "");
        name.setPromptText("Name this save (optional)");
        name.setMaxWidth(300);

        page.getChildren().addAll(heading, current, name);

        if (occupied) {
            Label warn = new Label("This slot already has a city in it. Saving replaces it.");
            warn.setStyle("-fx-font-size: 10px; -fx-text-fill: " + Palette.WARN + ";");
            warn.setWrapText(true);
            warn.setMaxWidth(320);
            page.getChildren().add(warn);
        }

        Button confirm = new Button(occupied ? "Overwrite" : "Save");
        Button cancel = new Button("Back");

        Kept.give(confirm.onActionProperty(), e -> {
            String typed = name.getText();
            saveInBackground(slot, (typed == null || typed.isBlank()) ? null : typed.trim());
        });
        Kept.give(cancel.onActionProperty(), e -> showSavingMenu());

        page.getChildren().addAll(confirm, cancel);
    }

    private void showLoadMenu() {
        game.awaitSaves();   // UP1: the menu shows the autosave on disk, so it waits for a write in flight
        clearMenu("showLoadMenu", () -> showLoadMenu());
        VBox page = menuPage();

        Label heading = new Label("LOAD GAME");
        heading.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        page.getChildren().add(heading);

        // Autosave first: it is the most recent thing the game wrote, so it is
        // what someone recovering from a crash is looking for.
        page.getChildren().add(
                slotRow(GameFiles.AUTOSAVE_SLOT, this::loadSlot, true));

        for (int slot = 1; slot <= GameFiles.SLOT_COUNT; slot++) {
            page.getChildren().add(slotRow(slot, this::loadSlot, true));
        }

        Button cancel = new Button("Cancel");
        Kept.give(cancel.onActionProperty(), e -> showMainMenu());
        page.getChildren().add(cancel);
    }

    private void loadSlot(int slot) {
        // (SVS1) Another city than the autosave asks first when the autosave is the only copy of the city in play or the last (see beforeAnotherCity);
        // the autosave itself - Continue's on a cold start - never asks.
        if (slot != GameFiles.AUTOSAVE_SLOT) beforeAnotherCity(() -> loadSlotNow(slot));
        // (SVS1 REV #1) The autosave loaded over a city in play replaces that city, and cannot autosave it first (that would write over
        // what is being loaded): it asks. A replay's throwaway copy is no city of the player's.
        else if (cityOpen && !replayOn()) autosaveOverCity();
        else loadSlotNow(slot);
    }

    /** (SVS1 REV #1) Load's autosave with a city open: save the city to a numbered slot first, load without saving, or cancel. */
    private void autosaveOverCity() {
        String name = game.getCityName();
        int free = game.getGameFiles().firstEmptySlot();
        String text = "Loading the autosave replaces " + name + ", and the game cannot autosave it first: that would write over the autosave being loaded."
                + (free > 0 ? "" : " All ten slots are in use: to keep it, cancel and save it over a slot you no longer need.");
        List<Button> buttons = new ArrayList<>();
        if (free > 0) buttons.add(cardButton("Save " + name + " to " + GameFiles.slotLabel(free) + ", then load", false, () -> saveThenLoad(free)));
        buttons.add(cardButton("Load without saving", true, () -> loadSlotNow(GameFiles.AUTOSAVE_SLOT)));
        buttons.add(cardButton("Cancel", false, null));
        showCard("Load the autosave over " + name + "?", text, buttons.toArray(Button[]::new));
    }

    /**
     * (SVS1 REV #1) The city in play saved to numbered slot {@code slot}, then the autosave loaded - only once that save landed whole.
     * (REV round 2 #4) Only into the slot still empty, as the card offered it: one that sync filled since is refused, untouched.
     */
    private void saveThenLoad(int slot) {
        Game city = game;
        int ticket = ++savesWaited;
        city.saveInBackground(slot, null, Game.STILL_EMPTY, whenReported(saved -> {
            if (!stillAsked(ticket)) return;   // cancelled: the save stands, nothing is loaded
            closeQuitDialog();
            if (saved.whole()) {
                loadSlotNow(GameFiles.AUTOSAVE_SLOT);
                return;
            }
            showCard(notWhole(slot, saved) + ".", saved.message(),
                    cardButton("Cancel", false, null),
                    cardButton(saved.ok ? "Load anyway" : "Load without saving", true, () -> loadSlotNow(GameFiles.AUTOSAVE_SLOT)));   // (REV round 2 #9) the city saved, without its history
        }));
        showSaving(city.getCityName(), false);
    }

    /** (SVS1 REV round 2 #9) A numbered Save that is not whole, in its message's terms: a city that landed without its history was saved. */
    private static String notWhole(int slot, GameFiles.Result saved) {
        return GameFiles.slotLabel(slot) + (saved.ok ? " was saved, but its history was not" : " could not be saved");
    }

    private void loadSlotNow(int slot) {

        game.loadGameSave(slot);
        bindMoney();

        String failure = game.getLoadFailure();
        if (failure != null) {
            clearMenu("loadSlot", () -> loadSlotNow(slot));
            VBox page = menuPage();
            Label outcome = new Label("Could not load.");
            outcome.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;"
                    + " -fx-text-fill: " + Palette.BAD + ";");
            Label why = new Label(failure);
            why.setStyle("-fx-font-size: 10px; -fx-text-fill: " + Palette.BAD + ";");
            why.setWrapText(true);
            why.setMaxWidth(320);
            Button back = new Button("Back");
            Kept.give(back.onActionProperty(), e -> showLoadMenu());
            page.getChildren().addAll(outcome, why, back);
            return;
        }

        // A load replaces the city - Continue's autosave on a cold start included.
        leaveTheLastCity();
        anotherCity();
        // ...and what it was already saying before the save is not toasted again (PT1).
        game.getInbox().markAllToasted(toasted);
        openCity();
    }

    /**
     * Where a city opens.
     *
     * Buildings, because it is the one screen a player who does not yet know
     * what they are doing can do something on - and because the rail is on
     * screen from here, every other screen is one click away rather than three.
     */
    void openCity() {   // package-private since FO2: foundCity
        /*
         * THE CITY'S NAME IN THE WINDOW'S TITLE (0.7.10), beside the build -
         * set here because this is where every city opens, founded or loaded.
         * A name is at most Founding.MAX_CITY_NAME_LENGTH, which the title
         * has room for.
         */
        stage.setTitle(game.getCityName() + " - " + GameVersion.title());
        replayRetitle();        // (TR1) "Replay - ..." while a replay is on
        // THE CITY OPENS ON ITS MAP (UX2): the ground, no page over it; the rail opens one.
        if (frame != null) frame.showGround();
        else buildScreen.showBuildMenu();
    }

    /**
     * Another city has just replaced the one on screen - founded, or loaded
     * (0.7.20): its toasts and its purchases are not this one's. Called from
     * foundCity() and a load that went through, and NOT from openCity(),
     * which is also how the player gets back to the SAME city - the time
     * skip's Cancel and Done, and Continue with no screen to go back to - where
     * clearing them toasted every unread urgent notice again and forgot the
     * session's purchases. The set is empty after it, so a notice raised
     * before a loaded save would toast at once: the load path marks the
     * save's notices toasted right after (PT1); a founded city has none.
     */
    private void anotherCity() {
        if (!replayOn() && !game.isReplayCopy()) beginPictures();
        cityOpen = true;
        pausedCity = null;
        tourAfterFounding = false;      // (TOUR2) the menu's ask was for one founding; foundCity read it before this
        pace.restart();     // the speed's window is the old city's (UP2)
        sound.forget();     // (SND1) the last city's alerts and milestones are not this one's news
        toasted.clear();
        stopToastLives();
        if (toastStack != null) toastStack.getChildren().clear();
        buildScreen.forgetReceipts();
        // A new city or a load opens Build on its Overview (0.7.24), every ring on its worst.
        buildScreen.buildCategory = BuildScreen.BUILD_HOME;
        buildScreen.measurePicked.clear();
        // ...and the land office forgets what it last showed: nothing on a new shelf is NEW (0.7.26).
        boolean keepsMap = replayKeepsMap();
        if (!keepsMap) landScreen.forget();     // (TR1) a replay's load keeps the map that is over the window, and its view
        else if (replayMonth) landScreen.mapView().replayMonth();
        // ...and the frame the scrolls the path's levels were left at, and its Wide (UX2, REV-UX2).
        if (frame != null) frame.forget(replayMonth && keepsMap);
        // ...and the alerts' page: nothing of the last city's open (UX3).
        alertsScreen.forget();
        // ...and People: no month has just landed on it (0.7.27).
        peopleScreen.forget();
        // ...and City History (KP1): its kept page is the last city's.
        historyScreen.forget();
        // ...and Infrastructure and Services (KP2): theirs too.
        infrastructureScreen.forget();
        servicesScreen.forget();
        // ...and Build and Construction (KP3): theirs too.
        buildScreen.forget();
        constructionScreen.forget();
        // ...and Sectors (KP4): its kept page is the last city's.
        sectorScreen.forget();
        // ...and the Bank (KP5): its kept page, and the charts on it, are the last city's.
        bankScreen.forget();
        // ...and Finances (KP5): its kept page, and the pictures on it, are the last city's.
        financesScreen.forget();
        // ...and Government, Trade and Policy (KP6, Policy with zoning's pages): their kept pages, and the charts on them, are the last city's.
        governmentScreen.forget();
        tradeScreen.forget();
        policyScreen.forget();
        // ...and Rankings (KP7): its kept page is the last city's (Household money's pool is forgotten with People's, above).
        rankingsScreen.forget();
        // ...and the header and the rail hand the next city none of this one's nodes (UP2).
        forgetChrome();
    }

    /* ===== WHAT THE WINDOW MAY KEEP OF A CITY (NGR1, 2026-11-30) =============
     *
     * The player's own settings of the window outlive a city: the speed, the
     * scrolls, the page and fold each tab was left on, a chart's range and its
     * hidden lines, a list's filter and its words, the pinned places and cards.
     *
     * What was half made of the last city, or read off it, does not: a fund's
     * ticket, an order's count, the borrow page's ask and its cap, a staged
     * dial, a pick to demolish, a nation or a bond open by its number, a chart
     * dragged to the last city's months, an export's report, and the clock. A
     * city opened in a window that has shown another opens as it does in a new
     * one: paused, on its first day. NewGameCheck's section on the window holds
     * every one of the screens' own fields to being put back here, or named
     * there as the window's.
     *
     * NOT a replay's loads: those follow one city from month to month, and what
     * its player had half made in one month is what the next's clicks are made
     * on. So this is apart from anotherCity(), which they do run.
     * ====================================================================== */

    /** The player has opened another city - a founding, or a load that went through: nothing half made of the last one is this one's. Before anotherCity(). */
    private void leaveTheLastCity() {
        tour.drop();            // (TOUR1) a tour of the last city is not this one's
        seenSteps.clear();
        clockRunning = false;
        pausedBecause = null;
        capToShow = false;      // (CAP1) a closing screen owed to the last city is not shown over this one
        pausedOnKey = "";
        clockAt = -1;
        pace.stopped();
        receiptSeen = 0;
        inboxExpanded = "";
        draftUnits = unitsOf(game);   // (REV-CUR1 delta 3, A) the new city's units, as a new window takes them: no move from the last city's
        landScreen.leaveCity();
        peopleScreen.leaveCity();
        historyScreen.leaveCity();
        servicesScreen.leaveCity();
        buildScreen.leaveCity();
        constructionScreen.leaveCity();
        sectorScreen.leaveCity();
        governmentScreen.leaveCity();
        bankScreen.leaveCity();
        financesScreen.leaveCity();
        tradeScreen.leaveCity();
        policyScreen.leaveCity();
        openingPolicies.reset();
    }

    /** The founding screen's last step with no promises (a harness's or a picture's founding): the city as founded, nothing promised. */
    void foundCity(Founding choices) { foundCity(choices, Map.of()); }

    /**
     * The founding page's last step: found the city as chosen, put the promises its second step made on it, and open it (GLB1-B).
     *
     * WHY. This is the opening policies' old popup path (FO2) with the popup gone: its "Start the city" staged the promises on PolicyScreen and put
     * them on the city through applyOpening(), and its "Start as it stands" put nothing on it - so no promises here founds exactly the city
     * that founding was. The tutorial's founding (TOUR2) opens the city as founded and takes no promises, as it took no popup.
     */
    void foundCity(Founding choices, Map<String, Double> promises) {
        boolean intoTour = tourAfterFounding;   // anotherCity() puts the flag back
        game.newGame(choices);
        bindMoney();
        leaveTheLastCity();
        anotherCity();
        policyScreen.dropProposal();
        if (!intoTour && !promises.isEmpty()) {
            for (Map.Entry<String, Double> promise : promises.entrySet()) policyScreen.stage(promise.getKey(), promise.getValue());
            policyScreen.applyOpening();
        }
        // A tooltip still up would hang over the map.
        hideTooltips();
        openCity();
        if (intoTour) tour.start();     // (TOUR2) no offer first
        else offerTour();               // (TOUR1) the city is open: a player's window offers the tutorial, once for this founding
    }

    /* ===== THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) ================
     *
     * The Save button hands the city to the writer (Game.saveInBackground()) and
     * opens the result page at once, saying "Saving..." until the write lands;
     * the window no longer freezes for the write (Jerus, 2026-10-23, on UP1's
     * star 2: "Background + 'Saving...'"). The menu's own screens are built
     * afresh by clearMenu() and the clock never redraws a game menu, so the page
     * is built once on arrival and, when the Save lands, its three lines are set
     * in place by fillSaveResult(), the one method the build also calls: there
     * is one code path for what the page shows. A Save that failed, or that
     * saved without its history (LB3-S), is shown even to a player who has left
     * the page; one that landed whole is not forced on him.
     * ====================================================================== */

    /** How many Saves this session has asked for: tells the last one's landing from an older one's. */
    private int savesAsked;

    /** Where the last Save goes, for the "Saving..." line. */
    private java.nio.file.Path savingFile;

    /** The last Save's result, or null while it is in the writer. */
    private GameFiles.Result saveLanded;

    /** The result page's three lines, set in place when the Save lands. */
    private Label saveOutcome, saveDetail, saveAdvice;

    private void saveInBackground(int slot, String slotName) {
        int ticket = ++savesAsked;
        savingFile = game.getGameFiles().requestedSaveFile(slot);
        saveLanded = null;
        game.saveInBackground(slot, slotName,
                whenReported(result -> saveLanded(ticket, slot, result)));   // (SVS1 REV #17) through the one mailbox, in the writer's order
        showSaveResult();
    }

    /** The writer's report, on the FX thread: an older Save's is ignored; the page, if it is showing, is filled in place. */
    private void saveLanded(int ticket, int slot, GameFiles.Result result) {
        // (SVS1 REV #17) One that failed while an exit waits for the writer (its report comes after this one) is shown by that exit, before it goes.
        // (REV round 2 #9) One whose city landed without its history too, worded as saved (notWhole): the slot loads without the
        // history the player made, which the Save's page says outside an exit, and an exit that went first would leave them unaware.
        boolean exitShowsIt = !result.whole() && exitWaiting();
        if (exitShowsIt) {
            failedSave = result;
            failedSlot = slot;
        }
        if (ticket != savesAsked) return;
        saveLanded = result;
        if ("showSaveResult".equals(currentScreen) && saveOutcome != null) {
            fillSaveResult();
        } else if (!result.whole() && !exitShowsIt) {
            showSaveResult();
        }
    }

    private void showSaveResult() {
        clearMenu("showSaveResult", this::showSaveResult);
        VBox page = menuPage();

        saveOutcome = new Label();
        saveOutcome.setWrapText(true);
        saveOutcome.setMaxWidth(320);

        saveDetail = new Label();
        saveDetail.setWrapText(true);
        saveDetail.setMaxWidth(320);

        // Worth saying out loud when it fails: the usual causes are a full disk or a
        // folder the player has no permission to write to, and neither is something
        // the game can fix for them.
        saveAdvice = new Label();
        saveAdvice.setWrapText(true);
        saveAdvice.setMaxWidth(320);

        Button back = new Button("Back");
        Kept.give(back.onActionProperty(), e -> showMainMenu());

        page.getChildren().addAll(saveOutcome, saveDetail, saveAdvice, back);

        fillSaveResult();
    }

    /** Sets the three lines from saveLanded (null while the Save is in the writer); every value is set on both sides. */
    private void fillSaveResult() {
        GameFiles.Result result = saveLanded;

        String outcomeText;
        String outcomeColour;
        String detailText;
        String detailColour;
        String adviceText = null;

        if (result == null) {
            outcomeText = "Saving...";
            outcomeColour = Palette.TEXT_MUTED;
            detailText = "To " + savingFile;
            detailColour = Palette.TEXT_MUTED;
        } else if (result.whole()) {
            outcomeText = result.outcome();
            outcomeColour = Palette.GOOD;
            detailText = result.file.toString();
            detailColour = Palette.TEXT_MUTED;
        } else if (result.ok) {
            outcomeText = result.outcome();
            outcomeColour = Palette.WARN;
            detailText = result.file.toString();
            detailColour = Palette.TEXT_MUTED;
            adviceText = "The city is still running. The slot holds this save beside an older history; "
                    + "the save that history belongs to is kept beside it as " + result.file.getFileName()
                    + ".bak. Check there is free disk space, then save again.";
        } else {
            outcomeText = result.outcome();
            outcomeColour = Palette.BAD;
            detailText = result.error;
            detailColour = Palette.BAD;
            adviceText = "The city is still running - nothing has been lost yet. "
                    + "Check there is free disk space, then try again.";
        }

        saveOutcome.setText(outcomeText);
        saveOutcome.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + outcomeColour + ";");

        saveDetail.setText(detailText);
        saveDetail.setStyle("-fx-font-size: 10px; -fx-text-fill: " + detailColour + ";");

        saveAdvice.setText(adviceText == null ? "" : adviceText);
        saveAdvice.setStyle("-fx-font-size: 10px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
        Kept.give(saveAdvice.visibleProperty(), adviceText != null);
        Kept.give(saveAdvice.managedProperty(), adviceText != null);
    }

    /** How the player likes the window. Loaded once in start(). */
    GamePrefs prefs = new GamePrefs();

    /** The game's sound (SND1): JavaFX's in a player's game, silent in every harness, bench and probe; SoundBench swaps in a recording one. */
    Sound sound = Sound.forWindow();

    /**
     * In and out of full screen, and remembered.
     *
     * Written to disk on every toggle rather than on quit, because a game that
     * only saves your preferences when you close it politely forgets them the
     * first time it crashes - and the file is forty bytes.
     */
    private void toggleFullScreen() {
        boolean on = !stage.isFullScreen();
        stage.setFullScreen(on);
        prefs.setFullScreen(on);
        prefs.save(game.getGameFiles());
        if (currentScreen != null && currentScreen.equals("showSettingsMenu")) {
            showSettingsMenu();
        }
    }

    /* =====================================================================
       QUIT ASKS FIRST (0.7.20)

       Quit went straight to the desktop: one click, no question. The
       autosave was written, so nothing was lost - but the autosave it
       overwrote was, and a menu button next to Save and Load is an easy one
       to hit by mistake. So it asks: "Quit to the desktop? This city is
       autosaved.", Quit and Cancel. Esc and Cancel close it (the key filter
       in start() hands Esc to an open dialog first).

       A DIALOG OVER THE WHOLE WINDOW, not a JavaFX Alert. An Alert is a
       window of its own, in the platform's light theme, and a second window
       over a full-screen one is the thing full screen does worst. This is a
       card on a dimmed layer over windowStack: it takes every click while it
       is up, so nothing behind it can be pressed by accident.
       ===================================================================== */
    void showQuitDialog() {   // package-private: OpeningBench asks the question as a player does
        if (quitDialog != null) return;

        Label ask = new Label("Quit to the desktop?");
        ask.setStyle(Palette.words(Palette.SIZE_LEAD, Palette.TEXT_HEAD) + " -fx-font-weight: bold;");
        // The model's shared guard also owns the words when a broken skip has suspended autosaves (UP6b).
        Label why = new Label(cityOpen ? game.autosaveStatus() : "There is no city open.");
        why.setWrapText(true);
        why.setMaxWidth(420);
        why.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));

        Button yes = new Button("Quit");
        yes.setStyle(Palette.words(Palette.SIZE_LABEL, "white")
                + " -fx-background-color: " + Palette.ALERT_EDGE + ";");
        Kept.give(yes.onActionProperty(), e -> quitNow());   // (SVS1) a failed save keeps the window; see THE EXIT THAT COULD NOT SAVE
        Button no = new Button("Cancel");
        Kept.give(no.onActionProperty(), e -> closeQuitDialog());
        HBox buttons = new HBox(Palette.GAP, no, yes);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(Palette.GAP, ask, why, buttons);
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        card.setStyle("-fx-padding: 18 20 16 20;" + Palette.block(Palette.PANEL, Palette.CONTROL_EDGE));
        VBox.setMargin(buttons, new javafx.geometry.Insets(8, 0, 0, 0));

        StackPane layer = new StackPane(card);
        layer.setStyle("-fx-background-color: rgba(5, 10, 15, 0.62);");
        // The layer swallows a click anywhere outside the card; Cancel is the way out.
        Kept.give(layer.onMouseClickedProperty(), javafx.scene.input.MouseEvent::consume);
        openDialog(layer, List.of(no, yes));
    }

    /** Both confirmations start on their safe button and take over keyboard focus until closed. */
    private void openDialog(StackPane layer, List<Button> buttons) {
        focusBeforeDialog = windowStack.getScene().getFocusOwner();
        dialogButtons = buttons;
        quitDialog = layer;
        windowStack.getChildren().add(layer);
        dialogButtons.getFirst().requestFocus();
    }

    /**
     * Whether a question is up that an exit may be waiting on: the quit question, an exit's saving card or the card of its failure, a confirmation.
     * The founding page founds no city while one is (GLB1-B REV round 1): a save of the last city landing after the new one is founded would
     * close the window without saving it.
     */
    boolean exitAsked() { return quitDialog != null; }

    /** Close the dialog that is up, Quit's or a confirmation: Cancel, or Esc. */
    void closeQuitDialog() {   // package-private: OpeningBench answers it
        if (quitDialog == null) return;
        windowStack.getChildren().remove(quitDialog);
        quitDialog = null;
        dialogButtons = List.of();
        if (focusBeforeDialog != null && focusBeforeDialog.getScene() == windowStack.getScene()) focusBeforeDialog.requestFocus();
        focusBeforeDialog = null;
    }

    /* =====================================================================
       THE EXIT THAT COULD NOT SAVE, AND THE CITY THAT ASKS FIRST (SVS1, 2026-12-16)

       WHY. Quit used to exit whatever its autosave did, and the window's close did the same: a disk that was full, a folder that
       was locked, and the city went with the window, the player told nothing. Now an exit that could not save stays in the
       window and says so, in the card Quit's question is on: Cancel (play on), Try again (the same Quit), or Quit without saving
       - the player's word, never the game's. And a New city or a Load that would replace a city whose only copy is the autosave
       asks first: the next city's autosaves would write over it (DS-SAVE finding 7). The model says when
       (Game.saveForQuit/saveForClose/saveBeforeAnotherCity report their result, Game.exitAllowed reads it, GameFiles
       .autosaveOnlyCopy names the city); this is only the words and the buttons.

       ONE CARD. showCard() is Quit's dialog over a dimmed layer (showQuitDialog) with a headline, a text and buttons of its own,
       in the same quitDialog field, so the clock holds while it is up, Esc closes it, and a card replaces the one that is up
       rather than stacking on it. Every button closes the card first; the focus starts on the first button that costs nothing.

       NEVER WAITING (SVS1 REV #11, #17; 2026-12-17). Quit, the close, a switch and Keep waited for the writer on the window's
       thread, so a stalled writer froze the window before the player could cancel. Now each hands its save over (the model's
       callback forms) and puts up "Saving <city>..." with a way out; the save's report comes back on this thread and acts only
       while that card is still up, so a Cancel (or Esc) leaves the save to carry on and the exit or the switch undone. The
       writer is first in first out, so a numbered Save handed over before an exit has reported before the exit's report comes:
       one that failed is shown before the exit goes ahead.
       ===================================================================== */

    /** Whether the window's close already autosaved the city it closes with (closeRequested): stop() does not write it a second time. */
    private boolean exitSaveTried;

    /** (SVS1 REV #11) How the game ends after an exit: System.exit in play; FirstHourBench puts its own here, to see an exit without the JVM ending. */
    java.util.function.IntConsumer exitSeam = System::exit;

    /** (SVS1 REV #11) The "Saving <city>..." card while an exit's, a switch's or a Keep's save is in the writer, or null. */
    private StackPane savingCard;

    /** (SVS1 REV #11) Whether the saving card that is up waits for an exit's save (Quit's or the close's) rather than a switch's. */
    private boolean savingForExit;

    /** (SVS1 REV #11) The saves a card has waited for: a report whose number is not the last is an older, cancelled one. */
    private int savesWaited;

    /** (SVS1 REV #11) The final night picture the waiting exit's save took, until that save reports; null when none is out. */
    private NightPictures pictureOut;

    /** (SVS1 REV #17) A numbered Save that failed while an exit waited for the writer, and its slot: shown before the exit goes ahead. */
    GameFiles.Result failedSave;   // package-private: FirstHourBench.saveFailureHeld reads it
    private int failedSlot;

    private static final String COSTLY = "costly";

    /** The city the exits save: the real one while a replay's throwaway copy is on screen (as stop() always picked it), or null before one exists. */
    private Game realCity() {
        return replayOn() ? replayMode.realGame() : game;
    }

    /** A card's button: closes the card, then does {@code then} (nothing for Cancel); {@code costly} is the alarm colour and never the first focus. */
    private Button cardButton(String text, boolean costly, Runnable then) {
        Button b = new Button(text);
        if (costly) {
            b.setStyle(Palette.words(Palette.SIZE_LABEL, "white") + " -fx-background-color: " + Palette.ALERT_EDGE + ";");
            b.getProperties().put(COSTLY, Boolean.TRUE);
        }
        Kept.give(b.onActionProperty(), e -> {
            closeQuitDialog();
            if (then != null) then.run();
        });
        return b;
    }

    /** A card over the window: a headline, a text, buttons left to right as given; it replaces any dialog that is up. */
    private void showCard(String headline, String text, Button... buttons) {
        Label ask = new Label(headline);
        ask.setWrapText(true);
        ask.setMaxWidth(440);
        ask.setStyle(Palette.words(Palette.SIZE_LEAD, Palette.TEXT_HEAD) + " -fx-font-weight: bold;");
        Label why = new Label(text);
        why.setWrapText(true);
        why.setMaxWidth(440);
        why.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
        HBox row = new HBox(Palette.GAP, buttons);
        row.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(Palette.GAP, ask, why, row);
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        card.setStyle("-fx-padding: 18 20 16 20;" + Palette.block(Palette.PANEL, Palette.CONTROL_EDGE));
        VBox.setMargin(row, new javafx.geometry.Insets(8, 0, 0, 0));

        StackPane layer = new StackPane(card);
        layer.setStyle("-fx-background-color: rgba(5, 10, 15, 0.62);");
        Kept.give(layer.onMouseClickedProperty(), javafx.scene.input.MouseEvent::consume);
        // A card that replaces another hands the focus back to where the first one found it, not to the first one's button.
        javafx.scene.Node before = focusBeforeDialog;
        boolean replacing = quitDialog != null;
        if (replacing) {
            windowStack.getChildren().remove(quitDialog);
            quitDialog = null;
        }
        openDialog(layer, List.of(buttons));
        if (replacing) focusBeforeDialog = before;
        for (Button b : buttons) {
            if (b.getProperties().get(COSTLY) == null) {
                b.requestFocus();
                break;
            }
        }
    }

    /** Quit's action: the autosave handed to the writer, then the exit once it landed - or the card of what to do when it did not. */
    private void quitNow() {
        exitSave(false);
    }

    /** The window's close (the stage's close request): the real city autosaves as Quit saves it, and the window goes only once that landed. */
    private void closeRequested(javafx.stage.WindowEvent e) {
        Game city = realCity();
        if (city == null) return;   // nothing to save: the window goes
        e.consume();                // (SVS1 REV #11) always: the window is closed by the code once its save landed
        if (exitWaiting()) return;  // an exit's save is already in the writer, its card up
        exitSave(true);
    }

    /**
     * (SVS1 REV #11) An exit's autosave handed to the writer, the window never waiting for it: "Saving <city>..." is up until it
     * reports, with Cancel (play on; the save carries on) and Quit without saving. {@code close} is the window's close, else Quit.
     */
    private void exitSave(boolean close) {
        Game city = realCity();
        NightPictures last = lastPicture();   // (GLB1-A) the exit's save takes the final night picture, as stop()'s did
        if (city == null) {   // a replay with no city behind it: nothing to save
            exitGoesAhead(close, last);
            return;
        }
        int ticket = ++savesWaited;
        pictureOut = last;
        java.util.function.Consumer<GameFiles.Result> told = whenReported(result -> exitSaved(close, ticket, city, last, result));
        if (close) city.saveForClose(told);
        else city.saveForQuit(told);
        showSaving(city.getCityName(), true);
    }

    /** (SVS1 REV #11, #17) An exit's save reported, on this thread: the exit, the card of a refusal, or a numbered Save's failure first. */
    private void exitSaved(boolean close, int ticket, Game city, NightPictures last, GameFiles.Result result) {
        boolean asked = stillAsked(ticket), mine = pictureOut == last;
        if (mine) pictureOut = null;
        if (!asked) {   // cancelled: the player plays on; the picture goes back unless a later exit took its own
            if (mine) picturesBack(city, last);
            else if (last != null) last.close();
            if (!exitWaiting()) heldFailureShown();   // (SVS1) a numbered Save that failed while it waited, unless another exit waits to show it
            return;
        }
        closeQuitDialog();
        if (!Game.exitAllowed(result)) {
            picturesBack(city, last);
            exitNotSaved(result, close);
            return;
        }
        if (failedSave != null) {   // (SVS1 REV #17) a numbered Save handed over before the exit failed: the player sees it before the game goes
            GameFiles.Result failed = failedSave;
            int slot = failedSlot;
            failedSave = null;
            showCard(notWhole(slot, failed) + ".", failed.message() + "\n" + "The autosave has the city as it is now"
                    + (failed.ok ? "." : "; " + GameFiles.slotLabel(slot) + " was not written."),
                    cardButton("Cancel", false, () -> picturesBack(city, last)),
                    cardButton("Quit anyway", true, () -> exitGoesAhead(close, last)));
            return;
        }
        exitGoesAhead(close, last);
    }

    /** (SVS1 REV #11) The exit's save landed: Quit closes the input log and exits; the close lets stop() finish the picture without saving again. */
    private void exitGoesAhead(boolean close, NightPictures last) {
        if (close) {
            exitSaveTried = true;   // the window goes with this save: stop() does not write it a second time
            exitPicture = last;     // ...and finishes its picture
            stage.close();
            javafx.application.Platform.exit();
            return;
        }
        closeForExit(last);         // (TR1) the input log is closed just before the exit
        exitSeam.accept(0);
    }

    /** (SVS1 REV #11) Quit without saving: the pictures end, the input log closes, and the game goes. */
    private void quitWithoutSaving() {
        endPictures();
        closeForExit(null);
        exitSeam.accept(0);
    }

    /** What an exit that could not save says, and what the player may do about it: Try again only where a retry can mend it. */
    private void exitNotSaved(GameFiles.Result failed, boolean close) {
        String also = "";
        if (failedSave != null) {   // (SVS1) a numbered Save that failed while this exit waited: said on this card, whichever way it is left
            also = "\n" + notWhole(failedSlot, failedSave) + (failedSave.ok ? ": " : " either: ") + failedSave.message();
            failedSave = null;
        }
        List<Button> buttons = new ArrayList<>();
        buttons.add(cardButton("Cancel", false, null));
        if (failed.tryAgainHelps) buttons.add(cardButton("Try again", false, () -> exitSave(close)));   // (SVS1 REV #8) never for a refusal no retry mends
        buttons.add(cardButton("Quit without saving", true, this::quitWithoutSaving));
        showCard(failed.exitHeadline(), failed.message() + also + "\n" + "Quitting now loses what was played since the last save.", buttons.toArray(Button[]::new));
    }

    /** (SVS1) An exit given up while its save was in the writer: a numbered Save that failed meanwhile, held back for that exit, is shown now. */
    private void heldFailureShown() {
        if (failedSave == null) return;
        failedSave = null;
        showSaveResult();
    }

    /** (SVS1 REV #11) The card while a save is in the writer: Cancel plays on (the save carries on); an exit's also has Quit without saving. */
    private void showSaving(String city, boolean exit) {
        Button cancel = cardButton("Cancel", false, null);
        if (exit) showCard("Saving " + city + "…", "The game quits once the save is written. Cancel keeps playing; the save still goes on.",
                cancel, cardButton("Quit without saving", true, this::quitWithoutSaving));
        else showCard("Saving " + city + "…", "The next step comes once the save is written. Cancel stays here; the save still goes on.", cancel);
        savingCard = quitDialog;
        savingForExit = exit;
    }

    /** (SVS1 REV #11) Whether the save with this number is the one the saving card still waits for: not cancelled, not replaced. */
    private boolean stillAsked(int ticket) {
        boolean up = savingCard != null && quitDialog == savingCard;
        if (ticket == savesWaited) savingCard = null;
        return up && ticket == savesWaited;
    }

    /** (SVS1 REV #17) Whether an exit's save is in the writer, its saving card up. */
    private boolean exitWaiting() {
        return savingForExit && savingCard != null && quitDialog == savingCard;
    }

    /*
     * THE WRITER'S REPORTS (SVS1 REV #11, #17). A save the window hands the writer reports through one mailbox: the writer's thread
     * only puts the report in it, and the window takes it on its own thread at the next pulse and runs the step that save waited for.
     * One mailbox for the player's Saves and the exits' alike keeps the writer's order (first in, first out), so a numbered Save handed
     * over before an exit is always seen before the exit's report. And the writer's thread never runs the window's next step itself (a
     * Keep, a load, a save asked again): nothing it does for another caller can lead into them (MoneyReformCheck proves the pinned reads
     * by every callback the writer may run).
     */

    /** (SVS1 REV #11) A save's report as the writer posts it: the number of the step it ends, and what the save did. */
    private record SaveReport(int key, GameFiles.Result result) {}

    /** (SVS1 REV #11) The reports the writer posted and this thread has not taken yet, in the writer's order. */
    private final java.util.Queue<SaveReport> reports = new java.util.concurrent.ConcurrentLinkedQueue<>();

    /** (SVS1 REV #11) The step each handed-over save runs on its report, by its number: put here on this thread as the save is handed over. */
    private final java.util.Map<Integer, java.util.function.Consumer<GameFiles.Result>> onReport = new java.util.HashMap<>();

    /** (SVS1 REV #11) The numbers given so far. */
    private int reportKeys;

    /** (SVS1 REV #11) Takes the reports at each pulse while a save is out, and stops when none is. */
    private final javafx.animation.AnimationTimer reportTaker = new javafx.animation.AnimationTimer() {
        @Override public void handle(long now) { takeReports(); }
    };

    /** (SVS1 REV #11) The writer's callback for a save handed over now: its report goes to the mailbox, and {@code then} runs with it on this thread. */
    private java.util.function.Consumer<GameFiles.Result> whenReported(java.util.function.Consumer<GameFiles.Result> then) {
        handedOver = reportTo(reports, keepStep(then));
        return handedOver;
    }

    /**
     * (SVS1 REV #11) The writer's callback whenReported made last, returned read off this field. MoneyReformCheck's proof takes a
     * callback returned as made for any callback its caller made, and one read off a field for any held in the fields the returning
     * method reads: so whenReported reads only this and the mailbox, and the steps (onReport, which the writer never runs) are kept
     * by keepStep, which returns no callback.
     */
    private java.util.function.Consumer<GameFiles.Result> handedOver;

    /** (SVS1 REV #11) {@code then} kept to run on this thread when its report comes, and the number it is kept under. */
    private int keepStep(java.util.function.Consumer<GameFiles.Result> then) {
        int key = ++reportKeys;
        onReport.put(key, then);
        reportTaker.start();
        return key;
    }

    /** (SVS1 REV #11) The callback the writer's thread runs: the report put in the mailbox, nothing else. */
    private static java.util.function.Consumer<GameFiles.Result> reportTo(java.util.Queue<SaveReport> mailbox, int key) {
        return result -> mailbox.add(new SaveReport(key, result));
    }

    /** (SVS1 REV #11) The reports posted so far, taken in the writer's order, each running its step. */
    private void takeReports() {
        for (SaveReport r = reports.poll(); r != null; r = reports.poll()) {
            java.util.function.Consumer<GameFiles.Result> then = onReport.remove(r.key());
            if (then != null) then.accept(r.result());
        }
        if (onReport.isEmpty()) reportTaker.stop();
    }

    /**
     * A New city or a Load is about to replace the city in play: it is autosaved first, so the autosave holds its latest month
     * (a refusal asks whether to leave it), and when the autosave then holds a city no numbered slot has, the player is asked
     * whether to keep it before the next city's autosaves replace it. {@code proceed} runs when the way is clear.
     */
    private void beforeAnotherCity(Runnable proceed) {
        if (!cityOpen || replayOn()) {
            keepTheAutosave(proceed);
            return;
        }
        // (SVS1 REV #11) Handed to the writer, never waited for here: "Saving <city>..." with Cancel until it reports.
        Game city = game;
        int ticket = ++savesWaited;
        city.saveBeforeAnotherCity(whenReported(saved -> {
            if (!stillAsked(ticket)) return;   // cancelled: the save stands, the switch does not happen
            closeQuitDialog();
            if (Game.exitAllowed(saved)) {
                keepTheAutosave(proceed);
                return;
            }
            List<Button> buttons = new ArrayList<>();
            buttons.add(cardButton("Cancel", false, null));
            if (saved.tryAgainHelps) buttons.add(cardButton("Try again", false, () -> beforeAnotherCity(proceed)));   // (SVS1 REV #8) only where a retry can mend it
            buttons.add(cardButton("Leave without saving", true, () -> keepTheAutosave(proceed)));
            showCard(saved.exitHeadline(), saved.message(), buttons.toArray(Button[]::new));
        }));
        showSaving(city.getCityName(), false);
    }

    /** The autosave's only copy of a city, offered a numbered slot before another city replaces it; {@code proceed} when nothing is in the way. */
    private void keepTheAutosave(Runnable proceed) {
        GameFiles.AutosaveToKeep toKeep = game.autosaveToKeep();   // (REV-SVS1 round 2 #1) the generation asked about is the one the next city may replace
        if (toKeep.unreadable() != null) {   // (SVS1 REV #3) an autosave not read just now may hold a city no slot has: asked, never taken for nothing
            showCard("The autosave could not be read.", toKeep.unreadable() + " The next city's autosaves will replace whatever it holds.",
                    cardButton("Cancel", false, null),
                    cardButton("Try again", false, () -> keepTheAutosave(proceed)),
                    cardButton("Replace it", true, proceed));
            return;
        }
        SaveHeader only = toKeep.onlyCopy();
        if (only == null) {
            proceed.run();
            return;
        }
        int free = game.getGameFiles().firstEmptySlot();
        String text = "The autosave holds " + slotSummary(GameFiles.AUTOSAVE_SLOT, only) + ", and no numbered slot has it. The next city's autosaves will replace it."
                + (free > 0 ? "" : " All ten slots are in use: to keep it, cancel, open it and save it over a slot you no longer need.");
        Button replace = cardButton("Replace it", true, proceed);
        Button cancel = cardButton("Cancel", false, null);
        if (free < 1) {
            showCard("Keep " + only.getCityName() + "?", text, replace, cancel);
            return;
        }
        Button keep = cardButton("Save it to " + GameFiles.slotLabel(free), false, () -> {
            // (SVS1 REV #11) Keep's load and write off this thread; its report acts only while "Saving..." is still up.
            int ticket = ++savesWaited;
            game.keepAutosaveIn(free, only, whenReported(kept -> {
                if (!stillAsked(ticket)) return;
                closeQuitDialog();
                if (kept.whole()) {
                    proceed.run();
                    return;
                }
                // (SVS1 REV #4) A slot no longer empty, the autosave changed or holding another city: the model's words, and a way on.
                showCard(only.getCityName() + " could not be kept.", kept.message(),
                        cardButton("Cancel", false, null),
                        cardButton("Choose again", false, () -> keepTheAutosave(proceed)),
                        cardButton("Replace it", true, proceed));
            }));
            showSaving(only.getCityName(), false);
        });
        showCard("Keep " + only.getCityName() + "?", text, keep, replace, cancel);
    }

    /* =====================================================================
       THE ONE COPY (SVS1, 2026-12-16)

       WHY. Two copies of the game on one saved folder each autosave from their own city and the later write lost the other's
       month (DS-SAVE finding 2; SaveFolderClaim). The second copy's window is this one: it says so and has one button, and no
       city is built, so nothing of the second copy can write. stop() runs on its way out with no game and no city.
       FirstHourCheck 12 starts this window with no game, the launcher's claim IN_USE, on launchFiles (SVS1 REV round 2 #8).
       ===================================================================== */

    /** For checks (SVS1 REV round 2 #8): the scratch folder a window started with no game claims and founds on; null is the player's. */
    GameFiles launchFiles;

    /** What the second copy's window says, the whole of it but its Close button. */
    static final String ALREADY_RUNNING = "Only one copy of the game can use your saved cities at a time. Switch to the window that is open, or close it and start the game again.";

    private void showAlreadyRunning(Stage window) {
        Fonts.load();
        Label why = new Label(ALREADY_RUNNING);
        why.setWrapText(true);
        why.setMaxWidth(380);
        why.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        Button close = new Button("Close");
        close.setOnAction(e -> javafx.application.Platform.exit());
        VBox box = new VBox(Palette.GAP * 2, why, close);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setStyle("-fx-padding: 18 20 16 20; -fx-background-color: " + Palette.STAGE + ";");
        Scene small = new Scene(box);
        applyTheme(small);
        window.setTitle(GameVersion.NAME + " is already running");
        Branding.dress(window);
        window.setScene(small);
        window.setResizable(false);
        window.show();
    }

    /* =====================================================================
       A CONFIRMATION, WITH THE MONEY IN IT (0.7.22)

       The construction page's cancel, demolition and buy-out each ask first,
       in the Quit dialog's style (0.7.20): a card on a dimmed layer over the
       whole window - the question, a line on what follows, the money in a
       column of figures, Cancel and the action. Esc and Cancel close it: it
       is the one dialog the key filter hands Esc to (quitDialog holds
       whichever is up). Cancel holds the focus, and the clock stands still
       while it is up, so the figures in it are the ones the action meets.
       With no action it is a notice, and its one button closes it.
       ===================================================================== */
    void confirm(String ask, String why, java.util.List<String[]> lines, String yesText, Runnable yes) {
        if (quitDialog != null) return;

        Label question = new Label(ask);
        question.setWrapText(true);
        question.setMaxWidth(440);
        question.setStyle(Palette.words(Palette.SIZE_LEAD, Palette.TEXT_HEAD) + " -fx-font-weight: bold;");
        Label what = new Label(why);
        what.setWrapText(true);
        what.setMaxWidth(440);
        what.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));

        VBox figures = new VBox(4);
        if (lines != null) {
            for (String[] line : lines) {
                Label name = new Label(line[0]);
                name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
                Region gap = new Region();
                HBox.setHgrow(gap, Priority.ALWAYS);
                Label figure = new Label(line[1]);
                figure.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD));
                HBox row = new HBox(Palette.GAP, name, gap, figure);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPrefWidth(440);
                figures.getChildren().add(row);
            }
        }

        Button no = new Button(yes == null ? "Close" : "Cancel");
        Kept.give(no.onActionProperty(), e -> closeQuitDialog());
        HBox buttons = new HBox(Palette.GAP, no);
        List<Button> actions = new ArrayList<>(List.of(no));
        buttons.setAlignment(Pos.CENTER_RIGHT);
        if (yes != null) {
            Button go = new Button(yesText);
            go.setStyle(Palette.words(Palette.SIZE_LABEL, "white")
                    + " -fx-background-color: " + Palette.ALERT_EDGE + ";");
            Kept.give(go.onActionProperty(), e -> {
                closeQuitDialog();
                yes.run();
            });
            buttons.getChildren().add(go);
            actions.add(go);
        }

        VBox card = new VBox(Palette.GAP, question, what);
        if (!figures.getChildren().isEmpty()) card.getChildren().add(figures);
        card.getChildren().add(buttons);
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        card.setStyle("-fx-padding: 18 20 16 20;" + Palette.block(Palette.PANEL, Palette.CONTROL_EDGE));
        VBox.setMargin(buttons, new javafx.geometry.Insets(8, 0, 0, 0));

        StackPane layer = new StackPane(card);
        layer.setStyle("-fx-background-color: rgba(5, 10, 15, 0.62);");
        Kept.give(layer.onMouseClickedProperty(), javafx.scene.input.MouseEvent::consume);
        openDialog(layer, actions);
    }

    /* =====================================================================
       EVERY TOOLTIP, DRESSED ONCE (0.7.20)

       Tooltips are made in some thirty places across the screens, each where
       it is needed. The stylesheet gives every one the same look (applyTheme's
       .tooltip); two things it cannot set are done here, on each tooltip as it
       is shown, by watching the window list:

         - A WIDTH TO WRAP AT, TIP_WIDTH, unless the tooltip set its own. A
           long tooltip ran across the panels on one line.
         - ESCAPE IS NOT ITS TO TAKE. A showing tooltip is a popup window,
           and a popup hides on Escape and CONSUMES it - in its owner window's
           dispatcher, before the scene's key filter ever sees the key. On the
           Build tab the pointer is nearly always over a card's tooltip, so
           Esc did nothing there while P opened the menu: Jerus's play-through,
           twice. With hideOnEscape off, Esc goes through to the filter, which
           opens the menu and puts the tooltips away (hideTooltips()).
       ===================================================================== */

    /** The width a tooltip's text wraps at, unless it asked for its own. */
    static final double TIP_WIDTH = 420;

    private void dressTooltips() {
        javafx.stage.Window.getWindows().addListener(
                (javafx.collections.ListChangeListener<javafx.stage.Window>) change -> {
            while (change.next()) {
                for (javafx.stage.Window w : change.getAddedSubList()) {
                    if (!(w instanceof Tooltip tip)) continue;
                    tip.setHideOnEscape(false);
                    tip.setWrapText(true);
                    if (tip.getMaxWidth() < 0) tip.setMaxWidth(TIP_WIDTH);   // USE_COMPUTED_SIZE: not set
                }
            }
        });
    }

    /** Every tooltip showing, put away - so one is not left hanging over the menu Esc opens. */
    static void hideTooltips() {
        for (javafx.stage.Window w : new ArrayList<>(javafx.stage.Window.getWindows())) {
            if (w instanceof Tooltip tip && tip.isShowing()) tip.hide();
        }
    }

    /* =====================================================================
       SETTINGS.

       Five toggles, the keys and a way back, and it had been three raw grey
       buttons since before the palette existed - which mattered less when it
       was buried behind a menu and matters now, because the menu at the foot
       of the rail is a click from here, from anywhere.
       ===================================================================== */
    void showSettingsMenu() {
        clearMenu("showSettingsMenu", () -> showSettingsMenu());
        VBox page = menuPage();

        Label title = pageTitle("SETTINGS");

        VBox column = new VBox(0);
        column.setAlignment(Pos.TOP_LEFT);
        column.setMaxWidth(Region.USE_PREF_SIZE);

        column.getChildren().add(statementHead("The window"));
        column.getChildren().add(toggleRow("Full screen", stage.isFullScreen(),
                "No title bar and no taskbar — F11 from anywhere, at any time.",
                this::toggleFullScreen));

        // The sound (SND1): a mute over everything and three volumes, kept with the game, each heard as it moves.
        column.getChildren().add(statementHead("Sound"));
        column.getChildren().add(toggleRow("Sound", !prefs.isSoundMuted(),
                "Off: the game is silent. On: the music and the effects play at the volumes below.",
                () -> {
                    prefs.setSoundMuted(!prefs.isSoundMuted());
                    prefs.save(game.getGameFiles());
                    sound.levels(prefs);
                    showSettingsMenu();
                }));
        column.getChildren().add(volumeRow("Volume", prefs.getSoundMaster(), "Everything the game plays.", prefs::setSoundMaster));
        column.getChildren().add(volumeRow("Music", prefs.getSoundMusic(), Sound.musicListed() ? "The music, a share of the volume above."
                : "The music, a share of the volume above. This version has none yet: it comes in a later one.", prefs::setSoundMusic));
        column.getChildren().add(volumeRow("Effects", prefs.getSoundEffects(),
                "A press, a building placed, a bond sold, a warning and a milestone, a share of the volume above.", prefs::setSoundEffects));

        column.getChildren().add(statementHead("The clock"));
        column.getChildren().add(toggleRow("Stop for anything important",
                prefs.isPauseOnEvents(),
                "Off: the clock runs until you stop it. On: it halts when the city "
                + "has something urgent to say - a bank failing, a family with "
                + "nowhere to sleep - and tells you what. Worth turning on when you "
                + "are crossing centuries at 10x and do not want to miss the month "
                + "it went wrong.",
                () -> {
                    prefs.setPauseOnEvents(!prefs.isPauseOnEvents());
                    prefs.save(game.getGameFiles());
                    showSettingsMenu();
                }));

        // The map (0.8.8, batch FR5): Haulage's trucks on the roads, at the near view alone; the next frame of an open map picks it up.
        column.getChildren().add(statementHead("The map"));
        column.getChildren().add(toggleRow("Trucks on the map",
                prefs.isTrucksOnMap(),
                "Haulage's trucks on the highways and the access roads, drawn at the "
                + "near view only: each one stands for a number of loads, which the "
                + "legend gives.",
                () -> {
                    prefs.setTrucksOnMap(!prefs.isTrucksOnMap());
                    prefs.save(game.getGameFiles());
                    showSettingsMenu();
                }));

        // The moneys' own reform (CUR1, Jerus 2026-12-13): on by default, kept with the city.
        column.getChildren().add(statementHead("The money"));
        column.getChildren().add(toggleRow("Moneys reform themselves",
                game.getMoneyReform().isOn(),
                "Every " + ham.citybuildersim.MoneyReform.EVERY_YEARS + " years from the founding, your money and "
                + "every nation's drop the zeros their prices have gained, all on the same date, so the "
                + "charts keep their size. Only the units change. Off: nothing happens by itself, and "
                + "your own reform button stays as it is either way. Kept with the city.",
                () -> { game.getMoneyReform().setOn(!game.getMoneyReform().isOn()); showSettingsMenu(); }));

        column.getChildren().add(statementHead("What the city prints"));
        column.getChildren().add(toggleRow("Graphs", game.isGraphsEnabled(),
                "The month-by-month charts under City History.",
                () -> { game.toggleGraphs(); showSettingsMenu(); }));
        column.getChildren().add(toggleRow("Reports", game.isReportsEnabled(),
                "The written month report in the console behind the window.",
                () -> { game.toggleReports(); showSettingsMenu(); }));
        column.getChildren().add(statementNote(
                "These two are kept with the city and travel in its save file. "
                + "Full screen, the sound and the map's trucks are kept with the game and are "
                + "the same for every city on this machine."));

        /*
         * THE WORLD THE NEXT CITY IS FOUNDED INTO was a block here until
         * 0.7.10: five chips and a note, the one setting on this screen that
         * did not take effect while you looked at it. It is chosen on the
         * founding screen now (FoundingScreen), with the city's name and its
         * money, which is the only moment it ever acted.
         */

        column.getChildren().add(statementHead("Keys"));
        column.getChildren().add(statementLine("Esc  ·  P", "the game menu (Esc first closes full-screen chart, inbox, page)"));
        column.getChildren().add(statementLine("F11", "the window's full screen on and off"));
        // ...and the four the list never carried (0.7.5): a shortcut nothing
        // announces is a shortcut for people who already know the game.
        column.getChildren().add(statementLine("Space", "the clock: run and pause"));
        column.getChildren().add(statementLine("\u2190  \u00b7  \u2192", "the speed, one rung a press"));
        column.getChildren().add(statementLine("Enter", "on the build tab: place every pending order on the page"));
        column.getChildren().add(statementLine("Backspace  \u00b7  Delete", "on the build tab: clear them"));

        Button back = new Button("Back");
        Kept.give(back.onActionProperty(), e -> showMainMenu());

        // Over the backdrop the panel scrolls itself; in a city the column scrolls in the page.
        page.getChildren().addAll(title, page == rootMenu ? scrolled(column) : column, back);
    }

    /* ----- the Credits page (CR1, 2026-11-09) ----- */

    /**
     * The Credits page: the data's, fonts', icons' and libraries' notices and licences in full,
     * each as Credits reads it from the jar (the game is sold, and those licences ask that the
     * credit reach the player). Drawn like Settings, and scrolled the same way: long legal texts, so
     * it must scroll in the Esc menu (the column in the page) and over the title backdrop (the panel
     * menuPage() makes scrolls itself, so the column is not wrapped a second time there).
     */
    private void showCreditsMenu() {
        clearMenu("showCreditsMenu", () -> showCreditsMenu());
        VBox page = menuPage();

        Label title = pageTitle("CREDITS");

        VBox column = new VBox(0);
        column.setAlignment(Pos.TOP_LEFT);
        column.setMaxWidth(Region.USE_PREF_SIZE);

        column.getChildren().add(statementNote(
                "The data the city's world is made from, the type it is set in, the icons it draws, the libraries and the Java runtime it uses, "
                + "and where their source code is. Their licences and notices are shown in full."));
        for (Credits.Section s : Credits.sections()) {
            column.getChildren().add(statementHead(s.title()));
            if (s.lead() != null) column.getChildren().add(statementNote(s.lead()));
            if (s.missing()) {
                column.getChildren().add(statementNote(Credits.missingNote(s)));
                continue;
            }
            // One label for each paragraph: a single label holding the whole file is slow to lay out.
            for (String paragraph : Credits.paragraphs(s.text())) {
                Label text = new Label(paragraph);
                text.setWrapText(true);
                text.setMaxWidth(STATEMENT - 16);
                text.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 12px; -fx-text-fill: "
                        + Palette.TEXT_MUTED + "; -fx-padding: 0 0 8 14;");
                column.getChildren().add(text);
            }
        }

        Button back = new Button("Back");
        Kept.give(back.onActionProperty(), e -> showMainMenu());

        // Over the backdrop the panel scrolls itself; in a city the column scrolls in the page.
        page.getChildren().addAll(title, page == rootMenu ? scrolled(column) : column, back);
    }

    /*
     * settledLevelAt() and worldChip() lived here until 0.7.10: the first is
     * a model figure and was WorldEconomy.settledLevelAt() until WN4, the second
     * the founding screen's (FoundingScreen.dollarChip() from WN1): WN4 took both with the dollar's chips.
     */

    /** How wide a volume's slider is on Settings (SND1). */
    static final double VOLUME_WIDTH = 220;

    /** A volume's step on its slider, in points of 0 to 100. */
    static final int VOLUME_STEP = 5;

    /**
     * A volume (SND1): its name, a slider from 0 to 100 in VOLUME_STEPs and the figure, what it is under them. A move is heard at once;
     * the prefs are written when the slider is let go (or moved by a key or a click on its track), and a click says the new level.
     */
    private VBox volumeRow(String label, int value, String what, java.util.function.IntConsumer set) {
        Label name = new Label(label);
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        javafx.scene.control.Slider bar = new javafx.scene.control.Slider(0, 100, value);
        bar.setBlockIncrement(VOLUME_STEP);
        bar.setMajorTickUnit(VOLUME_STEP);
        bar.setMinorTickCount(0);
        bar.setSnapToTicks(true);
        bar.setPrefWidth(VOLUME_WIDTH);
        bar.setMaxWidth(VOLUME_WIDTH);
        Label figure = new Label(value + "%");
        figure.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        figure.setMinWidth(44);
        figure.setAlignment(Pos.CENTER_RIGHT);
        bar.valueProperty().addListener((o, was, now) -> {
            int v = (int) Math.round(now.doubleValue() / VOLUME_STEP) * VOLUME_STEP;
            figure.setText(v + "%");
            set.accept(v);
            sound.levels(prefs);
            if (!bar.isValueChanging()) keepVolume();
        });
        bar.valueChangingProperty().addListener((o, was, now) -> { if (!now) keepVolume(); });

        HBox row = new HBox(Palette.GAP_LOOSE, name, gap, bar, figure);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(STATEMENT);
        row.setPrefWidth(STATEMENT);
        row.setStyle("-fx-padding: 4 0 2 0;");

        VBox box = new VBox(0, row, statementNote(what));
        box.setMaxWidth(STATEMENT);
        return box;
    }

    /** A volume let go: kept on disk, and a click at the new level. */
    private void keepVolume() {
        prefs.save(game.getGameFiles());
        sound.play(Sound.Effect.CLICK);
    }

    /**
     * A setting: what it is, what it does, and a switch that says which way
     * it is set without having to read the word next to it.
     */
    private VBox toggleRow(String label, boolean on, String what, Runnable flip) {

        Label name = new Label(label);
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        Button state = new Button(on ? "ON" : "OFF");
        state.setStyle(Palette.figure(Palette.SIZE_LABEL,
                    on ? "white" : Palette.TEXT_MUTED)
                + " -fx-background-color: "
                + (on ? Palette.CONFIRM : Palette.CONTROL) + ";"
                + " -fx-background-radius: " + Palette.RADIUS_TIGHT + ";"
                + " -fx-border-color: " + (on ? "transparent" : Palette.CONTROL_EDGE) + ";"
                + " -fx-border-radius: " + Palette.RADIUS_TIGHT + ";"
                + " -fx-min-width: 52; -fx-cursor: hand;");
        Kept.give(state.onActionProperty(), e -> flip.run());

        HBox row = new HBox(Palette.GAP_LOOSE, name, gap, state);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(STATEMENT);
        row.setPrefWidth(STATEMENT);
        row.setStyle("-fx-padding: 4 0 2 0;");

        VBox box = new VBox(0, row, statementNote(what));
        box.setMaxWidth(STATEMENT);
        return box;
    }

    /* =====================================================================
       THE MAIN SCREEN IS GONE, AND THAT IS THE POINT.

       showStartMenu() was seven buttons in a column - Buildings, Economy,
       Policy, Population, Next Month, Simulate, Back - plus whichever of four
       red banners applied. Every one of those seven is now somewhere it can be
       reached from ANY screen instead of only from this one: the first four are
       tabs on the rail down the left, the two time controls are the header's
       clock (since 0.7.21; they were round buttons at the bottom right), and
       Back was only ever a way to the game menu, which is Menu at the foot of
       the rail.

       The four banners moved further than that. They are Notices now - raised
       by the city once a month whether or not anybody is looking, kept after
       they are read, and kept greyed for two years after they are fixed. See
       Inbox, and the Letters tab of Alerts for what draws them.

       So there is no screen left to return to, and nothing calls this. A new
       or loaded city opens on Buildings, because it is the one screen where a
       player who does not yet know what to do can do something.
       ===================================================================== */


    /* =====================================================================
       ECONOMY IS GONE, AND IT SPLIT IN TWO.

       It was a column of seven buttons: Finance, Restructure, Debt Info, Sector
       Info, Government & National Accounts, The Bank, Trade & The World. Every
       one of those is now a place on the rail or a link on the screen that owns
       it, so this screen had become a list of shortcuts to the rail sitting
       three inches to its left.

       The split follows the line the game itself draws and the one Jerus asked
       for: GOVERNMENT ECONOMY is what the state takes and spends, SECTOR
       ECONOMY is what the businesses earn. Finance absorbed Restructure, Debt
       Info and the Bank, because they are the same subject - what the city owes
       and what money costs it.
       ===================================================================== */


    /* =====================================================================
       THE SCROLLER

       The scroll pane every screen sits in, and the one that remembers where
       the player was through a redraw. It reads the shell's current screen
       and scroller, so it is the shell's; its own section since 2026-09-18
       so the policy screen could leave without taking it.
       ===================================================================== */

    /** Room left under the end of every scrolled page: a margin, since nothing floats over the stage's foot (0.7.21; it was 90, the dome's 74 and a margin). */
    static final double PAGE_FOOT = 24;
    /** One bottom margin for every kept scrolling page; the dimensions follow PAGE_FOOT. */
    private static final javafx.geometry.Insets PAGE_FOOT_ROOM = new javafx.geometry.Insets(0, 0, PAGE_FOOT, 0);

    /** A left-aligned column inside a scroll pane, which these screens all want. */
    javafx.scene.control.ScrollPane scrolled(VBox column) {
        return scrolled(column, 150);
    }

    /**
     * @param chrome how much of the stage the screen has already spent above
     *               this scroller - a title alone is about 150; a title with a
     *               vitals bar and two strips pinned over it is a good deal
     *               more, and getting it wrong is a scrollbar that appears when
     *               there is nothing to scroll.
     */
    javafx.scene.control.ScrollPane scrolled(VBox column, double chrome) {
        return scrolled(column, chrome, false);
    }

    /**
     * The same, with the position kept from the bottom of the page instead of
     * as a fraction (fromBottom) - for a page that grows and shrinks ABOVE the
     * controls the player is using; see keptScrollerFromBottom.
     */
    javafx.scene.control.ScrollPane scrolled(VBox column, double chrome, boolean fromBottom) {
        // Kept (KP1): inside a kept draw the content box and the scroller are the ones the last draw made,
        // so the page keeps its place and what is bound to them is bound once; outside one both are new.
        VBox content = Kept.column(0);
        content.setAlignment(Pos.CENTER);
        /*
         * ROOM UNDER THE END OF THE PAGE (0.7.20). The end of a scrolled page
         * - the Middle School's Build button, the last row of plots, the foot
         * of the History chart - sat at the bottom edge of the stage where the
         * income dome was, and read as covered by it. The dome went in 0.7.21
         * (its figure was the header's TREASURY tile, and is the money
         * block's since 0.7.24), and PAGE_FOOT is a margin again.
         */
        Pieces.pad(content, PAGE_FOOT_ROOM);
        column.setMaxWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        content.getChildren().setAll(column);

        javafx.scene.control.ScrollPane scroll = Kept.drawing()
                ? keptScroller(innerScrollAt, currentScreen + ":body", content, fromBottom)
                : fromBottom
                ? keptScrollerFromBottom(currentScreen + ":body", content)
                : keptScroller(currentScreen + ":body", content);
        scroll.setFitToWidth(true);
        /*
         * AS TALL AS THE WINDOW ALLOWS, rather than 400px.
         *
         * 400 was set when this wrapped a policy screen of eight buttons. It
         * now wraps the People screen (until 0.7.27), the bank's books and the new Services
         * screen, and on a maximised window it was showing about half of each
         * inside a box with three hundred pixels of empty stage under it - so
         * the player scrolled a small window while a large one sat unused.
         *
         * The 150 is the title, the lead line and the padding above it; the
         * floor of 320 is for a window small enough that the arithmetic would
         * otherwise go negative.
         */
        // Bound once to the chrome it was given: a kept scroller is handed back each draw and must not pile a binding on a binding.
        if (!Double.valueOf(chrome).equals(scroll.getProperties().get(SCROLLED_CHROME))) {
            scroll.prefHeightProperty().bind(javafx.beans.binding.Bindings.max(
                    260, menuScroller.heightProperty().subtract(chrome)));
            scroll.getProperties().put(SCROLLED_CHROME, chrome);
        }
        scroll.setStyle("-fx-background-color:transparent;");
        return scroll;
    }

    /** The key in a scroller's properties for the chrome its height is bound to (scrolled()). */
    private static final String SCROLLED_CHROME = "scrolled.chrome";

    /* ---------------------------------------------------------------------
       WHAT THE HARNESS READS. BuildMenuCheck sits in the model package and
       cannot see BuildScreen, so the three card methods it checks are still
       answered here, by forwarding - and since 0.7.24 the Build tab's own
       pages, the page it opens on and the strip after it, so the harness can
       hold the window to the model's list (BuildAdvice.categories()).
       --------------------------------------------------------------------- */

    public List<String> whatItDoes(BuildingsTemplate t) { return buildScreen.whatItDoes(t); }
    public List<String> whatCareItGives(BuildingsTemplate t) { return buildScreen.whatCareItGives(t); }
    public String jobLabel(JobType job) { return buildScreen.jobLabel(job); }

    /** Build's pages as the window names them: where it opens (BuildScreen.BUILD_HOME), then the strip's categories in order. */
    public List<String> buildPages() {
        List<String> pages = new ArrayList<>();
        pages.add(BuildScreen.BUILD_HOME);
        for (BuildScreen.BuildCategory c : BuildScreen.buildCategories()) pages.add(c.name());
        return pages;
    }

    /** The page Build opens on in this window now: the Overview, until the player opens a category (0.7.24). */
    public String buildOpensOn() { return buildScreen.buildCategory; }


    /* =====================================================================
       SIMULATE MULTIPLE MONTHS

       The terminal version asked "How many months?" and read the answer from
       getInput(), which is stubbed to return 0 - so the loop never ran. This is
       the same increment-button pattern the build and debt screens use.
       ===================================================================== */

    private void showSimulateMonthsMenu() {
        if (replayOn()) return;     // (TR1) a replay runs no months
        clearMenu("showSimulateMonthsMenu", () -> showSimulateMonthsMenu());

        final int[] months = {0};

        Label title = new Label("SIMULATE MULTIPLE MONTHS");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10;");

        Label info = new Label("Month " + game.getMonth()
                + " | Cash: " + money(game.getCash()));

        Label totalLabel = new Label("Months to simulate: 0");
        totalLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label note = new Label("Reports and graphs are muted while fast-forwarding.");
        note.setStyle("-fx-font-size: 11px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");

        javafx.scene.layout.FlowPane grid = new javafx.scene.layout.FlowPane(10, 10);
        grid.setAlignment(Pos.CENTER);
        grid.setPrefWrapLength(320);

        int[] increments = {1, 5, 10, 25, 50, 100};
        for (int amount : increments) {
            final int step = amount;
            Button button = new Button("+" + amount);
            button.setPrefWidth(60);
            Kept.give(button.onActionProperty(), e -> {
                months[0] += step;
                totalLabel.setText("Months to simulate: " + months[0]);
            });
            grid.getChildren().add(button);
        }

        Button reset = new Button("Reset");
        Kept.give(reset.onActionProperty(), e -> {
            months[0] = 0;
            totalLabel.setText("Months to simulate: 0");
        });

        Button run = new Button("Run");
        run.setStyle("-fx-background-color: " + Palette.CONFIRM + "; -fx-text-fill: white;");
        Kept.give(run.onActionProperty(), e -> {
            if (months[0] > 0) {
                int completed = game.simulateMonths(months[0]);
                showSimulateResultMenu(months[0], completed);
            }
        });

        Button back = new Button("Cancel");
        Kept.give(back.onActionProperty(), e -> openCity());

        rootMenu.getChildren().addAll(title, info, totalLabel, grid, note, reset, run, back);
    }

    /**
     * What happened while the player was not watching.
     *
     * Fast-forwarding is how this game is actually played, and this screen used
     * to say "100 of 100 months simulated" and nothing else. Anything that
     * reports itself and then expires - the demolition log keeps entries for
     * two years - could happen and vanish entirely inside one skip, which is
     * exactly how a demolition went unnoticed through several test runs.
     *
     * Ordered worst-first: what went wrong, then what changed, then the detail.
     */
    private void showSimulateResultMenu(int requested, int completed) {
        clearMenu("showSimulateResultMenu", () -> showSimulateResultMenu(requested, completed));

        TimeSkipReport skip = game.getSkipReport();

        Label title = new Label("SIMULATION COMPLETE");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10;");

        Label result = new Label(String.format("Month %,d to %,d  -  %d month%s",
                skip.getStartMonth(), game.getMonth(),
                completed, completed == 1 ? "" : "s"));
        result.setStyle("-fx-font-size: 14px;");

        VBox column = new VBox(0);

        /*
         * If the simulation itself broke, say so first and say where to look.
         *
         * Before this the window simply stopped responding partway through a
         * skip: the exception reached the FX thread's default handler and a
         * stderr that does not exist in a packaged build, so the player got a
         * month counter that stopped and no explanation at all.
         */
        String failure = game.takeSkipFailure();
        if (failure != null) {
            VBox problem = reportSection("SOMETHING WENT WRONG");
            for (String line : failure.split("\n")) {
                Label item = monoLabel("  " + line);
                item.setWrapText(true);
                item.setMaxWidth(Double.MAX_VALUE);
                item.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: " + Palette.BAD + ";");
                problem.getChildren().add(item);
            }
            Label advice = monoLabel("  The months that did run are real. "
                    + "You can save by hand or reload the earlier autosave.");
            advice.setWrapText(true);
            advice.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
            problem.getChildren().add(advice);
            column.getChildren().add(problem);
        }

        /* ---------------------------- headlines ---------------------------- */
        VBox headlines = reportSection("WHAT HAPPENED");

        for (String line : skip.getHeadlines()) {

            // The only cheerful headline is the "nothing went wrong" one, which
            // is the single line the list contains when it contains nothing else.
            boolean good = line.startsWith("Nothing went wrong");

            Label item = monoLabel("  " + line);
            item.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: "
                    + (good ? Palette.GOOD : Palette.BAD) + ";");
            headlines.getChildren().add(item);
        }
        column.getChildren().add(headlines);

        /* ------------------------------ deltas ------------------------------ */
        VBox changes = reportSection("THE CITY");
        addSkipLine(changes, "Population", skip.getStartPopulation(), skip.getEndPopulation(),
                skip.getPopulationChange(), false);
        addSkipLine(changes, "Cash", skip.getStartCash(), skip.getEndCash(),
                skip.getCashChange(), true);
        changes.getChildren().add(monoLabel(String.format("%-20s%+,.1f a month",
                "", skip.getCashPerMonth())));

        // Only when there was something to grow FROM. A city that went 0 -> 192
        // has no meaningful rate, and printing "+0.0% a year" beside "+192"
        // reads like a contradiction rather than a division guard.
        if (skip.getStartPopulation() > 0 && skip.getPopulationChange() != 0) {
            changes.getChildren().add(monoLabel(String.format("%-20s%+.1f%% a year",
                    "Growth", skip.getPopulationGrowthRate() * 100)));
        }
        column.getChildren().add(changes);

        VBox econ = reportSection("ECONOMY");
        addChangeLine(econ, "Monthly GDP", skip.getMonthlyGdpChange(), true, true);
        addChangeLine(econ, "Jobs", skip.getJobsChange(), false, true);
        addChangeLine(econ, "Housing", skip.getHousingChange(), false, true);

        // Debt is the one place where up is bad. Negating the VALUE to get the
        // colour right would print "-$48,074" on a city whose debt rose by
        // exactly that much, so the sign stays honest and only the colour flips.
        addChangeLine(econ, "City debt", skip.getCityDebtChange(), true, false);
        addChangeLine(econ, "Business debt", skip.getBusinessDebtChange(), true, false);

        // What the central bank advanced the treasury over the skip (0.7.15): a
        // skip runs through an empty treasury on its advances, as play does.
        if (skip.getAdvancedDuringSkip() > 0 || skip.getAdvancesOwedAtEnd() > 0) {
            Label adv = monoLabel(String.format("%-20s%s advanced, %s owed at the end",
                    "Central bank", money(skip.getAdvancedDuringSkip()), money(skip.getAdvancesOwedAtEnd())));
            adv.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: " + Palette.WARN + ";");
            econ.getChildren().add(adv);
        }

        if (skip.getWriteOffsDuringSkip() > 0) {
            // Firms default a slice at a time since 0.7.8, so there is a
            // figure most skips; amber only when it was more than a sound
            // book loses (TimeSkipReport.defaultsWereNews()).
            Label wo = monoLabel(String.format("%-20s%s written off by lenders",
                    "Defaults", money(skip.getWriteOffsDuringSkip())));
            wo.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: "
                    + (skip.defaultsWereNews() ? Palette.WARN : Palette.TEXT_MUTED) + ";");
            econ.getChildren().add(wo);
        }
        column.getChildren().add(econ);

        /* ------------------------------- land ------------------------------- */
        VBox land = reportSection("LAND",
                String.format("%-20s%s%s", "Bought", skip.getLandBlocksBought() < 0 ? "-" : "+",
                        LandManager.areaWords(Math.abs(skip.getLandBlocksBought()) * LandManager.BLOCK_SQ_FT)),
                String.format("%-20s%.1f%% used at the end",
                        "Utilisation", skip.getEndLandUtilisation() * 100));
        column.getChildren().add(land);

        /* ----------------------------- buildings ----------------------------- */
        java.util.List<TimeSkipReport.BuildingChange> built = skip.getBuildingChanges();

        VBox buildings = reportSection("BUILDINGS");
        if (built.isEmpty()) {
            buildings.getChildren().add(monoLabel("  nothing was built or lost"));
        } else {
            for (TimeSkipReport.BuildingChange change : built) {
                Label line = monoLabel(String.format("  %+d  %s", change.change, change.name));
                line.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: "
                        + (change.isGain() ? Palette.GOOD : Palette.BAD) + ";");
                buildings.getChildren().add(line);
            }
        }
        column.getChildren().add(buildings);

        /* ---------------------------- demolitions ---------------------------- */
        // Pulled from the log rather than the snapshots, because only the log
        // knows WHEN each one happened - and a hundred-month skip is long enough
        // that they would otherwise have aged off the side panel unseen.
        java.util.List<DemolitionLog.Entry> lost = new java.util.ArrayList<>();
        for (DemolitionLog.Entry entry : game.getDemolitionLog().all()) {
            if (entry.month > skip.getStartMonth()) {
                lost.add(entry);
            }
        }

        if (!lost.isEmpty()) {
            VBox demolished = reportSection("DEMOLISHED DURING THE SKIP");
            for (DemolitionLog.Entry entry : lost) {
                Label line = monoLabel(String.format("  month %,d: %,d x %s (%s)",
                        entry.month, entry.quantity, entry.building, entry.sector));
                line.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: " + Palette.BAD + ";");
                demolished.getChildren().add(line);
            }
            demolished.getChildren().add(monoLabel(
                    "  their owners could not afford to keep them, or the city pulled them down"));
            column.getChildren().add(demolished);
        }

        /* ------------------------------ health ------------------------------ */
        /*
         * An epidemic lasts three or four months and then decays to nothing, so
         * a city that lost a quarter of its output to one in the middle of a
         * twenty-month skip looks identical at both ends to a city that was well
         * throughout. That is the same argument the power and water samples were
         * added for, and a sharper case of it - a brownout at least tends to
         * persist long enough to still be there when the skip stops.
         */
        if (skip.getOutbreaks() > 0 || skip.getMonthsSick() > 0
                || skip.getPeakUnburied() > 0) {

            VBox illness = reportSection("HEALTH DURING THE SKIP");

            if (skip.getOutbreaks() > 0) {
                Label epidemic = monoLabel(String.format(
                        "%-20s%d, running for %d months in total",
                        "Outbreaks", skip.getOutbreaks(), skip.getMonthsInOutbreak()));
                epidemic.setStyle("-fx-font-family: " + Palette.mono() + ";"
                        + " -fx-font-weight: bold; -fx-text-fill: " + Palette.BAD + ";");
                illness.getChildren().add(epidemic);
            } else {
                illness.getChildren().add(monoLabel(
                        String.format("%-20s%s", "Outbreaks", "none")));
            }

            illness.getChildren().add(monoLabel(String.format(
                    "%-20s%.0f%% of the workforce, in the worst month",
                    "Worst absence", (1 - skip.getWorstWorkRatio()) * 100)));
            illness.getChildren().add(monoLabel(String.format(
                    "%-20s%d of %d", "Months below full", skip.getMonthsSick(),
                    skip.getCompleted())));

            if (skip.getPeakUnburied() > 0) {
                Label dead = monoLabel(String.format(
                        "%-20s%,.0f at its worst - build a cemetery or a crematorium",
                        "Left unburied", skip.getPeakUnburied()));
                dead.setStyle("-fx-font-family: " + Palette.mono() + ";"
                        + " -fx-font-weight: bold; -fx-text-fill: " + Palette.BAD + ";");
                illness.getChildren().add(dead);
            }
            column.getChildren().add(illness);
        }

        /* ---------------------------- households ---------------------------- */
        column.getChildren().add(reportSection("HOUSEHOLDS",
                String.format("%-20s%.1f%% of take-home", "Rent",
                        skip.getEndRentBurden() * 100),
                String.format("%-20s%.1f%%  (was %.1f%%)", "Saving rate",
                        skip.getEndSavingRate() * 100, skip.getStartSavingRate() * 100)));

        VBox content = new VBox(0);
        content.setAlignment(Pos.CENTER);
        column.setAlignment(Pos.TOP_LEFT);
        column.setMaxWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        content.getChildren().add(column);

        javafx.scene.control.ScrollPane scroll = keptScroller("showSimulateResultMenu", content);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(520);
        scroll.setStyle("-fx-background-color:transparent;");

        Button again = new Button("Simulate more");
        Kept.give(again.onActionProperty(), e -> showSimulateMonthsMenu());

        Button done = new Button("Done");
        Kept.give(done.onActionProperty(), e -> openCity());

        rootMenu.getChildren().addAll(title, result, scroll, again, done);
    }

    /** "Population  192 -> 664  (+472)", coloured by direction. */
    private void addSkipLine(VBox section, String label,
                             double start, double end, double change, boolean isMoney) {

        String text = isMoney
                ? String.format("%-20s%s -> %s", label, money(start), money(end))
                : String.format("%-20s%,.0f -> %,.0f", label, start, end);

        section.getChildren().add(monoLabel(text));
        addChangeLine(section, "", change, isMoney, true);
    }

    /**
     * A signed change, coloured by whether it is good news.
     *
     * The sign always tells the truth about the direction; `higherIsBetter`
     * only decides the colour. Debt is the case that forces the distinction -
     * more of it is worse, but a line reading "-$48,074" on a city whose debt
     * went UP by that much is simply a lie in service of a colour.
     */
    private void addChangeLine(VBox section, String label, double change,
                               boolean isMoney, boolean higherIsBetter) {

        // Suppress arithmetic noise in counts. Small money changes keep their precision.
        if (!isMoney && Math.abs(change) < .005) {
            change = 0;
        }

        String value = isMoney
                ? (change >= 0 ? "+" : "\u2212") + money(Math.abs(change))
                : String.format("%+,.0f", change);

        boolean good = higherIsBetter ? change > 0 : change < 0;
        boolean bad = higherIsBetter ? change < 0 : change > 0;

        Label line = monoLabel(String.format("%-20s%s", label, value));
        line.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: "
                + (bad ? Palette.BAD : good ? Palette.GOOD : Palette.TEXT_MUTED) + ";");
        section.getChildren().add(line);
    }

    /** Shared scaffolding for the sector report screens - of which none is left: Household money, the last, became a page of its own in 0.7.27, and nothing calls this now. */
    void showSectorReport(String title, VBox column, Runnable back) {
        showSectorReport(title, column, back, null);
    }

    /**
     * @param extra an optional button shown above Back, for screens that lead
     *              somewhere else - e.g. the industrial report linking to its
     *              financial statements. rootMenu is a VBox, so the buttons
     *              stack, which matches every other menu in the game.
     */
    void showSectorReport(String title, VBox column, Runnable back, Button extra) {
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 10;");

        column.setAlignment(Pos.TOP_LEFT);
        column.setMaxWidth(javafx.scene.layout.Region.USE_PREF_SIZE);

        VBox content = new VBox(0);
        content.setAlignment(Pos.CENTER);
        content.getChildren().add(column);

        javafx.scene.control.ScrollPane scrollPane =
                keptScroller(currentScreen + ":report", content);
        scrollPane.setFitToWidth(true);
        /*
         * AS TALL AS THE WINDOW ALLOWS, for the reason scrolled() gives: 500
         * was set against a smaller window and now leaves a strip of empty
         * stage under every report while the report itself is scrolled in a
         * box. The 150 is the heading and the Back button; the floor of 320 is
         * for a window small enough that the arithmetic would go negative.
         *
         * KEYED TO THE SCREEN, not to the literal "showSectorReport". Fifteen
         * screens come through here and they were sharing one remembered
         * position, so leaving one of them half way down and opening another
         * put the second one half way down too.
         */
        scrollPane.prefHeightProperty().bind(javafx.beans.binding.Bindings.max(
                320, menuScroller.heightProperty().subtract(150)));
        scrollPane.setStyle("-fx-background-color:transparent;");

        /*
         * AND, IF SOMETHING ASKED TO BE SEEN, put it in view once.
         *
         * A screen that opens a panel below the fold has opened it where the
         * player cannot see it, and the click reads as having done nothing.
         *
         * TWO NODES, NOT ONE. What wants revealing is usually a stretch - the
         * grid you clicked and the panel that opened under it - and the two
         * ends want different things. The top wants to sit at the top of the
         * view; the bottom just has to be ON screen. When both fit, the top
         * wins and the panel lands underneath it; when they do not, the bottom
         * wins, because the bottom of a statement is its total and the top of a
         * grid is a row of column headings.
         *
         * ONE-SHOT on purpose: it fires on the click that opened the panel and
         * not on the monthly redraw, so advancing time does not yank a screen
         * the player has scrolled somewhere deliberately.
         */
        if (peopleScreen.revealTop != null) {
            javafx.scene.Node first = peopleScreen.revealTop;
            javafx.scene.Node last = peopleScreen.revealBottom == null ? peopleScreen.revealTop : peopleScreen.revealBottom;
            peopleScreen.revealTop = null;
            peopleScreen.revealBottom = null;
            javafx.application.Platform.runLater(() -> {
                scrollPane.applyCss();
                scrollPane.layout();
                double tall = content.getBoundsInLocal().getHeight();
                double view = scrollPane.getViewportBounds().getHeight();
                if (tall <= view) return;
                double topY = Pieces.scrollY(content, first, 0) - 8;
                double botY = Pieces.scrollY(content, last, last.getBoundsInLocal().getHeight()) + 8;
                double want = Math.max(topY, botY - view);
                scrollPane.setVvalue(Math.max(0, Math.min(1, want / (tall - view))));
            });
        }

        Button backButton = new Button("Back");
        Kept.give(backButton.onActionProperty(), e -> back.run());

        rootMenu.getChildren().addAll(heading, scrollPane);
        if (extra != null) {
            rootMenu.getChildren().add(extra);
        }
        rootMenu.getChildren().add(backButton);
    }


    /* =====================================================================
       THE FRAME FOLDS AWAY (0.7.24)

       Jerus chose "B: panels fold away", for every screen. On the 0.7.23
       walkthrough the three fixed things round every page - the City
       overview at the left, Under construction at the right and NEXT DUE
       along the foot - left the page about 55% of the window. Now:

         THE CITY OVERVIEW WAS A DRAWER until UX3: the header's chip, "Needs
           you" and the count NEEDS YOU lists, opened the panel over the left
           of the stage. The chip and the drawer went with the alert row
           (AlertRow): what bites is its marks, and the sidebar of needs is
           UX4's, which takes the panel's rows (SummaryScreen, drawn by no
           window meanwhile).
         UNDER CONSTRUCTION IS A TAB, 44 px down the stage's right edge: a
           crane, the count of sites (the panel's own "N site(s)"), and the
           words down it. A click opens the panel as it was, over the stage;
           its "Open ›" still goes to the construction page. Open or folded
           is kept (GamePrefs.isConstructionOpen()), folded by default.
         NEXT DUE is a card at the top of the Finances hub
           (FinancesScreen.nextDueCard(); beside the hub's ladder since
           0.7.32), and its red maturity a NEEDS YOU row, FALLS DUE.

       The stage gains the width: at 1,389 px it was about 743 px wide and is
       about 1,269 now, with the tab closed.
       ===================================================================== */

    /** The borrow ticket opened over the map (UX15; BorrowTicket): the one method a console's Borrow calls, and Finances' "Quick borrow". */
    public void openBorrowTicket() {
        if (frame != null) frame.ticket.open();
    }

    /** Finances' Borrow, At home, opened on a whole ask taken (UX16): Build's funding page's "More ways to borrow", the gap filled in as a bond's sale that raises it. `epoch` is the money the gap was worked out in. */
    public void openBorrowFor(ham.citybuildersim.Borrowing.Ask ask, int epoch) {
        financesScreen.borrowScreen.askFor(ask, epoch);
        financesScreen.open("Borrow", "At home", null);
    }

    /**
     * The toasts stand over what lies at the stage's foot, `tall` pixels of it: the borrow ticket while it is out, the bottom console
     * where it reaches their corner (UXE1); nothing for none.
     */
    void toastsOver(double tall) {
        if (toastStack == null) return;
        // A lift, not a margin (UXE1): set from inside a layout pass (BottomConsole.lay()), a margin's request for the stage's layout
        // stopped at its parent, laying out too, and the toasts stood where they were until something else asked (UiSteadyCheck's
        // 005-build-overview); asked again after the pass, the stage laid out all it holds once more, an open console card with it
        // (ConsoleBench's bill card). A translation is drawn in the same pulse and lays nothing out.
        if (toastStack.getTranslateY() != -tall) toastStack.setTranslateY(-tall);
    }

    /** How far over the stage's foot the toasts stand lifted (BorrowBench, ToastRoom). */
    double toastsLifted() {
        return toastStack == null ? 0 : -toastStack.getTranslateY();
    }

    /** The construction panel and its tab, shown as the player left them - and none of it on the menus - and the frame. */
    private void placeFrame() {
        if (frame == null) return;
        boolean inCity = !isGameMenu(currentScreen);
        boolean open = prefs != null && prefs.isConstructionOpen();
        showIf(constructionPanel, inCity && open);
        refreshConstructionTab(inCity, open);
        // ...and the frame for the screen on show (UX2): the sheet as the panel, wide, or away, the map under it, the alert row over it.
        frame.place();
        hearTheMonth();     // (SND1) the month's news from the alert row just laid: once a month, nothing read in a silent window
    }

    /** Whether the page on show is drawn in its narrow form, in the panel beside the map (UX10; Frame.inPanel()); a window with no frame, a bench's, draws the form its bench asks for. */
    boolean narrowNow() { return frame == null ? benchNarrow : frame.inPanel(); }

    /**
     * What a held arrow or a second click on the same node means now, as one reading the input fence compares (InputFence, TOUR2):
     * where it reads differently, the arrow's repeats, or the second click, act on nothing. Enter, Esc and Space never need it (the
     * fence holds their repeats), nor a second click on a node the first one showed (the fence holds that too); what is left is a
     * button that stays where it was while the window changes round it - the tutorial's Next from card to card, a rail button whose
     * page opened - and Right, which steps the cards, then the clock's speed off the menus. So its parts are a dialog, the tutorial,
     * the screen and whether a city is open.
     */
    Object inputMeaning() {
        return String.join("|", String.valueOf(quitDialog != null), tour.inputMeaning(), String.valueOf(currentScreen), String.valueOf(cityOpen), String.valueOf(pausedCity != null));
    }

    /** The form a window with no frame draws its pages in (KeptBench). */
    boolean benchNarrow;

    /**
     * The building chip, empty: the construction panel's door in the strip (UX2; the panel's fold on the stage's right
     * edge, 44 wide, until then), its parts in a row (refreshConstructionTab()).
     *
     * MADE ONCE, WITH ITS WIDTHS AND ITS ALIGNMENT: they were set again at every redraw along with the children
     * (UP7), and a box that holds still has nothing to set. Its look, which follows the panel and the pointer,
     * is the draw's.
     */
    static HBox constructionTabBox() {
        HBox box = new HBox(6);
        box.setMinWidth(Region.USE_PREF_SIZE);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /**
     * The tab the construction panel folds to, drawn kept (UP7; tabPool): a crane, how many sites, and the words
     * down it. The labels, the icon and the rotated words are the ones the last draw made, with this month's
     * count set on them, and the one tooltip is the tab's own with its text set.
     *
     * WHY. placeFrame() calls it at every redraw, so every month made all of them and a Tooltip new, and
     * installed the tooltip on the tab again over the last month's. The tab's look is chosen from the pointer
     * where it is drawn (Kept's rule since KP2): a pointer that has not moved stays over the tab but sends no
     * mouse-entered, and a style set back to rest at the draw would lose the look the pointer gives it.
     */
    void refreshConstructionTab(boolean inCity, boolean open) {
        if (tabPool.holds()) dropFocusIn(constructionTab);
        Kept.draw(tabPool, () -> drawConstructionTab(inCity, open));
    }

    /** The least width of the Building chip's months, "\u00b7 99 mo" at 11 px mono, so a month that changes a digit moves nothing at the strip's right. */
    static final double MONTHS_LEAST = 52;

    private void drawConstructionTab(boolean inCity, boolean open) {
        showIf(constructionTab, inCity);
        // A chip in the strip since UX2 (the stage's right-edge tab, 44 wide, until then): lit while the panel is open.
        String rest = "-fx-padding: 4 9 4 8; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-cursor: hand; -fx-background-color: ";
        constructionTab.setStyle(rest + (open || constructionTab.isHover() ? Palette.RAISED : Palette.CONTROL) + ";");
        Kept.give(constructionTab.onMouseEnteredProperty(), e -> constructionTab.setStyle(rest + Palette.RAISED + ";"));
        Kept.give(constructionTab.onMouseExitedProperty(), e -> constructionTab.setStyle(rest + (open ? Palette.RAISED : Palette.CONTROL) + ";"));

        Label words = Kept.label("Building");
        words.setStyle(Fonts.sansSemiBold() + " -fx-font-size: 12px; -fx-text-fill: " + Palette.TEXT + ";");
        words.setMinWidth(Region.USE_PREF_SIZE);

        // The panel's own count: the kinds of building on site ("N site(s)").
        int sites = game.getBuildingManager().getUnderConstruction();
        Label count = Kept.label(String.valueOf(sites));
        count.setStyle(Fonts.monoSemiBold() + " -fx-font-size: 11px; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + (sites > 0 ? Palette.BUILDING : Palette.TEXT_SPENT) + ";"
                + " -fx-background-radius: 9; -fx-padding: 0 5 0 5;");
        count.setMinSize(20, 18);
        count.setAlignment(Pos.CENTER);

        // ...and the queue in months beside it, "· 14 mo" (UX23): the model's months queued at home, which Construction's own QUEUE reads too; nothing queued, nothing said.
        String queued = ConstructionScreen.queueWords(game);
        List<javafx.scene.Node> chipKids = new ArrayList<>(List.of(Pieces.icon(Icons.CRANE, Palette.BUILDING, 16), words, count));
        if (!queued.isEmpty()) {
            Label months = Kept.label("· " + queued);
            months.setStyle(Fonts.monoSemiBold() + " -fx-font-size: 11px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
            // A month changes the figure's digits, and the strip's right end must not move with them (UX23): its least width is that of "\u00b7 99 mo" in this face.
            months.setMinWidth(MONTHS_LEAST);
            chipKids.add(months);
        }
        Kept.set(constructionTab.getChildren(), chipKids);
        Kept.tip(constructionTab, sites == 0 ? "Under construction: nothing on site. Click to " + (open ? "fold the panel." : "open the panel.")
                : "Under construction: " + sites + " site" + (sites == 1 ? "" : "s") + ". Click to "
                        + (open ? "fold the panel." : "open the panel."), 300);
        Kept.give(constructionTab.onMouseClickedProperty(), e -> {
            if (prefs == null) return;
            prefs.setConstructionOpen(!prefs.isConstructionOpen());
            prefs.save(game.getGameFiles());
            placeFrame();
        });
    }

    /* =====================================================================
       CONSTRUCTION PANEL

       Ports the terminal build's per-stack construction readout - the
       "0/1 Coal Power Plant(s) finished construction. 177 month(s)." line - into
       a panel that's visible from every screen - since 0.7.24 behind a tab
       on the stage's right edge, open or folded as the player left it (THE
       FRAME FOLDS AWAY).

       It also surfaces something that was previously invisible: how the
       builders' output is divided between sites. It was divided evenly between
       *sites* (stacks), so every extra building type you queued slowed down
       everything already in progress; since 0.7.17 what the sites are left
       after the repairs goes to each building by the crew it can use
       (BuildingManager, EVERY BUILDING GETS THE CREW IT CAN USE), and since
       0.7.20 each site's months are the wait the quote reads
       (Game.onSiteMonths()), "at today's queue". The "N site(s), M
       building(s)" line and each site's months make that legible.
       ===================================================================== */

    /**
     * The construction panel, drawn kept (UP2): the nodes the last draw made, with this month's sites set
     * on them (sitesPool). Each part is a scope of its own - the head, the output line, a site keyed by the
     * building it shows, the logs - so a site that finishes takes its own nodes with it.
     */
    void refreshConstructionPanel() {
        Kept.Places places = Kept.Places.within(constructionPanel);
        if (sitesPool.holds()) dropFocusIn(constructionPanel);
        Kept.draw(sitesPool, this::drawConstructionPanel);
        places.hold(constructionPanel.getScene());
    }

    private void drawConstructionPanel() {
        List<javafx.scene.Node> into = new ArrayList<>();

        into.add(Kept.scope("head", this::constructionHead));
        constructionBody(into, game.getBuildingManager());
        Kept.set(constructionPanel.getChildren(), into);
    }

    private HBox constructionHead() {
        // The label is handed its swatch where it is made: a kept one is not stripped of it and given it back.
        Label header = Kept.label("UNDER CONSTRUCTION", areaSwatch(Palette.BUILDING, 8));
        header.setGraphicTextGap(8);
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;"
                + " -fx-text-fill: " + Palette.TEXT_HEAD + "; -fx-padding: 0 0 4 2;");
        /*
         * OPEN, TO THE CONSTRUCTION PAGE (0.7.22): the panel keeps its summary,
         * and the page behind it has every site's order, crews, time and
         * money, and the player's hand on them (ConstructionScreen).
         */
        Label open = Kept.label("Open ›");
        open.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand; -fx-padding: 0 2 4 0;");
        Kept.give(open.onMouseClickedProperty(), e -> constructionScreen.show());
        Region headGap = Kept.region();
        HBox.setHgrow(headGap, Priority.ALWAYS);
        HBox headRow = Kept.row(4, header, headGap, open);
        headRow.setAlignment(Pos.CENTER_LEFT);
        headRow.setMaxWidth(PANEL_TEXT + 8);
        return headRow;
    }

    /** ...and what is under the head: the output, the sites or the idle line, the logs. */
    private void constructionBody(List<javafx.scene.Node> into, BuildingManager buildingManager) {
        List<BuildingsStacks> sites = buildingManager.getStacksUnderConstruction();

        int output = game.getConstructionOutput();
        int siteCount = buildingManager.getUnderConstruction();
        // What the sites are left after the repairs, shared by the crew each
        // building can use (0.7.17): each site's own share, which a site owed
        // less than its crews could do is capped at. See BuildingManager,
        // EVERY BUILDING GETS THE CREW IT CAN USE.
        int forSites = game.getBuildingOutput();
        long buildingsOnSite = 0;
        for (BuildingsStacks s : sites) buildingsOnSite += s.getUnderConstruction();

        // ...and the crews kept on, when the builders have laid some off
        // (sectors.Construction, THE CREWS THE WORK NEEDS).
        ham.citybuildersim.sectors.Construction builders = game.getSectors().construction();
        long postsStanding = builders.getPostsStanding(), postsKept = builders.getPostsOffered();
        Label capacity = Kept.scope("capacity", () -> monoLabel("Output: " + formatter.format(output) + " pts/mo"
                + (postsStanding > 0 && postsKept < postsStanding
                        ? " (crews kept on: " + formatter.format(postsKept) + " of " + formatter.format(postsStanding) + " posts)"
                        : "")));
        capacity.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
        // Wrapped, not cut (0.7.20): the panel is narrower than these lines.
        capacity.setWrapText(true);
        capacity.setMaxWidth(PANEL_TEXT);
        // Its full height, or the panel squeezes it back to one cut line once
        // the build log below needs the room (0.7.20, seen on the PC at month 5).
        capacity.setMinHeight(Region.USE_PREF_SIZE);
        into.add(capacity);

        if (sites.isEmpty()) {
            ConstructionControl idleHand = buildingManager.getControl();
            boolean handOnIt = !idleHand.demolitions().isEmpty() || !idleHand.shells().isEmpty();
            Label idle = Kept.scope("idle", () -> {
                Label l = Kept.label(handOnIt
                        ? String.format("Nothing being built. %d demolition(s) on site, %d shell(s) stopped.",
                                idleHand.demolitions().size(), idleHand.shells().size())
                        : "Nothing being built.");
                l.setWrapText(true);
                l.setMaxWidth(PANEL_TEXT);
                l.setStyle("-fx-text-fill: " + Palette.TEXT_FAINT + "; -fx-padding: 8 0 0 0;");
                if (handOnIt) {
                    l.setStyle(l.getStyle() + " -fx-cursor: hand;");
                    Kept.give(l.onMouseClickedProperty(), e -> constructionScreen.show());
                }
                return l;
            });
            into.add(idle);
            addBuildLog(into);
            addDemolitionLog(into);
            return;
        }

        final long sitesOnShow = siteCount, onSite = buildingsOnSite;
        Label split = Kept.scope("split", () -> monoLabel(sitesOnShow + " site(s), " + formatter.format(onSite)
                + " building(s): " + formatter.format(forSites) + " after repairs, crews by what each building can use"));
        split.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
        split.setWrapText(true);
        split.setMaxWidth(PANEL_TEXT);
        split.setMinHeight(Region.USE_PREF_SIZE);
        into.add(split);

        // The sites, their hand and their scroller: a scope, so the idle line and this do not trade nodes.
        Kept.scope("sites", () -> constructionSites(into, buildingManager, sites, forSites));
        addBuildLog(into);
        addDemolitionLog(into);
    }

    private void constructionSites(List<javafx.scene.Node> into, BuildingManager buildingManager,
                                   List<BuildingsStacks> sites, int forSites) {
        VBox list = Kept.column(12);
        list.setStyle("-fx-padding: 10 0 0 0;");

        // This month's crews, site by site, as the month will apply them (0.7.22): the month's plan as the advance takes it, the city's
        // crews and the foreign contractor's (Game.sitesPlan(), ASH1), for each site's standing and months left (Game.siteLeft()), struck once.
        BuildingManager.Plan pacePlan = game.sitesPlan();

        for (BuildingsStacks site : sites) {
            // Keyed by the building it shows: a site that finishes takes its nodes with it, the others keep theirs.
            list.getChildren().add(Kept.scope("site:" + ConstructionControl.keyOf(site.getBuilding()),
                    () -> siteRow(site, pacePlan)));
        }

        // ...and the player's own hand on the queue, in a line (0.7.22): the
        // demolitions on site and the shells stopped, which the page lists.
        ConstructionControl control = buildingManager.getControl();
        if (!control.demolitions().isEmpty() || !control.shells().isEmpty()) {
            list.getChildren().add(Kept.scope("hand", () -> {
                Label hand = monoLabel(String.format("%d demolition(s) on site, %d shell(s) stopped",
                        control.demolitions().size(), control.shells().size()));
                hand.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px; -fx-text-fill: "
                        + Palette.TEXT_MUTED + "; -fx-cursor: hand;");
                hand.setWrapText(true);
                hand.setMaxWidth(PANEL_TEXT);
                Kept.give(hand.onMouseClickedProperty(), e -> constructionScreen.show());
                return hand;
            }));
        }

        javafx.scene.control.ScrollPane scroller = keptPanelScroller("construction", list);
        scroller.setFitToWidth(true);
        scroller.setPrefHeight(560);
        scroller.setStyle("-fx-background-color:transparent; -fx-background:transparent;");
        into.add(scroller);
    }

    /** One site's row: its name, its bar, and its months. */
    private VBox siteRow(BuildingsStacks site, BuildingManager.Plan pacePlan) {
        {

            long remaining = site.getUnderConstruction();
            long built = site.getQuantity();
            int pointsEach = site.getBuilding().getConstructionPoints();
            double progress = site.getConstructionProgress();

            // fraction of the NEXT building that's complete
            double fraction = (pointsEach > 0)
                    ? Math.max(0, Math.min(progress / pointsEach, 1.0))
                    : 0;

            Label name = Kept.label(site.getName());
            // The site's name in the text's colour, its bar in the building
            // area's (the stylesheet's progress bar) since 0.7.21 - and a
            // click opens the construction page at it (0.7.22).
            name.setStyle(Fonts.sansSemiBold() + " -fx-font-size: 12px; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                    + " -fx-cursor: hand;");
            String siteKey = ConstructionControl.keyOf(site.getBuilding());
            Kept.give(name.onMouseClickedProperty(), e -> constructionScreen.showSite(siteKey));

            ProgressBar bar = Kept.of(ProgressBar.class, ProgressBar::new);
            bar.setProgress(fraction);
            bar.setPrefWidth(240);

            // Stalled when the site gets nothing this month - the month's plan
            // as the advance takes it, the city's crews and the foreign
            // contractor's (REV-ASH1 3: the city's crews alone said stalled
            // while his crews built it) - and, when the rule would have given
            // it crews and the order gave them to a site ahead of it, waiting
            // for them; otherwise the months left every screen reads, at the
            // site's pace (Game.siteLeft(), sitePaceMonths(), ASH1). It is a
            // reading of today's queue, and says so: orders placed after it
            // take crews from it.
            Game.SiteLeft left = game.siteLeft(siteKey, pacePlan);
            double monthsLeft = left.months();
            String eta = switch (left.progress()) {
                case WAITING_FOR_CREWS -> "waiting for crews, " + (Double.isNaN(monthsLeft) ? "stalled" : atTodaysQueue(monthsLeft));
                // Two things can stall a site now, and they want different
                // words: nobody to do the work, or nothing able to reach it.
                case STALLED -> game.getInfrastructureManager().isCongested() ? "stalled - gridlocked" : "stalled - no workers";
                case BUILDING -> Double.isNaN(monthsLeft) ? "stalled - no output" : atTodaysQueue(monthsLeft);
            };

            Label detail = monoLabel(remaining + " left / " + built + " built - " + eta);
            detail.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");
            detail.setWrapText(true);
            detail.setMaxWidth(PANEL_TEXT);

            VBox row = Kept.column(3);
            row.getChildren().addAll(name, bar, detail);
            return row;
        }
    }

    /** A small square in an area's colour, before a heading (0.7.21): the pages' titles' swatch, smaller. */
    static Region areaSwatch(String colour, double size) {
        Region swatch = Kept.region();
        swatch.setMinSize(size, size);
        Pieces.prefSize(swatch, size, size);
        swatch.setMaxSize(size, size);
        swatch.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
        return swatch;
    }

    /** How wide the construction panel's lines wrap: the panel less its padding. */
    private static final double PANEL_TEXT = 256;

    /**
     * What the city has lost lately, under what it is building.
     *
     * Deliberately in the same panel as construction rather than on a screen of
     * its own: these are the two halves of the same thing, and a player watching
     * their city go up should see it come down in the same place. Entries stay
     * for two years of turns because someone fast-forwarding fifty months
     * otherwise has to reconstruct what happened from a building count that went
     * down while they were not looking.
     */
    private void addDemolitionLog(List<javafx.scene.Node> into) {

        java.util.List<DemolitionLog.Entry> lost =
                game.getDemolitionLog().recent(game.getMonth());

        if (lost.isEmpty()) {
            return;
        }

        into.add(Kept.scope("demolished", () -> demolishedLog(into, lost)));
    }

    private javafx.scene.Node demolishedLog(List<javafx.scene.Node> into, java.util.List<DemolitionLog.Entry> lost) {
        Label header = Kept.label("RECENTLY DEMOLISHED");
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;"
                + " -fx-text-fill: " + Palette.BAD + "; -fx-padding: 14 0 2 0;");
        into.add(header);

        VBox list = Kept.column(6);

        for (DemolitionLog.Entry entry : lost) {
          list.getChildren().add(Kept.scope("entry", () -> {

            Label what = Kept.label(String.format("%,d x %s", entry.quantity, entry.building));
            what.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + Palette.BAD_SOFT + ";");

            // Fading with age, so the eye goes to what just happened without the
            // older entries disappearing entirely.
            int ago = entry.monthsAgo(game.getMonth());
            String shade = (ago <= 1) ? Palette.BAD : (ago <= 6) ? Palette.TEXT_LABEL : Palette.TEXT_FAINT;

            Label when = Kept.anchor(monoLabel("  " + entry.sector + ", " + entry.when(game.getMonth())), entry);
            when.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px;"
                    + " -fx-text-fill: " + shade + ";");

            // The player's own demolitions (0.7.22) are the city's order, not a
            // plot given back - a bought one's ground was paid for in the buy-out.
            boolean ordered = entry.sector != null && entry.sector.startsWith("City");
            Label how = monoLabel(ordered
                    ? (entry.wasPaidFor()
                            ? String.format("  bought out, its ground %s", money(entry.proceeds))
                            : "  demolished by the city's order")
                    : entry.wasPaidFor()
                    ? String.format("  plot sold back for %s", money(entry.proceeds))
                    : "  plot abandoned");
            how.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px;"
                    + " -fx-text-fill: " + Palette.TEXT_FAINT + ";");

            VBox row = Kept.column(1);
            row.getChildren().addAll(what, when, how);
            return row;
          }));
        }

        javafx.scene.control.ScrollPane scroller = keptPanelScroller("demolition", list);
        Kept.followEnd(scroller);
        scroller.setFitToWidth(true);
        scroller.setPrefHeight(Math.min(190, 62 * lost.size() + 8));
        scroller.setStyle("-fx-background-color:transparent; -fx-background:transparent;");
        return scroller;
    }

    /**
     * What the city has GAINED lately, above what it has lost.
     *
     * Deliberately the same panel, the same two-year window and the same fading
     * as the demolition log, because they are two halves of one question - what
     * changed while I was not watching - and a player comparing them should not
     * have to hold two different clocks in their head.
     *
     * Above rather than below: things going up is the more common event and the
     * more expected one, so it reads in the order the eye already travels -
     * under construction, then opened, then lost.
     */
    private void addBuildLog(List<javafx.scene.Node> into) {

        java.util.List<BuildLog.Entry> built =
                game.getBuildLog().recent(game.getMonth());

        if (built.isEmpty()) {
            return;
        }

        // In the building colour since 0.7.21: a building opening is a log
        // entry, not a verdict, and green is for a verdict.
        into.add(Kept.scope("built", () -> builtLog(into, built)));
    }

    private javafx.scene.Node builtLog(List<javafx.scene.Node> into, java.util.List<BuildLog.Entry> built) {
        Label header = Kept.label("RECENTLY BUILT");
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;"
                + " -fx-text-fill: " + Palette.BUILDING + "; -fx-padding: 14 0 2 0;");
        into.add(header);

        VBox list = Kept.column(6);

        for (BuildLog.Entry entry : built) {
          list.getChildren().add(Kept.scope("entry", () -> {

            Label what = Kept.label(String.format("%,d x %s", entry.quantity, entry.building));
            what.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + Palette.TEXT_HEAD + ";");

            // Fading with age, same as demolitions, so the eye goes to what just
            // happened without older entries disappearing entirely.
            int ago = entry.monthsAgo(game.getMonth());
            String shade = (ago <= 1) ? Palette.BUILDING : (ago <= 6) ? Palette.TEXT_LABEL : Palette.TEXT_FAINT;

            Label when = Kept.anchor(monoLabel("  opened " + entry.when(game.getMonth())
                    + " (" + CityCalendar.formatShort(entry.month) + ")"), entry);
            when.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px;"
                    + " -fx-text-fill: " + shade + ";");

            VBox row = Kept.column(1);
            row.getChildren().addAll(what, when);
            return row;
          }));
        }

        javafx.scene.control.ScrollPane scroller = keptPanelScroller("build", list);
        Kept.followEnd(scroller);
        scroller.setFitToWidth(true);
        scroller.setPrefHeight(Math.min(190, 44 * built.size() + 8));
        scroller.setStyle("-fx-background-color:transparent; -fx-background:transparent;");
        return scroller;
    }


    /* =====================================================================
       THE RAIL

       0.7.21, AS THE MOCKUPS DRAW IT: 76 wide at the window's left edge,
       each button an icon over its name, so the rail reads without learning
       its glyphs. The one that is showing is on the raised ground, with a
       bar down its edge and its icon in its AREA's colour - building and
       land pink, people teal, business violet, money blue (areaOf()) - the
       same colour as its page title's swatch and its header tile. The
       names are the game's own, short enough for the button: "Land office",
       "Infrastructure" and "Finances" where the mockups had Land, Transport
       and Finance; "Sectors", "Trade" and "History" stand for the pages
       titled Sector economy, Trade & the world and City History, whose full
       names are the tooltips. At the foot, Menu: the game menu, which the
       gear there opened and which was all it did; Settings is on it. Above
       Menu from 0.7.134 (batch MM2) the minimap: a stamp of the city, its
       preview on hover, the land office's map on a click. Since UX2 the rail
       is the destinations alone: the map is the stage's ground under every
       page (Frame), so the stamp went, and Menu is the strip's, at its right.
       ===================================================================== */

    /** The rail's width: an icon over its name, as the mockups draw it (0.7.21; it was 46). */
    private static final double RAIL_WIDTH = Palette.RAIL;

    /** A rail button's height, and the least it may shrink to on a short window. */
    private static final double RAIL_BUTTON = 54;
    private static final double RAIL_BUTTON_MIN = 40;

    /** How big a rail icon is drawn: its 24-unit grid at 20 pixels. */
    private static final double RAIL_ICON = 20;

    /**
     * One destination.
     *
     * @param key    what the highlight matches on
     * @param svg    a drawn outline, because the alternative was emoji and a
     *               colour cartoon in the middle of an instrument panel is
     *               the one thing that would look wrong in a Steam screenshot
     * @param label  the name under the icon, short enough for the button
     * @param name   what the tooltip says: the page's full name
     */
    private record Tab(String key, String svg, String label, String name, Runnable go) { }

    /**
     * Which of the four areas a rail key is in (0.7.21): building and land,
     * people and services, business and trade, money and policy. Its colour
     * is on the rail button, the page title's swatch and the header tile.
     */
    static String areaOf(String key) {
        switch (key) {
            case "build": case "land":
                return Palette.BUILDING;
            case "population": case "services": case "infrastructure":
                return Palette.PEOPLE;
            case "sector": case "trade":
                return Palette.BUSINESS;
            case "government": case "finances": case "bank": case "policy": case "reports": case "rankings":
                return Palette.MONEY;
            default:
                return null;
        }
    }

    /**
     * A page's title, with its area's swatch before it (0.7.21): a small
     * square in the colour of the rail tab that owns the screen showing, as
     * the mockups set the title. A page no tab owns - Settings, the save
     * menus - has no swatch. Every screen's title is made here.
     */
    Label pageTitle(String text) {
        // Kept (KP2): through Kept as Pieces.pageHead is; the graphic is null where the screen has no area.
        String area = areaOf(tabFor(currentScreen));
        Region swatch = area == null ? null : Kept.scope("pageTitle.swatch", () -> {
            Region s = Kept.region();
            s.setMinSize(10, 10);
            Pieces.prefSize(s, 10, 10);
            s.setMaxSize(10, 10);
            s.setStyle("-fx-background-color: " + area + "; -fx-background-radius: 3;");
            return s;
        });
        Label title = Kept.label(text, swatch);
        title.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0;");
        title.setGraphicTextGap(area != null ? 10 : 4);
        return title;
    }

    /**
     * The rail, in the order a city is actually run.
     *
     * Build first because it is what a new player does first, then the ground
     * to build on, then the money, then the state, then the two screens that
     * only report. The graph is last because it is the one you go to when you
     * have already decided something is wrong.
     *
     * The rail, and every entry is a PLACE.
     *
     * The first version had eleven tabs of which two - Economy and Sector -
     * were menus of other menus, and three real systems of the game had no home
     * at all: healthcare was behind Buildings > Services, the schools were
     * reachable only through a tuition policy, and the construction authority
     * that decides whether anything gets built was three clicks inside "sector
     * info". A rail whose entries are menus is the old main screen turned
     * sideways.
     *
     * So: no tab opens a list of other tabs. Economy split in two along the
     * line the game itself draws - what the STATE takes and spends, and what
     * the BUSINESSES earn - which is the division Jerus asked for and the one
     * an accountant would make. Finance absorbed the bank, because credit is
     * the price of money and the bank is one screen. Trade stayed separate,
     * because foreign exchange, the balance of payments and foreign debt are a
     * subsystem with three screens of their own.
     *
     * Ordered by what a city needs in the order it needs it: build the place,
     * buy the ground, count the people, serve them, then the two economies,
     * then the money, then the world, then the rules, then the record.
     */
    private Tab[] tabs() {
        return new Tab[] {
            new Tab("build",      Icons.BUILD,      "Build",       "Build",              buildScreen::showBuildMenu),
            new Tab("land",       Icons.LAND,       "Land office", "Land office",        landScreen::showLandMenu),
            new Tab("population", Icons.POPULATION, "People",      "People",             peopleScreen::showPopulationInfoMenu),
            new Tab("services",   Icons.SERVICES,   "Services",    "Services",           servicesScreen::showServicesStatsMenu),
            /*
             * INFRASTRUCTURE IS ITS OWN TAB (2026-09-17). Jerus: "add a tab
             * called infrastruture or transporation and basically it shows all
             * the info about transportation and buses, and even a sub tab for
             * specific info about the rail sector system."
             *
             * Nine batches of transport shipped before this tab existed and
             * not one of them was on a screen. The road's throughput was a
             * percentage on a panel with no page behind it; the three streams
             * it is made of could not be seen at all; the fare was a dial in
             * TaxPolicy with NOTHING anywhere that could turn it; the railway
             * had a sector page like any other sector and nothing that said
             * what it was doing to the band; and the fleets a sector's
             * operating rate now depends on were invisible, so a player whose
             * mill was running at 65% had no way to find out why.
             *
             * It sits after Services because that is where the eye goes
             * looking for it - roads and buses are things the city builds for
             * people - and before the two economies, because the railway is a
             * business and this tab is where a player finds out whether to
             * care about it.
             */
            new Tab("infrastructure", Icons.INFRASTRUCTURE, "Infrastructure", "Infrastructure",
                    infrastructureScreen::showInfrastructureMenu),
            new Tab("sector",     Icons.SECTOR,     "Sectors",     "Sector economy",     sectorScreen::showSectorMenu),
            new Tab("government", Icons.GOVERNMENT, "Government",  "Government economy", governmentScreen::showGovernmentMenu),
            new Tab("finances",   Icons.FINANCES,   "Finances",    "Finances",           financesScreen::showFinanceMenu),
            /*
             * THE BANK IS ITS OWN TAB NOW. Jerus: "i think we are going to have
             * 11 rails, bank is its own thing."
             *
             * It was a button at the foot of Finances, and that was defensible
             * while it was one screen of statements a player consulted before
             * borrowing. It is not: the bank is the counterparty to every loan
             * in the city, it has its own capital, its own funding, its own
             * failure mode and its own bailout - and what it costs to run and
             * to fund is in the price of every loan in the city (since 0.7.7;
             * until then, when it was strained every borrower paid for it).
             * That is a subsystem, and a
             * subsystem reached by scrolling to the bottom of another screen is
             * a subsystem the player finds once and never again.
             */
            new Tab("bank",       Icons.BANK,       "Bank",        "The bank",           bankScreen::showBankMenu),
            new Tab("trade",      Icons.TRADE,      "Trade",       "Trade & the world",  tradeScreen::showForeignMenu),
            new Tab("policy",     Icons.POLICY,     "Policy",      "Policy",             policyScreen::showPolicyMenu),
            new Tab("reports",    Icons.REPORTS,    "History",     "City History",       historyScreen::showHistoryMenu),
            // Jerus, D5 of spec-leaderboards (2026-10-21): "Rail tab after History", Lucide's trophy, in money blue (LB2).
            new Tab("rankings",   Icons.TROPHY,     "Rankings",    "Rankings",           rankingsScreen::showRankingsMenu),
        };
    }

    /**
     * Which tab owns the screen that is showing.
     *
     * Keyed off currentScreen, which clearMenu already records - so a screen
     * three levels down inside Economy still lights the Economy tab, and the
     * player can see where they are rather than only where they can go.
     *
     * A screen not in here lights nothing, which is correct: the save menu and
     * the debt-issuance flow are not places on the rail.
     */
    String tabFor(String screen) {      // package-private since TOUR1: FirstHourCheck asks which rail page a stop has on show
        switch (screen) {
            case "handleAllBuildingMenus": case ConstructionScreen.SCREEN:
            case "showNoDepositMenu": case "showNoLandMenu":
            case "showBuildFunding": case "showBuildFellShort":
            case "showNoLicenceMenu": case "showNoCoastMenu": case "showNoRiverMenu":
                return "build";
            /*
             * ...AND ITS FUNDING PAGE AND THE PAGE AFTER IT (0.7.26): the
             * office's own pages lit nothing on the rail and had no swatch
             * on their title, as the build tab's refusal pages always had.
             */
            case "showLandMenu": case "showLandFunding": case "showLandFellShort":
                return "land";
            case "showPopulationInfoMenu": case "showHouseholdMenu":
                return "population";
            case "showServicesStatsMenu":
                return "services";
            case "showInfrastructureMenu":
                return "infrastructure";
            /*
             * THE UTILITIES' BOOKS AND THE BUILDERS' BOOKS ARE BUSINESS, and
             * light the business tab even though Services links to them.
             * Jerus: "construction goes in the business, not service, in this
             * game construction is private." Both of them have revenue, cash
             * and a net income; what belongs on Services is whether the lights
             * are on, which is a different question with a different answer.
             */
            /*
             * ONE SCREEN NOW. Seven of these were separate destinations - a
             * commercial screen, its financials, an industrial screen, its
             * financials, mining, heavy industry, construction - and every one
             * of them printed its own version of a set of books in its own
             * shape. They are one screen with a strip across the top, so this
             * case is one name instead of eight.
             */
            case "showSectorMenu":
                return "sector";
            case "showGovernmentMenu":
                return "government";
            // The default page is Finances' own since 0.7.32, reached from
            // Borrow › Abroad; it lit Trade (the Finances spec's B7).
            case "showFinanceMenu": case "showDebtResultMenu": case "showForeignDefaultMenu":
                return "finances";
            case "showBankMenu":
                return "bank";
            case "showForeignMenu":
                return "trade";
            case AlertsScreen.SCREEN:
                return "alerts";     // on no rail tab (UX3): a mark of the row opens it
            case "showPolicyMenu":
                return "policy";
            case "showHistoryMenu":
                return "reports";
            case "showRankingsMenu":
                return "rankings";
            default:
                return "";
        }
    }

    /**
     * The rail, drawn kept (UP2): the twelve destinations, the gap, the minimap and Menu. The buttons are
     * the ones the last draw made, each in a scope of its own keyed by its tab; the minimap's node is
     * never taken out and put back.
     */
    void refreshTabRail() {

        if (tabRail == null) return;
        showIf(tabRail, !isGameMenu(currentScreen));
        if (railPool.holds()) dropFocusIn(tabRail);
        Kept.draw(railPool, this::drawTabRail);
    }

    private void drawTabRail() {
        String active = tabFor(currentScreen);

        List<javafx.scene.Node> buttons = new ArrayList<>();
        for (Tab tab : tabs()) {
            final Tab t = tab;
            VBox cell = Kept.scope(t.key(), () -> railButton(t.svg(), t.label(), t.name(), areaOf(t.key()),
                    t.key().equals(active), () -> railPress(t.key())));
            Kept.give(cell.idProperty(), FirstHour.railControl(t.key()));      // the tour's stable id (TOUR1): each entry, given at every draw
            buttons.add(cell);
        }
        // The destinations alone since UX2: Menu is the strip's (menuButton()), and the minimap went with the map under every page.
        Kept.set(tabRail.getChildren(), buttons);
    }

    /**
     * The minimap's click (0.7.134): the land office, as its rail button
     * opens it, and its map over the window on the minimap's frame - the
     * city's built-up ground (MiniMapFrame.frame(); none yet, as Expand
     * opens it).
     */
    void openMapOn(MiniMapFrame.Box frame) {
        for (Tab t : tabs()) if ("land".equals(t.key())) goHome(t);
        landScreen.expandMapOn(frame);
    }

    /* =====================================================================
       THE RAIL GOES TO THE TOP OF ITS SECTION, NOT TO WHERE YOU LEFT OFF

       Jerus, 2026-09-14: "for the rail system, i need it so that if you press
       teh rail again, it takes you to that main area for that rail if you get
       what i mean".

       WHAT IT DID INSTEAD, AND WHY IT LOOKED LIKE NOTHING. Every section
       remembers its own sub-page - openSector, sectorPage, financePage,
       bankPage, tradePage, policyPage, servicePage, buildCategory - and its
       entry point honours that memory. showSectorMenu() opens with

           if (openSector != null) { drawSectorScreen(); return; }

       so pressing Sector while the mining screen was up ran the method, took
       the early return, and redrew the mining screen. The rail was working
       perfectly and doing nothing, which is the worst way for a control to
       fail: the player presses it twice, sees no change, and concludes it is
       broken.

       That memory is RIGHT for coming back from somewhere else and wrong for
       the rail, because the rail is the one control that means "take me to the
       top of this part of the game". Everything else - the strips across the
       tops of these screens, the links between them - still lands wherever it
       is pointed. See resetSection().

       BUILD IS THE EXCEPTION since 0.7.20: it keeps its category for the
       session - Jerus's play-through came back to Residential every time -
       and the rail still lands at the top of the page.
       ===================================================================== */

    /**
     * Press a tab: forget where you were inside it - Build's category apart,
     * since 0.7.20 - and land at the top.
     *
     * `tab.go().run()`, AND THE .run() IS THE WHOLE THING. Tab is a record, so
     * tab.go() is the ACCESSOR - it hands back the Runnable and does not call
     * it. The first version of this said `tab.go();`, which compiles without a
     * murmur because discarding a return value is legal Java, and shipped a
     * rail where every button did nothing at all. Jerus, one build later: "now
     * i cant press anything other than the building rail button" - he was not
     * stuck on Build, he was stuck FULL STOP, on whatever screen he happened to
     * be on when it landed.
     *
     * The old line read `railButton(..., tab.go())` and was correct for the
     * opposite reason: it was PASSING the Runnable, not calling it. Moving the
     * call one level up turned a correct accessor into a silent no-op.
     */
    private void goHome(Tab tab) {
        resetSection(tab.key());
        railJump = true;            // clearMenu: treat this as arriving, not redrawing
        tab.go().run();
    }

    /**
     * A section's own idea of where you were, forgotten.
     *
     * TWO LAYERS, NOT ONE, and the first draft of this only cleared the second.
     * Five of these sections have an AREA as well as a page - financeArea,
     * bankArea, tradeArea (since 0.7.35 only a page named from outside,
     * read once), policyArea, serviceArea, and openSector doing the
     * same job for Sector - and the area is what the entry point checks:
     *
     *     if (bankArea == null) overviewPage(page, fresh); else ...pages
     *
     * Resetting only bankPage would have reset which chip was lit inside an
     * area the player was still stuck in. Four of the five use null for the
     * landing, Services uses a named one, and Build keyed off its category
     * until 0.7.20, when it began keeping it (its case below).
     *
     * Each case restores the field to the SAME constant its declaration uses,
     * so the two cannot drift apart - a reset that said "Overview" in one place
     * and an initialiser that said "Summary" in the other would be a bug nobody
     * would find for months.
     */
    private void resetSection(String key) {
        switch (key) {
            // Build keeps its category for the session (0.7.20): Jerus's play-through
            // came back to Residential every time. The rail still lands at the top.
            case "build":      break;
            case "sector":     sectorScreen.openSector  = null;
                               sectorScreen.sectorPage  = SectorScreen.SECTOR_HOME;
                               sectorScreen.topPage     = SectorScreen.TOP_PAGES[1];  // the rail lands on The list, the chain behind its tab (UX21)
                               sectorScreen.economy     = false;                       // ...not on The economy (UX20's field: the tab lands on the list)
                               break;
            case "finances":   financesScreen.financeArea = null;
                               financesScreen.financePage = FinancesScreen.FINANCE_HOME;   break;
            case "bank":       bankScreen.bankArea    = null;
                               bankScreen.bankPage    = BankScreen.BANK_HOME;
                               bankScreen.side        = BankScreen.COMMERCIAL;     // the rail's bank icon lands on the commercial bank (UX22; on a choice of the two banks, CBK1, until then)
                               bankScreen.central.page = CentralBankScreen.OVERVIEW;      break;
            case "trade":      tradeScreen.tradeArea   = null;
                               tradeScreen.tradePage   = TradeScreen.TRADE_HOME;     break;
            case "policy":     policyScreen.policyArea  = null;
                               policyScreen.policyPage  = PolicyScreen.POLICY_HOME;    break;
            case "services":   servicesScreen.serviceArea = ServicesScreen.SERVICE_AREA_HOME;
                               servicesScreen.servicePage = ServicesScreen.SERVICE_HOME;   break;
            case "land":       landScreen.zoningTab     = false;                       // the rail lands on Buy ground, Zoning behind its tab (UX21)
                               landScreen.zoningPage    = null;                        break;
            default: break;     // population, government, reports hold none
        }
    }

    /**
     * Every selection resetSection forgets, and Build's category, which the rail keeps, as they stand now: run, it puts them back
     * (TOUR2, REV-TOUR2 1 and 8). The tour opens its pages at their homes; a player who began it on Finances > Borrow, Policy > Taxes
     * or Build > Education is back there when it ends. The same fields as resetSection's, one for one.
     */
    Runnable sectionsAgain() {
        Sector openSector = sectorScreen.openSector;
        String sectorPage = sectorScreen.sectorPage, topPage = sectorScreen.topPage;
        boolean economy = sectorScreen.economy;
        String financeArea = financesScreen.financeArea, financePage = financesScreen.financePage;
        String bankArea = bankScreen.bankArea, bankPage = bankScreen.bankPage, side = bankScreen.side, central = bankScreen.central.page;
        String tradeArea = tradeScreen.tradeArea, tradePage = tradeScreen.tradePage;
        String policyArea = policyScreen.policyArea, policyPage = policyScreen.policyPage;
        String serviceArea = servicesScreen.serviceArea, servicePage = servicesScreen.servicePage;
        boolean zoningTab = landScreen.zoningTab;
        String zoningPage = landScreen.zoningPage;
        String buildCategory = buildScreen.buildCategory;
        return () -> {
            sectorScreen.openSector = openSector;
            sectorScreen.sectorPage = sectorPage;
            sectorScreen.topPage = topPage;
            sectorScreen.economy = economy;
            financesScreen.financeArea = financeArea;
            financesScreen.financePage = financePage;
            bankScreen.bankArea = bankArea;
            bankScreen.bankPage = bankPage;
            bankScreen.side = side;
            bankScreen.central.page = central;
            tradeScreen.tradeArea = tradeArea;
            tradeScreen.tradePage = tradePage;
            policyScreen.policyArea = policyArea;
            policyScreen.policyPage = policyPage;
            servicesScreen.serviceArea = serviceArea;
            servicesScreen.servicePage = servicePage;
            landScreen.zoningTab = zoningTab;
            landScreen.zoningPage = zoningPage;
            buildScreen.buildCategory = buildCategory;
        };
    }

    /** A rail page opened at its home, Build on its Overview though the rail keeps Build's category: the tour's cards (TOUR2, REV-TOUR2 1). */
    void openHome(String key) {
        if ("build".equals(key)) buildScreen.buildCategory = BuildScreen.BUILD_HOME;
        openRail(key);
    }

    /**
     * Set for exactly one clearMenu, by goHome().
     *
     * The scroll-keeping rule is "the same screen redrawn keeps its position",
     * and pressing the rail on the section you are already in IS the same
     * screen - so without this you would reset the sub-page and then be left
     * looking at the middle of it. Arriving from the rail is arriving.
     */
    private boolean railJump;

    /**
     * One button on the rail: its icon over its name (0.7.21).
     *
     * DRAWN, NOT TYPED. This used to be a Label carrying a Unicode glyph, with
     * the font family named explicitly because the platform default has no gear
     * at U+2699 and would have drawn an empty box. An SVGPath has no font, so
     * it cannot be missing a character, and it takes its colour from the stroke
     * rather than from a text fill - which is what lets the same marks be
     * grey, in their area's colour when showing, and paler on hover without
     * three copies of anything.
     *
     * STROKED, NOT FILLED. These are outline icons: fill null, 2px stroke on
     * the 24-unit grid, round caps and joins, exactly as Lucide draws them.
     * Filling them would turn every one into a solid blob.
     */
    private VBox railButton(String svg, String label, String name, String area, boolean active, Runnable go) {

        javafx.scene.shape.SVGPath mark = Kept.of(javafx.scene.shape.SVGPath.class, javafx.scene.shape.SVGPath::new);
        mark.setContent(svg);
        mark.setFill(null);
        mark.setStrokeWidth(2);
        mark.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        mark.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        /*
         * PINNED TO THE 24-GRID, in a Pane of exactly that size.
         *
         * An SVGPath's layout bounds are the bounds of the INK, not of the
         * drawing it was designed on - so a globe that fills its 24 square and a
         * graph that uses two thirds of one would be centred to different sizes
         * and sit at different heights, and a rail of those never lines up. A
         * Pane does not resize or move its children, so each icon draws at the
         * coordinates Lucide gave it inside a box the same size for all of them.
         */
        javafx.scene.layout.Pane box = Kept.plain(mark);
        Pieces.prefSize(box, 24, 24);
        box.setMinSize(24, 24);
        box.setMaxSize(24, 24);
        box.setScaleX(RAIL_ICON / 24);
        box.setScaleY(RAIL_ICON / 24);

        Label word = Kept.label(label);
        String wordRest = "-fx-font-size: 10.5px; -fx-text-fill: ";
        word.setMinWidth(Region.USE_PREF_SIZE);

        VBox cell = Kept.column(1, box, word);
        cell.setAlignment(Pos.CENTER);
        Pieces.prefSize(cell, RAIL_WIDTH, RAIL_BUTTON);
        cell.setMinSize(RAIL_WIDTH, RAIL_BUTTON_MIN);
        cell.setMaxSize(RAIL_WIDTH, RAIL_BUTTON);

        // The look the pointer calls for: a kept button is not entered afresh when it is drawn again under the pointer.
        boolean lit = !active && cell.isHover();
        mark.setStroke(javafx.scene.paint.Color.web(active ? area : lit ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        word.setStyle(wordRest + (active ? Palette.TEXT_HEAD : lit ? Palette.TEXT_LABEL : Palette.TEXT_MUTED) + ";");
        // The one showing is raised, with a bar down its outer edge in its
        // area's colour - the page it is showing is that area's.
        String bar = "-fx-border-width: 0 0 0 3; -fx-border-color: transparent transparent transparent ";
        cell.setStyle(active
                ? "-fx-background-color: " + Palette.RAISED + "; " + bar + area + ";"
                : lit ? "-fx-background-color: " + Palette.CONTROL + "; " + bar + "transparent; -fx-cursor: hand;"
                : bar + "transparent; -fx-cursor: hand;");

        Kept.tip(cell, name, 400);

        Kept.give(cell.onMouseClickedProperty(), e -> go.run());
        if (!active) {
            Kept.give(cell.onMouseEnteredProperty(), e -> {
                cell.setStyle("-fx-background-color: " + Palette.CONTROL + "; " + bar + "transparent; -fx-cursor: hand;");
                mark.setStroke(javafx.scene.paint.Color.web(Palette.TEXT_HEAD));
                word.setStyle(wordRest + Palette.TEXT_LABEL + ";");
            });
            Kept.give(cell.onMouseExitedProperty(), e -> {
                cell.setStyle(bar + "transparent; -fx-cursor: hand;");
                mark.setStroke(javafx.scene.paint.Color.web(Palette.TEXT_LABEL));
                word.setStyle(wordRest + Palette.TEXT_MUTED + ";");
            });
        }
        return cell;
    }

    /* =====================================================================
       THE INBOX

       Jerus: "the messages about issues, i think they should be in an inbox...
       and when a new one urgent pops it displays only the title until you
       click, and then it stays in the inbox."

       Which is three separate behaviours, and the third is the one that makes
       it an inbox rather than a banner with extra steps:

       1. AT REST it is an envelope with a count. Nothing else. A warning system
          that occupies the screen when there is nothing wrong is a warning
          system players stop reading.
       2. A NEW URGENT NOTICE shows its title, and only its title - loud
          enough to be seen from another screen, quiet enough not to be a
          dialog box in the way of what you were doing. Since 0.7.20 it is a
          toast in the bottom-right corner that fades (see TOASTS); it hung
          under the envelope, over the strips, until then.
       3. IT STAYS. Read notices stay in the list. Resolved ones stay, greyed,
          for two years. The old banners were gone the moment they were
          dismissed, so "what was that warning three months ago" had no answer.
       ===================================================================== */

    /** See noticeRow: sized to the notice bodies, which are hand-wrapped at about 62 characters. */
    static final double INBOX_WIDTH = 530;

    /** Which letter's body is unfolded on Alerts' Letters tab, by key. Empty for none. */
    String inboxExpanded = "";

    /**
     * The envelope and the toasts. The list that dropped down under the envelope went with UX23: the letters are Alerts' Letters tab,
     * drawn there by noticeRow().
     */
    void refreshInbox() {

        refreshInboxButton();

        /* ----------------- what an urgent notice gets -----------------
         *
         * A toast, bottom right, since 0.7.20 - not a line under the envelope,
         * which sat over every page's strip for as long as it was unread. See
         * TOASTS.
         */
        refreshToasts();
    }

    /* ------------------------- the envelope -------------------------
     *
     * AT REST IT IS AN ENVELOPE WITH A COUNT (rule 1 above), at the header's
     * right since 0.7.21: the mockups' button, the unread count as a badge on
     * its corner - red while something urgent is unread, grey otherwise. A
     * click opens Alerts on its Letters tab (UX23); the list that used to drop down under it is that tab's, drawn by noticeRow() there.
     */
    void refreshInboxButton() {
        if (inboxHolder == null || game.getInbox() == null) return;
        // Its own pool: the header draws it, and a notice read elsewhere draws it alone (inside the header's draw this is a draw within a draw: Kept.draw).
        Kept.draw(inboxPool, this::drawInboxButton);
    }

    private void drawInboxButton() {
        Inbox inbox = game.getInbox();
        // The letters' alone since the alert row (UX3): an alert's notices are its mark's.
        Notice urgent = inbox.urgentLetter();
        int unread = inbox.unreadLetters();
        int letters = inbox.lettersNewestFirst().size();

        javafx.scene.shape.SVGPath mark = Kept.of(javafx.scene.shape.SVGPath.class, javafx.scene.shape.SVGPath::new);
        mark.setContent(Icons.MAIL);
        mark.setFill(null);
        mark.setStrokeWidth(2);
        mark.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        mark.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        mark.setStroke(javafx.scene.paint.Color.web(urgent != null ? Palette.BAD : Palette.TEXT_LABEL));
        javafx.scene.layout.Pane glyph = Kept.plain(mark);
        Pieces.prefSize(glyph, 24, 24);
        glyph.setMinSize(24, 24);
        glyph.setMaxSize(24, 24);
        glyph.setScaleX(.75);
        glyph.setScaleY(.75);

        StackPane envelope = Kept.stack(glyph);
        envelope.setMinSize(40, 40);
        Pieces.prefSize(envelope, 40, 40);
        envelope.setMaxSize(40, 40);
        // On while the letters are the page on show (UX23): the envelope opens Alerts on its Letters tab.
        boolean lettersOn = AlertsScreen.SCREEN.equals(currentScreen) && alertsScreen.kind() == null && AlertsScreen.LETTERS.equals(alertsScreen.tab());
        envelope.setStyle("-fx-background-color: " + (lettersOn ? Palette.PINNED : Palette.RAISED) + ";"
                + " -fx-background-radius: 8; -fx-border-color: " + (lettersOn ? Palette.ACCENT : Palette.EDGE) + ";"
                + " -fx-border-radius: 8; -fx-cursor: hand;");
        if (unread > 0) {
            // The count comes and goes: a scope of its own.
            envelope.getChildren().add(Kept.scope("count", () -> {
                Label count = Kept.label(unread > 99 ? "99+" : String.valueOf(unread));
                count.setStyle(Fonts.sansSemiBold() + " -fx-font-size: 11px; -fx-text-fill: white;"
                        + " -fx-background-color: " + (urgent != null ? Palette.BAD : Palette.TEXT_SPENT) + ";"
                        + " -fx-background-radius: 9; -fx-padding: 0 5 0 5;");
                count.setMinSize(18, 18);
                count.setAlignment(Pos.CENTER);
                StackPane.setAlignment(count, Pos.TOP_RIGHT);
                count.setTranslateX(6);
                count.setTranslateY(-6);
                Kept.give(count.mouseTransparentProperty(), true);
                return count;
            }));
        }
        Kept.give(envelope.onMouseClickedProperty(), e -> {
            mapAwayFromHeader();
            alertsScreen.openLetters();
        });
        Kept.tip(envelope, letters == 0 ? "Letters: none"
                : "Letters: " + letters + (letters == 1 ? " letter" : " letters") + (unread > 0 ? ", " + unread + " unread" : ""), 1000);
        Kept.set(inboxHolder.getChildren(), List.of(envelope));
    }

    /**
     * One notice: its title, and its body when it is unfolded.
     *
     * THE MESSAGE IS THE REAL ONE. It says the same thing the banner said, with
     * this month's figures in it, because a warning that has been softened into
     * a headline is a warning that cannot be acted on - the numbers were the
     * argument.
     *
     * ONE BUTTON, and it goes to the screen that fixes it rather than fixing it
     * from here. The old banners each carried two or three - pay, manage,
     * dismiss - and dismiss is now what closing the inbox means, while pay and
     * manage are both on the screen the button opens.
     */
    VBox noticeRow(Notice notice) {

        boolean open = notice.getKey().equals(inboxExpanded);
        boolean done = notice.isResolved();

        Label title = Kept.label((done ? "✓  " : notice.isRead() ? "     " : "[!]  ")
                + notice.getTitle());
        title.setWrapText(true);
        title.setMaxWidth(INBOX_WIDTH - 40);
        title.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: "
                + (done ? Palette.TEXT_SPENT : notice.isRead() ? Palette.TEXT_BODY : Palette.BAD_SOFT) + ";");

        Label when = Kept.label(done
                ? CityCalendar.format(notice.getRaised()) + "  ·  settled "
                        + CityCalendar.format(notice.getResolved())
                : CityCalendar.format(notice.getRaised()));
        when.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 10px;"
                + " -fx-text-fill: " + Palette.TEXT_SPENT + ";");

        VBox head = Kept.column(1, title, when);
        head.setStyle("-fx-padding: 5 4 5 4; -fx-cursor: hand;"
                + (open ? " -fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 3;" : ""));
        Kept.give(head.onMouseClickedProperty(), e -> {
            game.getInbox().markRead(notice, game.getMonth());
            inboxExpanded = open ? "" : notice.getKey();
            refreshInbox();
            // Drawn on the Letters tab too (UX23): the page it is on draws the letter again, unfolded or folded.
            if (AlertsScreen.SCREEN.equals(currentScreen)) alertsScreen.show();
        });

        VBox row = Kept.column(0, head);
        row.setStyle(done ? "" : "-fx-border-color: "
                + (notice.isRead() ? Palette.EDGE : Palette.ALERT_EDGE)
                + "; -fx-border-width: 0 0 0 2;");

        if (!open) return row;

        // The unfolded body in a scope of its own: folded, its lines and its button are let go.
        row.getChildren().add(Kept.scope("body", () -> {
            VBox body = Kept.column(0);
            body.setStyle("-fx-padding: 2 4 8 10;");
            for (String line : notice.getBody()) {
                Label text = Kept.scope("line", () -> {
                    Label l = Kept.label(line.isEmpty() ? " " : line);
                    l.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 11.5px;"
                            + " -fx-text-fill: " + (done ? Palette.TEXT_SPENT : Palette.TEXT_BODY) + ";");
                    return l;
                });
                body.getChildren().add(text);
            }

            // A settled notice gets no button. There is nothing to deal with, and
            // an enabled button that fixes something already fixed is a lie.
            String actionLabel = done ? null : dealLabel(notice.getKey());
            if (actionLabel != null) {
                body.getChildren().add(Kept.scope("act", () -> {
                    Button act = Kept.of(Button.class, Button::new);
                    act.setText(actionLabel);
                    act.setStyle("-fx-font-size: 11px; -fx-background-color: " + Palette.CONFIRM + ";"
                            + " -fx-text-fill: white;");
                    Kept.give(act.onActionProperty(), e -> deal(notice));
                    VBox.setMargin(act, new javafx.geometry.Insets(6, 0, 0, 0));
                    return act;
                }));
            }
            return body;
        }));
        return row;
    }

    String dealLabel(String key) {
        // The ground no port links (ET5): one notice for each landmass, "island:" and its id, so no exact key names it.
        if (LandmassView.noticeId(key) >= 0) {
            int island = LandmassView.noticeId(key);
            return LandmassView.noticeButton(game.getLandManager().getLandmasses(), island, BuildAdvice.islandLink(game, island));
        }
        switch (key) {
            case "shedding":   return "Go to the builders →";
            case "landlock":   return "Go to the land office →";
            case "bank":       return "Go to the bank →";
            case "preferred":  return "Answer the bank →";
            case "resolved":   return "See the bank's rescue →";
            case "defaults":   return "See who owes the bank →";
            case "healthcare": return "Go and build healthcare →";
            case "influenza":  return "Services: Health →";
            case "overtime":   return "Go to the construction page →";
            case "demolished": return "See the construction page →";
            case "autobuild":  return "See automatic building →";
            case "autobuild-land": return "See the land office →";
            default:           return null;
        }
    }

    /**
     * Take the player to the control that answers it.
     *
     * The two acknowledgements are here rather than on the screens because they
     * are what "I have seen this and I am dealing with it" means, and the game
     * already used them for exactly that - isConstructionShedding() and
     * isPrivateInvestmentLandLocked() both go quiet once acknowledged, which is
     * what resolves the notice next month.
     */
    void deal(Notice notice) {
        // The ground no port links (ET5): the port card, with that landmass chosen for the terminal's next order - or, where the
        // city owns no shore on it and a terminal cannot stand there yet, the Land office, where the sea in front of it is bought.
        int island = LandmassView.noticeId(notice.getKey());
        if (island >= 0) {
            openLandmass(island);
            return;
        }
        switch (notice.getKey()) {
            case "shedding":
                game.acknowledgeConstructionShedding();
                sectorScreen.openSectorBooks(game.getSectors().construction(), "Investors");
                break;
            case "landlock":
                game.acknowledgeLandLock();
                landScreen.showLandMenu();
                break;
            case "bank":
                bankScreen.side = BankScreen.COMMERCIAL;     // the commercial bank's notice (CBK1)
                bankScreen.showBankMenu();
                break;
            case "preferred":
                // The offer's Accept and Decline are at the top of the landing (0.7.14).
                bankScreen.side = BankScreen.COMMERCIAL;
                bankScreen.bankArea = null;
                bankScreen.showBankMenu();
                break;
            case "resolved":
                bankScreen.openPage("Capital & owners");
                break;
            case "defaults":
                bankScreen.openPage("Lending");
                break;
            case "healthcare":
                buildScreen.openCategory(BuildAdvice.HEALTHCARE);
                break;
            case "influenza":
                servicesScreen.open("Health", null);
                break;
            // The player's hand on the queue (0.7.22): the rushed site's row
            // has Stop rush on it; the finished demolition is off the list.
            case "overtime":
            case "demolished":
                constructionScreen.show();
                break;
            // Automatic building held back (0.7.73): its cards are on Build's Overview.
            case "autobuild":
                buildScreen.showOverview();
                break;
            // ...and the ground it bought for its orders (0.7.77): the land office, where the city's ground is.
            case "autobuild-land":
                landScreen.showLandMenu();
                break;
        }
    }

    /** The card that would link a landmass: its bridge's or its port's, or the land office where the shore must be bought first. */
    void openLandmass(int island) {
        // ...or, where the rule would link the island by a bridge (FB13, AL1-W), or one is on site to it, the bridge's card.
        BuildAdvice.Link link = BuildAdvice.islandLink(game, island);
        switch (LandmassView.noticeDoor(game.getLandManager().getLandmasses(), island, link)) {
            case BRIDGE -> buildScreen.openBridgeCardFor(island, link);
            case PORT -> buildScreen.openPortCardFor(island);
            case LAND_OFFICE -> landScreen.showLandMenu();
        }
    }

    /* =====================================================================
       AN ALERT DISMISSED (UX3)

       A right click on a mark, or the button on its page: the mark goes at
       once, its story says so, and a short toast says when it is back and
       takes it back.
       ===================================================================== */

    /** The alert row. */
    AlertRow alertRow() { return frame.alerts; }

    /** Puts an alert away until it worsens a step or for a year (Alerts.dismiss()), with the toast that takes it back. */
    void dismissAlert(Alerts.Kind kind) {
        Alerts.Alert was = game.getAlerts().view(game).of(kind);
        if (was == null || was.standing().isDismissed()) return;
        game.getAlerts().dismiss(game, kind);
        toastDismissed(was);
        redraw();
    }

    /** ...and back on the row. */
    void undismissAlert(Alerts.Kind kind) {
        game.getAlerts().undo(game, kind);
        toastStack.getChildren().removeIf(n -> n.getUserData() == kind);
        redraw();
    }

    /** "Dismissed · Streets jammed · Undo", and when it is back. */
    private void toastDismissed(Alerts.Alert a) {
        if (toastStack == null) return;
        Label what = new Label("Dismissed · " + a.title());
        what.setWrapText(true);
        what.setStyle(Palette.words(13, Palette.TEXT));
        Label when = new Label(AlertsScreen.backWhen(a, game.getMonth()));
        when.setWrapText(true);
        when.setStyle(Palette.words(11, Palette.TEXT_MUTED));
        VBox words = new VBox(2, what, when);
        HBox.setHgrow(words, Priority.ALWAYS);
        Label undo = new Label("Undo");
        undo.setMinWidth(Region.USE_PREF_SIZE);
        undo.setStyle(Palette.strong(13, Palette.ACCENT) + " -fx-cursor: hand; -fx-padding: 2 4 2 8;");
        HBox toast = new HBox(8, words, undo);
        toast.setAlignment(Pos.CENTER_LEFT);
        toast.setMaxWidth(TOAST_WIDTH);
        toast.setStyle(TOAST_LOOK);
        toast.setUserData(a.kind());
        toastStack.getChildren().removeIf(n -> n.getUserData() == a.kind());
        Game city = game;
        undo.setOnMouseClicked(e -> { if (city == game) undismissAlert(a.kind()); });
        toastLives(toast, DISMISSED_SECONDS);
        toastStack.getChildren().add(toast);
        while (toastStack.getChildren().size() > TOAST_MAX) toastStack.getChildren().remove(0);
    }

    /* =====================================================================
       TOASTS (0.7.20)

       An urgent notice's title used to hang under the envelope, top right,
       for as long as it was unread - over the strip at the top of every page.
       "[!] Crime is running above Canada's" sat over the stats strip on every
       tab and hid the People page's "Off sick" card.

       So each became a toast: stacked in the stage's bottom-right corner,
       clear of the strips and the inbox; three at most, a newer one pushing
       the oldest out; each fades after TOAST_SECONDS, and holds while the
       pointer is on it.

       The "[!]" cards went with the alert row (UX3): a condition is a mark,
       and its notice toasts no more. What is toasted is short and plain: a
       new letter the clock stops for - a rescue, an offer - and "Dismissed",
       with its Undo. A click on a letter's opens the inbox at it, as the old
       line did. The envelope still goes red, with its count, for as long as a
       letter that stands is unread - a toast is the interruption, not the
       record.

       A notice is toasted once, by its key and the month it was raised
       (Inbox.toToast()); the set is emptied when another city is founded or
       loaded (anotherCity()), and not when the player returns to the same
       one. A LOAD then counts every notice the save holds as toasted
       (Inbox.markAllToasted(), PT1): one raised before the save does not
       toast on load - it stays unread in the inbox, the envelope still red.

       And since TS1 the page gives the corner up: a toast passed over a
       control (the Build overview's "Turn automatic building off", mid-page,
       went under it for about 50 px of scrolling), so while any toast shows
       the page takes a bottom padding as tall as the toasts (ToastRoom), its
       pixel offset kept, and gives it back when the last one goes.
       ===================================================================== */

    /** How long a toast stays before it fades, in seconds. */
    static final double TOAST_SECONDS = 8;

    /** How many toasts at once. */
    static final int TOAST_MAX = 3;

    /** How wide a toast's text wraps. */
    static final double TOAST_WIDTH = 340;

    /** The toasts' corner: this far in from the stage's right edge, left of the map's zoom in the gutter (UX2), and this far up from its foot. */
    static final double TOAST_RIGHT = Frame.GUTTER + 8, TOAST_FOOT = 16;

    /** How long "Dismissed" stays, with its Undo, in seconds. */
    static final double DISMISSED_SECONDS = 6;

    /** A toast's look: the panels' ground and edge, quiet beside the marks. */
    private static final String TOAST_LOOK = "-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6;"
            + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6; -fx-padding: 8 12 8 12;"
            + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);";

    /** The notices already toasted, as key@raised. */
    private final java.util.Set<String> toasted = new java.util.HashSet<>();
    /** Every toast's running or hover-held lifetime, including one already removed by the stack's cap or filter. */
    private final java.util.Set<javafx.animation.Animation> toastLifetimes =
            java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    int toastLifeCount() { return toastLifetimes.size(); }

    /** The owning window or city is gone: no toast can finish against its old stack. */
    private void stopToastLives() {
        for (javafx.animation.Animation life : new ArrayList<>(toastLifetimes)) life.stop();
        toastLifetimes.clear();
    }

    /** New urgent letters become toasts (an alert's notices are its mark's, UX3); read or settled ones leave the stack. */
    private void refreshToasts() {
        if (toastStack == null) return;
        showIf(toastStack, !isGameMenu(currentScreen));
        if (game.getInbox() == null) return;
        toastStack.getChildren().removeIf(n ->
                n.getUserData() instanceof Notice was && !was.isUrgent());
        for (Notice notice : game.getInbox().toToast(toasted)) {   // oldest first: the newest lands lowest, in the corner
            if (Alerts.isLetter(notice)) {
                toastStack.getChildren().add(toast(notice));
                sound.play(Sound.Effect.WARNING);   // (SND1) a letter the clock stops for: one sting for a stack, its gap keeps it one
            }
        }
        while (toastStack.getChildren().size() > TOAST_MAX) toastStack.getChildren().remove(0);
    }

    /** The property a toast carries its timer under, for the bench that runs it to its end (FrameBench.toastLeaves). */
    static final String TOAST_LIFE = "cbs.toast.life";

    /** One letter's toast: its title, a timer, and a door to the inbox. */
    Label toast(Notice notice) {
        Label toast = new Label(notice.getTitle());
        toast.setUserData(notice);
        toast.setWrapText(true);
        toast.setMaxWidth(TOAST_WIDTH);
        toast.setStyle(Palette.strong(13, Palette.TEXT) + TOAST_LOOK + " -fx-cursor: hand;");
        javafx.animation.Animation life = toastLives(toast, TOAST_SECONDS);
        Kept.give(toast.onMouseClickedProperty(), e -> {
            life.stop();
            toastLifetimes.remove(life);
            toastStack.getChildren().remove(toast);
            game.getInbox().markRead(notice, game.getMonth());
            alertsScreen.openLetter(notice.getKey());
            refreshInbox();
        });
        return toast;
    }

    /** A toast's life started: it stays, fades and leaves the stack; held while the pointer is on it, so it cannot fade under a click. */
    private javafx.animation.Animation toastLives(Region toast, double seconds) {
        javafx.animation.FadeTransition fade = new javafx.animation.FadeTransition(Duration.millis(700), toast);
        fade.setFromValue(1);
        fade.setToValue(0);
        javafx.animation.SequentialTransition life = new javafx.animation.SequentialTransition(
                new javafx.animation.PauseTransition(Duration.seconds(seconds)), fade);
        life.setOnFinished(e -> {
            toastLifetimes.remove(life);
            toastStack.getChildren().remove(toast);
        });
        toast.getProperties().put(TOAST_LIFE, life);
        Kept.give(toast.onMouseEnteredProperty(), e -> { life.stop(); Kept.give(toast.opacityProperty(), 1); });
        Kept.give(toast.onMouseExitedProperty(), e -> {
            if (toastLifetimes.contains(life)) life.playFromStart();
        });
        toastLifetimes.add(life);
        life.play();
        return life;
    }

    /* =====================================================================
       TIME, AND WHAT THE MONTH IS WORTH

       The two things that used to be buttons in the column - Next Month and
       Simulate Multiple Months - became one round play button pinned to the
       bottom right, because it is the one control in the game that is true of
       every screen. A player reading the household books should not have to
       leave to advance a month. Since 0.7.21 it is in the header, beside the
       date (THE HEADER, clockBlock()).
       ===================================================================== */

    /**
     * Starts the frame loop. Called once, after the stage is up.
     *
     * An AnimationTimer rather than a Timeline because the DAY has to move
     * smoothly and the MONTH has to land exactly: a Timeline firing every
     * frame would do the same job with a KeyFrame in the way, and one firing
     * every month could not draw a day at all.
     *
     * PACED BY WHAT IT COSTS (UP2). The arithmetic is ClockPace's: a frame
     * runs the months that are due until they have taken MONTH_FRAME_MS (the
     * first always runs) and drops the time it could not run instead of
     * banking it; a redraw is measured from the draw to the end of the layout
     * pulse after it (the scene's post-layout listener below), and the next
     * waits REDRAW_SPACING times that, whether or not a month lands in the
     * frame; and the header's speed says when the months landed fall short of
     * the rung (paintSpeed()). The press rule (0.7.40) is untouched: nothing
     * is drawn while a button is down, and the first frame after the release
     * draws what is pending at once.
     */
    private void startClock() {
        if (clock != null) return;
        // A redraw's cost ends with the layout pass of the pulse it was made in (the timer's
        // handle runs inside the pulse, before its CSS and layout). Added once.
        scene.addPostLayoutPulseListener(() -> pace.redrawEnded());    // not pace::redrawEnded: that binds the pace of this call, and the field is not final (UP7b)
        clock = new javafx.animation.AnimationTimer() {
            @Override public void handle(long now) {
                // A disposed window no longer owns this scene; a harness may close it while the toolkit serves another window.
                if (stage == null || stage.getScene() != scene) {
                    stopToastLives(); // Disposal ends the window's toast animations.
                    if (receiptPulse != null) {
                        receiptPulse.stop(); // Disposal ends the window's receipt animation.
                        receiptPulse = null;
                    }
                    stop();
                    return;
                }
                if (lastFrame == 0) { lastFrame = now; return; }
                double dt = (now - lastFrame) / 1e9;
                lastFrame = now;
                // The first frame after a release (0.7.40): it draws what the press held back.
                boolean released = letGo;
                letGo = false;

                // ...and while a dialog is up (0.7.22): a confirmation's figures
                // are the ones its action will meet. A press of Borrow the same (UX15).
                if (!clockRunning || game == null || isGameMenu(currentScreen) || quitDialog != null || clockHeld || replayOn()) {    // (TR1) a replay's clock never runs
                    pace.idle(dt);
                    // A month landed and its redraw was throttled away; the
                    // clock has since stopped, so nothing else will draw it.
                    if (redrawPending && game != null && !isGameMenu(currentScreen) && !pressHeld) {
                        redrawPending = false;
                        drawPaced();
                    }
                    return;
                }

                // The frame clamp, and why it is there, are ClockPace.FRAME_CLAMP's now.
                int landed = pace.frame(dt, SPEEDS[speedIndex], SECONDS_PER_MONTH, () -> {
                    if (stopAtTheCap()) return true;        // (CAP1) the demo build plays no month at its cap
                    try {
                        game.toggleNextMonth();
                    } catch (RuntimeException | Error broken) {
                        // (SVS1, DS-SAVE finding 8) A month that threw has stopped the autosaves (Game.toggleNextMonth); the clock
                        // stops with it, so the player is told before the next month, not after the city is lost to a quiet one.
                        GameLog.failure("The simulation failed during month " + game.getMonth(), broken);
                        pausedBecause = "The simulation failed in this month. Autosaves are off until this city is loaded again; the details are in the log.";
                        clockRunning = false;
                        return true;
                    }
                    return stopIfSomethingHappened() | stopAtTheCap();
                });
                if (landed > 0) redrawPending = true;
                // (REV-CUR1 13) A month that moved the units clears the money typed and draws at once, never leaving it on show; a held press
                // too, since the reform aborted it (Kept, THE REFORM; delta 6, A): a box under the hand shows the new money before a key reaches it.
                if (landed > 0 && !capToShow && dropDraftsIfUnitsMoved()) {
                    redrawPending = false;
                    drawPaced();
                }
                // (CAP1) The month that reached the cap is drawn by the closing screen's way back, not here: the screen is up first.
                if (capToShow) {
                    capToShow = false;
                    showDemoEnd();
                    return;
                }
                if (!pressHeld && redrawPending && (released || pace.redrawDue())) {
                    redrawPending = false;
                    drawPaced();
                } else {
                    // The day still moves every frame - it is one label's text
                    // and it is what makes a paused-looking screen look alive.
                    paintDay();
                }
            }
        };
        clock.start();
    }

    /**
     * The month on show, told to the sound (SND1) as the frame lays it (placeFrame()): an alert red that was not, or a milestone, the
     * People page's own (PeopleScreen.milestone()). The reds are the alert row's, from the view it was just laid with, never measured
     * again; with no row on show (a menu) the month waits until there is one. Sound.month() takes a month once, so the redraws after
     * the first in a month cost a comparison. The readings are taken only in a player's window; a silent one reads nothing.
     */
    void hearTheMonth() {
        if (!sound.audible() || game == null || !cityOpen || replayOn() || frame == null) return;
        Alerts.View shown = alertRow().view();
        if (shown == null) return;
        sound.month(game.getMonth(), () -> {
            List<Alerts.Kind> reds = new ArrayList<>();
            for (Alerts.Alert a : shown.row()) if (a.isBad()) reds.add(a.kind());
            return reds;
        }, peopleScreen::milestone);
    }

    /** The clock's redraw of the open screen: begun for the pace, which takes its cost when the layout pass after it is done. */
    private void drawPaced() {
        dropDraftsIfUnitsMoved();
        pace.redrawStarted();
        redrawScreen.run();
    }

    /**
     * A PRESS IS NEVER REBUILT AWAY (0.7.40; see the clock's fields): a press
     * anywhere in the window holds the clock's redraw, and the release lets
     * it go once the release - and the click the scene makes of it - has
     * been delivered (a runLater, after both). Filters, so a node that
     * consumes the event still counts. A move with no button down, the
     * window losing the focus, or the window hidden, lets go as well, so a
     * release the window never saw cannot hold the screen still for ever.
     *
     * A press that takes its own node out of the window (the tour's last ring: its layer goes in the press) has its release sent
     * to that node apart from the window (Scene.MouseHandler, JavaFX 21: the gesture keeps the press's node, and retargets only a
     * node removed after its press), so the scene's filter never hears it. The press's node and every node it hangs from keep a
     * filter of their own for it, which lets go only on a node out of the scene: the release's way runs down from the top of
     * what was taken out, and every filter on that node hears it, whatever a filter beside it consumes - the tour's layer
     * consumes every release, and a press on its shade went to the shade beneath it (REV-TOUR2 deltas 6 and 7).
     */
    private void holdPresses() {
        scene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> {
            buttonsDown.add(e.getButton());
            clockHeld |= holdsClock(e.getTarget());
            setPressHeld(true);
            watchPressed(e.getTarget());
        });
        scene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, this::released);
        scene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_MOVED, e -> letAllGo());
        stage.focusedProperty().addListener((o, was, now) -> { if (!now) letAllGo(); });
        stage.addEventHandler(javafx.stage.WindowEvent.WINDOW_HIDDEN, e -> letAllGo());     // closed with a button down and the focus already gone (REV-TOUR2 delta 8)
    }

    /**
     * A release heard: its button up at once, and the hold let go once the release, and the click the scene makes of it, are
     * delivered (a runLater, after both) - if no button is down by then: a fresh press before it keeps its own hold.
     */
    private void released(javafx.scene.input.MouseEvent e) {
        buttonsDown.remove(e.getButton());
        javafx.application.Platform.runLater(() -> {
            if (buttonsDown.isEmpty()) {
                setPressHeld(false);
                watchPressed(null);
            }
        });
    }

    /** The node the gesture's press went to and the nodes it hung from then, while a button is down, each with a filter for a release sent to it out of the window. */
    private final List<javafx.scene.Node> pressedChain = new ArrayList<>();
    private final javafx.event.EventHandler<javafx.scene.input.MouseEvent> releasedApart = e -> {
        if (e.getSource() instanceof javafx.scene.Node n && n.getScene() != scene) released(e);
    };

    private void watchPressed(Object target) {
        javafx.scene.Node n = target instanceof javafx.scene.Node at ? at : null;
        if (!pressedChain.isEmpty() && pressedChain.get(0) == n) return;
        for (javafx.scene.Node at : pressedChain) at.removeEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, releasedApart);
        pressedChain.clear();
        for (javafx.scene.Node at = n; at != null; at = at.getParent()) {
            pressedChain.add(at);
            at.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, releasedApart);
        }
    }

    /** No button is down after all: a move without one, or the window gone from under the pointer. */
    private void letAllGo() {
        buttonsDown.clear();
        watchPressed(null);
        if (pressHeld) setPressHeld(false);
    }

    /** Whether what is pressed, or what it stands on, is something the clock waits for (HOLDS_CLOCK). */
    private static boolean holdsClock(Object target) {
        for (javafx.scene.Node n = target instanceof javafx.scene.Node at ? at : null; n != null; n = n.getParent()) {
            if (n.hasProperties() && Boolean.TRUE.equals(n.getProperties().get(HOLDS_CLOCK))) return true;
        }
        return false;
    }

    /** Holds the redraw, or lets it go - and says so on the scene, for TimeChart. */
    private void setPressHeld(boolean held) {
        if (pressHeld && !held) letGo = true;
        pressHeld = held;
        if (!held) clockHeld = false;
        scene.getProperties().put(PRESS_HELD, held);
    }

    /**
     * The open screen redrawn on the next frame no button is held on (0.7.40):
     * for a change made as a press takes the focus - Finances' ask, set as
     * its box is left - which a redraw at once would take from under the
     * release.
     */
    void redrawSoon() {
        redrawPending = true;
        letGo = true;
    }

    /** Whether a mouse button is down in the scene a node is in (0.7.40): what a redraw on a timer waits for. */
    static boolean pressHeld(javafx.scene.Node node) {
        javafx.scene.Scene s = node == null ? null : node.getScene();
        return s != null && Boolean.TRUE.equals(s.getProperties().get(PRESS_HELD));
    }

    /**
     * The day, repainted in place.
     *
     * Deliberately NOT a redraw. At 1x this runs sixty times a second and the
     * month behind it has not changed, so rebuilding the screen for it would be
     * rebuilding the same screen sixty times a second. One label's text.
     */
    private void paintDay() {
        if (chartFullClock != null) chartFullClock.setText(clockWords());
        paintSpeed();
        if (dayLabel == null) return;
        dayLabel.setText(CityCalendar.formatDay(game.getMonth(), pace.progress()));
    }

    /**
     * The speed's reading between the arrows (UP2, UP7): the speed reached, alone and in amber, in
     * place of the rung, when the months landed over the last two seconds add up to more than a tenth
     * under the rung ("39×" for a rung of 50×) and to a figure that is not the rung's own words;
     * null when the header reads the rung - the city keeps up, the window has not run its two
     * seconds, or the clock is stopped, because nothing is being reached then.
     */
    private String speedReached() {
        return clockRunning ? pace.reached(speedLabel(speedIndex), SPEEDS[speedIndex]) : null;
    }

    /** The reading's style: the figures' face at 11 px, in the header's heading colour at pace and in amber (WARN) when the city is short of the rung. */
    private static String speedStyle(boolean amber) {
        return "-fx-font-family: " + Palette.mono() + "; -fx-font-size: 11px;"
                + " -fx-text-fill: " + (amber ? Palette.WARN : Palette.TEXT_HEAD) + ";";
    }

    /** The least the reading is wide, in pixels: the width it held before UP7, so that at pace it sits where it did. */
    static final double SPEED_MIN_WIDTH = 34;

    /** The reading's one width, measured on its first draw. */
    private double speedWidth;

    /**
     * The reading's width, for ever (UP7): the widest text it can show - every rung's words and every
     * speed ClockPace can say it reached under the top rung - measured once in the label's own font
     * (the figures' face, 11 px), and never under SPEED_MIN_WIDTH.
     *
     * WHY. The reading grew to hold the rung and the speed reached after it, and the header's tiles
     * moved with it each time the city fell short and caught up. Now the label is the same width
     * whatever it says, and nothing beside it moves.
     */
    double speedWidth() {
        if (speedWidth == 0) {
            javafx.scene.text.Font font = Fonts.monoFont(11);
            double widest = 0;
            for (int i = 0; i < SPEEDS.length; i++) widest = Math.max(widest, TimeChart.textWidth(speedLabel(i), font));
            for (String text : ClockPace.reachedTexts(SPEED_TOP)) widest = Math.max(widest, TimeChart.textWidth(text, font));
            speedWidth = Math.max(SPEED_MIN_WIDTH, Math.ceil(widest));
        }
        return speedWidth;
    }

    /**
     * The reading, repainted in place and only where it changes (the words, the colour): no rebuild, and no
     * layout for a figure that is the same. The words and the colour come from one call of the pace.
     */
    void paintSpeed() {
        if (speedReading == null) return;
        String reached = speedReached();
        String text = reached != null ? reached : speedLabel(speedIndex);
        String style = speedStyle(reached != null);
        if (!text.equals(speedReading.getText())) speedReading.setText(text);
        if (!style.equals(speedReading.getStyle())) speedReading.setStyle(style);
    }

    /* =====================================================================
       THE CHART OVER THE WHOLE WINDOW (0.7.23)

       City History's full screen (HistoryScreen, FULL SCREEN): a pane laid
       over the whole window, as a dialog and the main menu are, so the rail,
       the panels and the header are under it. The clock is left as it was -
       running or paused - and its day ticks on the pane's own line, since
       the header's is covered. Esc, the pane's button, and any other screen
       taking over (clearMenu()) close it. F11 is separate: the window's own
       full screen, which this does not read or change. Since 0.7.61 the land
       office's map expands into the same pane (MapView), and "any other
       screen" is any but the one that laid it, whose redraws on the clock
       go on under the pane. Since MS1 (2026-10-26) the map's pane lies
       under the header, not over it: the header stays in view and drawn on
       the clock (showChartFullScreen()'s `underHeader`), and the clock line
       is the header's own.
       ===================================================================== */

    /** The chart's pane while it has the window, its clock line, and what closes it; null otherwise. */
    private javafx.scene.Node chartFull;
    private Label chartFullClock;
    private java.util.function.Consumer<Boolean> chartFullLeave;

    /** The screen that laid the pane (a clearMenu() name): its own redraws keep it, any other screen closes it (0.7.61: City History's chart, the land office's map). */
    private String chartFullOwner;

    /** The map W, A, S and D pan while it is over the window (0.7.135, batch E9): MapView's expand() sets it, its collapse() clears it. */
    private MapView panKeys;

    /** ...set, or cleared with null: the map that had them lets go of any key held, whose key-up it would no longer hear (REV-UX2). */
    void panKeysTo(MapView map) {
        if (panKeys != null && panKeys != map) panKeys.releaseKeys();
        panKeys = map;
    }

    /** The land office's map with its own head on the ground (the map over the window until UX2), or null: what a replay moves and Follow opens and closes. */
    private MapView landMap() {
        return panKeys != null && panKeys.landTools() ? panKeys : null;
    }

    /** The plain ground where it is in front of the page or beside the panel, or null: where a click opens a building's card (UX5). */
    private MapView groundMap() {
        return panKeys != null && !panKeys.landTools() ? panKeys : null;
    }

    /**
     * Lays the chart's pane over the whole window. `leave` is the screen's
     * own way back, which Esc calls with true - come back and redraw the
     * page - and P or another screen with false: the page is not what is
     * drawn next.
     */
    void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave) {
        showChartFullScreen(pane, clockLine, leave, false);
    }

    /**
     * ...or, with `underHeader` (MS1, the expanded map's: Jerus, 2026-10-26, "i should be able to see the top
     * part of the screen aka population, gdp, treasury, rate, exchange rate inflation all that i already see"),
     * laid over the window below its header instead of over all of it: the pane's top margin held at the
     * header's height by a listener, taken off when the pane leaves, so the clock and speed, the money block,
     * the five tiles, the rating and the inbox stay in view and drawn on the clock as ever - the header
     * itself, shared and not copied. City History's full screen keeps covering it.
     */
    void showChartFullScreen(Region pane, Label clockLine, java.util.function.Consumer<Boolean> leave, boolean underHeader) {
        if (chartFull != null) windowStack.getChildren().remove(chartFull);
        letGoOfHeader();
        hideTooltips();
        chartFull = pane;
        chartFullClock = clockLine;
        chartFullLeave = leave;
        chartFullOwner = currentScreen;
        if (clockLine != null) clockLine.setText(clockWords());
        if (underHeader && header != null) {
            StackPane.setAlignment(pane, Pos.TOP_LEFT);
            chartFullTop = headerHeight();
            StackPane.setMargin(pane, new javafx.geometry.Insets(chartFullTop, 0, 0, 0));
            chartFullHeaderHeight = (o, was, now) -> {
                chartFullTop = headerHeight();
                StackPane.setMargin(pane, new javafx.geometry.Insets(chartFullTop, 0, 0, 0));
            };
            header.heightProperty().addListener(chartFullHeaderHeight);
        }
        windowStack.getChildren().add(pane);
        replayCinematicPane(underHeader);       // (TR1) laid in cinematic mode, it starts at the window's top
    }

    /** The overlay's top margin while it lies under the header (MS1): the header's height, 0 when it covers the window. */
    private double chartFullTop;

    /** ...and the listener holding it there, or null. */
    private javafx.beans.value.ChangeListener<Number> chartFullHeaderHeight;

    /** The header's height as laid out, never under its own minimum (it has not been laid out before its first pulse). */
    private double headerHeight() {
        return Math.max(header.getHeight(), Palette.HEADER);
    }

    /** How far down the window the overlay starts: the header's height while it lies under it (MapView.fitPane() sizes the canvas to the room under), 0 over the whole window. */
    double chartFullTop() { return chartFullTop; }

    /** The header's listener removed and the overlay's margin back to none: the pane may be laid again, over all of the window or under it. */
    private void letGoOfHeader() {
        if (chartFullHeaderHeight != null && header != null) header.heightProperty().removeListener(chartFullHeaderHeight);
        chartFullHeaderHeight = null;
        if (chartFull != null && chartFullTop > 0) {
            StackPane.setMargin(chartFull, null);
            StackPane.setAlignment(chartFull, null);
        }
        chartFullTop = 0;
    }

    /**
     * A header control that opens a panel under the pane (the inbox's list) takes
     * the map away first (MS1), as another screen's coming does (clearMenu()): the panel would open hidden
     * under it. The controls that open a screen - a tile's History, the money block's Finances - come through
     * clearMenu() and need no call.
     */
    private void mapAwayFromHeader() {
        if (chartFull != null && chartFullTop > 0) leaveChartFullScreen(false);
    }

    /** Takes the pane off the window; the screen redraws its page. */
    void closeChartFullScreen() {
        letGoOfHeader();
        if (chartFull != null) windowStack.getChildren().remove(chartFull);
        chartFull = null;
        chartFullClock = null;
        chartFullLeave = null;
        chartFullOwner = null;
    }

    /** Esc, P or another screen: the screen's own way back, which calls closeChartFullScreen(). */
    private void leaveChartFullScreen(boolean redraw) {
        java.util.function.Consumer<Boolean> leave = chartFullLeave;
        if (leave != null) leave.accept(redraw); else closeChartFullScreen();
    }

    /** Whether a chart has the whole window. */
    boolean isChartFullScreen() { return chartFull != null; }

    /** Whether this screen - a clearMenu() name, "showHistoryMenu" - is the one on show: a late redraw asks before it draws. */
    boolean isShowing(String screen) { return screen != null && screen.equals(currentScreen); }

    /**
     * The game's clock in months (0.7.97, batch O13): the month and the share
     * of the next the clock has run - what the map's boats sail on
     * (MapView.BOAT_GAME_MONTHS). It stands while the clock is paused.
     */
    double clockMonths() {
        if (replayOn()) return replayClockMonths();     // (TR1) a replay's clock is stopped; its boats and trains sail on real time
        return game == null ? 0 : game.getMonth() + pace.progress();
    }

    /** The date and what the clock is doing, for a line that stands in for the header: "14 February 2151 · paused". */
    String clockWords() {
        return CityCalendar.formatDay(game.getMonth(), pace.progress()) + "  ·  "
                + (clockRunning ? "running at " + speedLabel(speedIndex) : "paused");
    }

    /** Whether a wheel event's target is inside a chart that takes the wheel (TimeChart.WHEEL_OWNER). */
    private static boolean overAChart(Object target) {
        javafx.scene.Node n = target instanceof javafx.scene.Node node ? node : null;
        while (n != null) {
            if (n.getProperties().containsKey(TimeChart.WHEEL_OWNER)) return true;
            n = n.getParent();
        }
        return false;
    }

    /**
     * Stops the clock when the city has something to say, if the player wants
     * that. Returns true if it stopped.
     *
     * THE INBOX ALREADY DECIDES WHAT IS WORTH INTERRUPTING FOR - urgent() is
     * "the newest unread notice whose condition still holds", and its own note
     * says it is null most of the time by design. Re-deciding that here would
     * be a second opinion about severity that drifts away from the first.
     *
     * ONE CONDITION INTERRUPTS ONCE. Keyed on the notice, so a player who
     * presses play again is not stopped by the same bank on the same month for
     * ever - which is what turns a useful stop into an unusable one.
     */
    private boolean stopIfSomethingHappened() {
        if (prefs == null || !prefs.isPauseOnEvents()) return false;
        Notice urgent = game.getInbox() == null ? null : game.getInbox().urgent();
        if (urgent == null) return false;
        String key = urgent.getKey() + "@" + urgent.getRaised();
        if (key.equals(pausedOnKey)) return false;
        pausedOnKey = key;
        pausedBecause = urgent.getTitle();
        clockRunning = false;
        return true;
    }

    /** Play, or pause. The one control the whole game now runs on. */
    void setClockRunning(boolean run) {     // package-private since TOUR1: the tour pauses the clock while it is up and puts it back as it was
        if (run && replayOn()) return;      // (TR1) a replay's clock never runs
        if (run && atTheCap()) {            // (CAP1) the demo build's clock at its cap: the closing screen again, and no month
            clockRunning = false;
            showDemoEnd();
            return;
        }
        clockRunning = run;
        if (run) {
            pausedBecause = null;
            lastFrame = 0;          // do not bank the time spent paused
            pace.restart();         // ...nor the months it ran before (UP2)
        }
    }

    /* =====================================================================
       THE DEMO'S END (CAP1, 2026-12-12).

       Jerus, 2026-12-11: Early Access in late January 2027, "and then cap the
       demo", at 1950. In the demo build (DemoCap.isDemoBuild(), a marker
       only "Build EXE.bat demo" puts in the jar) the clock stops when the
       city reaches January 1950, the closing screen comes up, and every
       press of play there brings it back instead of a month. Game.ourMonth
       refuses the month as well, so no other path plays past it. Every
       screen and the history stay open; a new city plays its own fifty
       years. The paid build never has the marker, so none of this runs.
       ===================================================================== */

    /** Asked for by the clock's frame when it stopped at the cap: the closing screen goes up after the frame, not inside it; leaveTheLastCity drops it (NGR1). */
    private boolean capToShow;

    /** Whether the city on show is at the demo build's cap. */
    private boolean atTheCap() {
        return game != null && DemoCap.stops(game.getMonth());
    }

    /** At the cap, the clock stopped and the closing screen asked for; false, and nothing done, anywhere else. */
    private boolean stopAtTheCap() {
        if (!atTheCap()) return false;
        clockRunning = false;
        capToShow = true;
        return true;
    }

    /** The closing screen, Continue's way back kept as Esc keeps it (showMainMenu) so "Read the city" returns to the screen it covered. */
    void showDemoEnd() {
        if (!currentScreen.isEmpty() && !isGameMenu(currentScreen)) resumeTo = redrawScreen;
        demoEndScreen.show();
    }

    /** Back from the closing screen to the city, on the screen it covered: Continue's way (showMainMenu). */
    void backToTheCity() {
        game.resumeGame();
        if (resumeTo != null) resumeTo.run(); else openCity();
    }

    /** "0.25×", "1×", "10×" - no trailing zeros on the round ones; the header's speed reads it (0.7.21: "×", the mockups', for "x"). */
    static String speedLabel(int index) {
        double s = SPEEDS[index];
        return (s == Math.floor(s) ? String.valueOf((int) s) : String.valueOf(s)) + "×";
    }

    /* =====================================================================
       TWELVE PIPS, AND ONE OF THEM MOVED.

       Jerus: "in the next month button, perhaps add something so that the
       player knows that a month passed or something, perhaps a small count of
       the month of the year."

       The date bar had said the date all along and it was not enough,
       because nothing about it MOVED, forty pixels from where the player was
       looking: the click was at the bottom right and the confirmation at the
       top left. So twelve pips sat beside the button, filled up to this
       month, and the current one popped when the month landed.

       Since 0.7.21 the clock is in the header and the date is beside the
       button, so the confirmation is at the click again; the pips went, and
       the month's figure under the date pops instead (clockBlock()). It pops
       only when the month CHANGES - the header is rebuilt on every redraw,
       and a figure that flashed on all of those would be noise.
       ===================================================================== */

    /** A quarter second of "that landed", on the figure the month just changed - and since 0.7.26 on the land office's figures the month moved. */
    static void popPip(Region pip) {
        javafx.animation.ScaleTransition pop =
                new javafx.animation.ScaleTransition(Duration.millis(130), pip);
        pop.setFromX(1);
        pop.setFromY(1);
        pop.setToX(1.25);
        pop.setToY(1.25);
        pop.setCycleCount(2);
        pop.setAutoReverse(true);
        // Through Kept.play: a figure that is kept (the clock's month) pops again from rest when a month lands
        // while the last pop still runs, and not twice over.
        Kept.play(pip, pop);
    }

    /* ===== THE REPLAY AND THE RECORDING (TR1, 2026-10-31) ===================
     *
     * The window's half of "Record this city" and "Replay a recording": the
     * code is ReplayMode (the list, entering and leaving, the time bar, the
     * keys) and InputRecorder (the input log); what is here is what they
     * cannot reach - this class's private fields - as small package-private
     * methods, and the cinematic mode's hiding of the window's chrome.
     * Nothing here runs in normal play: replayMode is idle and the recorder
     * writes only while the city on screen is recording.
     * ====================================================================== */

    /** The replay (the list of recordings, the copy on show, the time bar); null until first asked for (replayMode()). */
    private ReplayMode replayMode;

    /** The input log's recorder (TR1); null until start() has made the scene. */
    private InputRecorder inputRecorder;

    /** Whether cinematic mode is on: the header, the rail, the construction panel and its tab, the toasts, the inbox's list, the time bar and the mouse cursor hidden. */
    private boolean cinematic;

    /** The expanded map's pane while cinematic mode holds it at the window's top (it lay under the header), to put back under the header when cinematic mode ends. */
    private javafx.scene.Node cinematicLifted;

    /** Whether cinematic mode that is on keeps the header and the rail (TR2: Follow's clicks land where the player's layout put them). */
    private boolean cinematicKeepsChrome;

    /** The replay's mode, made when first asked for: the first main menu is drawn in start() before the recorder is, and a harness's window never starts. Package-private since TR2: FollowBench enters a recording through it. */
    ReplayMode replayMode() {
        if (replayMode == null) replayMode = new ReplayMode(this);
        return replayMode;
    }

    /** Called at the end of start(): the recorder listening to this scene. */
    private void startReplayAndRecording() {
        stage.addEventHandler(javafx.stage.WindowEvent.WINDOW_HIDDEN, e -> endPictures());
        replayMode();
        inputRecorder = new InputRecorder(this);
        inputRecorder.install(scene);
    }

    /**
     * The platform calls this as the last window goes: the input log is closed (flushed) with it, and the city is autosaved
     * as Quit autosaves it (UP6), unless a broken skip has suspended autosaves (UP6b). Pending writes finish before this returns.
     */
    @Override
    public void stop() {
        sound.close();      // (SND1) the music and the clips let go

        // The window's close autosaves like Quit (UP6; Jerus, 2026-10-23, on UP1's star 1: "Yes, autosave on close"): the real
        // city, never a replay's throwaway copy (Quit leaves the replay first, ReplayMode). Game uses the skip's completion
        // flag for both exits, preserving its return point after a broken month. Nothing is written before a city is in play.
        Game city = realCity();
        NightPictures last = exitSaveTried ? exitPicture : lastPicture();   // (SVS1) the close request's save already took its picture
        closeForExit(last);
        try { if (city != null && !exitSaveTried) city.saveForClose(); }   // (SVS1) unless the close request already saved it
        finally {
            if (last != null) {
                city.setSavePicture(null);
                last.finish();
            }
        }
    }

    /**
     * The final save's night picture (GLB1-A), set on the real city before its exit save, which takes it; with no city in play the
     * pictures end and there is none. SVS1 split this from closing the input log: an exit save can now be refused and the window
     * stay, so the log closes only once the exit goes ahead ({@link #closeForExit}), and a refusal gives the picture back
     * ({@link #picturesBack}).
     */
    private NightPictures lastPicture() {
        Game city = realCity();
        if (cityOpen && city != null) return finalPicture(city);
        endPictures();
        return null;
    }

    /** The exit goes ahead: the input log closed, if one is open, and the final picture finished by a shutdown hook. */
    private void closeForExit(NightPictures last) {
        if (inputRecorder != null) inputRecorder.close();
        if (last == null) return;
        // The exit comes once its save reported (SVS1 REV #11). Only this final job can still have a picture.
        try { Runtime.getRuntime().addShutdownHook(new Thread(last::finishAtExit, "Last night picture")); }
        catch (IllegalStateException closing) { last.close(); }
    }

    /** (SVS1) An exit save refused, the window stays: the final picture is dropped and the city's pictures carry on as before it. */
    private void picturesBack(Game city, NightPictures last) {
        if (last == null) return;
        city.setSavePicture(null);
        last.close();
        if (!replayOn() && !game.isReplayCopy()) beginPictures();
    }

    /** The close request's save landed with this final picture (SVS1): stop() finishes it rather than saving again. */
    private NightPictures exitPicture;

    private NightPictures pictures;

    private void beginPictures() {
        endPictures();
        pictures = new NightPictures(game.getGameFiles());
        game.setSavePicture(pictures::capture);
    }

    private void endPictures() {
        if (pictures != null) {
            Game city = replayOn() ? replayMode.realGame() : game;
            if (city != null) city.setSavePicture(null);
            pictures.close();
            pictures = null;
        }
    }

    void saveForGlobe() {
        NightPictures last = finalPicture(game);
        try { game.saveForQuit(); }
        finally {
            game.setSavePicture(null);
            last.finish();
        }
    }

    /** Cancel the old queue before the last save. A single-use worker takes only that save. */
    private NightPictures finalPicture(Game city) {
        endPictures();
        NightPictures last = new NightPictures(city.getGameFiles());
        city.setSavePicture(last::capture);
        return last;
    }

    /** Whether a replay is on: the game on screen is its throwaway copy. */
    boolean replayOn() {
        return replayMode != null && replayMode.isOn();
    }

    /** A key the replay takes (ReplayMode.key()); false when none is on. */
    private boolean replayKey(javafx.scene.input.KeyEvent e, boolean typing) {
        // A key Follow re-enacts (TR2) reaches the game's own handlers as it did in the sitting, not the replay's camera.
        if (reenactor != null && reenactor.isFiring()) return false;
        return replayMode != null && replayMode.key(e, typing);
    }

    /** Follow's re-enactor, made on first use (TR2). */
    private Reenactor reenactor;

    Reenactor reenactor() {
        if (reenactor == null) reenactor = new Reenactor(this);
        return reenactor;
    }

    /** Whether the focus is in a text field: the key handler's `typing`. */
    boolean typingNow() {
        return scene != null && scene.getFocusOwner() instanceof javafx.scene.control.TextInputControl field && field.getScene() == scene;
    }

    /**
     * Whether Esc would open the game menu now (TR2: Follow drops it then). The key handler gives Esc to the quit dialog, the full
     * chart, then the frame (a mark's card, the wide sheet, the panel, the borrow ticket: Frame.escapeTakes()); the expanded map's
     * card also takes the first Esc, and this cannot see that card, so with the map up it says yes: a dropped Esc that only closed
     * a card costs the ghost one key.
     */
    boolean escapeOpensMenu() {
        return quitDialog == null && chartFull == null
                && (frame == null || !frame.escapeTakes());      // (UX2) the frame's Esc comes first
    }

    /** Whether P (not typing) would open the game menu now: it does whenever no dialog is up, and it leaves the full chart on the way. */
    boolean pOpensMenu() {
        return quitDialog == null;
    }

    /** The clock the map's boats, trains and trucks sail on in a replay (ReplayMode.clockMonths()). */
    private double replayClockMonths() {
        return replayMode.clockMonths();
    }

    /** In a replay: the replay's own menu drawn in place of the main menu; false otherwise, and the main menu draws. */
    private boolean replayMenu() {
        return replayMode != null && replayMode.showMenu();
    }

    /** The list of recordings. */
    void showReplayList() {
        replayMode().showList(null);
    }

    /** The window's title for a replay, after openCity() has set the city's. */
    private void replayRetitle() {
        if (replayOn()) stage.setTitle(replayMode.title());
    }

    /** Whether a load in a replay leaves alone the map and its view: the land office's is the next shot's start, and the plain ground's (UX5) the one the sitting's next click is in. */
    private boolean replayKeepsMap() {
        return replayOn() && (landMap() != null || replayMonth && landScreen.mapView().grounded());
    }

    /** Set while a replay's other month of the city on show is put on (replayAnotherMonth()). */
    private boolean replayMonth;

    /** Another month of the replay's city on screen, loaded whole: as replayAnotherCity(), and the plain ground keeps its view, its card and its lit set, under a page too, as the sitting it replays did from month to month (UX5). */
    void replayAnotherMonth() {
        replayMonth = true;
        try {
            replayAnotherCity();
        } finally {
            replayMonth = false;
        }
    }

    /** The land office's map redrawn from the copy's new map (a quick step swapped it). */
    void replayMapChanged() {
        landScreen.replayMapChanged();
    }

    /** The view the input log keeps, {globe, a, b, scale, roll, plain} (MapView.replayView()): the land office's map's, else the plain ground's where that is in front of the page or beside the panel (UX5), else null. */
    double[] loggedMapView() {
        MapView m = landMap(), g = groundMap();
        double[] v = m != null ? m.replayView() : g != null ? g.replayView() : null;
        if (v == null) return null;
        double[] out = java.util.Arrays.copyOf(v, v.length + 1);
        out[v.length] = m == null ? 1 : 0;
        return out;
    }

    /** The plain ground's view as the map reads it, or null while it is not in front. */
    double[] replayGroundView() {
        MapView g = groundMap();
        return g == null ? null : g.replayView();
    }

    /** Whether Follow holds the plain ground in front to the view its log has (ReplayMode.holdsGround()): the input re-enacted on it moves no view. */
    boolean replayHoldsGround() {
        return groundMap() != null && replayMode != null && replayMode.holdsGround();
    }

    /** A logged view put on the plain ground: false, and nothing done, while it is not in front. */
    boolean replaySetGroundView(CameraPath.View view) {
        MapView g = groundMap();
        if (g == null || g.replayView() == null) return false;
        g.replayShowView(view);
        return true;
    }

    /** The replay's camera (MapView.replayCamera()), or null when no replay is on. */
    ReplayCamera replayCamera() {
        return replayMode != null && replayMode.isOn() ? replayMode.camera() : null;
    }

    /** The expanded map's view as a camera view (month 0), or null when it is not over the window (MapView.cameraView()). */
    CameraPath.View expandedMapCameraView() {
        MapView m = landMap();
        return m == null ? null : m.cameraView();
    }

    /** ...and the widest view the camera flies out to (MapView.cameraWhole()). */
    CameraPath.View expandedMapWhole() {
        MapView m = landMap();
        return m == null ? null : m.cameraWhole();
    }

    /** The expanded map's frames asked for (the camera has a move to make). */
    void replayWake() {
        MapView m = landMap();
        if (m != null) m.replayChanged();
    }

    /** A cancelled camera move releases its store now, even when Ready has stopped the map's frames (CM1b). */
    void replayCancelMove(ReplayCamera camera) {
        MapView m = landMap();
        if (m != null) m.cancelMove(camera);
    }

    /** The land office's map over the window on the city, as Expand opens it (the replay's M key). */
    void replayOpenMap() { openMapOn(null); }

    /** Whether the land office's map is over the window (TR2: Follow opens, closes and moves it as the log says). */
    boolean replayMapOpen() { return landMap() != null; }

    /** The expanded map closed, the office drawn again, as Esc does it; nothing when it is not over the window. */
    void replayCloseMap() {
        MapView m = landMap();
        if (m != null) m.collapse(true);
    }

    /** A logged view put on the expanded map, as the camera puts a view (MapView.replayShowView()); nothing when the map is not over the window or is on the other kind of ground. */
    void replaySetMapView(CameraPath.View view) {
        MapView m = landMap();
        if (m != null) m.replayShowView(view);
    }

    /** The rail tab a screen belongs to ("land", "bank"...), or "" for a screen that is on no tab (the game menus, the funding pages...). */
    String replayTabOf(String screen) {
        return screen == null ? "" : tabFor(screen);
    }

    /** Goes to the rail tab a screen belongs to, as pressing its rail button does (goHome); false when the screen is on no tab. */
    boolean replayGoTab(String screen) {
        String key = replayTabOf(screen);
        if (key.isEmpty()) return false;
        for (Tab t : tabs()) {
            if (t.key().equals(key)) {
                goHome(t);
                return true;
            }
        }
        return false;
    }

    /** The rail's keys, top to foot ("build", "land"... "rankings"): what PagePictures and UiSteadyCheck walk (UX1). */
    List<String> railKeys() {
        List<String> keys = new ArrayList<>();
        for (Tab t : tabs()) keys.add(t.key());
        return keys;
    }

    /** A rail entry's icon and its name on the rail, by its key (null for no such entry): the tour's rail card draws the rail's own (TOUR2). */
    String railIcon(String key) { for (Tab t : tabs()) if (t.key().equals(key)) return t.svg(); return null; }
    String railLabel(String key) { for (Tab t : tabs()) if (t.key().equals(key)) return t.label(); return null; }

    /**
     * A rail button pressed (UX2): its page again closes onto the map; any other opens it, the land office's map head
     * put away first. The walk's pressRail() below opens without the toggle.
     */
    void railPress(String key) {
        if (frame != null && frame.closes(key)) {
            frame.showGround();
            return;
        }
        if (frame != null) frame.leaveMapTools();
        pressRail(key);
    }

    /**
     * The first hour's seen steps (TOUR1): the one seam every screen passes, clearMenu(), names the screen drawn - Build's, Policy's,
     * and the Finances tab with its Borrow area on - and the step it is is put in seenSteps, so the advice box moves on from it.
     */
    private void noteSeen(String screen) {
        if (BuildScreen.SCREEN.equals(screen)) seenSteps.add(FirstHour.Step.BUILD);
        else if ("showPolicyMenu".equals(screen)) seenSteps.add(FirstHour.Step.POLICIES);
        else if ("showFinanceMenu".equals(screen) && financesScreen != null && "Borrow".equals(financesScreen.financeArea)) seenSteps.add(FirstHour.Step.DEBT);
    }

    /**
     * The advice box's next step done (TOUR1; the link in the console's quick-build wing): the game's own action for it, as its
     * own control does it - the clock's play (then the redraw), the page the alert's card names, the rail's Build, Policy and
     * History (opened, never closed onto the map as a second press of the rail would), and the Finances tab's Borrow at home.
     */
    void doNextStep(FirstHour.Next next) {
        switch (next.step()) {
            case PLAY -> {
                setClockRunning(true);
                redrawScreen.run();
            }
            case WARNING -> alertsScreen.go(next.page(), next.alert().kind());
            case BUILD -> openRail("build");
            case DEBT -> {
                if (frame != null) frame.leaveMapTools();
                financesScreen.open("Borrow", "At home", null);
            }
            case POLICIES -> openRail("policy");
            case QUIET -> openRail("reports");
        }
    }

    /** A rail page opened as its button opens it, the land office's map head put away first (railPress() without its toggle). */
    void openRail(String key) {     // package-private since TOUR1: the tour's cards open their page as the rail does
        if (frame != null) frame.leaveMapTools();
        pressRail(key);
    }

    /** The rail button with this key pressed, as the player's click does (goHome); false for a key the rail has not (UX1). */
    boolean pressRail(String key) {
        for (Tab t : tabs()) {
            if (t.key().equals(key)) {
                goHome(t);
                return true;
            }
        }
        return false;
    }

    // What ReplayMode needs of this class's private parts, one small method each.

    Stage replayStage() { return stage; }

    Scene replayScene() { return scene; }

    VBox replayPage() { return menuPage(); }

    Button replayButton(String text, String under, boolean primary) { return menuButton(text, under, primary); }

    boolean replayCityOpen() { return cityOpen; }

    void replaySetCityOpen(boolean open) { cityOpen = open; }

    Runnable replayResumeTo() { return resumeTo; }

    void replaySetResumeTo(Runnable again) { resumeTo = again; }

    void replayStopClock() { setClockRunning(false); }

    /** The player's own prefs while a replay's copy is on screen holding prefs of its own (replayHoldPrefs); null when none is. */
    private GamePrefs playerPrefs;

    /**
     * The copy takes prefs of its own (TR2-G): the player's values, in a copy that never writes (GamePrefs.copyForReplay), so a
     * click in the copy on the construction tab, a map toggle or the Reports' pins changes the copy's and no
     * more, in memory and on disk. One seam, at the replay's entry, in place of a guard in each handler that writes a pref.
     * The player's F11 on the window in a replay is not remembered for the same reason (the window is the film's there).
     */
    void replayHoldPrefs() {
        if (playerPrefs != null || prefs == null) return;
        playerPrefs = prefs;
        prefs = prefs.copyForReplay();
    }

    /** The replay is left: the player's own prefs are the window's again, as they were when it was entered. */
    void replayReleasePrefs() {
        if (playerPrefs == null) return;
        prefs = playerPrefs;
        playerPrefs = null;
    }

    /** Another city on screen (the copy's month loaded, or the real city given back): the per-city reset a load does, and the notices it already had not toasted. */
    void replayAnotherCity() {
        anotherCity();
        if (game != null && game.getInbox() != null) game.getInbox().markAllToasted(toasted);
    }

    void replayOpenCity() { openCity(); }

    void replayQuit() { showQuitDialog(); }

    void replayPlaceMenu(Runnable place) { placeMenu = place; }

    /** The layers that stay above the time bar: the title layer (the menu) and the dialog that is up. */
    javafx.scene.Node replayTitleLayer() { return titleLayer; }

    javafx.scene.Node replayDialog() { return quitDialog; }

    /** Whether a mouse button is down: nothing is rebuilt or loaded under a press (0.7.40). */
    boolean replayPressHeld() { return pressHeld; }

    /** Whether a menu of the game's own is up (the replay's menu, the list): the screens' keys and the time bar's step aside. */
    boolean replayGameMenuUp() { return isGameMenu(currentScreen); }

    void replayHideTooltips() { hideTooltips(); }

    /** The window's root: the BorderPane the header, the rail and the stage hang off, the first layer of windowStack. */
    BorderPane replayRoot() {
        return windowStack != null && !windowStack.getChildren().isEmpty()
                && windowStack.getChildren().get(0) instanceof BorderPane root ? root : null;
    }

    /** Whether cinematic mode is on. */
    boolean isCinematic() { return cinematic; }

    /** Whether cinematic mode is on and takes the chrome away (not the form Follow keeps, TR2): what a map expanded in it follows. */
    boolean cinematicHidesChrome() { return cinematic && !cinematicKeepsChrome; }

    /**
     * Cinematic mode on or off (ReplayMode: the C key and the bar's button). On, the header, the rail (the minimap at its foot),
     * the construction panel and its tab, the toasts and the inbox's list are taken off the window - taken out of their parents
     * rather than hidden, because the screens show and hide them on every redraw and would show them again - and the mouse
     * cursor is none; the expanded map's pane, which lay under the header, starts at the window's top, and the map takes its
     * own chrome away (MapView.setCinematic()). Off, every one of them goes back where it was, in the order it was. The page on
     * show stays. The time bar is ReplayMode's.
     */
    void replayCinematic(boolean on) {
        replayCinematic(on, false);
    }

    /**
     * ...and, with {@code keepChrome} (TR2, while Follow plays), the header and the rail stay and the map's pane stays under the
     * header: the player's clicks that Follow re-enacts land where his layout put them. Asked for the other form while one is on,
     * it takes the first back and then makes the second.
     */
    void replayCinematic(boolean on, boolean keepChrome) {
        BorderPane root = replayRoot();
        if (root == null || stagePane == null) return;
        if (on == cinematic && (!on || keepChrome == cinematicKeepsChrome)) return;
        if (cinematic) {
            if (!cinematicKeepsChrome) {       // the kept form took nothing off
                root.setTop(header);
                root.setLeft(tabRail);
                stagePane.getChildren().addAll(constructionPanel, toastStack, frame.alerts.tip);
                liftChartPane(false);
            }
            Kept.give(scene.cursorProperty(), null);
            cinematic = false;
            cinematicKeepsChrome = false;
        }
        if (on) {
            cinematic = true;
            cinematicKeepsChrome = keepChrome;
            hideTooltips();
            // Kept, the whole layout stays as the player had it: the header, the rail, the construction tab and the panels over the page.
            if (!keepChrome) {
                root.setTop(null);
                root.setLeft(null);
                stagePane.getChildren().removeAll(constructionPanel, toastStack, frame.alerts.tip);
            }
            Kept.give(scene.cursorProperty(), javafx.scene.Cursor.NONE);
            if (!keepChrome) liftChartPane(true);
        }
        // The expanded map keeps its own chrome in the kept form too: its canvas is then the size the player's clicks were made on.
        // ...and the map on the ground, plain or with the land office's head (UX2).
        MapView m = game == null ? null : landScreen.mapView();
        if (m != null && m.grounded()) m.setCinematic(on && !keepChrome);
        if (frame != null) frame.cinematic(on && !keepChrome);
    }

    /** A pane laid under the header while cinematic mode is on (showChartFullScreen()) starts at the window's top. */
    private void replayCinematicPane(boolean underHeader) {
        if (cinematic && !cinematicKeepsChrome && underHeader) liftChartPane(true);
    }

    /** The expanded map's pane at the window's top (chartFullTop() 0, no margin) or, ending cinematic mode, back under the header as it was. */
    private void liftChartPane(boolean lift) {
        if (lift) {
            if (chartFull != null && chartFullTop > 0) {
                cinematicLifted = chartFull;
                chartFullTop = 0;
                StackPane.setMargin(chartFull, null);
            }
        } else {
            // Only the very pane that was lifted: the pane may have gone, and another one over the whole window may be there.
            if (cinematicLifted != null && cinematicLifted == chartFull && header != null) {
                chartFullTop = headerHeight();
                StackPane.setMargin(chartFull, new javafx.geometry.Insets(chartFullTop, 0, 0, 0));
            }
            cinematicLifted = null;
        }
    }
}
