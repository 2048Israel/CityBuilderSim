package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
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
 * it (a page is never Borrow and another at once), so Frame keeps the borrow dock as it was.
 *
 * <p>HOW. A page drawn in the panel calls {@link #show(String, List)} with its cards, each drawn inside a Kept scope
 * keyed by the page and the card ({@code Kept.scope(page + "/" + i, ...)}), so the clock's redraw sets the month on
 * the nodes on show and a card's scroll never moves; a page with nothing to dock calls {@link #hide()}. Frame.place()
 * shows the box only while the screen that docked it is the one on show, in the panel. Wide, a page draws the same
 * cards in its own column and docks nothing.
 */
final class PageDock {

    /** The dock's width: the borrow quote's, so the two docks are one column over the map. */
    static final double WIDTH = BorrowScreen.QUOTE_WIDTH;

    /** The cards, one under another. */
    final VBox box = new VBox(10);

    /** Their kept nodes, between redraws. */
    final Kept.Pool pool = new Kept.Pool();

    private final UserInterface ui;

    /** The screen whose page docked the cards (UserInterface.currentScreen), and the page's own key; null with none. */
    private String screen, page;

    PageDock(UserInterface ui) {
        this.ui = ui;
        box.setMinSize(0, 0);
        box.setPrefWidth(WIDTH);
        box.setMaxSize(WIDTH, Region.USE_PREF_SIZE);
        box.setPickOnBounds(false);
        StackPane.setAlignment(box, Pos.TOP_LEFT);
        StackPane.setMargin(box, new Insets(AlertRow.TOP + AlertRow.MARK + 10, 0, 12, Frame.PANEL_WIDTH + 12));
        Pieces.showIf(box, false);
    }

    /**
     * Docks a page's cards: `page` names the page (the Kept scopes' key, so another page's cards are never reused for
     * this one), and each supplier draws one card. Called by the page's own draw, in the panel.
     */
    void show(String page, List<Supplier<Node>> cards) {
        this.screen = ui.currentScreen;
        this.page = page;
        Kept.draw(pool, () -> {
            List<Node> want = new ArrayList<>();
            for (int i = 0; i < cards.size(); i++) {
                Supplier<Node> card = cards.get(i);
                Node n = Kept.scope(page + "/" + i, card);
                if (n != null) want.add(n);
            }
            Kept.set(box.getChildren(), want);
        });
        place();
    }

    /** Nothing docked: the page on show has no card beside the panel. */
    void hide() {
        screen = null;
        page = null;
        place();
    }

    /** The page whose cards are docked, or null: what a check reads. */
    String page() { return screen != null && screen.equals(ui.currentScreen) ? page : null; }

    /** Whether the cards are on show: a page docked them, its screen is on show, and it is drawn in the panel. */
    boolean showing() {
        return page() != null && ui.frame != null && ui.frame.inPanel() && !box.getChildren().isEmpty();
    }

    /** Shows the box, or not: at the frame's every placing and at each show() and hide(). */
    void place() {
        Pieces.showIf(box, showing() && (ui.frame == null || !ui.frame.borrowing() && !ui.frame.filming()));
    }

    /** A new city: nothing kept, nothing docked. */
    void forget() {
        pool.forget();
        box.getChildren().clear();
        screen = null;
        page = null;
        Pieces.showIf(box, false);
    }
}
