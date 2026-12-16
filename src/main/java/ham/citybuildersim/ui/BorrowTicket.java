package ham.citybuildersim.ui;

import ham.citybuildersim.Borrowing;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The borrow ticket (UX15): one strip over the map - the amount and its presets, the kind as icons, at home or abroad, the term, the
 * quote and the button - that the console's Borrow opens.
 *
 * WHY. Borrowing was three clicks and a scroll from the map. Jerus, 2026-11-29, on docs/studies/ux15's mockup 3: "i love ticket.png
 * image for its wuick borrow". It is the borrow screen's other door: every choice, figure and press is BorrowScreen's and stands on
 * the same ask, so what is picked here is what the whole page opens on, the quote is the same quote and the button books the same
 * issue. What it leaves out - who buys it, the bids, the highest yield, the finer steps - is on the page, one link away.
 *
 * THE WAY IN is {@link #open()}, which UserInterface.openBorrowTicket() runs: the one method a console calls. It lies over the plain
 * map only: a page opened over the map puts it away, Esc and its close button close it. standOver() lifts it clear of a console's
 * crown at the stage's foot (UX14); until there is one it stands FOOT off the edge.
 */
public final class BorrowTicket {

    /** How wide it is at the most, and how far off the stage's sides and its foot it stands. */
    static final double WIDTH = 1340, SIDE = 14, FOOT = 24;

    /** The amount's column and the quote's; what is between them is the kinds'. */
    private static final double MUCH_WIDTH = 384, QUOTE_WIDTH = 360;

    /** A kind's button. */
    private static final double TILE = 56;

    private final UserInterface ui;
    private final Frame frame;

    /** The strip, over the map at the stage's foot. */
    final HBox box = new HBox();

    final Kept.Pool pool = new Kept.Pool();

    /** Whether it has been opened and not closed, and whether the plain map is on show for it to lie over. */
    private boolean open, onMap;

    /** How tall what stands at the stage's foot under it is (standOver()). */
    private double over;

    BorrowTicket(UserInterface ui, Frame frame) {
        this.ui = ui;
        this.frame = frame;
        box.setMinSize(0, 0);
        box.setMaxSize(WIDTH, Region.USE_PREF_SIZE);
        box.setStyle("-fx-background-color: " + Palette.STAGE + "; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: " + Palette.EDGE + ";"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 18, 0, 0, 3);");
        StackPane.setAlignment(box, Pos.BOTTOM_CENTER);
        // A press on it is never the map's under it.
        box.setOnMousePressed(javafx.event.Event::consume);
        box.setOnMouseClicked(javafx.event.Event::consume);
        box.setOnMouseDragged(javafx.event.Event::consume);
        box.setOnScroll(javafx.event.Event::consume);
        Pieces.showIf(box, false);
        box.heightProperty().addListener((o, was, now) -> toasts());
        stand();
    }

    /* ----- the way in and out ----- */

    /** The ticket opened over the map: what the console's Borrow runs (UserInterface.openBorrowTicket()). A page open over the map is put away first. */
    public void open() {
        if (ui.game == null || ui.currentScreen == null || UserInterface.isGameMenu(ui.currentScreen)) return;
        frame.leaveMapTools();
        // Opened anew, what a press said before is spent; opened again while it is out, it stands.
        if (!open) ui.financesScreen.borrowScreen.said = null;
        open = true;
        // The map alone drawn, which lays the ticket over it (place()); the page that was open is put away.
        frame.showGround();
    }

    /** ...and closed: the map is as it was, and what was chosen is kept. */
    public void close() {
        if (!open) return;
        open = false;
        place(onMap, false);
    }

    /** Open and on show over the map. */
    public boolean showing() { return open && onMap; }

    /** Lifts it over what stands at the stage's foot, `tall` pixels of it (UX14's console); nothing for none. */
    public void standOver(double tall) {
        if (tall == over) return;
        over = tall;
        stand();
        toasts();
    }

    /** Another city: closed, and nothing kept. */
    void forget() {
        open = false;
        redrawn();
    }

    /** A replay's other month of the same city (Frame.forget()): open as it stands, its nodes made new at the next draw. */
    void redrawn() {
        pool.forget();
        box.getChildren().clear();
        Pieces.showIf(box, false);
        toasts();
    }

    /* ----- laid and drawn ----- */

    /** Clear of the needs bar, and of the construction panel it stands beside where that is open; over what stands at the foot. */
    private void stand() {
        double beside = ui.constructionPanel != null && ui.constructionPanel.isVisible() ? ui.constructionPanel.getPrefWidth() : 0;
        Insets m = new Insets(SIDE, beside + NeedsBar.OFF + NeedsBar.WIDTH + SIDE, FOOT + over, SIDE);
        if (!m.equals(StackPane.getMargin(box))) StackPane.setMargin(box, m);
    }

    /** Its box in the window while it is out, or null: the tag of a kind being placed stands clear of it (UX7). */
    javafx.geometry.Bounds covers() { return showing() ? box.localToScene(box.getLayoutBounds()) : null; }

    /** How tall the console stands under the toasts' corner, where it reaches it (UXE1; BottomConsole.lay()): 0 where it stands beside them. */
    private double underToasts;

    /** The console's height under the toasts' corner as BottomConsole.lay() last gave it (BorrowBench). */
    double underToasts() { return underToasts; }

    /** The console's height under the toasts' corner, `tall` pixels of it, or 0 where it stands clear of them (UXE1). */
    void consoleUnderToasts(double tall) {
        if (tall == underToasts) return;
        underToasts = tall;
        toasts();
    }

    /** The toasts stand over it while it is out, and over the console where it reaches their corner while it is not (UXE1). */
    private void toasts() { ui.toastsOver(showing() ? box.getHeight() + FOOT + over - SIDE : underToasts); }

    /**
     * Laid with the rest of the frame at every draw (Frame.place()): `map` is whether the plain map is on show, `page` whether a page is over
     * it. A page closes it; the menu, the land office's tools on the map and the bare map (Cinematic) only hide it.
     */
    void place(boolean map, boolean page) {
        onMap = map;
        if (page) open = false;
        Pieces.showIf(box, showing());
        if (showing()) {
            stand();
            draw();
        }
        toasts();
    }

    /** Drawn on the ask as it stands, kept: a month that lands sets the figures on the nodes on show. */
    void draw() {
        if (ui.game == null) return;
        Kept.draw(pool, () -> {
            BorrowScreen s = ui.financesScreen.borrowScreen;
            BorrowScreen.Look at = s.look();
            Node much = Kept.scope("much", () -> much(s, at));
            Node what = Kept.scope("what", () -> what(s, at));
            HBox.setHgrow(what, Priority.ALWAYS);
            Node quote = Kept.scope("quote", () -> {
                VBox q = s.quoteShort(at);
                q.setMinWidth(QUOTE_WIDTH - 60);
                q.setPrefWidth(QUOTE_WIDTH);
                q.setMaxWidth(QUOTE_WIDTH);
                q.setStyle("-fx-padding: 14 16 14 16; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 0 1;");
                return q;
            });
            Kept.set(box.getChildren(), List.of(much, what, quote));
        });
    }

    /* ----- the amount ----- */

    private Node much(BorrowScreen s, BorrowScreen.Look at) {
        Label title = Kept.label("Borrow");
        title.setStyle(Palette.Fonts.sansSemiBold() + " -fx-font-size: " + Palette.SIZE_SECTION + "px; -fx-text-fill: " + Palette.TEXT_HEAD + ";");
        title.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label page = Kept.label("the whole page ›");
        page.setMinWidth(Region.USE_PREF_SIZE);
        page.setStyle(Palette.words(Palette.SIZE_BODY, Palette.ACCENT) + " -fx-cursor: hand;");
        Kept.give(page.onMouseClickedProperty(), e -> wholePage());
        BorrowScreen.tip(page, "The borrow screen, on what is chosen here: who buys it, the bids, the highest yield you will take and the ladder.");
        Label close = Kept.label("", icon(Icons.CLOSE, Palette.TEXT_LABEL, 12));
        close.setMinSize(22, 22);
        close.setAlignment(Pos.CENTER);
        close.setStyle("-fx-cursor: hand;");
        Kept.give(close.onMouseClickedProperty(), e -> close());
        BorrowScreen.tip(close, "Close  (Esc)");
        HBox head = Kept.row(10, title, gap, page, close);
        head.setAlignment(Pos.CENTER_LEFT);
        VBox col = Kept.column(10, head, Kept.scope("box", () -> s.amountBox(at, true)));
        if (s.refusal() != null) col.getChildren().add(Kept.scope("refused", () -> FinancesScreen.words(s.refusal(), Palette.SIZE_LABEL, Palette.BAD)));
        col.getChildren().add(Kept.scope("presets", () -> s.presets(at)));
        col.setMinWidth(MUCH_WIDTH - 80);
        col.setPrefWidth(MUCH_WIDTH);
        col.setMaxWidth(MUCH_WIDTH);
        col.setStyle("-fx-padding: 14 16 14 16; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 1 0 0;");
        return col;
    }

    /** The whole page, on the ask as it stands. */
    void wholePage() {
        FinancesScreen fin = ui.financesScreen;
        fin.open("Borrow", fin.borrowAbroad ? "Abroad" : "At home", null);
    }

    /* ----- what kind, where and for how long ----- */

    private Node what(BorrowScreen s, BorrowScreen.Look at) {
        Borrowing.Ask ask = at.ask();
        FlowPane tiles = Kept.flow(7, 7);
        for (Borrowing.Choice c : Borrowing.kinds(ask)) {
            boolean on = c.key().equals(ask.kind());
            tiles.getChildren().add(Kept.scope("kind:" + c.key(), () -> tile(BorrowScreen.kindIcon(c.key()), BorrowScreen.kindName(c.key()), on, c.offered(),
                    () -> { if (!on) s.pickKind(c.key()); },
                    c.offered() ? ask.abroad() ? FinancesScreen.abroadBlurb(FinancesScreen.instrument(c.key()), ask.money()) : FinancesScreen.instrument(c.key()).blurb() : c.why())));
        }
        Borrowing.Choice call = Borrowing.callable(ask);
        tiles.getChildren().add(Kept.scope("rule1", BorrowTicket::rule));
        tiles.getChildren().add(Kept.scope("callable", () -> tile(Icons.CALLABLE, "Callable", ask.called(), call.offered(),
                () -> s.pickCallable(!ask.callable()), call.offered() ? FinancesScreen.CALLABLE_SALE_INFO : call.why())));
        tiles.getChildren().add(Kept.scope("rule2", BorrowTicket::rule));
        Borrowing.Choice abroad = Borrowing.abroad(ui.game);
        tiles.getChildren().add(Kept.scope("home", () -> tile(Icons.HOMES, Money.sign(), !ask.abroad(), true, () -> { if (ask.abroad()) s.pickWhere(false); },
                "Sold at auction at home, owed in the city's own money.")));
        tiles.getChildren().add(Kept.scope("abroad", () -> tile(Icons.TRADE, "Abroad", ask.abroad(), abroad.offered(), () -> { if (!ask.abroad()) s.pickWhere(true); },
                abroad.offered() ? "Sold to the world at its price, owed in one of its moneys." : FinancesScreen.upFirst(abroad.why()) + ".")));
        VBox col = Kept.column(8, title("WHAT KIND", "hover names it; the line under says what it means"), tiles);
        Label means = FinancesScreen.words(meaning(s, at), Palette.SIZE_BODY, Palette.TEXT_LABEL);
        col.getChildren().add(means);
        if (ask.abroad() && !at.shut()) col.getChildren().add(Kept.scope("moneys", () -> s.moneys(at)));
        if (!at.shut()) {
            List<Borrowing.TermChoice> terms = Borrowing.terms(ui.game, ask, at.quote());
            col.getChildren().add(Kept.scope("termsTitle", () -> title("FOR HOW LONG", s.termsSay(ask))));
            col.getChildren().add(Kept.scope("terms:" + ask.kind(), () -> {
                GridPane grid = equalColumns(terms.size(), 6);
                for (int i = 0; i < terms.size(); i++) {
                    Borrowing.TermChoice t = terms.get(i);
                    grid.add(Kept.scope("term:" + t.term(), () -> term(s, t, ask)), i, 0);
                }
                return grid;
            }));
        }
        col.setMinWidth(0);
        col.setStyle("-fx-padding: 14 16 14 16;");
        return col;
    }

    /** What the kind is, in a sentence, and what the call is or why it is not to be had; abroad, whose money it is owed in. */
    private String meaning(BorrowScreen s, BorrowScreen.Look at) {
        Borrowing.Ask ask = at.ask();
        if (at.shut()) return "The window abroad is shut: " + Borrowing.abroad(ui.game).why() + ".";
        String kind = BorrowScreen.kindName(ask.kind()) + ": " + BorrowScreen.kindLine(ask.kind(), ask.abroad()) + ".";
        if (ask.abroad()) return kind + " Owed in " + FinancesScreen.moneyWords(ask.money()) + (ask.hold() ? ", and held as reserves." : ", and converted to spend.");
        return kind + " " + (ask.called() ? FinancesScreen.upFirst(s.callWords(at)) + "." : Borrowing.callable(ask).offered() ? "Not callable." : "Callable is for a bond of ten years or more.");
    }

    private static Node title(String words, String says) {
        HBox row = Kept.row(8, BorrowScreen.caps(words, Palette.TEXT_LABEL));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label l = Kept.label(says);
        l.setMinWidth(0);
        l.setWrapText(true); // The currency name can take a second line when the map fits the window.
        l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        row.getChildren().addAll(gap, l);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Region rule() {
        Region r = Kept.region();
        r.setMinWidth(1);
        r.setPrefWidth(1);
        r.setMaxWidth(1);
        r.setMinHeight(34);
        r.setMaxHeight(34);
        r.setStyle("-fx-background-color: " + Palette.EDGE + ";");
        return r;
    }

    /** A choice as its icon over its name. */
    private static Node tile(String svg, String name, boolean on, boolean offered, Runnable go, String tip) {
        Label l = Kept.label(name);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(Palette.words(Palette.SIZE_CAPTION, on ? Palette.TEXT_HEAD : offered ? Palette.TEXT_LABEL : Palette.TEXT_SPENT));
        VBox tile = Kept.column(5, icon(svg, on ? Palette.MONEY : offered ? Palette.TEXT_LABEL : Palette.TEXT_SPENT, 20), l);
        tile.setAlignment(Pos.CENTER);
        tile.setMinSize(TILE, TILE);
        prefSize(tile, TILE, TILE);
        tile.setMaxHeight(TILE);
        if (offered) BorrowScreen.choice(tile, "-fx-padding: 4 2 4 2;", on, go);
        else {
            BorrowScreen.spent(tile, "-fx-padding: 4 2 4 2;");
            if (on) Kept.give(tile.onMouseClickedProperty(), e -> go.run());
        }
        BorrowScreen.tip(tile, tip);
        return tile;
    }

    private Node term(BorrowScreen s, Borrowing.TermChoice t, Borrowing.Ask ask) {
        boolean on = t.term() == ask.term();
        Label name = Kept.label(BorrowScreen.termName(ask, t.term()));
        name.setStyle(Palette.strong(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        Label figure = Kept.label(BorrowScreen.termFigure(t, ask));
        figure.setMinWidth(0);
        figure.setStyle(BuildScreen.figureAt(Palette.SIZE_LABEL, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        VBox tile = Kept.column(1, name, figure);
        tile.setAlignment(Pos.CENTER);
        tile.setMinHeight(44);
        tile.setMaxWidth(Double.MAX_VALUE);
        BorrowScreen.choice(tile, "-fx-padding: 4 4 4 4;", on, () -> { if (!on) s.pickTerm(t.term()); });
        BorrowScreen.tip(tile, s.termWords(t, ask));
        return tile;
    }
}
