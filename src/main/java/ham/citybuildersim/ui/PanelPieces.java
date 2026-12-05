package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The shapes a page drawn in the panel is made of (batch UX9, mockup 1): its tabs, its figures in one row, its
 * cards as rows with a ring, the one "Build for it" button, and the line that stands for a long table until Wide.
 *
 * <p>WHY. The pages were drawn for a sheet 1,480 px wide: five limit cells of 190, cards three abreast, tables
 * of six columns. The panel beside the map is {@link Frame#PANEL_WIDTH}, and each tab drawn narrow on its own
 * would have made its own tabs, its own figures and its own build button: the four tabs People, Services,
 * Infrastructure and the Land office already had four of each. The shapes are here once, so a page of any tab
 * reads as the same page.
 *
 * <p>A page asks {@code ui.narrowNow()} and draws one of two forms, each in a {@link Kept} scope of its own, from
 * the same view of the model. The narrow form keeps every figure: what is a table of many columns is
 * {@link #openWide a line and "Open wide"}, which opens the same page over the map.
 */
final class PanelPieces {

    /** The room at either side of a panel page. */
    static final double ROOM = 18;

    /** The width a panel page is drawn at: the panel less its two sides. */
    static final double WIDE = Frame.PANEL_WIDTH - 2 * ROOM;

    /** The width inside one of the panel's cards: the page's less the card's padding (14 a side) and its edge. */
    static final double CARD_WIDE = WIDE - 30;

    /** The gap between a panel page's cards. */
    static final double GAP = 10;

    /** The served ring's size and stroke in the panel: one size on every page. */
    static final double RING = 52, RING_STROKE = 5;

    /** The most figures in one row; more run on to a second row of the same cells. */
    static final int FIGURES = 4;

    /** A figure longer than this is written a size smaller, so four fit the panel's width. */
    private static final int LONG_FIGURE = 8;

    private static final Insets SIDES = new Insets(0, ROOM, 0, ROOM);
    private static final Insets BODY = new Insets(0, 0, UserInterface.PAGE_FOOT, ROOM);

    private PanelPieces() { }

    /* =====================================================================
       THE PAGE: a head that stays, and a body that scrolls under it
       ===================================================================== */

    /** The page's column: what stays at the top, then the scroller the body is in. */
    static VBox page(Node... kids) {
        VBox page = Kept.column(GAP, kids);
        page.setMaxWidth(Double.MAX_VALUE);
        page.setFillWidth(true);
        VBox.setVgrow(page, Priority.ALWAYS);
        return page;
    }

    /** What stays at the top of a panel page: its systems, its tabs. */
    static VBox head(Node... kids) {
        VBox head = Kept.column(8);
        for (Node n : kids) if (n != null) head.getChildren().add(n);
        head.setFillWidth(true);
        head.setPadding(SIDES);
        return head;
    }

    /** The column a panel page's body is drawn in. */
    static VBox column() {
        VBox column = Kept.column(GAP);
        column.setFillWidth(true);
        column.setMinWidth(WIDE);
        column.setPrefWidth(WIDE);
        column.setMaxWidth(WIDE);
        return column;
    }

    /**
     * The body in its scroller, which takes the height the head leaves. It is not bound to the window's height less
     * a figure for the chrome, as the wide pages' is (UserInterface.scrolled()): it grows into the room there is, so
     * a head of one row or of three leaves neither a bar beside the bar nor a gap under it.
     */
    static ScrollPane body(UserInterface ui, VBox column) {
        VBox content = Kept.column(0, column);
        content.setAlignment(Pos.TOP_LEFT);
        content.setPadding(BODY);
        ScrollPane scroll = ui.keptScroller(ui.innerScrollAt, ui.currentScreen + ":body", content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinHeight(0);
        scroll.setPrefHeight(BODY_LEAST);
        scroll.setMaxHeight(Double.MAX_VALUE);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return scroll;
    }

    /** The height a body asks for before it grows into what the window leaves it. */
    private static final double BODY_LEAST = 160;

    /* =====================================================================
       THE TABS
       ===================================================================== */

    /** The page's tabs: words, the one on show underlined, as many rows as they need. */
    static FlowPane tabs(String[] names, String current, Consumer<String> go) {
        FlowPane flow = Kept.flow(2, 0);
        List<Node> kids = new ArrayList<>();
        for (String name : names) kids.add(Kept.scope(name, () -> tab(name, name.equals(current), go)));
        Kept.set(flow.getChildren(), kids);
        return flow;
    }

    private static Label tab(String name, boolean on, Consumer<String> go) {
        Label l = Kept.label(name);
        l.setMinWidth(Region.USE_PREF_SIZE);
        String rest = Palette.words(Palette.SIZE_HEADING, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL)
                + " -fx-padding: 6 9 6 9; -fx-cursor: hand; -fx-border-width: 0 0 2 0; -fx-border-color: ";
        String edge = on ? Palette.PEOPLE : "transparent";
        l.setStyle(rest + (l.isHover() && !on ? Palette.CONTROL_EDGE : edge) + ";");
        Kept.give(l.onMouseEnteredProperty(), e -> l.setStyle(rest + (on ? edge : Palette.CONTROL_EDGE) + ";"));
        Kept.give(l.onMouseExitedProperty(), e -> l.setStyle(rest + edge + ";"));
        Kept.give(l.onMouseClickedProperty(), e -> go.accept(name));
        return l;
    }

    /* =====================================================================
       THE FIGURES: the page's own, in one row
       ===================================================================== */

    /**
     * One of a page's figures: its label, the figure in its tone, a note under it, how it moved, what hovering says
     * and where a click goes; change, tip and go null for none.
     */
    record Figure(String label, String value, String tone, String note, String change, String tip, Runnable go) {
        static Figure of(String label, String value, String tone, String note) {
            return new Figure(label, value, tone, note, null, null, null);
        }

        Figure to(String tip, Runnable go) { return new Figure(label, value, tone, note, change, tip, go); }

        Figure moved(String change) { return new Figure(label, value, tone, note, change, tip, go); }
    }

    /** The key in a figures strip's properties that marks it, for the bench to read its words. */
    static final String FIGURES_ROW = "panel.figures";

    /** The page's figures in one strip of equal cells: up to five in a row, six and more in two rows. */
    static GridPane figures(List<Figure> figures) {
        int count = Math.max(1, figures.size());
        int across = count <= FIGURES + 1 ? count : Math.min(FIGURES, (count + 1) / 2);
        GridPane grid = Pieces.equalColumns(across, 0);
        grid.getProperties().put(FIGURES_ROW, Boolean.TRUE);
        grid.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + ";");
        for (int i = 0; i < figures.size(); i++) {
            Figure f = figures.get(i);
            boolean first = i % across == 0, top = i < across;
            grid.add(Kept.scope(f.label(), () -> cell(f, across, first, top)), i % across, i / across);
        }
        return grid;
    }

    private static VBox cell(Figure f, int across, boolean first, boolean top) {
        VBox cell = Kept.column(1);
        Label label = Kept.label(f.label());
        label.setStyle(Palette.strong(Palette.SIZE_LABEL, f.go() == null ? Palette.TEXT_LABEL : Palette.ACCENT));
        label.setWrapText(true);
        Label value = Kept.label(f.value());
        boolean small = f.value().length() > (across > FIGURES ? LONG_FIGURE - 2 : LONG_FIGURE);
        value.setStyle(Palette.figure(small ? Palette.SIZE_HEADING : Palette.SIZE_LEAD - 1, f.tone()));
        value.setWrapText(true);
        cell.getChildren().addAll(label, value);
        if (f.note() != null && !f.note().isEmpty()) cell.getChildren().add(Kept.scope("note", () -> note(f.note(), Palette.TEXT_LABEL)));
        if (f.change() != null && !f.change().isEmpty()) cell.getChildren().add(Kept.scope("change", () -> note(f.change(), Palette.TEXT_MUTED)));
        cell.setMinWidth(0);
        cell.setMaxWidth(Double.MAX_VALUE);
        cell.setMaxHeight(Double.MAX_VALUE);
        String rest = "-fx-padding: 8 8 8 10; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: "
                + (top ? 0 : 1) + " 0 0 " + (first ? 0 : 1) + ";" + (f.go() == null ? "" : " -fx-cursor: hand;");
        String over = rest + " -fx-background-color: " + Palette.PINNED + ";";
        cell.setStyle(f.go() != null && cell.isHover() ? over : rest);
        if (f.go() != null) {
            Kept.give(cell.onMouseEnteredProperty(), e -> cell.setStyle(over));
            Kept.give(cell.onMouseExitedProperty(), e -> cell.setStyle(rest));
            Kept.give(cell.onMouseClickedProperty(), e -> f.go().run());
        }
        if (f.tip() != null) Kept.tip(cell, f.tip(), 300);
        return cell;
    }

    /** A note's line: label size, wrapped to the width it has. */
    static Label note(String text, String tone) {
        Label l = Kept.label(text);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, tone));
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    /** A sentence of the page's: body size, wrapped. */
    static Label sentence(String text, String tone) {
        Label l = Kept.label(text);
        l.setStyle(Palette.words(Palette.SIZE_BODY, tone));
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    /* =====================================================================
       THE ROW: a ring, a name and its build button, a line and a bar
       ===================================================================== */

    /**
     * A card of the wide page as a row of the panel's: the ring at the left; beside it the name with the one build
     * button, the line, the bar and what is under it.
     *
     * @param ring  the served ring ({@link Pieces#ring} at {@link #RING}), or null for none
     * @param door  {@link #buildFor}, a door, or null
     * @param go    what a click on the card opens, or null
     * @param under the line, the bar, the notes, in order; a null is left out
     */
    static VBox ringRow(Node ring, String svg, String iconTone, String name, String info, Node door, Runnable go, String tip, Node... under) {
        Label title = Kept.label(name);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        title.setMinWidth(0);
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox head = Kept.row(7);
        if (svg != null) head.getChildren().add(Kept.scope("icon", () -> Pieces.icon(svg, iconTone, 14)));
        head.getChildren().add(title);
        if (info != null) head.getChildren().add(Kept.scope("info", () -> Pieces.infoButton(info, false)));
        head.getChildren().add(push);
        if (door != null) head.getChildren().add(door);
        head.setAlignment(Pos.CENTER_LEFT);
        VBox said = Kept.column(4, head);
        for (Node n : under) if (n != null) said.getChildren().add(n);
        said.setMinWidth(0);
        said.setFillWidth(true);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox row = Kept.row(RING_GAP);
        if (ring != null) row.getChildren().add(ring);
        row.getChildren().add(said);
        row.setAlignment(Pos.CENTER_LEFT);
        return ServicesScreen.card(go, tip, row);
    }

    /** The gap between the ring and the words beside it. */
    private static final double RING_GAP = 12;

    /**
     * The served ring, the one drawing of a share served in the panel (UX9): {@link #RING} across, in its tone, `figure`
     * in the middle. A figure of four signs ("100%") is set a size smaller, so it stands clear of the stroke.
     */
    static Region ring(double arc, String tone, String figure) {
        return Pieces.ring(arc, tone, RING, RING_STROKE, figure, figure.length() > RING_LONG ? RING_LABEL - 1 : RING_LABEL);
    }

    private static final int RING_LABEL = 12, RING_LONG = 3;

    /** A ring with its words beside it, with no card round it: for a card that holds several. */
    static HBox beside(Node ring, Node... said) {
        VBox words = Kept.column(4);
        for (Node n : said) if (n != null) words.getChildren().add(n);
        words.setMinWidth(0);
        words.setFillWidth(true);
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox row = Kept.row(RING_GAP);
        if (ring != null) row.getChildren().add(ring);
        row.getChildren().add(words);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** How high a row of a section stands, so a ring row and a row with none are one height in it (an unbuilt school beside a built). */
    static final double ROW = 80;

    /** A row of a section whose rows stand level: at least {@link #ROW} high, its words in the middle of it. */
    static VBox level(VBox row) {
        row.setMinHeight(ROW);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The width beside the ring in a {@link #ringRow}: what a bar in it is drawn at. */
    static final double BESIDE_RING = CARD_WIDE - RING - RING_GAP;

    /** The one build button (UX9, brief 4): "Build for it", in the building pink, opening Build at its category. */
    static HBox buildFor(Runnable go) {
        return Pieces.doorPill(BUILD_FOR, Icons.BUILD, Palette.BUILDING, go);
    }

    /** The build button's words, the same on every page. */
    static final String BUILD_FOR = "Build for it";

    /* =====================================================================
       THE LINE FOR A LONG TABLE, and a page with nothing on it
       ===================================================================== */

    /** A long table as a line: what it says in short, and "Open wide", which opens the same page over the map. */
    static HBox openWide(UserInterface ui, String line, String note) {
        return openWide(ui, line, note, null);
    }

    /** ...with what the press does first (UX12): the fold the table is under on the wide page is opened by it. */
    static HBox openWide(UserInterface ui, String line, String note, Runnable first) {
        VBox said = Kept.column(1, sentence(line, Palette.TEXT_LABEL));
        if (note != null) said.getChildren().add(Kept.scope("note", () -> note(note, Palette.TEXT_MUTED)));
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        Label words = Kept.label(OPEN_WIDE);
        HBox button = Kept.row(6, Pieces.icon(Icons.EXPAND, Palette.TEXT_LABEL, 12), words);
        words.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT));
        words.setMinWidth(Region.USE_PREF_SIZE);
        button.setAlignment(Pos.CENTER);
        button.setMinWidth(Region.USE_PREF_SIZE);
        String rest = "-fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 6; -fx-border-radius: 6;"
                + " -fx-padding: 5 10 5 10; -fx-cursor: hand; -fx-border-color: ";
        button.setStyle(rest + (button.isHover() ? Palette.TEXT_LABEL : Palette.EDGE) + ";");
        Kept.give(button.onMouseEnteredProperty(), e -> button.setStyle(rest + Palette.TEXT_LABEL + ";"));
        Kept.give(button.onMouseExitedProperty(), e -> button.setStyle(rest + Palette.EDGE + ";"));
        Kept.give(button.onMouseClickedProperty(), e -> {
            if (first != null) first.run();
            if (ui.frame != null) ui.frame.widen(true);
        });
        HBox row = Kept.row(10, said, button);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-padding: 10 14 10 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return row;
    }

    /** "Open wide"'s words. */
    static final String OPEN_WIDE = "Open wide";

    /** A page with nothing built, in one line and no chart (brief 3). */
    static VBox nothing(String line) {
        return ServicesScreen.card(sentence(line, Palette.TEXT_LABEL));
    }

    /** A section's heading in the panel: its title with its (i), and under it, quiet, what would not fit at its right. */
    static VBox heading(String title, String info, String hint) {
        VBox head = Kept.column(1, Pieces.sectionHead(title, info, null));
        if (hint != null && !hint.isEmpty()) head.getChildren().add(Kept.scope("hint", () -> note(hint, Palette.TEXT_MUTED)));
        return head;
    }

    /**
     * One line of a statement in the panel: its name at the left and its figure at the right, as wide as the column; a
     * total has a rule over it and its name in the head's colour.
     */
    static HBox line(String name, String figure, String tone, boolean total) {
        Label n = Kept.label(name);
        n.setStyle(Palette.words(Palette.SIZE_BODY, total ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        n.setWrapText(true);
        n.setMinWidth(0);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label f = Kept.label(figure);
        f.setStyle(Palette.figure(Palette.SIZE_BODY, tone == null ? Palette.TEXT_BODY : tone));
        f.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(10, n, gap, f);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(total ? "-fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0; -fx-padding: 4 0 0 0;" : "-fx-padding: 0;");
        return row;
    }

    /** The first line of a statement in the panel, the one it comes to: the heading's size in the head's colour, with no rule over it. */
    static HBox lead(String name, String figure, String tone) {
        Label n = Kept.label(name);
        n.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        n.setWrapText(true);
        n.setMinWidth(0);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label f = Kept.label(figure);
        f.setStyle(Palette.figure(Palette.SIZE_HEADING, tone == null ? Palette.TEXT_HEAD : tone));
        f.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(10, n, gap, f);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 0 0 3 0;");
        return row;
    }

    /** Cards in a grid of `across` on the wide page, and one under another in the panel. */
    static Region cards(boolean narrow, int across, List<? extends Node> cards) {
        if (narrow) {
            VBox stack = Kept.column(GAP);
            stack.setFillWidth(true);
            stack.getChildren().addAll(cards);
            return stack;
        }
        GridPane grid = Pieces.equalColumns(across, Palette.GAP);
        for (int i = 0; i < cards.size(); i++) grid.add(cards.get(i), i % across, i / across);
        return grid;
    }

    /**
     * A docked card (UX22; docs/studies/ux19/c/lib/set.css, ".dock"): its head - the icon, the title in capitals and
     * anything at its right - over a rule, then its body. The same card docked beside the panel (PageDock) and drawn
     * in a wide page's own column; `docked` gives it the dock's shadow. Built inside the caller's Kept scope.
     */
    static VBox dockCard(String svg, String tone, String title, Node right, boolean docked, Node... body) {
        HBox head = Kept.row(8);
        head.getChildren().add(Pieces.icon(svg, tone, 14));
        head.getChildren().add(BorrowScreen.caps(title, Palette.TEXT_HEAD));
        if (right != null) {
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            head.getChildren().addAll(gap, right);
        }
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMinHeight(38);
        head.setStyle("-fx-padding: 0 14 0 14; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");
        VBox inner = Kept.column(10);
        inner.setFillWidth(true);
        inner.getChildren().addAll(body);
        inner.setStyle("-fx-padding: 10 14 12 14;");
        VBox card = Kept.column(0, head, inner);
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: " + Palette.EDGE + ";"
                + (docked ? " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 18, 0, 0, 4);" : ""));
        return card;
    }

    /**
     * A docked page's head (UX23, slice 18; mockups 3, 6 and 10): the way it was reached ("Taxes › Who pays") and a × that puts it away,
     * on a card of the dock's own look. Built inside the caller's Kept scope; `away` runs on the ×.
     */
    static HBox dockHead(String path, String tip, Runnable away) {
        Label words = Kept.label(path);
        words.setMinWidth(Region.USE_PREF_SIZE);
        words.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label cross = Kept.label("×");
        cross.setStyle(Palette.words(Palette.SIZE_SECTION, Palette.TEXT_MUTED) + " -fx-cursor: hand; -fx-padding: 0 2 0 8;");
        cross.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(cross.onMouseClickedProperty(), e -> {
            e.consume();
            away.run();
        });
        Kept.tip(cross, tip, 400);
        HBox head = Kept.row(8, words, gap, cross);
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMinHeight(38);
        head.setMaxWidth(Double.MAX_VALUE);
        head.setStyle("-fx-padding: 0 14 0 14; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: "
                + Palette.EDGE + "; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 18, 0, 0, 4);");
        return head;
    }

    /**
     * dockCard() with a title that wraps (UX22, slice 13), for a card named by what it is about: a bond is named by its issuer's name and
     * number, which is wider than the dock's head in the longer sectors. The title keeps the capitals' look and gives up its room
     * to the icon and what is at the right, and the head grows a line instead of the card growing past its dock.
     */
    static VBox dockCardWrapping(String svg, String tone, String title, Node right, boolean docked, Node... body) {
        HBox head = Kept.row(8);
        head.getChildren().add(Pieces.icon(svg, tone, 14));
        Label name = Kept.label(title);
        name.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinWidth(0);
        HBox.setHgrow(name, Priority.SOMETIMES);
        head.getChildren().add(name);
        if (right != null) {
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            head.getChildren().addAll(gap, right);
        }
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMinHeight(38);
        head.setStyle("-fx-padding: 0 14 0 14; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");
        VBox inner = Kept.column(10);
        inner.setFillWidth(true);
        inner.getChildren().addAll(body);
        inner.setStyle("-fx-padding: 10 14 12 14;");
        VBox card = Kept.column(0, head, inner);
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: " + Palette.EDGE + ";"
                + (docked ? " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 18, 0, 0, 4);" : ""));
        return card;
    }

    /* =====================================================================
       THE GROUPS (UX20, People's mockup 1): a head with its icon, a row of tiles, an alarm

       A page of groups is read top to bottom: an alarm row where the eye goes first, then
       groups that each open with their own icon and hold a row of tiles. Added beside the
       figures strip above, never in place of it; the panel and Wide draw the same pieces.
       ===================================================================== */

    /**
     * A group's head (UX20): its icon in the area's colour, its title, and at the right either what the caller puts there
     * (a switch, a link) or, quiet, the hint of what the group says; `right` and `hint` may each be null.
     */
    static HBox groupHead(String svg, String colour, String title, String hint, Node right) {
        Label name = Kept.label(title.toUpperCase());
        name.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox head = Kept.row(8, Pieces.icon(svg, colour, 15), name);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        head.getChildren().add(gap);
        if (right != null) {
            head.getChildren().add(right);
        } else if (hint != null && !hint.isEmpty()) {
            Label said = Kept.label(hint);
            said.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            said.setWrapText(true);
            said.setMinWidth(0);
            said.setMinHeight(Region.USE_PREF_SIZE);
            said.setAlignment(Pos.CENTER_RIGHT);
            said.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
            head.getChildren().add(said);
        }
        head.setAlignment(Pos.CENTER_LEFT);
        return head;
    }

    /**
     * One tile of a group's row of tiles (UX20): an icon and a name over the figure in its tone, a note under it, what hovering
     * says and what a click does (given the tile, to anchor a popover to); tip and go null for none.
     */
    record Tile(String icon, String name, String value, String tone, String note, String tip, Consumer<Node> go) {
        static Tile of(String icon, String name, String value, String tone, String note) {
            return new Tile(icon, name, value, tone, note, null, null);
        }

        Tile to(String tip, Consumer<Node> go) { return new Tile(icon, name, value, tone, note, tip, go); }
    }

    /** A group's tiles in one row of equal cells, each a small card of its own: the verdict tones (amber, red) tint the card they are on. */
    static GridPane tiles(List<Tile> tiles) {
        GridPane grid = Pieces.equalColumns(Math.max(1, tiles.size()), 6);
        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            grid.add(Kept.scope(t.name(), () -> tile(t)), i, 0);
        }
        return grid;
    }

    private static VBox tile(Tile t) {
        Label name = Kept.label(t.name());
        name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setMinHeight(Region.USE_PREF_SIZE);
        HBox top = Kept.row(4, Pieces.icon(t.icon(), Palette.TEXT_LABEL, 12), name);
        top.setAlignment(Pos.CENTER_LEFT);
        Label value = Kept.label(t.value());
        int size = t.value().length() <= 5 ? Palette.SIZE_LEAD : t.value().length() <= 8 ? Palette.SIZE_SECTION : Palette.SIZE_HEADING;
        value.setStyle(Palette.figure(size, t.tone()));
        value.setMinWidth(Region.USE_PREF_SIZE);
        VBox tile = Kept.column(2, top, value);
        if (t.note() != null && !t.note().isEmpty()) tile.getChildren().add(Kept.scope("note", () -> sentence(t.note(), Palette.TEXT_MUTED)));
        tile.setMinWidth(0);
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.setMaxHeight(Double.MAX_VALUE);
        boolean verdict = Palette.WARN.equals(t.tone()) || Palette.BAD.equals(t.tone());
        String edge = verdict ? Pieces.tint(t.tone(), .55) : Palette.EDGE;
        String rest = "-fx-padding: 7 7 7 9; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + edge + ";"
                + " -fx-background-color: " + (verdict ? Pieces.tint(t.tone(), .08) : Palette.PANEL) + ";"
                + (t.go() == null ? "" : " -fx-cursor: hand;");
        String over = rest + " -fx-border-color: " + Palette.ACCENT + ";";
        tile.setStyle(t.go() != null && tile.isHover() ? over : rest);
        if (t.go() != null) {
            Kept.give(tile.onMouseEnteredProperty(), e -> tile.setStyle(over));
            Kept.give(tile.onMouseExitedProperty(), e -> tile.setStyle(rest));
            Kept.give(tile.onMouseClickedProperty(), e -> t.go().accept(tile));
        }
        if (t.tip() != null) Kept.tip(tile, t.tip(), 300);
        return tile;
    }

    /**
     * One alarm of a page (UX20): an icon square in its tone, the figure and its words on a line, what lies behind it under
     * that, and at the right the door that mends it (any node: a link, the page's one build pill). The tones are the alert's:
     * red for what is going wrong, amber for what is straining.
     */
    static HBox alarm(String svg, String tone, String figure, String words, String why, Node door) {
        Label f = Kept.label(figure);
        f.setStyle(Palette.figure(Palette.SIZE_SECTION, tone));
        f.setMinWidth(Region.USE_PREF_SIZE);
        Label w = Kept.label(words);
        w.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        w.setWrapText(true);
        w.setMinWidth(0);
        w.setMinHeight(Region.USE_PREF_SIZE);
        HBox line = Kept.row(6, f, w);
        line.setAlignment(Pos.TOP_LEFT);
        VBox said = Kept.column(2, line, sentence(why, Palette.TEXT_LABEL));
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox row = Kept.row(10, Pieces.iconSquare(svg, tone, 30, 16), said, door);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        boolean red = Palette.BAD.equals(tone);
        row.setStyle("-fx-padding: 8 12 8 10; " + Palette.block(red ? Palette.ALERT_GROUND : Pieces.tint(tone, .12),
                red ? Palette.ALERT_EDGE : Pieces.tint(tone, .55)));
        return row;
    }

    /** A chip with its pictogram before the words (UX20), at label size: Pieces.chip's look, at the size the panel's words are held to. */
    static Label iconChip(String text, String colour, String svg) {
        Label l = Kept.label(text, Pieces.icon(svg, colour, 11));
        l.setGraphicTextGap(4);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, colour) + " -fx-background-color: " + Pieces.tint(colour, .16)
                + "; -fx-background-radius: 10; -fx-padding: 2 8 2 8;");
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** The line an alarm row gives way to when nothing is wrong (UX20): one tick and the words. */
    static HBox allWell(String words) {
        HBox row = Kept.row(8, Pieces.icon(Icons.TICK, Palette.GOOD, 14), sentence(words, Palette.TEXT_LABEL));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 6 10 6 10; " + Palette.block(Palette.RAISED, Palette.EDGE));
        return row;
    }
}
