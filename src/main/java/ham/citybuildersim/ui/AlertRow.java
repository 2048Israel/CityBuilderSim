package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.CityCalendar;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

/**
 * The alert row (UX3, UX23): a mark for every red alert the game warns of, each with its figure under its icon, the reds in the needs'
 * order (people, services, ground, money, business, the game's: {@link Alerts#groupOf}) and the newest first inside a group, a gap
 * between the groups, and the ambers as one chip, "N alerts" over their short names, that opens Alerts on its watch list. A mark
 * opens its card in place.
 *
 * <p>WHY. The same warning stood in up to four places: a row behind the header's "Needs you" chip, a toast, a line of the
 * inbox and a card repeated on every page of the Bank or of Trade. UX1's study drew one mark for it (docs/queue/UX1-notes.md,
 * section 5 and mockup 7), Jerus's P2: "click on it and then deals with the concern, or dismiss the concern". UX23 (mockup 11) took
 * "+N" away: it hid nine alarms behind a number, and an icon stood without a word, so a mark says its figure and the ambers, which
 * wait, are one chip that names them. What is on the row is {@link Alerts}' to say; nothing here measures anything.
 *
 * <p>HOW. {@link Frame} lays it with the rest of the frame at every draw: on the map and beside the panel it stands under
 * the strip, {@link #MARK} px tall; over the wide sheet, which has no room beside it, it stands at the right of the path
 * line with {@link #WIDE_MARK} px ones (the figure beside the icon, the chip without its names), so it is on every page of the city and
 * covers none. Where the row is wider than the room between its left and the needs bar, the chip's names give way, a whole name at a
 * time with "and N more" for the rest (no word is cut: DrawnEdgeCheck), and no mark does. The marks are drawn kept, a scope a kind: a month that changes no alert changes no node of it.
 *
 * <p>The card is the click's: a press on a mark opens it under the mark, a second press, Esc or a press anywhere else puts it away. A
 * plain tooltip with the alert's title stands where the hover card did.
 */
final class AlertRow {

    /** The row's band in px: a mark's height on the map and beside the panel (the figure under its icon), and what the map's cards keep clear (MapCards.TOP). */
    static final double MARK = 54;

    /** A mark's least width there; a longer figure widens it. */
    static final double MARK_WIDTH = 42;

    /** A mark's height in the path line over the wide sheet, which is 40 px tall. */
    static final double WIDE_MARK = 28;

    /** The room between two marks of one group. */
    static final double GAP = 6;

    /** The room between two groups of marks, and before the chip of ambers. */
    static final double GROUP_GAP = 16;

    /** The room between the strip and the row, and between the rail or the panel and its first mark. */
    static final double TOP = 10, LEFT = 12;

    /** A compact mark's height: the figure alone on the alert's colour, where the row is short of room. */
    static final double COMPACT_MARK = 30;

    /** The card a mark opens. */
    static final double CARD_WIDTH = 360;

    /** The room the path line's own buttons take at the wide sheet's right: close, and "Back to the panel" where the page has one. */
    static final double CLOSE_ROOM = 52, FOLD_ROOM = 152;

    /** A warning's ground, edge and icon; a bad one's are the alert grounds and BAD_SOFT (Palette). */
    private static final String WARN_GROUND = "#2c2614", WARN_EDGE = "#8a6d1f";

    private final UserInterface ui;

    /** The marks, over the map and the sheet; not picked between them. */
    final HBox row = new HBox(GAP) {
        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            shrinkToFit();
        }
    };

    /** The row's shrink across from its left corner, 1 while its marks fit (GDV2). */
    private final Scale shrink = new Scale(1, 1, 0, 0);

    /** The card a mark opened, over everything on the stage. */
    final VBox tip = new VBox(8);

    final Kept.Pool pool = new Kept.Pool();
    private final Kept.Pool tipPool = new Kept.Pool();

    /** The row as it was last drawn, or null on the menu and in cinematic mode. */
    private Alerts.View view;

    /** The marks as last drawn, in the order they stand (the reds by group, newest first), and the ambers the chip names (the row's order). */
    private final List<Alerts.Alert> reds = new ArrayList<>(), ambers = new ArrayList<>();

    /** The mark whose card is open: a kind, or null. */
    private Alerts.Kind opened;
    private Node openedMark;

    /** How it is laid: the margin and the marks' side, set only when they change. */
    private boolean small;

    /** Whether the row is short of room for its marks whole (the chip's names already given way): each red is its figure alone, the groups' gaps the marks' own (UX23). */
    private boolean compact;

    private static final int FULL_PADDING = 5, FULL_ICON = 19, FULL_FIGURE = 11;
    private static final int WATCH_COUNT = 16, WATCH_WORDS = 13, WATCH_GAP = 8, WATCH_HEAD_GAP = 5;
    /** Only the latest reading per kind is measured; an unchanged redraw measures no new text nodes. */
    private record MarkWidth(String figure, int count, double inside) { }
    private final EnumMap<Alerts.Kind, MarkWidth> fullWidths = new EnumMap<>(Alerts.Kind.class);
    private final Text ruler = new Text();
    private int measuredAmbers = -1;
    private double watchMinimum;
    private Insets margin;

    /** The stage and the scene the row's own watchers are on. */
    private Region staged;
    private Scene hooked;

    AlertRow(UserInterface ui) {
        this.ui = ui;
        row.getTransforms().add(shrink);
        row.setPickOnBounds(false);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        row.setVisible(false);
        row.setManaged(false);
        row.setId(ham.citybuildersim.FirstHour.ALERTS_CONTROL);     // the row the tour's warnings card points at, where it has a warning (TOUR2)
        tip.setPrefWidth(CARD_WIDTH);
        tip.setMinWidth(CARD_WIDTH);
        tip.setMaxSize(CARD_WIDTH, Region.USE_PREF_SIZE);
        tip.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 1; -fx-padding: 12 14 12 14;"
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
        hook();
        compact = shortOfRoom();
        Kept.draw(pool, this::drawMarks);
        fit();
        if (opened != null && (view == null || openedMark == null || !row.getChildren().contains(openedMark))) close(false);
        else if (opened != null) showCard();
    }

    /** The alerts on show, for a check: what the row was last drawn from. */
    Alerts.View view() { return view; }

    /** The reds as the marks stand, first to last: the needs' order by group, the newest first inside one. */
    List<Alerts.Alert> reds() { return List.copyOf(reds); }

    /** The ambers the chip names, in the row's order (the newest first). */
    List<Alerts.Alert> ambers() { return List.copyOf(ambers); }

    /** The kind whose card is open, or null. */
    Alerts.Kind opened() { return opened; }

    /** The chip's words for the ambers: each one's short name, as the chip lists them. */
    List<String> names() {
        List<String> out = new ArrayList<>();
        for (Alerts.Alert a : ambers) out.add(shortName(a));
        return out;
    }

    /** The row's own watchers: the stage's width (the chip's names give way as it narrows) and the scene's presses (the card is put away); Esc is Frame.escape()'s. */
    private void hook() {
        if (tip.getParent() instanceof Region stage && stage != staged) {
            staged = stage;
            stage.widthProperty().addListener((o, was, now) -> fit());
        }
        Scene scene = tip.getScene();
        if (scene != null && scene != hooked) {
            hooked = scene;
            scene.addEventFilter(MouseEvent.MOUSE_PRESSED, this::pressed);
        }
    }

    /** Whether a mark's card is open: Esc is the frame's then, and puts it away first (Frame.escape()). */
    boolean cardOpen() { return opened != null; }

    /** A bench's press on the first red mark: its card opens where none is open (a second press would put it away); false where no red mark is drawn. */
    boolean openFirstCardForCheck() {
        if (opened != null) return true;
        if (reds.isEmpty() || row.getChildren().isEmpty()) return false;
        toggle(reds.get(0).kind(), row.getChildren().get(0));
        return opened != null;
    }

    /** Whether the marks are drawn compact now (the figure alone), for a check. */
    boolean compact() { return compact; }

    /** Choose the form from whole-mark metrics before Kept commits any children or properties. */
    private boolean shortOfRoom() {
        if (small || view == null || margin == null || row.getScene() == null
                || !(tip.getParent() instanceof Region stage) || stage.getWidth() <= 0) return false;
        double room = stage.getWidth() - margin.getLeft() - NeedsBar.OFF - NeedsBar.WIDTH - GAP;
        double need = 0;
        boolean first = true;
        for (Alerts.Cluster group : view.groups()) {
            boolean head = true;
            for (Alerts.Alert a : group.alerts()) {
                if (!a.isBad()) continue;
                if (!first) need += head ? GROUP_GAP : GAP;
                need += wholeWidth(a);
                head = false;
                first = false;
            }
        }
        int warnings = 0;
        for (Alerts.Alert a : view.row()) if (!a.isBad()) warnings++;
        if (warnings > 0) {
            if (!first) need += GROUP_GAP;
            if (warnings != measuredAmbers) {
                measuredAmbers = warnings;
                watchMinimum = FULL_ICON + WATCH_GAP + width(String.valueOf(warnings), Palette.Fonts.monoStrongFont(WATCH_COUNT))
                        + WATCH_HEAD_GAP + width("alerts", Palette.Fonts.sansStrongFont(WATCH_WORDS)) + 2 * FULL_PADDING + 2;
            }
            need += watchMinimum;
        }
        return need > room;
    }

    /** The full box's preferred width: content, padding and border; the corner badge has a -6px right margin. */
    private double wholeWidth(Alerts.Alert a) {
        String figure = a.reading().figure();
        MarkWidth old = fullWidths.get(a.kind());
        if (old == null || !old.figure().equals(figure) || old.count() != a.count()) {
            double inside = Math.max(MARK_WIDTH - 2 * FULL_PADDING, width(figure, Palette.Fonts.monoStrongFont(FULL_FIGURE)));
            if (a.count() > 1) inside = Math.max(inside,
                    Math.max(16, width(String.valueOf(a.count()), Palette.Fonts.monoStrongFont(10)) + 6) - 6);
            old = new MarkWidth(figure, a.count(), inside);
            fullWidths.put(a.kind(), old);
        }
        return old.inside() + 2 * FULL_PADDING + (a.kind() == opened ? 4 : 2);
    }

    private double width(String text, javafx.scene.text.Font font) {
        if (!font.equals(ruler.getFont())) ruler.setFont(font);
        if (!text.equals(ruler.getText())) ruler.setText(text);
        return Math.ceil(ruler.getLayoutBounds().getWidth());
    }

    /** The room between the row's left and the needs bar: past it the chip's names give way, whole names at a time, and no mark does. Nothing beside the wide sheet, where the chip has no names. */
    private void fit() {
        double room = small || margin == null || !(tip.getParent() instanceof Region stage) || stage.getWidth() <= 0 ? Region.USE_PREF_SIZE
                : Math.max(0, stage.getWidth() - margin.getLeft() - NeedsBar.OFF - NeedsBar.WIDTH - GAP);
        if (row.getMaxWidth() != room) row.setMaxWidth(room);
    }

    /**
     * Past the room even compact, the whole row shrinks across from its left until its last mark meets the room fit() gave it (the marks'
     * own widths outweigh that maximum): no mark is cut or dropped at any count of reds (GDV2). Across only: each mark keeps the compact
     * side's height, a click's whole target, where shrinking both ways took a red mark below it past a twentieth over (REV-GDV2 9).
     */
    private void shrinkToFit() {
        double right = 0;
        for (Node n : row.getChildren()) if (n.isManaged()) right = Math.max(right, n.getLayoutX() + n.getLayoutBounds().getMaxX());
        double room = row.getMaxWidth();
        double s = room > 0 && right > room ? room / right : 1;
        if (shrink.getX() != s) shrink.setX(s);
    }

    private void drawMarks() {
        List<Node> marks = new ArrayList<>();
        reds.clear();
        ambers.clear();
        if (view != null) {
            boolean first = true;
            for (Alerts.Cluster c : view.groups()) {
                boolean head = true;
                for (Alerts.Alert a : c.alerts()) {
                    if (!a.isBad()) continue;
                    Node mark = Kept.scope(a.kind(), () -> mark(a));
                    spaced(mark, head && !first && !compact ? GROUP_GAP - GAP : 0);
                    head = false;
                    first = false;
                    reds.add(a);
                    marks.add(mark);
                }
            }
            for (Alerts.Alert a : view.row()) if (!a.isBad()) ambers.add(a);
            if (!ambers.isEmpty()) {
                Node chip = Kept.scope("watch", this::watch);
                spaced(chip, reds.isEmpty() || compact ? 0 : GROUP_GAP - GAP);
                marks.add(chip);
            }
        }
        Kept.set(row.getChildren(), marks);
    }

    /** The room before a node, over the row's gap; none where it stands first in a group. */
    private static void spaced(Node n, double extra) {
        Insets want = extra > 0 ? new Insets(0, 0, 0, extra) : null;
        if (!Objects.equals(HBox.getMargin(n), want)) HBox.setMargin(n, want);
    }

    /** One red alert's mark: its icon with its figure under it (beside it over the wide sheet), its count where the kind has several, a white ring while its card is open. */
    private Node mark(Alerts.Alert a) {
        boolean open = a.kind() == opened;
        String tone = Palette.BAD_SOFT;
        if (compact && !small) return compactMark(a, open, tone);
        Region icon = Pieces.icon(icon(a.kind()), tone, small ? 15 : FULL_ICON);
        String said = a.reading().figure();
        Label figure = null;
        if (!said.isEmpty()) {
            figure = Kept.label(said);
            figure.setStyle(Palette.figure(small ? 10 : FULL_FIGURE, tone));
            Kept.give(figure.minWidthProperty(), Region.USE_PREF_SIZE);
        }
        Node[] kids = figure == null ? new Node[] {icon} : new Node[] {icon, figure};
        Node inside;
        if (small) {
            HBox beside = Kept.row(4, kids);
            beside.setAlignment(Pos.CENTER);
            inside = beside;
        } else {
            VBox under = Kept.column(3, kids);
            under.setAlignment(Pos.CENTER);
            Kept.give(under.minWidthProperty(), MARK_WIDTH - 2 * FULL_PADDING);
            inside = under;
        }
        return hands(box(Palette.ALERT_GROUND, Palette.ALERT_EDGE, open, inside, small ? WIDE_MARK : MARK), a);
    }

    /** A compact mark: the figure alone on the alert's colour (the icon where it has no figure), as narrow as it and its padding; the title is the tooltip and the card's. */
    private Node compactMark(Alerts.Alert a, boolean open, String tone) {
        String said = a.reading().figure();
        Node inside;
        if (said.isEmpty()) {
            inside = Pieces.icon(icon(a.kind()), tone, 14);
        } else {
            Label figure = Kept.label(said);
            figure.setStyle(Palette.figure(11, tone));
            Kept.give(figure.minWidthProperty(), Region.USE_PREF_SIZE);
            inside = figure;
        }
        return hands(box(Palette.ALERT_GROUND, Palette.ALERT_EDGE, open, inside, COMPACT_MARK), a);
    }

    /** A mark's count, tooltip and its two hands: a click opens its card (a second closes it), a right click puts it away. */
    private StackPane hands(StackPane mark, Alerts.Alert a) {
        if (a.count() > 1) mark.getChildren().add(badge(String.valueOf(a.count())));
        Kept.tip(mark, a.title(), 400);
        Kept.give(mark.onMouseClickedProperty(), e -> {
            e.consume();
            if (e.getButton() == MouseButton.PRIMARY) toggle(a.kind(), mark);
            else if (e.getButton() == MouseButton.SECONDARY) {
                unpoint();
                ui.dismissAlert(a.kind());
            }
        });
        return mark;
    }

    /** The ambers' chip: "N alerts" over their short names; it opens Alerts on its watch list. */
    private Node watch() {
        Region icon = Pieces.icon(Icons.ALERT, Palette.WARN, small ? 15 : FULL_ICON);
        Label count = Kept.label(String.valueOf(ambers.size()));
        count.setStyle(Palette.figure(small ? 12 : WATCH_COUNT, Palette.WARN));
        Label words = Kept.label(ambers.size() == 1 ? "alert" : "alerts");
        words.setStyle(Palette.strong(small ? 11 : WATCH_WORDS, Palette.TEXT));
        for (Label l : new Label[] {count, words}) Kept.give(l.minWidthProperty(), Region.USE_PREF_SIZE);
        HBox head = Kept.row(WATCH_HEAD_GAP, count, words);
        head.setAlignment(Pos.BASELINE_LEFT);
        Node text = head;
        if (!small) {
            // whole names only, as many as the chip's width takes, the rest "and N more" (UXE1's DrawnEdgeCheck: no word cut at an edge).
            Names list = Kept.of(Names.class, Names::new);
            list.setStyle(Palette.words(10, Palette.TEXT_MUTED));
            list.set(names());
            Kept.give(list.minWidthProperty(), 0.0);
            VBox stacked = Kept.column(1, head, list);
            stacked.setAlignment(Pos.CENTER_LEFT);
            text = stacked;
        }
        HBox inside = Kept.row(WATCH_GAP, icon, text);
        inside.setAlignment(Pos.CENTER_LEFT);
        StackPane chip = box(WARN_GROUND, WARN_EDGE, false, inside, small ? WIDE_MARK : MARK);
        StackPane.setAlignment(inside, Pos.CENTER_LEFT);
        Kept.give(chip.minWidthProperty(), Region.USE_COMPUTED_SIZE);
        Kept.give(chip.onMouseClickedProperty(), e -> {
            e.consume();
            if (e.getButton() != MouseButton.PRIMARY) return;
            unpoint();
            ui.alertsScreen.openWatch();
        });
        return chip;
    }

    private StackPane box(String ground, String edge, boolean open, Node inside, double side) {
        StackPane mark = Kept.stack(inside);
        Kept.give(mark.minWidthProperty(), Region.USE_PREF_SIZE);
        Kept.give(mark.prefWidthProperty(), Region.USE_COMPUTED_SIZE);
        Kept.give(mark.maxWidthProperty(), Region.USE_PREF_SIZE);
        Kept.give(mark.minHeightProperty(), side);
        Kept.give(mark.prefHeightProperty(), side);
        Kept.give(mark.maxHeightProperty(), side);
        int radius = small ? 7 : 9;
        mark.setStyle("-fx-background-color: " + ground + "; -fx-background-radius: " + radius + "; -fx-border-radius: " + radius + ";"
                + " -fx-border-color: " + (open ? "white" : edge) + "; -fx-border-width: " + (open ? 2 : 1) + "; -fx-cursor: hand;"
                + " -fx-padding: 0 " + (small ? 6 : FULL_PADDING) + " 0 " + (small ? 6 : FULL_PADDING) + ";"
                + (small ? "" : " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 2);"));
        return mark;
    }

    /** How many a mark stands for, on its corner. */
    private Label badge(String n) {
        double side = small ? 13 : 16;
        Label l = Kept.label(n);
        l.setAlignment(Pos.CENTER);
        l.setMinSize(side, side);
        l.setMaxHeight(side);
        l.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: " + (small ? 9 : 10) + "px; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + Palette.BAD + "; -fx-background-radius: 8; -fx-padding: 0 3 0 3;");
        l.setMouseTransparent(true);
        StackPane.setAlignment(l, Pos.TOP_RIGHT);
        StackPane.setMargin(l, new Insets(-6, -6, 0, 0));
        return l;
    }

    /**
     * The ambers' names under the chip's count: as many whole names as its width takes, and "and N more" for the rest, or none where not even
     * one fits (the count above says how many). Its preferred width is every name's, so the row gives it the room it has; the text it
     * shows is set at layout, from the width it was given.
     */
    static final class Names extends Label {
        private List<String> all = List.of();

        /** The names to show, in the row's order. */
        void set(List<String> names) {
            if (names.equals(all)) return;
            all = List.copyOf(names);
            setText(String.join(", ", all));
            requestLayout();
        }

        /** The names it was given, every one, in the row's order (what it says when the width takes them all). */
        List<String> all() { return all; }

        /** The words for a width: the first names that fit whole, then "and N more" for the rest ("+N" is the fold UX23 took away). */
        String fitting(double width) {
            String whole = String.join(", ", all);
            if (wide(whole) <= width) return whole;
            for (int k = all.size() - 1; k >= 1; k--) {
                String s = String.join(", ", all.subList(0, k)) + " and " + (all.size() - k) + " more";
                if (wide(s) <= width) return s;
            }
            return "";
        }

        private double wide(String s) {
            Text t = new Text(s);
            t.setFont(getFont());
            return Math.ceil(t.getLayoutBounds().getWidth()) + 1 + snappedLeftInset() + snappedRightInset();
        }

        @Override
        protected double computePrefWidth(double height) {
            return wide(String.join(", ", all));
        }

        @Override
        protected void layoutChildren() {
            String s = fitting(getWidth());
            if (!s.equals(getText())) setText(s);
            super.layoutChildren();
        }
    }

    /* ----- the ambers' short names ----- */

    /** What the chip calls the prices amber, the bank's credit with the people (TOUR1: it said "trust"). */
    static final String BANK_TRUST = "central bank credibility";

    /** ...the bank's minimum capital (TOUR1: "capital"). */
    static final String BANK_CAPITAL = "bank capital";

    /** Sectors with defaults or restructuring this month. */
    static final String FIRMS_BUST = "sectors with defaults or restructuring";

    /** ...the city's debt in US dollars (TOUR1: "owed"). */
    static final String DOLLAR_DEBT_NAME = "dollar debt";

    /**
     * What the chip calls an amber: the mockup's short words ("the highway", "idle cash", "idle", "dollar debt"), which the model has no field
     * for ({@link Alerts.Kind#label()} is a list's name, "Government wealth", "Out of work", "Dollar debt"). The state a kind is in names
     * itself where its title has one after a colon ("Government wealth: idle cash" or ": broke").
     */
    static String shortName(Alerts.Alert a) {
        // Alerts.abroad replaces the reserve ratio with the fall only when the fall caused the stop.
        if (a.kind() == Alerts.Kind.MONEY_LEAVING && !a.reading().headline().isEmpty()) return "currency depreciation";
        if (a.reading().bankUnavailable()) return a.title();
        if (a.kind() == Alerts.Kind.BANK && !a.reading().figure().isBlank()) return "bank lending capacity";
        if (a.kind() == Alerts.Kind.HIGHWAYS && a.reading().headline().isEmpty()) return "unserved traffic in highway equivalents";
        return shortName(a.kind(), a.reading().title());
    }

    /** What the chip calls an amber of this kind with this title (the title's state names a wealth band); the chip's own rule, and what a check reads a name by. */
    static String shortName(Alerts.Kind kind, String title) {
        return switch (kind) {
            case POWER -> "power demand coverage";
            case WATER -> "water demand coverage";
            case STREETS -> "street capacity vs. demand";
            case HIGHWAYS -> "through trips on highways";
            case GENERAL_CARE -> "general care coverage";
            case CHILDCARE -> "childcare";
            case SENIOR_CARE -> "senior care";
            case DEAD -> "burial backlog";
            case PLOTS -> "burial plot supply";
            case DISEASE -> "of workers off sick";
            case SCHOOLS -> "school capacity vs. demand";
            case COLLEGES -> "higher education capacity vs. demand";
            case CRIME -> "crime relative to Canada";
            case CELLS -> "arrested but not held";
            case HOMES -> "households needing housing";
            case FOOD -> "hungry";
            case LAND -> "land";
            case ISLANDS -> "unconnected landmasses";
            case BUILDERS -> "builders";
            case OVERTIME -> "overtime";
            case AUTO_BUILD -> "automatic building deferrals";
            case TREASURY -> "treasury";
            case BANK -> "bank";
            case BANK_MINIMUM -> BANK_CAPITAL;
            case BORROWING -> "borrowing";
            case FALLS_DUE -> "to debt maturity";
            case PENSIONS -> "monthly pension shortfall";
            case WAGES -> "wage bands at minimum wage";
            case BUDGET -> "monthly budget deficit";
            case PRICES -> BANK_TRUST;
            case DEFLATION -> "annual inflation";
            case BUSTS -> FIRMS_BUST;
            case WEALTH -> Alerts.wealthWords(title);
            case OUT_OF_WORK -> "unemployment";
            case POPULATION -> "population change";
            case OUTPUT -> "real output change";
            case IMPORT_COVER -> "import cover";
            case MONEY_LEAVING -> "reserve coverage of short-term capital";
            case DOLLAR_DEBT -> DOLLAR_DEBT_NAME;
            case AUTOSAVE -> "autosave";
        };
    }

    /* ----- the card a mark opens ----- */

    /** A press on a mark: its card opens, or, where it is the one open, goes. */
    private void toggle(Alerts.Kind kind, Node mark) {
        if (opened == kind) {
            unpoint();
            return;
        }
        opened = kind;
        openedMark = mark;
        Kept.draw(pool, this::drawMarks);
        showCard();
    }

    /** The card put away: a second press, Esc, a press elsewhere, the page it opened, the alert put away or gone. */
    void unpoint() {
        close(true);
    }

    private void close(boolean redraw) {
        boolean was = opened != null;
        opened = null;
        openedMark = null;
        if (tip.isVisible()) tip.setVisible(false);
        if (was && redraw && view != null) Kept.draw(pool, this::drawMarks);
    }

    /** A press anywhere in the window but on the row and its card: the map's, a page's. It goes on to what it pressed. */
    private void pressed(MouseEvent e) {
        if (opened == null) return;
        for (Node n = e.getTarget() instanceof Node t ? t : null; n != null; n = n.getParent()) if (n == tip || n == row) return;
        unpoint();
    }

    private void showCard() {
        Alerts.Alert a = opened != null && view != null ? view.of(opened) : null;
        if (a == null) {
            close(false);
            return;
        }
        Kept.draw(tipPool, () -> Kept.set(tip.getChildren(), Kept.scope(a.kind(), () -> card(a))));
        if (!(tip.getParent() instanceof Region stage) || openedMark.getScene() == null) return;
        Bounds at = stage.sceneToLocal(openedMark.localToScene(openedMark.getLayoutBounds()));
        if (at == null) return;
        tip.applyCss();
        double tall = tip.prefHeight(CARD_WIDTH);
        tip.resizeRelocate(Math.max(8, Math.min(at.getMinX(), stage.getWidth() - CARD_WIDTH - 8)), at.getMaxY() + 8, CARD_WIDTH, tall);
        tip.layout();
        tip.setVisible(true);
    }

    /** The card: the figure in the alert's colour and its title (which opens the alert's own view), its line, since when, the page that answers it and Dismiss. */
    private List<Node> card(Alerts.Alert a) {
        Alerts.Reading r = a.reading();
        String colour = a.isBad() ? Palette.BAD : Palette.WARN;
        List<Node> kids = new ArrayList<>();
        kids.add(Kept.scope("head", () -> {
            List<Node> in = new ArrayList<>();
            if (!r.figure().isEmpty()) {
                Label figure = Kept.label(r.figure());
                figure.setStyle(Palette.figure(20, colour));
                Kept.give(figure.minWidthProperty(), Region.USE_PREF_SIZE);
                in.add(figure);
            }
            Label title = Kept.label(a.title());
            title.setWrapText(true);
            title.setMinHeight(Region.USE_PREF_SIZE);
            title.setStyle(Palette.strong(14, Palette.TEXT_HEAD) + " -fx-cursor: hand;");
            Kept.give(title.onMouseClickedProperty(), e -> {
                if (e.getButton() != MouseButton.PRIMARY) return;
                e.consume();
                unpoint();
                ui.alertsScreen.open(a.kind());
            });
            in.add(title);
            HBox head = Kept.row(10);
            head.setAlignment(Pos.CENTER_LEFT);
            Kept.set(head.getChildren(), in);
            return head;
        }));
        kids.add(Kept.scope("line", () -> line(a.line(), Palette.words(12, Palette.TEXT_LABEL))));
        kids.add(Kept.scope("since", () -> line(sinceWords(a), Palette.words(11, Palette.TEXT_MUTED))));
        kids.add(Kept.scope("hands", () -> {
            List<Node> in = new ArrayList<>();
            if (!r.pages().isEmpty()) {
                Alerts.Page p = r.pages().get(0);
                in.add(Kept.scope("page", () -> button(p.label(ui.game) + " ›", () -> ui.alertsScreen.go(p, a.kind()))));
            }
            in.add(Kept.scope("dismiss", () -> button("Dismiss", () -> {
                unpoint();
                ui.dismissAlert(a.kind());
            })));
            HBox hands = Kept.row(8);
            hands.setAlignment(Pos.CENTER_LEFT);
            Kept.set(hands.getChildren(), in);
            return hands;
        }));
        return kids;
    }

    /** A button of the card: a chip that does its one thing. */
    private static Label button(String words, Runnable go) {
        Label l = Kept.label(words);
        l.setStyle(Palette.words(12, Palette.TEXT) + " -fx-padding: 4 10 4 10; -fx-background-color: " + Palette.PINNED
                + "; -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6; -fx-cursor: hand;");
        Kept.give(l.minWidthProperty(), Region.USE_PREF_SIZE);
        Kept.give(l.onMouseClickedProperty(), e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            e.consume();
            go.run();
        });
        return l;
    }

    private static Label line(String text, String style) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMaxWidth(CARD_WIDTH - 28);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.setStyle(style);
        return l;
    }

    /** "Open since Mar 1907 · 117 years": since when, and how long it has run (the Alerts page's own words for both). */
    private String sinceWords(Alerts.Alert a) {
        return ui.game == null ? since(a) : since(a) + " · " + AlertsScreen.span(Math.max(0, ui.game.getMonth() - a.opened()));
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
