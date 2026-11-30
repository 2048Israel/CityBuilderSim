package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.CityCalendar;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * The alert row (UX3): a mark for every open condition the game warns of, under the strip beside the panel, bad before
 * warnings and the newest first, with the card the pointer brings up and the two hands a mark takes.
 *
 * <p>WHY. The same warning stood in up to four places: a row behind the header's "Needs you" chip, a toast, a line of the
 * inbox and a card repeated on every page of the Bank or of Trade. UX1's study drew one mark for it (docs/queue/UX1-notes.md,
 * section 5 and mockup 7), Jerus's P2: "click on it and then deals with the concern, or dismiss the concern". What is on
 * the row is {@link Alerts}' to say; nothing here measures anything.
 *
 * <p>HOW. {@link Frame} lays it with the rest of the frame at every draw: on the map and beside the panel it stands under
 * the strip, {@link #MARK} px marks; over the wide sheet, which has no room beside it, it stands at the right of the path
 * line with {@link #WIDE_MARK} px ones, so it is on every page of the city and covers none. The marks are drawn kept, a
 * scope a kind: a month that changes no alert changes no node of it.
 */
final class AlertRow {

    /** A mark's side, on the map and beside the panel. */
    static final double MARK = 38;

    /** ...and in the path line over the wide sheet, which is 40 px tall. */
    static final double WIDE_MARK = 28;

    /** The room between two marks. */
    static final double GAP = 8;

    /** The room between the strip and the row, and between the rail or the panel and its first mark. */
    static final double TOP = 10, LEFT = 12;

    /** The card under a mark the pointer is on. */
    static final double TIP_WIDTH = 290;

    /** The room the path line's own buttons take at the wide sheet's right: close, and "Back to the panel" where the page has one. */
    static final double CLOSE_ROOM = 52, FOLD_ROOM = 152;

    /** A warning's ground, edge and icon; a bad one's are the alert grounds and BAD_SOFT (Palette). */
    private static final String WARN_GROUND = "#2c2614", WARN_EDGE = "#8a6d1f";

    private final UserInterface ui;

    /** The marks, over the map and the sheet; not picked between them. */
    final HBox row = new HBox(GAP);

    /** The card the pointer brings up, over everything on the stage; never picked. */
    final VBox tip = new VBox(6);

    final Kept.Pool pool = new Kept.Pool();
    private final Kept.Pool tipPool = new Kept.Pool();

    /** The row as it was last drawn, or null on the menu and in cinematic mode. */
    private Alerts.View view;

    /** The mark the pointer is on: a kind, "+" for the fold, or null. */
    private Object pointed;
    private Node pointedMark;

    /** How it is laid: the margin and the marks' side, set only when they change. */
    private boolean small;
    private Insets margin;

    AlertRow(UserInterface ui) {
        this.ui = ui;
        row.setPickOnBounds(false);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        row.setVisible(false);
        row.setManaged(false);
        tip.setMouseTransparent(true);
        tip.setPrefWidth(TIP_WIDTH);
        tip.setMinWidth(TIP_WIDTH);
        tip.setMaxSize(TIP_WIDTH, Region.USE_PREF_SIZE);
        tip.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 1; -fx-padding: 10 12 10 12;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 14, 0, 0, 3);");
        tip.setVisible(false);
        tip.setManaged(false);
    }

    /* ----- laid, and drawn ----- */

    /**
     * Laid for the frame's mode and drawn for the month.
     *
     * @param shown whether there is a city on show with its chrome
     * @param wide  whether the sheet is wide: the row in the path line
     * @param left  how far right of the rail it starts past LEFT (the panel's width, the land office's map inset, or nothing), where the sheet is not wide
     * @param down  how far under the strip it starts past TOP (the land office's map head, or nothing)
     * @param right how much of the path line's right is its buttons', where the sheet is wide
     */
    void place(boolean shown, boolean wide, double left, double down, double right) {
        view = shown && ui.game != null ? ui.game.getAlerts().view(ui.game) : null;
        small = wide;
        Pos at = wide ? Pos.TOP_RIGHT : Pos.TOP_LEFT;
        if (StackPane.getAlignment(row) != at) StackPane.setAlignment(row, at);
        Insets m = wide ? new Insets((Frame.PATH_HEIGHT - WIDE_MARK) / 2, Frame.GUTTER + right, 0, 0)
                : new Insets(TOP + down, 0, 0, left + LEFT);
        if (!m.equals(margin)) {
            margin = m;
            StackPane.setMargin(row, m);
        }
        Pieces.showIf(row, view != null && !view.row().isEmpty());
        Kept.draw(pool, this::drawMarks);
        if (pointed != null && (view == null || pointedMark == null || !row.getChildren().contains(pointedMark))) unpoint();
        else if (pointed != null) showTip();
    }

    /** The alerts on show, for a check: what the row was last drawn from. */
    Alerts.View view() { return view; }

    private void drawMarks() {
        List<Node> marks = new ArrayList<>();
        if (view != null) {
            for (Alerts.Alert a : view.marks()) marks.add(Kept.scope(a.kind(), () -> mark(a)));
            if (view.folded() > 0) marks.add(Kept.scope("+", this::fold));
        }
        Kept.set(row.getChildren(), marks);
    }

    /** One alert's mark: its icon on red or amber, its count where the kind has several, a white ring while it is the one open. */
    private Node mark(Alerts.Alert a) {
        boolean bad = a.isBad();
        boolean open = ui.alertsScreen.isOn(a.kind());
        StackPane mark = box(bad ? Palette.ALERT_GROUND : WARN_GROUND,
                bad ? Palette.ALERT_EDGE : WARN_EDGE, open, Pieces.icon(icon(a.kind()), bad ? Palette.BAD_SOFT : Palette.WARN, small ? 15 : 19));
        if (a.count() > 1) mark.getChildren().add(badge(String.valueOf(a.count()), bad));
        Kept.give(mark.onMouseClickedProperty(), e -> {
            e.consume();
            unpoint();
            if (e.getButton() == MouseButton.PRIMARY) ui.alertsScreen.open(a.kind());
            else if (e.getButton() == MouseButton.SECONDARY) ui.dismissAlert(a.kind());
        });
        Kept.give(mark.onMouseEnteredProperty(), e -> point(a.kind(), mark));
        Kept.give(mark.onMouseExitedProperty(), e -> unpoint());
        return mark;
    }

    /** The "+N" mark: the rest of the row, folded; it opens the whole list. */
    private Node fold() {
        boolean bad = view.row().stream().skip(Alerts.SHOWN).anyMatch(Alerts.Alert::isBad);
        Label n = Kept.label("+" + view.folded());
        n.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: " + (small ? 11 : 13) + "px; -fx-text-fill: "
                + (bad ? Palette.BAD_SOFT : Palette.WARN) + ";");
        StackPane mark = box(bad ? Palette.ALERT_GROUND : WARN_GROUND, bad ? Palette.ALERT_EDGE : WARN_EDGE, false, n);
        Kept.give(mark.onMouseClickedProperty(), e -> {
            e.consume();
            unpoint();
            if (e.getButton() == MouseButton.PRIMARY) ui.alertsScreen.openList();
        });
        Kept.give(mark.onMouseEnteredProperty(), e -> point("+", mark));
        Kept.give(mark.onMouseExitedProperty(), e -> unpoint());
        return mark;
    }

    private StackPane box(String ground, String edge, boolean open, Node inside) {
        double side = small ? WIDE_MARK : MARK;
        StackPane mark = Kept.stack(inside);
        mark.setMinSize(side, side);
        Pieces.prefSize(mark, side, side);
        mark.setMaxSize(side, side);
        int radius = small ? 7 : 9;
        mark.setStyle("-fx-background-color: " + ground + "; -fx-background-radius: " + radius + "; -fx-border-radius: " + radius + ";"
                + " -fx-border-color: " + (open ? "white" : edge) + "; -fx-border-width: " + (open ? 2 : 1) + "; -fx-cursor: hand;"
                + (small ? "" : " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 2);"));
        return mark;
    }

    /** How many a mark stands for, on its corner. */
    private Label badge(String n, boolean bad) {
        double side = small ? 13 : 16;
        Label l = Kept.label(n);
        l.setAlignment(Pos.CENTER);
        l.setMinSize(side, side);
        l.setMaxHeight(side);
        l.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: " + (small ? 9 : 10) + "px; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + (bad ? Palette.BAD : Palette.WARN) + "; -fx-background-radius: 8; -fx-padding: 0 3 0 3;");
        l.setMouseTransparent(true);
        StackPane.setAlignment(l, Pos.TOP_RIGHT);
        StackPane.setMargin(l, new Insets(-6, -6, 0, 0));
        return l;
    }

    /* ----- the card under the pointer ----- */

    private void point(Object what, Node mark) {
        pointed = what;
        pointedMark = mark;
        showTip();
    }

    /** The card put away: the pointer has left, the mark has gone, or its click was taken. */
    void unpoint() {
        pointed = null;
        pointedMark = null;
        if (tip.isVisible()) tip.setVisible(false);
    }

    private void showTip() {
        Alerts.Alert a = pointed instanceof Alerts.Kind k && view != null ? view.of(k) : null;
        if (a == null && !"+".equals(pointed)) {
            unpoint();
            return;
        }
        Kept.draw(tipPool, () -> Kept.set(tip.getChildren(), a != null ? Kept.scope(a.kind(), () -> card(a)) : Kept.scope("+", this::foldCard)));
        if (!(tip.getParent() instanceof Region stage) || pointedMark.getScene() == null) return;
        Bounds at = stage.sceneToLocal(pointedMark.localToScene(pointedMark.getLayoutBounds()));
        if (at == null) return;
        tip.applyCss();
        double tall = tip.prefHeight(TIP_WIDTH);
        tip.resizeRelocate(Math.max(8, Math.min(at.getMinX(), stage.getWidth() - TIP_WIDTH - 8)), at.getMaxY() + 8, TIP_WIDTH, tall);
        tip.layout();
        tip.setVisible(true);
    }

    private List<Node> card(Alerts.Alert a) {
        Alerts.Reading r = a.reading();
        List<Node> kids = new ArrayList<>();
        kids.add(Kept.scope("title", () -> line(a.title(), Palette.strong(13, a.isBad() ? Palette.BAD_SOFT : Palette.WARN))));
        kids.add(Kept.scope("line", () -> line(a.line(), Palette.words(12, Palette.TEXT))));
        if (!r.figure().isEmpty()) kids.add(Kept.scope("figure", () -> line(figureWords(r), Palette.words(12, Palette.TEXT_LABEL))));
        kids.add(Kept.scope("since", () -> line(since(a), Palette.words(11, Palette.TEXT_MUTED))));
        kids.add(Kept.scope("hands", () -> line("Left click opens it · right click dismisses it", Palette.words(11, Palette.TEXT_MUTED))));
        return kids;
    }

    private List<Node> foldCard() {
        List<Node> kids = new ArrayList<>();
        kids.add(Kept.scope("title", () -> line(view.folded() + " more", Palette.strong(13, Palette.TEXT_HEAD))));
        List<Alerts.Alert> rest = view.row().subList(Math.min(Alerts.SHOWN, view.row().size()), view.row().size());
        for (Alerts.Alert a : rest) {
            kids.add(Kept.scope(a.kind(), () -> line(a.title(), Palette.words(12, a.isBad() ? Palette.BAD_SOFT : Palette.WARN))));
        }
        kids.add(Kept.scope("hands", () -> line("Left click opens the whole list", Palette.words(11, Palette.TEXT_MUTED))));
        return kids;
    }

    private static Label line(String text, String style) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMaxWidth(TIP_WIDTH - 26);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.setStyle(style);
        return l;
    }

    /** "72%, past 75%; worse at 50%": the figure, the step it crossed and the next. */
    static String figureWords(Alerts.Reading r) {
        return r.figure() + (r.crossedWords().isEmpty() ? "" : ", past " + r.crossedWords())
                + (r.nextWords().isEmpty() ? "" : "; worse at " + r.nextWords());
    }

    /** "Open since Mar 1907", and "back since" where it came back later than it opened. */
    static String since(Alerts.Alert a) {
        Alerts.Standing s = a.standing();
        String open = "Open since " + CityCalendar.format(s.opened());
        return s.shown() > s.opened() ? open + ", back since " + CityCalendar.format(s.shown()) : open;
    }

    /* ----- each kind's icon ----- */

    /** The outline a kind is drawn by: its page's, where it has one. */
    static String icon(Alerts.Kind kind) {
        return switch (kind) {
            case POWER -> Icons.UTILITIES;
            case WATER -> Icons.DROP;
            case STREETS -> Icons.ROADS;
            case HIGHWAYS -> Icons.LORRY;
            case GENERAL_CARE, DISEASE -> Icons.HEALTH;
            case CHILDCARE -> Icons.CHILD;
            case SENIOR_CARE, PENSIONS -> Icons.CANE;
            case DEAD -> Icons.DEATH;
            case PLOTS -> Icons.TREES;
            case SCHOOLS -> Icons.EDUCATION;
            case COLLEGES -> Icons.FLASK;
            case CRIME -> Icons.SAFETY;
            case CELLS -> Icons.CELL;
            case HOMES -> Icons.HOMES;
            case FOOD -> Icons.FOOD;
            case LAND -> Icons.LAND;
            case ISLANDS -> Icons.MAP;
            case BUILDERS, OVERTIME -> Icons.CRANE;
            case AUTO_BUILD -> Icons.BUILD;
            case TREASURY -> Icons.COIN;
            case BANK -> Icons.BANK;
            case BANK_MINIMUM -> Icons.SAFE;
            case BORROWING -> Icons.FINANCES;
            case FALLS_DUE -> Icons.PAPER;
            case WAGES, OUT_OF_WORK -> Icons.STAFF;
            case BUDGET, WEALTH -> Icons.GOVERNMENT;
            case PRICES -> Icons.POLICY;
            case DEFLATION -> Icons.BANKNOTE;
            case BUSTS -> Icons.SECTOR;
            case POPULATION -> Icons.POPULATION;
            case OUTPUT -> Icons.REPORTS;
            case IMPORT_COVER -> Icons.TRADE;
            case MONEY_LEAVING -> Icons.LEAVE;
            case DOLLAR_DEBT -> Icons.EXCHANGE;
            case AUTOSAVE -> Icons.SAVE;
        };
    }
}
