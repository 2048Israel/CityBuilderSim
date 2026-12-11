package ham.citybuildersim.ui;

import ham.citybuildersim.EconomyManager;
import ham.citybuildersim.FirstHour;
import ham.citybuildersim.Game;
import ham.citybuildersim.GameFiles;
import ham.citybuildersim.PolicyPreview;
import ham.citybuildersim.SaveHeader;
import ham.citybuildersim.Sector;
import ham.citybuildersim.TaxPolicy;
import ham.citybuildersim.Unemployment;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import java.util.function.ToDoubleFunction;

import static ham.citybuildersim.ui.Pieces.*;

/**
 * The opening policies: the popup between "Found the city" and the city's first month, where its promises - pensions,
 * EI, food assistance and subsidies - are set, or the city starts as it stands (FO2, 2026-11-30; one page since UX23).
 *
 * WHY. A city is founded promising nothing (OP1, TaxPolicy.openAtFounding()), and what it promises could be set only
 * once it was open, down in the Policy tab, so a founding's retired had no income until the player found it (BO1-S).
 * Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up some policies before
 * game start, aka pension food assistance amd ei, subsidy. like same as in policy acreen just immediately available the
 * pmayer can just click and set or just skip and done".
 *
 * ONE PAGE, BY WHOM (UX23, mockup 17). It had four tabs, and each card counted its own dial alone: with both pension dials
 * moved, one card said the treasury pays $4,229 and the other $2,568, where together it is $1,091. Now the page has what
 * the city starts paying at its head - out of the treasury a month, raised for the promises, what a payslip loses - and four
 * rows by whom: seniors, the out of work, the hungry, sectors. Every figure on it is read of the policy with EVERYTHING
 * staged put through a copy (PolicyScreen.stagedPolicy(), through PolicyPreview), against the city as it stands: Start
 * puts every staged dial on the city together, so a figure that counted a dial alone would be a figure of no city. A dial
 * is PolicyScreen's own Ladder, on its Lever's ends, step and reading, today's value ticked on it and a change in the
 * accent; a sector is a chip to tick. Every promise stays on Policy, under Promises, to set or take back whenever.
 *
 * NOTHING REACHES THE CITY UNTIL START. "Start as it stands" (and Esc) is a founding nobody touched: no dial, no subsidy and
 * no line in the decision log. "Start the city" (and Enter) puts the staged set on the city through the dials' own setters
 * (PolicyScreen.applyOpening()). Every change staged is a chip, and a chip takes its change out.
 *
 * A GAME MENU, NOT A DIALOG (UserInterface.GAME_MENUS). It is drawn over the founding screen's dimmed backdrop and
 * redrawn as any screen is, so a dial's redraw is ui.redraw(); the clock stands still on it, the rail and the keys are
 * away, and a replay's Follow drops what was clicked on it, as it does what was clicked on the founding screen.
 *
 * THE DEFAULTS BUTTON (TOUR1, 2026-12-11; Jerus: "Yes, send it"). A first city meets this page as a wall of rows before its
 * first month. So on a first city - the window's save folder holds no saved city, in any slot or the autosave, as the main menu's
 * YOUR CITIES and Continue read it - one button stands at the top of the panel, on the title's row and above the rows,
 * FirstHour.DEFAULTS, and it is the button Enter presses while nothing is staged. It is "Start as it stands" by another name: nothing staged, no dial moved, no subsidy, no decision
 * logged. Nothing is hidden - the rows, the dials and both buttons below stay - and a later city's page is as it was.
 *
 * DRAWN KEPT (Kept), from a pool of its own: a dial moved sets its figures on the nodes on show.
 */
final class OpeningPolicies {

    /** This screen's name for keepMenu(), the key filter and isGameMenu(). */
    static final String SCREEN = "showOpeningPolicies";

    /** The panel's width: the three figures of its head across, and a row's who beside its two dials. */
    static final double PANEL = 1320;

    /** The panel's padding, left and right, the founding panel's. */
    static final double PANEL_PAD = 40;

    /** The rows' height, held whatever is staged so the buttons never move: the four rows whole with their figures moved, and the sectors unfolded scroll inside it. */
    static final double ROWS = 470;

    /** The least the rows' scroller gives way to on a short window. */
    static final double ROWS_LEAST = 160;

    /** The staged list's height, two rows of its chips, held with nothing staged so the buttons never move. */
    static final double STAGED = 62;

    /** How wide the who of a row is: its name, what it is, and what it pays. */
    static final double WHO = 460;

    /** How wide one dial is: its name over its Ladder. */
    static final double DIAL = 330;

    /** How many sectors show before "+ more" opens the rest. */
    static final int SECTORS_SHOWN = 12;

    /** The property a row of the page carries its name under, for a harness to find it by. */
    static final String ROW = "opening.row";

    /** The property a dial carries its key under, for a harness to find it by. */
    static final String DIAL_KEY = "opening.dial";

    /** The property the head carries, for a harness to find it by. */
    static final String HEAD = "opening.head";

    private final UserInterface ui;

    OpeningPolicies(UserInterface ui) { this.ui = ui; }

    /** The nodes this popup made at its last draw, handed back to it at the next. */
    final Kept.Pool pool = new Kept.Pool();

    /** Whether the sectors past the first few are shown. */
    private boolean moreOpen;

    /** Whether this city is the player's first (TOUR1), asked as the popup comes up: the defaults button is on a first city's page only. */
    private boolean firstCity;

    /** Whether the Enter that founded the city is still held: its repeats start nothing. */
    private boolean enterHeld;

    /* ----- up and away ----- */

    /** Up, on the city just founded: nothing staged - nothing of the last city's among it. */
    void show() {
        leaveCity();
        firstCity = noSavedCity();
        ui.policyScreen.dropProposal();
        pool.forget();
        draw();
    }

    /** Whether the window's save folder holds no saved city: none readable here in slots 1 to 10, none in the autosave - what YOUR CITIES and Continue read (UserInterface.headerOf()). */
    private boolean noSavedCity() {
        for (int slot = GameFiles.AUTOSAVE_SLOT; slot <= GameFiles.SLOT_COUNT; slot++) {
            SaveHeader header = ui.headerOf(slot);
            if (header != null && header.isReadableHere()) return false;
        }
        return true;
    }

    /** Whether Enter presses the defaults button: on a first city, while nothing is staged (with something staged, Enter starts the city with it, as ever). */
    private boolean enterIsDefaults() { return firstCity && changes().isEmpty(); }

    /** Nothing of the last city's popup: its sectors folded, no Enter held, and no first city's button (NGR1; UserInterface.leaveTheLastCity()). */
    void leaveCity() {
        moreOpen = false;
        enterHeld = false;
        firstCity = false;
    }

    /** Whether the popup is what the window shows. */
    boolean isUp() { return SCREEN.equals(ui.currentScreen); }

    /** "Start the city": the promises staged, put on the city; and the city opens. */
    void start() {
        if (!isUp()) return;
        ui.policyScreen.applyOpening();
        leave();
    }

    /** "Start as it stands": nothing put on the city, whatever was staged: it opens as it was founded. */
    void startAsItStands() {
        if (!isUp()) return;
        ui.policyScreen.dropProposal();
        leave();
    }

    /** "Use the defaults" (a first city's, TOUR1): what the form's defaults are - nothing staged, the city as founded, so exactly "Start as it stands". */
    void useDefaults() { startAsItStands(); }

    private void leave() {
        // A tooltip still up would hang over the map.
        UserInterface.hideTooltips();
        ui.openCity();
        pool.forget();
        ui.offerTour();     // (TOUR1) the city is open: a player's window offers the tutorial, once for this founding
    }

    /* ----- the keys ----- */

    /** Enter founded the city, and is down: it starts nothing until it is let go. */
    void heldEnter() { enterHeld = isUp(); }

    /** A key let go. */
    void released(KeyCode code) {
        if (code == KeyCode.ENTER) enterHeld = false;
    }

    /** A key pressed while the popup is up: Enter starts, Esc starts as it stands, P opens no menu over it. True when the key was one of them. */
    boolean key(KeyCode code) {
        if (!isUp()) return false;
        switch (code) {
            case ENTER -> { if (!enterHeld) { if (enterIsDefaults()) useDefaults(); else start(); } }
            case ESCAPE -> startAsItStands();
            case P -> { }
            default -> { return false; }
        }
        return true;
    }

    /* ----- the dials, as PolicyScreen's Levers have them ----- */

    /** One of the five dials: its staged key, its name on the page and on its chip, what it is of, the city's value, its top, its step and how it reads. */
    record Dial(String key, String name, String chip, String of, ToDoubleFunction<TaxPolicy> now, double max, double step, DoubleFunction<String> read) {
        /** The dial as PolicyScreen's Lever has it, at the city's own value: its ends, its step and its reading are the one source of every word about it. */
        PolicyScreen.Lever lever(TaxPolicy policy) {
            return new PolicyScreen.Lever(key, name, now.applyAsDouble(policy), 0, max, step, read, v -> { });
        }
    }

    /** The dials, in the order of their rows. */
    static final List<Dial> DIALS = List.of(
            new Dial("contrib", "What workers pay in", "Pension contribution", "of every wage", TaxPolicy::getContributionRate,
                    TaxPolicy.MAX_CONTRIBUTION, .0025, Money::pct2),
            new Dial("pension", "What seniors receive", "Pension", "of the founding unskilled wage", TaxPolicy::getPensionReplacement,
                    TaxPolicy.MAX_REPLACEMENT, .01, PolicyScreen::pct0),
            new Dial("eiPremium", "What workers pay for EI", "EI premium", "of every wage", TaxPolicy::getEiPremiumRate,
                    TaxPolicy.MAX_EI_PREMIUM, .0005, Money::pct2),
            new Dial("eiBenefit", "What EI replaces", "EI benefit", "of the wage they lost", TaxPolicy::getEiBenefitRate,
                    TaxPolicy.MAX_EI_BENEFIT, .01, PolicyScreen::pct0),
            new Dial("foodAssistance", "Food assistance", "Food assistance", "of an eligible household's baskets", TaxPolicy::getFoodAssistance,
                    TaxPolicy.MAX_FOOD_ASSISTANCE, .05, PolicyScreen::pct0));

    /** A dial by its key. */
    static Dial dial(String key) {
        for (Dial d : DIALS) if (d.key().equals(key)) return d;
        throw new IllegalArgumentException("no dial " + key);
    }

    /* ----- what is staged ----- */

    /** One staged change in the list: what it is, and what takes it back out. */
    record Change(String key, String words, Runnable out) { }

    /** Every staged change: the dials in their rows' order, then the sectors protected as one. */
    List<Change> changes() {
        PolicyScreen policy = ui.policyScreen;
        List<Change> out = new ArrayList<>();
        for (Dial d : DIALS) {
            if (!policy.isStaged(d.key())) continue;
            PolicyScreen.Lever lever = d.lever(policy.policy());
            out.add(new Change(d.key(), d.chip() + " " + lever.read().apply(lever.current()) + " → " + lever.read().apply(policy.staged(d.key(), lever.current())),
                    () -> policy.unstage(d.key())));
        }
        List<Sector> sectors = new ArrayList<>();
        for (Sector s : ui.game.getSectors().all()) if (policy.isStaged(PolicyScreen.subsidyKey(s))) sectors.add(s);
        if (!sectors.isEmpty()) {
            out.add(new Change("subsidies", sectors.size() == 1 ? sectors.get(0).label() + " protected" : sectors.size() + " sectors protected",
                    () -> { for (Sector s : sectors) policy.unstage(PolicyScreen.subsidyKey(s)); }));
        }
        return out;
    }

    /* ----- the drawing ----- */

    void draw() {
        ui.keepMenu(SCREEN, this::draw, pool, this::panel);
    }

    /** The panel in the middle of the window, over the founding screen's dimmed backdrop. */
    private void panel() {
        Node top = firstCity ? Kept.scope("top", this::titleWithDefaults) : title();
        Label lead = PolicyScreen.words("The promises the city starts with, by whom they are for. Change any before the first month, or start as it"
                + " stands: every one stays on Policy › Promises, to set or take back whenever you want.", Palette.SIZE_BODY, Palette.TEXT_LABEL);
        lead.setMaxWidth(PANEL - 2 * PANEL_PAD);

        Node head = Kept.scope("head", this::head);
        ScrollPane body = Kept.scope("rows", this::rows);
        VBox.setVgrow(body, Priority.ALWAYS);
        Node staged = Kept.scope("staged", this::staged);
        Node bar = Kept.scope("bar", this::bar);

        VBox panel = Kept.column(10, top, lead, head, body, staged, bar);
        panel.setPrefWidth(PANEL);
        panel.setMinWidth(PANEL);
        panel.setMaxWidth(PANEL);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        panel.setStyle("-fx-padding: 20 " + PANEL_PAD + " 18 " + PANEL_PAD + ";"
                + " -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 14;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 14;");
        StackPane page = Kept.stack(panel);
        page.setStyle("-fx-padding: 16;");
        Kept.set(ui.titleContent().getChildren(), List.of(page));
    }

    private Label title() {
        Label title = Kept.label("Opening policies");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + Palette.TEXT_HEAD + ";");
        return title;
    }

    /**
     * A first city's title row (TOUR1): the title, and at its right FirstHour.DEFAULTS, the one click past the form and the button Enter presses
     * while nothing is staged. On the title's row, not a row of its own: at 1536 x 864 the four rows stand whole with nothing to scroll, and a row
     * more would take that from them.
     */
    private Node titleWithDefaults() {
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(10, title(), gap, Kept.scope("defaults", this::defaults));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The defaults button: FirstHour.DEFAULTS, pressed it is "Start as it stands". */
    private Button defaults() {
        Button defaults = Kept.of(Button.class, Button::new);
        defaults.setText(FirstHour.DEFAULTS);
        defaults.setFocusTraversable(false);
        defaults.setDefaultButton(changes().isEmpty());
        defaults.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + Palette.GOOD + "; -fx-background-radius: 8;"
                + " -fx-border-color: transparent; -fx-padding: 12 26 12 26; -fx-cursor: hand;");
        Kept.give(defaults.onActionProperty(), e -> useDefaults());
        return defaults;
    }

    /* ----- what the city starts paying ----- */

    /**
     * What the city starts paying: out of the treasury a month, raised for the promises, and what a payslip loses, each as it stands
     * and then as everything staged would have it - the one preview (PolicyScreen.stagedPolicy()).
     */
    private Node head() {
        Game game = ui.game;
        TaxPolicy now = ui.policyScreen.policy(), then = ui.policyScreen.stagedPolicy();
        HBox head = Kept.row(0,
                Kept.scope("treasury", () -> cell(Effect.of("OUT OF THE TREASURY, A MONTH", PolicyPreview.promisesCostUnder(game, now),
                        PolicyPreview.promisesCostUnder(game, then), PolicyScreen::amount), "pensions, EI and food help, less what the premiums raise")),
                Kept.scope("raised", () -> cell(Effect.of("RAISED FOR THEM", PolicyPreview.promisesRaisedUnder(game, now),
                        PolicyPreview.promisesRaisedUnder(game, then), PolicyScreen::amount), "the pension contribution and the EI premium, off the payroll")),
                Kept.scope("payslip", () -> cell(Effect.of("A PAYSLIP LOSES", now.payslipShare(null), then.payslipShare(null), Money::pct2),
                        "the wage tax and the premiums")));
        head.getProperties().put(HEAD, "head");
        head.setStyle("-fx-padding: 8 14 8 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8;");
        return head;
    }

    /** One head figure: its caption, as it stands in muted words and then the staged figure in the accent (the one figure, when nothing moves it), and a line. */
    private Node cell(Effect e, String line) {
        boolean moved = e.moved();
        Label caption = Kept.label(e.label());
        caption.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        Label before = Kept.label(e.fmt().apply(e.before()));
        before.setStyle(Palette.figure(moved ? Palette.SIZE_SECTION : Palette.SIZE_LEAD, moved ? Palette.TEXT_MUTED : Palette.TEXT_HEAD));
        HBox figure = Kept.row(8, before);
        figure.setAlignment(Pos.BASELINE_LEFT);
        if (moved) {
            figure.getChildren().addAll(Kept.scope("moved", () -> {
                Label arrow = Kept.label("→");
                arrow.setStyle(Palette.words(Palette.SIZE_SECTION, Palette.TEXT_MUTED));
                Label after = Kept.label(e.fmt().apply(e.after()));
                after.setStyle(Palette.figure(Palette.SIZE_LEAD, Palette.ACCENT));
                return List.of(arrow, after);
            }));
        }
        Label says = PolicyScreen.words(line, Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        VBox cell = Kept.column(2, caption, figure, says);
        cell.setPrefWidth((PANEL - 2 * PANEL_PAD - 28) / 3);
        cell.setMinWidth((PANEL - 2 * PANEL_PAD - 28) / 3);
        cell.setMaxWidth((PANEL - 2 * PANEL_PAD - 28) / 3);
        return cell;
    }

    /* ----- the four rows, by whom ----- */

    /** The four rows - seniors, the out of work, the hungry, sectors - scrolling where they are taller than their room. */
    private ScrollPane rows() {
        PolicyScreen policy = ui.policyScreen;
        EconomyManager em = ui.game.getEconomyManager();
        Unemployment u = ui.game.getUnemployment();
        TaxPolicy now = policy.policy(), then = policy.stagedPolicy();
        Game game = ui.game;

        VBox rows = Kept.column(8);
        rows.setMaxWidth(Double.MAX_VALUE);
        rows.getChildren().add(Kept.scope("seniors", () -> row("seniors", Icons.CANE, Palette.MONEY, "Seniors",
                "a flat pension, paid to every senior in the city, and what is charged on every wage to pay for it",
                PolicyScreen.seniorsBasis(em) + " " + policy.payrollBasis(em, "last month's"),
                List.of(Effect.of("each senior gets", now.pensionPerSenior(), then.pensionPerSenior(), Money::moneyFull),
                        Effect.of("paid", em.pensionsPaidUnder(now), em.pensionsPaidUnder(then), PolicyScreen::amount),
                        Effect.of("collected", em.contributionsAt(now.getContributionRate()), em.contributionsAt(then.getContributionRate()), PolicyScreen::amount),
                        Effect.of("covered", em.pensionsPaidUnder(now) > 0 ? PolicyPreview.pensionCoverageUnder(game, now) : Double.NaN,
                                em.pensionsPaidUnder(then) > 0 ? PolicyPreview.pensionCoverageUnder(game, then) : Double.NaN,
                                v -> Double.isNaN(v) ? "of no pension paid" : PolicyScreen.pct0(v)),
                        Effect.of("the treasury pays", PolicyPreview.pensionGapUnder(game, now), PolicyPreview.pensionGapUnder(game, then), PolicyScreen::amount)),
                dials("contrib", "pension"))));
        rows.getChildren().add(Kept.scope("outOfWork", () -> row("outOfWork", Icons.STAFF, Palette.MONEY, "The out of work",
                "EI: of the wage a claimant lost, for twelve months, up to the insured maximum of " + Money.moneyFull(policy.insuredMaximum(u)) + " a month"
                        + (u.getInsuredCap() > 0 ? "" : " at today's unskilled wage"),
                policy.payrollBasis(em, "last month's") + " " + PolicyScreen.claimantsBasis(u),
                List.of(Effect.of("paid a month", u.benefitsAt(now.getEiBenefitRate()), u.benefitsAt(then.getEiBenefitRate()), PolicyScreen::amount),
                        Effect.of("a claimant's cheque", u.benefitPerClaimantAt(now.getEiBenefitRate()), u.benefitPerClaimantAt(then.getEiBenefitRate()), Money::moneyFull),
                        Effect.of("raised", em.premiumAt(now.getEiPremiumRate()), em.premiumAt(then.getEiPremiumRate()), PolicyScreen::amount)),
                dials("eiPremium", "eiBenefit"))));
        rows.getChildren().add(Kept.scope("hungry", () -> row("hungry", Icons.FOOD, Palette.PEOPLE, "The hungry",
                "a voucher for households whose baskets take over half of what is left after bills",
                "Against the last sale: a voucher bids, so who gets the baskets moves too.",
                List.of(Effect.of("households hold one", PolicyPreview.foodAssistanceHouseholdsAt(game, now.getFoodAssistance()),
                                PolicyPreview.foodAssistanceHouseholdsAt(game, then.getFoodAssistance()), Money::people),
                        Effect.of("baskets paid", PolicyPreview.foodAssistanceBasketsAt(game, now.getFoodAssistance()),
                                PolicyPreview.foodAssistanceBasketsAt(game, then.getFoodAssistance()), Money::people),
                        Effect.of("a month, at the last sale", PolicyPreview.foodAssistanceAt(game, now.getFoodAssistance()),
                                PolicyPreview.foodAssistanceAt(game, then.getFoodAssistance()), PolicyScreen::amount)),
                dials("foodAssistance"))));
        rows.getChildren().add(Kept.scope("sectors", () -> row("sectors", Icons.SECTOR, Palette.BUSINESS, "Sectors",
                "a protected sector is topped up to break-even any month it loses money, so it never sells its plants to pay a bill",
                "What it costs is not known until a month has lost money.", List.of(), sectors())));

        ScrollPane scroller = Kept.of(ScrollPane.class, ScrollPane::new);
        if (scroller.getContent() != rows) scroller.setContent(rows);
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setPrefHeight(ROWS);
        scroller.setMinHeight(ROWS_LEAST);
        scroller.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        return scroller;
    }

    /** One row: its edge (in the accent once a dial of it is staged), its icon, who it is for and what it pays, and at the right its dials. */
    private Node row(String key, String svg, String colour, String name, String says, String basis, List<Effect> pays, Node dials) {
        boolean changed = changed(key);
        Region edge = Kept.region();
        edge.setMinWidth(3);
        edge.setPrefWidth(3);
        edge.setMaxWidth(3);
        edge.setStyle("-fx-background-color: " + (changed ? Palette.ACCENT : Palette.EDGE) + "; -fx-background-radius: 2;");
        Node icon = Kept.scope("icon", () -> iconSquare(svg, colour, 34, 18));

        Label title = Kept.label(name);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        VBox who = Kept.column(3, title, PolicyScreen.words(says, Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        if (!pays.isEmpty()) {
            FlowPane figures = Kept.flow(14, 2);
            figures.setPrefWrapLength(WHO);
            for (Effect e : pays) figures.getChildren().add(Kept.scope("pays:" + e.label(), () -> pays(e)));
            who.getChildren().add(figures);
        }
        who.getChildren().add(PolicyScreen.words(basis, Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        who.setPrefWidth(WHO);
        who.setMinWidth(WHO);
        who.setMaxWidth(WHO);

        HBox row = Kept.row(14, edge, icon, who, dials);
        row.setAlignment(Pos.TOP_LEFT);
        row.getProperties().put(ROW, name);
        row.setStyle("-fx-padding: 8 12 8 0; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8;");
        return row;
    }

    /** Whether a row has a change of its own staged: a dial of it, or a sector. */
    private boolean changed(String key) {
        PolicyScreen policy = ui.policyScreen;
        return switch (key) {
            case "seniors" -> policy.isStaged("contrib") || policy.isStaged("pension");
            case "outOfWork" -> policy.isStaged("eiPremium") || policy.isStaged("eiBenefit");
            case "hungry" -> policy.isStaged("foodAssistance");
            default -> ui.game.getSectors().all().stream().anyMatch(s -> policy.isStaged(PolicyScreen.subsidyKey(s)));
        };
    }

    /** One figure of what a row pays: its words, the figure as it stands in muted ink and, once staged, the staged figure in the accent. */
    private Node pays(Effect e) {
        Label words = Kept.label(e.label());
        words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        boolean moved = e.moved();
        Label before = Kept.label(e.fmt().apply(e.before()));
        before.setStyle(Palette.figure(Palette.SIZE_BODY, moved ? Palette.TEXT_MUTED : Palette.TEXT_HEAD));
        HBox one = Kept.row(4, words, before);
        one.setAlignment(Pos.BASELINE_LEFT);
        if (moved) {
            one.getChildren().addAll(Kept.scope("moved", () -> {
                Label arrow = Kept.label("→");
                arrow.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                Label after = Kept.label(e.fmt().apply(e.after()));
                after.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.ACCENT));
                return List.of(arrow, after);
            }));
        }
        return one;
    }

    /** The dials of a row side by side. */
    private Node dials(String... keys) {
        HBox dials = Kept.row(16);
        for (String key : keys) dials.getChildren().add(Kept.scope("dial:" + key, () -> dial(ui.policyScreen, dial(key))));
        return dials;
    }

    /**
     * One dial: its name, and PolicyScreen's own Ladder on its Lever's ends, step and reading, today's value ticked on the track and
     * what is staged in the accent. The thumb stages; a thumb brought back to today's value takes the change out (PolicyScreen.ownLadder()).
     */
    private Node dial(PolicyScreen policy, Dial d) {
        PolicyScreen.Lever lever = d.lever(policy.policy());
        Ladder ladder = policy.ownLadder(lever.key(), lever.current(), lever.min(), lever.max(), lever.step(), lever.read())
                .wide(DIAL).marks(new double[] {lever.current()}, new String[] {"today"});
        Label name = Kept.label(lever.name());
        name.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
        Label of = Kept.label(d.of());
        of.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        HBox named = Kept.row(6, name, of);
        named.setAlignment(Pos.BASELINE_LEFT);
        VBox dial = Kept.column(0, named, ladder.build());
        dial.setPrefWidth(DIAL);
        dial.setMinWidth(DIAL);
        dial.setMaxWidth(DIAL);
        dial.getProperties().put(DIAL_KEY, d.key());
        return dial;
    }

    /** The sectors as chips to tick, the first few and "+ more" to open the rest. */
    private Node sectors() {
        FlowPane chips = Kept.flow(6, 6);
        chips.setPrefWrapLength(2 * DIAL + 16);
        chips.setMinWidth(2 * DIAL + 16);
        List<Sector> all = ui.game.getSectors().all();
        int shown = moreOpen ? all.size() : Math.min(SECTORS_SHOWN, all.size());
        for (int i = 0; i < shown; i++) {
            Sector sector = all.get(i);
            chips.getChildren().add(Kept.scope("sector:" + sector.key(), () -> sectorChip(sector)));
        }
        if (all.size() > SECTORS_SHOWN) {
            chips.getChildren().add(Kept.scope("more", () -> chip(moreOpen ? "fewer" : "+ " + (all.size() - SECTORS_SHOWN) + " more", false, false, false, () -> {
                moreOpen = !moreOpen;
                ui.redraw();
            })));
        }
        return chips;
    }

    /** A sector's chip: ticked when it is to be protected from the first month, in the accent when that is not what it is today. */
    private Node sectorChip(Sector sector) {
        PolicyScreen policy = ui.policyScreen;
        String key = PolicyScreen.subsidyKey(sector);
        boolean now = ui.game.isAutoSubsidised(sector), on = policy.staged(key, now ? 1 : 0) > 0;
        return chip(sector.label(), on, on != now, true, () -> {
            if (on == now) policy.stage(key, on ? 0 : 1); else policy.unstage(key);
            ui.redraw();
        });
    }

    /** A chip, drawn one way ticked or not: its tick is always there, shown or not, and a change from today is in the accent. */
    private Node chip(String words, boolean on, boolean changed, boolean ticked, Runnable press) {
        Button chip = Kept.of(Button.class, Button::new);
        chip.setText(words);
        chip.setFocusTraversable(false);
        Label tick = Kept.label("✓");
        tick.setStyle(Palette.strong(Palette.SIZE_LABEL, changed ? Palette.ACCENT : Palette.TEXT_HEAD));
        Kept.give(tick.opacityProperty(), ticked && on ? 1.0 : 0.0);
        if (ticked && chip.getGraphic() != tick) chip.setGraphic(tick);
        chip.setGraphicTextGap(4);
        chip.setStyle(Palette.words(Palette.SIZE_LABEL, changed ? Palette.ACCENT : on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL)
                + " -fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 12;"
                + " -fx-border-color: " + (changed ? Palette.ACCENT : on ? Palette.CONTROL_EDGE : Palette.EDGE) + "; -fx-border-radius: 12;"
                + " -fx-padding: 2 10 2 " + (ticked ? 6 : 10) + "; -fx-cursor: hand;");
        Kept.give(chip.onActionProperty(), e -> press.run());
        return chip;
    }

    /* ----- what is changed, and the way out ----- */

    /** What is changed, a chip a change that comes out with its ×; its room is held with nothing in it. */
    private Node staged() {
        FlowPane list = Kept.flow(8, 6);
        list.setMinHeight(STAGED);
        list.setPrefHeight(STAGED);
        list.setPrefWrapLength(PANEL - 2 * PANEL_PAD);
        list.setAlignment(Pos.TOP_LEFT);
        List<Change> changes = changes();
        if (changes.isEmpty()) {
            list.getChildren().add(Kept.scope("none", () -> PolicyScreen.muted("Nothing is changed: the city starts as it stands.")));
        } else {
            list.getChildren().add(Kept.scope("changed", () -> PolicyScreen.muted("Changed:")));
        }
        for (Change c : changes) {
            list.getChildren().add(Kept.scope("staged:" + c.key(), () -> stagedChip(c.words(), () -> {
                c.out().run();
                ui.redraw();
            })));
        }
        return list;
    }

    /** The keys in words, then "Start as it stands" and "Start the city" at the right - clear of where the founding screen's Found was clicked, so a double click starts nothing. */
    private Node bar() {
        Label keys = Kept.label("Enter starts · Esc starts as it stands");
        keys.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.TEXT_MUTED));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Button asItStands = Kept.of(Button.class, Button::new);
        asItStands.setText("Start as it stands");
        asItStands.setFocusTraversable(false);
        asItStands.setStyle("-fx-font-size: 15px; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                + " -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8;"
                + " -fx-padding: 12 20 12 20; -fx-cursor: hand;");
        Kept.give(asItStands.onActionProperty(), e -> startAsItStands());
        Button start = Kept.of(Button.class, Button::new);
        start.setText("Start the city");
        start.setFocusTraversable(false);
        start.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + Palette.GOOD + "; -fx-background-radius: 8;"
                + " -fx-border-color: transparent; -fx-padding: 12 26 12 26; -fx-cursor: hand;");
        Kept.give(start.onActionProperty(), e -> start());
        HBox bar = Kept.row(10, keys, gap, asItStands, start);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }
}
