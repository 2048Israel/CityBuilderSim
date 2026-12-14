package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A page's docked cards (UX22, docs/queue/UX22.md; docs/studies/ux19/c/README.md, "the docked card"): over the map at
 * the panel's right while a page of Finances, the Bank or Trade is in the panel, as Borrow's quote is (Frame.borrowDock,
 * UX15) - a line of the book's ticket, the fund's rules, the bank's trading desk, the floor under the vault.
 *
 * <p>WHY. A line's page and its close ticket were two pages, and the fund's rules a tab: what a page acts on was a click
 * away from what it shows. Docked beside the panel, the card and the list stay in sight together, on the map's side
 * the panel leaves empty. Borrow's quote had the only dock, its own; this is the same place for every other page, beside
 * it (a page is never Borrow and another at once), so Frame keeps the borrow dock as it was. The room is the window's,
 * though: at the laptop's 1536 x 864 the fund's rules card is taller than the room between the alert row and the bottom
 * console, which stands over the dock's column, so a card that only grew would be squeezed (a note cut to one line) or
 * run under the console with its buttons out of reach. The dock scrolls.
 *
 * <p>HOW. A page drawn in the panel calls {@link #show(String, List)} with its cards, each drawn inside a Kept scope
 * keyed by the page and the card ({@code Kept.scope(page + "/" + i, ...)}), so the clock's redraw sets the month on
 * the nodes on show and a card's scroll never moves; a page with nothing to dock calls {@link #hide()}. Frame.place()
 * shows the scroller only while the screen that docked it is the one on show, in the panel. Wide, a page draws the same
 * cards in its own column and docks nothing.
 *
 * <p>The cards stand in {@link #box}, a VBox that is as wide as the quote and as tall as its cards need; the stage holds
 * {@link #scroller}, a transparent ScrollPane around it (fit to width, no horizontal bar, the vertical one as needed, in
 * {@link #BAR} of room at the cards' right so the cards keep their width with it on). The scroller is as tall as the cards,
 * or as the room from its top margin to the console's top ({@link BottomConsole#ABOVE} between; the stage's foot while the
 * console is not on show), whichever is less: never taller than its cards, so the map under it stays clickable, and never
 * under the console. Its height is read at the layout pass, and the room is told of at its three changes (the stage's
 * height, the console put on or away, the console folded), each only when it is not the room the scroller was laid for.
 * The scroll stays at its pixel through a redraw (Kept.Places holds it: the run changes with the cards, and a vvalue is a
 * fraction of the run), and goes back to the top when another page docks.
 */
final class PageDock {

    /** The dock's width: the borrow quote's, so the two docks are one column over the map. */
    static final double WIDTH = BorrowScreen.QUOTE_WIDTH;

    /** The room the scroller keeps at the cards' right for its vertical bar, so the cards are as wide with the bar as without. */
    static final double BAR = 16;

    /** The gap between the dock and the stage's foot where no console stands there. */
    static final double FOOT = 12;

    /** The dock's top margin: under the alert row. */
    static final double TOP = AlertRow.TOP + AlertRow.MARK + 10;

    /** The cards, one under another. */
    final VBox box = new VBox(10);

    /** What the stage holds: the cards in a transparent scroller, as tall as they are or as the room allows. */
    final ScrollPane scroller;

    /** Their kept nodes, between redraws. */
    final Kept.Pool pool = new Kept.Pool();

    private final UserInterface ui;

    /** The screen whose page docked the cards (UserInterface.currentScreen), and the page's own key; null with none. */
    private String screen, page;

    /** The width the cards are docked at now (HHS1): WIDTH for every page but one that asks for more, which show() sets and forget() puts back. */
    private double width = WIDTH;

    /** The screen and page last docked, kept through the page's own hide() and show() at a redraw; null once a placing finds nothing docked. */
    private String shownKey;

    /** The room the scroller was last laid for (NaN: none yet). */
    private double fitted = Double.NaN;

    /**
     * What the page that docked the cards asks to run when the stage's width or height changes while they are on show (REV-HHS1-c 4: the
     * household's books took their width from the stage at a draw alone, so a window resized while paused kept the old width until the
     * month drew again); null for a page whose cards keep the dock's own width.
     */
    private Runnable resized;

    /** The cards last docked, as their page gave them: what a check's fresh draw draws again (drawFresh(), KeptCheck UX20 on the household's books). */
    private List<Supplier<Node>> cards = List.of();

    PageDock(UserInterface ui) {
        this.ui = ui;
        box.setMinSize(0, 0);
        box.setPrefWidth(WIDTH);
        box.setMaxSize(WIDTH, Region.USE_PREF_SIZE);
        box.setPickOnBounds(false);
        scroller = new ScrollPane(box) {
            @Override protected double computePrefHeight(double across) {
                return Math.min(box.prefHeight(PageDock.this.width), room());
            }
        };
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroller.setMinSize(0, 0);
        scroller.setPrefWidth(WIDTH + BAR);
        scroller.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        scroller.setPickOnBounds(false);
        scroller.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        StackPane.setAlignment(scroller, Pos.TOP_LEFT);
        StackPane.setMargin(scroller, new Insets(TOP, 0, FOOT, Frame.PANEL_WIDTH + 12));
        Pieces.showIf(scroller, false);
    }

    /**
     * Told the stage that holds the scroller (UserInterface, where the stage is built): the room changes with the stage's height,
     * with the console put on or away, and with it folded (BottomConsole.fold() sets the knob's accessible text, then places).
     */
    void standOn(Region stage) {
        stage.heightProperty().addListener((o, was, is) -> {
            fit();
            followStage();
        });
        stage.widthProperty().addListener((o, was, is) -> followStage());
        BottomConsole console = ui.frame.console;
        console.box.visibleProperty().addListener((o, was, is) -> fit());
        console.knob.accessibleTextProperty().addListener((o, was, is) -> fit());
    }

    /** The room for the scroller: under its top margin, over the console's top and the gap above it (the stage's foot with no console). */
    double room() {
        double high = scroller.getParent() instanceof Region stage ? stage.getHeight() : 0;
        return Math.max(0, high - TOP - foot());
    }

    /** How much of the stage's foot is taken: the gap, or the console's shell and its knob and the gap above them. */
    private double foot() {
        BottomConsole console = ui.frame == null ? null : ui.frame.console;
        if (console == null || !console.box.isVisible()) return FOOT;
        return (console.folded ? BottomConsole.FOLD_TALL : BottomConsole.CROWN + BottomConsole.KNOB / 2) + BottomConsole.ABOVE;
    }

    /** The page's own answer to a stage of another size (resized), while its cards are on show. */
    private void followStage() {
        if (resized != null && showing()) resized.run();
    }

    /** The scroller laid again where the room is not the one it was laid for. */
    private void fit() {
        double room = room();
        if (room == fitted) return;
        fitted = room;
        scroller.requestLayout();
    }

    /**
     * The room for a docked card's width (HHS1): from the dock's left margin, beside the panel, to the Needs column the alert row also keeps
     * clear of (AlertRow's own measure), less the scroller's bar; 0 before the scroller stands in a stage.
     */
    double across() {
        if (!(scroller.getParent() instanceof Region stage)) return 0;
        return Math.max(0, stage.getWidth() - (Frame.PANEL_WIDTH + 12) - NeedsBar.OFF - NeedsBar.WIDTH - AlertRow.GAP - BAR);
    }

    /** Docks a page's cards at the dock's own width: the borrow quote's. */
    void show(String page, List<Supplier<Node>> cards) {
        show(page, cards, WIDTH);
    }

    /**
     * Docks a page's cards at `width` (HHS1; a page that wants more than the quote's width, as the household's books do): `page` names the
     * page (the Kept scopes' key, so another page's cards are never reused for this one), and each supplier draws one card. Called by
     * the page's own draw, in the panel.
     */
    void show(String page, List<Supplier<Node>> cards, double width) {
        show(page, cards, width, null);
    }

    /** ...and `resized`, what to run when the stage's width or height changes while these cards are on show (the household's books, HHS1). */
    void show(String page, List<Supplier<Node>> cards, double width, Runnable resized) {
        this.resized = resized;
        this.screen = ui.currentScreen;
        this.page = page;
        this.cards = List.copyOf(cards);
        if (this.width != width) {
            this.width = width;
            box.setPrefWidth(width);
            box.setMaxSize(width, Region.USE_PREF_SIZE);
            scroller.setPrefWidth(width + BAR);
        }
        // Another page's cards start at their top; the same page's, drawn again, stay at the pixel they were scrolled to (Kept.Places:
        // a vvalue is a fraction of the run, and the run is what a month's redraw changes).
        String key = screen + "|" + page;
        boolean another = !key.equals(shownKey);
        if (another) {
            shownKey = key;
            scroller.setVvalue(0);
        }
        Runnable draw = () -> {
            Kept.draw(pool, () -> {
                List<Node> want = new ArrayList<>();
                for (int i = 0; i < cards.size(); i++) {
                    Supplier<Node> card = cards.get(i);
                    Node n = Kept.scope(page + "/" + i, card);
                    if (n != null) want.add(n);
                }
                Kept.set(box.getChildren(), want);
            });
            // The cards may have grown or shrunk: the scroller is as tall as they are, so it is asked again at the next layout.
            scroller.requestLayout();
            lay();
        };
        if (another || scroller.getScene() == null) draw.run();
        else Kept.Places.across(scroller, draw);
    }

    /**
     * The cards drawn again from a pool of nothing into the box, the kept ones taken out of it and returned, for putBack() (REV-HHS1 8:
     * KeptCheck compares the household's docked books with a draw built new, as it compares a page). Nothing kept is changed.
     */
    List<Node> drawFresh() {
        List<Node> kept = new ArrayList<>(box.getChildren());
        Kept.draw(new Kept.Pool(), () -> {
            List<Node> fresh = new ArrayList<>();
            for (int i = 0; i < cards.size(); i++) {
                Node n = Kept.scope(page + "/" + i, cards.get(i));
                if (n != null) fresh.add(n);
            }
            Kept.set(box.getChildren(), fresh);
        });
        return kept;
    }

    /** The kept cards back in the box after drawFresh(), as they were, with no draw that could heal one. */
    void putBack(List<Node> kept) {
        Kept.set(box.getChildren(), kept);
    }

    /** Nothing docked: the page on show has no card beside the panel. */
    void hide() {
        screen = null;
        page = null;
        resized = null;
        lay();
    }

    /** The page whose cards are docked, or null: what a check reads. */
    String page() { return screen != null && screen.equals(ui.currentScreen) ? page : null; }

    /** Whether the cards are on show: a page docked them, its screen is on show, and it is drawn in the panel. */
    boolean showing() {
        return page() != null && ui.frame != null && ui.frame.inPanel() && !box.getChildren().isEmpty();
    }

    /** Shows the scroller, or not: at the frame's every placing, and at each show() and hide(). A placing that finds nothing docked ends the page's hold on the scroll. */
    void place() {
        if (page == null) shownKey = null;
        lay();
    }

    private void lay() {
        Pieces.showIf(scroller, showing() && (ui.frame == null || !ui.frame.borrowing() && !ui.frame.filming()));
        fit();
    }

    /** A new city: nothing kept, nothing docked. */
    void forget() {
        pool.forget();
        box.getChildren().clear();
        width = WIDTH;
        cards = List.of();
        box.setPrefWidth(WIDTH);
        box.setMaxSize(WIDTH, Region.USE_PREF_SIZE);
        scroller.setPrefWidth(WIDTH + BAR);
        screen = null;
        page = null;
        shownKey = null;
        resized = null;
        Pieces.showIf(scroller, false);
    }
}
