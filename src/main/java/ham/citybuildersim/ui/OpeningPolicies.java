package ham.citybuildersim.ui;

import ham.citybuildersim.EconomyManager;
import ham.citybuildersim.Sector;
import ham.citybuildersim.TaxPolicy;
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
 * EI, food assistance and subsidies - are set or skipped (FO2, 2026-11-30).
 *
 * WHY. A city is founded promising nothing (OP1, TaxPolicy.openAtFounding()), and what it promises could be set only
 * once it was open, down in the Policy tab, so a founding's retired had no income until the player found it (BO1-S).
 * Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up some policies before
 * game start, aka pension food assistance amd ei, subsidy. like same as in policy acreen just immediately available the
 * pmayer can just click and set or just skip and done".
 *
 * THE POLICY SCREEN'S OWN CONTROLS. Every card here is the one the PROMISES pages draw (PolicyScreen.contributionCard()
 * and its four fellows, and the subsidies' sector cards), staged into the policy screen's own set and read through the
 * same previews; nothing is copied and no figure is this class's. Two things differ, because the popup is one decision
 * and not a page of them: a card has no Apply of its own (PolicyScreen.applyFoot()) and a sector's "Protect it" is
 * staged like a dial. NOTHING REACHES THE CITY UNTIL START, so Skip, or Esc, is a founding nobody touched: no dial, no
 * subsidy and no line in the decision log. Start puts the staged set on the city through the dials' own setters
 * (PolicyScreen.applyOpening()).
 *
 * A GAME MENU, NOT A DIALOG (UserInterface.GAME_MENUS). It is drawn over the founding screen's dimmed backdrop and
 * redrawn as any screen is, so a dial's redraw is ui.redraw(); the clock stands still on it, the rail and the keys are
 * away, and a replay's Follow drops what was clicked on it, as it does what was clicked on the founding screen.
 *
 * DRAWN KEPT (Kept), from a pool of its own: a dial moved sets its figures on the nodes on show.
 */
final class OpeningPolicies {

    /** This screen's name for keepMenu(), the key filter and isGameMenu(). */
    static final String SCREEN = "showOpeningPolicies";

    /** The four pages Jerus named, by the PROMISES tabs' own names and in their order; Health and Schools stay on the tab. */
    static final String[] PAGES = {"Pensions", "Out of work", "Food", "Subsidies"};

    /** The panel's width: two dial cards at their policy-screen ladder (380) beside each other, and its padding. */
    static final double PANEL = 980;

    /** The panel's padding, left and right, the founding panel's. */
    static final double PANEL_PAD = 40;

    /** The cards' height: the tallest page of dials whole at 1,920 and at the laptop's 1,536 wide; Subsidies scrolls inside it. */
    static final double BODY = 370;

    /** The least the cards' scroller gives way to on a short window. */
    static final double BODY_LEAST = 160;

    /** The staged list's height, two rows of its chips, held with nothing staged so the buttons never move. */
    static final double STAGED = 62;

    /** How many sector cards stand side by side on Subsidies. */
    static final int SECTORS_ACROSS = 4;

    private final UserInterface ui;

    OpeningPolicies(UserInterface ui) { this.ui = ui; }

    /** The nodes this popup made at its last draw, handed back to it at the next. */
    final Kept.Pool pool = new Kept.Pool();

    /** The page open, one of PAGES. */
    private String page = PAGES[0];

    /** Whether the Enter that founded the city is still held: its repeats start nothing. */
    private boolean enterHeld;

    /* ----- up and away ----- */

    /** Up, on the city just founded: its first page, with nothing staged - nothing of the last city's among it. */
    void show() {
        leaveCity();
        ui.policyScreen.dropProposal();
        pool.forget();
        draw();
    }

    /** Nothing of the last city's popup: its first page, and no Enter held (NGR1; UserInterface.leaveTheLastCity()). */
    void leaveCity() {
        page = PAGES[0];
        enterHeld = false;
    }

    /** Whether the popup is what the window shows. */
    boolean isUp() { return SCREEN.equals(ui.currentScreen); }

    /** The promises staged, put on the city; and the city opens. */
    void start() {
        if (!isUp()) return;
        ui.policyScreen.applyOpening();
        leave();
    }

    /** Nothing put on the city: it opens as it was founded. */
    void skip() {
        if (!isUp()) return;
        ui.policyScreen.dropProposal();
        leave();
    }

    private void leave() {
        // A tooltip still up would hang over the map.
        UserInterface.hideTooltips();
        ui.openCity();
        pool.forget();
    }

    /* ----- the keys ----- */

    /** Enter founded the city, and is down: it starts nothing until it is let go. */
    void heldEnter() { enterHeld = isUp(); }

    /** A key let go. */
    void released(KeyCode code) {
        if (code == KeyCode.ENTER) enterHeld = false;
    }

    /** A key pressed while the popup is up: Enter starts, Esc skips, P opens no menu over it. True when the key was one of them. */
    boolean key(KeyCode code) {
        if (!isUp()) return false;
        switch (code) {
            case ENTER -> { if (!enterHeld) start(); }
            case ESCAPE -> skip();
            case P -> { }
            default -> { return false; }
        }
        return true;
    }

    /* ----- what is staged ----- */

    /** One of the five dials, as the staged list names it: its key in the staged set, its name, the city's value and how it reads. */
    private record Dial(String key, String name, ToDoubleFunction<TaxPolicy> now, DoubleFunction<String> read) { }

    private static final List<Dial> DIALS = List.of(
            new Dial("contrib", "Pension contribution", TaxPolicy::getContributionRate, Money::pct2),
            new Dial("pension", "Pension", TaxPolicy::getPensionReplacement, PolicyScreen::pct0),
            new Dial("eiPremium", "EI premium", TaxPolicy::getEiPremiumRate, Money::pct2),
            new Dial("eiBenefit", "EI benefit", TaxPolicy::getEiBenefitRate, PolicyScreen::pct0),
            new Dial("foodAssistance", "Food assistance", TaxPolicy::getFoodAssistance, PolicyScreen::pct0));

    /** One staged change in the list: what it is, and what takes it back out. */
    record Change(String key, String words, Runnable out) { }

    /** Every staged change: the dials in their pages' order, then the sectors protected as one. */
    List<Change> changes() {
        PolicyScreen policy = ui.policyScreen;
        List<Change> out = new ArrayList<>();
        for (Dial d : DIALS) {
            if (!policy.isStaged(d.key())) continue;
            double now = d.now().applyAsDouble(policy.policy());
            out.add(new Change(d.key(), d.name() + " " + d.read().apply(now) + " → " + d.read().apply(policy.staged(d.key(), now)),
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
        Label title = Kept.label("Opening policies");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + Palette.TEXT_HEAD + ";");
        Label lead = PolicyScreen.words("Set any of these promises before the first month, or skip. They all stay on Policy, under"
                + " Promises, to set or take back whenever you want. No month has run yet, so what each one costs fills in"
                + " from the first.", Palette.SIZE_BODY, Palette.TEXT_LABEL);
        lead.setMaxWidth(PANEL - 2 * PANEL_PAD);

        Node tabs = Kept.scope("tabs", () -> chipStrip(PAGES, icons(), page, Palette.SIZE_LABEL, this::open));
        ScrollPane body = Kept.scope("page:" + page, this::body);
        VBox.setVgrow(body, Priority.ALWAYS);
        Node staged = Kept.scope("staged", this::staged);
        Node bar = Kept.scope("bar", this::bar);

        VBox panel = Kept.column(14, title, lead, tabs, body, staged, bar);
        panel.setPrefWidth(PANEL);
        panel.setMinWidth(PANEL);
        panel.setMaxWidth(PANEL);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        panel.setStyle("-fx-padding: 28 " + PANEL_PAD + " 26 " + PANEL_PAD + ";"
                + " -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 14;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 14;");
        StackPane page = Kept.stack(panel);
        page.setStyle("-fx-padding: 16;");
        Kept.set(ui.titleContent().getChildren(), List.of(page));
    }

    /** The pages' icons, the PROMISES tabs' own. */
    private static String[] icons() {
        String[] out = new String[PAGES.length];
        List<String> tabs = List.of(PolicyScreen.POLICY_PROMISE_PAGES);
        for (int i = 0; i < PAGES.length; i++) out[i] = PolicyScreen.PROMISE_ICONS[tabs.indexOf(PAGES[i])];
        return out;
    }

    /** A page's chip. */
    void open(String name) {
        page = name;
        ui.redraw();
    }

    /** The page's cards, scrolling where they are taller than their room. */
    private ScrollPane body() {
        VBox cards = Kept.column(TILE_GAP);
        cards.setMaxWidth(Double.MAX_VALUE);
        PolicyScreen policy = ui.policyScreen;
        EconomyManager em = ui.game.getEconomyManager();
        TaxPolicy now = policy.policy();
        switch (page) {
            case "Out of work" -> cards.getChildren().add(PolicyScreen.row(
                    Kept.scope("eiPremium", () -> policy.eiPremiumCard(em, now)),
                    Kept.scope("eiBenefit", () -> policy.eiBenefitCard(em, now, ui.game.getUnemployment()))));
            // One dial: half the row, as wide as the other pages' cards.
            case "Food" -> cards.getChildren().add(PolicyScreen.row(
                    Kept.scope("assistance", () -> policy.foodAssistanceCard(now)), Kept.region()));
            case "Subsidies" -> {
                cards.getChildren().add(PolicyScreen.noteLine(firstWords(PolicyScreen.SUBSIDY_INFO), PolicyScreen.SUBSIDY_INFO, 860));
                cards.getChildren().add(policy.openingSubsidies(SECTORS_ACROSS));
            }
            default -> cards.getChildren().add(PolicyScreen.row(
                    Kept.scope("contribution", () -> policy.contributionCard(em, now)),
                    Kept.scope("pension", () -> policy.pensionDialCard(em, now, ui.game.getHouseholdBalance()))));
        }
        ScrollPane scroller = Kept.of(ScrollPane.class, ScrollPane::new);
        if (scroller.getContent() != cards) scroller.setContent(cards);
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setPrefHeight(BODY);
        scroller.setMinHeight(BODY_LEAST);
        scroller.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        return scroller;
    }

    /** What is staged, a chip a change that comes out with its ×; its room is held with nothing in it. */
    private Node staged() {
        FlowPane list = Kept.flow(8, 6);
        list.setMinHeight(STAGED);
        list.setPrefHeight(STAGED);
        list.setPrefWrapLength(PANEL - 2 * PANEL_PAD);
        list.setAlignment(Pos.TOP_LEFT);
        List<Change> changes = changes();
        if (changes.isEmpty()) {
            list.getChildren().add(Kept.scope("none", () -> PolicyScreen.muted("Nothing is set: starting now is the same as skipping.")));
        }
        for (Change c : changes) {
            list.getChildren().add(Kept.scope("staged:" + c.key(), () -> stagedChip(c.words(), () -> {
                c.out().run();
                ui.redraw();
            })));
        }
        return list;
    }

    /** The keys in words, then Skip and Start at the right - clear of where the founding screen's Found was clicked, so a double click starts nothing. */
    private Node bar() {
        Label keys = Kept.label("Enter starts · Esc skips");
        keys.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.TEXT_MUTED));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Button skip = Kept.of(Button.class, Button::new);
        skip.setText("Skip");
        skip.setFocusTraversable(false);
        skip.setStyle("-fx-font-size: 15px; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                + " -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8;"
                + " -fx-padding: 12 20 12 20; -fx-cursor: hand;");
        Kept.give(skip.onActionProperty(), e -> skip());
        Button start = Kept.of(Button.class, Button::new);
        start.setText("Start the city");
        start.setFocusTraversable(false);
        start.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + Palette.GOOD + "; -fx-background-radius: 8;"
                + " -fx-border-color: transparent; -fx-padding: 12 26 12 26; -fx-cursor: hand;");
        Kept.give(start.onActionProperty(), e -> start());
        HBox bar = Kept.row(10, keys, gap, skip, start);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }
}
