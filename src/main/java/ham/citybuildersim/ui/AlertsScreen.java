package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.ChartModel;
import ham.citybuildersim.CityCalendar;
import ham.citybuildersim.Inbox;
import ham.citybuildersim.LandmassView;
import ham.citybuildersim.Notice;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import static ham.citybuildersim.ui.Pieces.hint;
import static ham.citybuildersim.ui.Pieces.icon;
import static ham.citybuildersim.ui.Pieces.sectionHead;

/**
 * The alerts' page (UX3): one alert in the panel - what is happening, its figures, its last two years against the steps
 * it worsens by, what to do about it, and putting it away - and the lists of the open ones, the dismissed and the settled.
 *
 * <p>WHY. A mark on the row (AlertRow) says what; this says the rest, in one place for every kind, where the game had a
 * notice's monospaced body in the inbox, a card on a page or nothing. Laid out as UX1's mockup 7 drew it.
 *
 * <p>It opens in the panel beside the map (Frame.NARROW), and draws nothing of its own making: the figure, the steps, the
 * words, the months and the pages that mend it are {@link Alerts}', the history the inbox's.
 *
 * <p>UX23 (mockups 13 and 14) folds the inbox in. The head is three figures (TO ACT ON and TO WATCH press to filter the list
 * to their colour, THE OLDEST); the tabs are Open, Letters, Dismissed and History. Open is grouped by the page that answers each
 * alert ({@link Alerts.Group}), or by age, or the worst first, the choice kept for the session; a row opens in place. Letters are
 * the inbox's list as it was (UserInterface.noticeRow()). History is the record as a time line, a bar to an alert, from the month
 * it opened (Inbox.AlertStory) to now or to the month it settled. Every count on it is the model's: Alerts.View's and the Inbox's.
 */
final class AlertsScreen {

    /** Its screen's name. */
    static final String SCREEN = "showAlerts";

    static final String ALL = "All open", LETTERS = "Letters", DISMISSED = "Dismissed", HISTORY = "History";

    /** The page's column: the panel's width less its margins; wide, the same column. */
    static final double WIDE = Frame.PANEL_WIDTH - 36;

    /** How many recorded alerts the history draws a bar for: the newest of them. */
    static final int STORIES = 60;

    /** How long an open alert has stood, in months, to be called long-standing in the sentence the record earns: a decade. */
    static final int LONG_STANDING = 120;

    /** The time line's width in px: its bars run from the line's start to now across it. */
    static final double TRACK = 290;

    /** How the Open list is ordered (UX23): by the page that answers it, the oldest first, or the worst first. */
    enum Order {
        PAGE("By page"), AGE("By age"), WORST("Worst");

        final String label;

        Order(String label) { this.label = label; }
    }

    /** How far back History draws, in months, 0 for from the first alert in the record. */
    enum Range {
        FIRST(0), FIFTY(600), TEN(120);

        final int months;

        Range(int months) { this.months = months; }
    }

    private final UserInterface ui;
    final Kept.Pool pool = new Kept.Pool();

    /** The alert open, or null for a list; and the list's tab. */
    private Alerts.Kind kind;
    private String tab = ALL;

    /** The order the Open list is in: kept for the session, whatever the city. */
    Order order = Order.PAGE;

    /** The colour the Open list is filtered to: true for red, false for amber, null for both. */
    Boolean red;

    /** The row opened in place on the Open list, or null; the range History draws and the bar it has open. */
    Alerts.Kind unfolded;
    Range range = Range.FIRST;
    String picked = "";

    AlertsScreen(UserInterface ui) { this.ui = ui; }

    /* ----- going to it ----- */

    /** One alert, at its top; the notices it is told by are read from here on. */
    void open(Alerts.Kind k) {
        if (ui.game == null) return;
        ui.game.getAlerts().seen(ui.game, k);
        if (k != kind) toTop();
        kind = k;
        show();
    }

    /** The first mark's alert, as a click on it opens it, or the list where none is open (PagePictures). */
    void openFirst() {
        java.util.List<Alerts.Alert> marks = ui.game.getAlerts().view(ui.game).marks();
        if (marks.isEmpty()) openList();
        else open(marks.get(0).kind());
    }

    /** Every open alert: the "+N" mark's, and the path's "Alerts". */
    void openList() {
        red = null;
        openTab(ALL);
    }

    /** The Open tab filtered to the ambers: what the city's chip of them opens (UX23). */
    void openWatch() {
        red = false;
        unfolded = null;
        openTab(ALL);
    }

    /** The letters, as the strip's envelope opens them. */
    void openLetters() { openTab(LETTERS); }

    /** One letter unfolded on Letters, read, as a toast's press opens it. */
    void openLetter(String key) {
        ui.inboxExpanded = key;
        openTab(LETTERS);
    }

    void openTab(String name) {
        if (kind != null || !name.equals(tab)) toTop();
        kind = null;
        tab = name;
        show();
    }

    private void toTop() {
        if (SCREEN.equals(ui.currentScreen) && ui.menuScroller != null && ui.menuScroller.getVvalue() != 0) ui.menuScroller.setVvalue(0);
    }

    void show() {
        ui.keepMenu(SCREEN, this::show, pool, this::page);
    }

    /** Whether this alert is the one open in the panel. */
    boolean isOn(Alerts.Kind k) { return k == kind && SCREEN.equals(ui.currentScreen); }

    /** The alert open, or null for a list. */
    Alerts.Kind kind() { return kind; }

    String tab() { return tab; }

    /** Another city: the list, and nothing of the last one's open. */
    void forget() {
        kind = null;
        tab = ALL;
        red = null;
        unfolded = null;

        picked = "";
        range = Range.FIRST;
        pool.forget();
    }

    /** What the path calls the alert open: its title, or its kind's name once it has settled. */
    String words() {
        Alerts.Alert a = kind == null ? null : ui.game.getAlerts().view(ui.game).of(kind);
        return a != null ? a.title() : kind == null ? "" : kind.label();
    }

    /* ----- the page ----- */

    private void page() {
        Alerts.View view = ui.game.getAlerts().view(ui.game);
        VBox page = Kept.column(Palette.GAP);
        page.setMaxWidth(WIDE);
        page.setFillWidth(true);
        Alerts.Kind one = kind;
        if (one == null && ALL.equals(tab)) page.getChildren().add(Kept.scope("head:open", () -> openHead(view)));
        if (one == null && HISTORY.equals(tab)) page.getChildren().add(Kept.scope("head:history", () -> historyHead(view)));
        page.getChildren().add(Kept.scope("tabs", () -> tabs(view)));
        if (one == null && (ALL.equals(tab) || HISTORY.equals(tab))) page.getChildren().add(Kept.scope("choice", () -> choice()));
        String key = one != null ? "alert:" + one : "list:" + tab;
        page.getChildren().add(Kept.scope(key, () -> {
            VBox body = Kept.column(Palette.GAP);
            if (one != null) alert(body, view.of(one));
            else if (DISMISSED.equals(tab)) dismissed(body, view);
            else if (HISTORY.equals(tab)) history(body, view);
            else if (LETTERS.equals(tab)) letters(body);
            else open(body, view);
            return body;
        }));
        ui.setPage(page);
    }

    /** The page's own chips: the alert open, then the four lists. */
    private Node tabs(Alerts.View view) {
        HBox row = Kept.row(6);
        row.setAlignment(Pos.CENTER_LEFT);
        List<Node> kids = new ArrayList<>();
        if (kind != null) kids.add(Kept.scope("this", () -> chip("This alert", true, () -> { })));
        int open = view.row().size(), away = view.dismissed().size(), unread = ui.game.getInbox().unreadLetters();
        kids.add(Kept.scope(ALL, () -> chip("Open" + (open == 0 ? "" : " · " + open), kind == null && ALL.equals(tab), () -> openTab(ALL))));
        kids.add(Kept.scope(LETTERS, () -> chip(LETTERS + (unread == 0 ? "" : " · " + unread), kind == null && LETTERS.equals(tab), () -> openTab(LETTERS))));
        kids.add(Kept.scope(DISMISSED, () -> chip(DISMISSED + (away == 0 ? "" : " · " + away), kind == null && DISMISSED.equals(tab), () -> openTab(DISMISSED))));
        kids.add(Kept.scope(HISTORY, () -> chip(HISTORY, kind == null && HISTORY.equals(tab), () -> openTab(HISTORY))));
        Kept.set(row.getChildren(), kids);
        return row;
    }

    /** The choice under the tabs: the Open list's order, or how far back History draws. */
    private Node choice() {
        HBox row = Kept.row(6);
        row.setAlignment(Pos.CENTER_RIGHT);
        List<Node> kids = new ArrayList<>();
        if (HISTORY.equals(tab)) {
            int first = ui.game.getInbox().firstOpened();
            kids.add(Kept.scope("from", () -> words("from", Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED))));
            kids.add(Kept.scope(Range.FIRST, () -> chip(first < 0 ? "the first" : String.valueOf(CityCalendar.yearOf(first)), range == Range.FIRST, () -> setRange(Range.FIRST))));
            kids.add(Kept.scope(Range.FIFTY, () -> chip("50 years", range == Range.FIFTY, () -> setRange(Range.FIFTY))));
            kids.add(Kept.scope(Range.TEN, () -> chip("10 years", range == Range.TEN, () -> setRange(Range.TEN))));
        } else {
            kids.add(Kept.scope("order", () -> words("order", Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED))));
            for (Order o : Order.values()) kids.add(Kept.scope(o, () -> chip(o.label, order == o, () -> setOrder(o))));
        }
        for (Node n : kids) if (n instanceof Label l) l.setWrapText(false);
        Kept.set(row.getChildren(), kids);
        return row;
    }

    private void setOrder(Order o) {
        order = o;
        show();
    }

    private void setRange(Range r) {
        range = r;
        picked = "";
        show();
    }

    private static Label chip(String words, boolean on, Runnable go) {
        Label l = Kept.label(words);
        l.setMinWidth(Region.USE_PREF_SIZE);
        String rest = Palette.words(12, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL) + " -fx-background-radius: 6; -fx-border-radius: 6;"
                + " -fx-padding: 5 10 5 10; -fx-border-width: 1; -fx-cursor: hand; -fx-background-color: "
                + (on ? Palette.PINNED : Palette.RAISED) + ";";
        String edge = on ? Palette.ACCENT : Palette.EDGE;
        l.setStyle(rest + " -fx-border-color: " + (l.isHover() ? Palette.TEXT_LABEL : edge) + ";");
        Kept.give(l.onMouseEnteredProperty(), e -> l.setStyle(rest + " -fx-border-color: " + Palette.TEXT_LABEL + ";"));
        Kept.give(l.onMouseExitedProperty(), e -> l.setStyle(rest + " -fx-border-color: " + edge + ";"));
        Kept.give(l.onMouseClickedProperty(), e -> go.run());
        return l;
    }

    /* =====================================================================
       ONE ALERT
       ===================================================================== */

    private void alert(VBox body, Alerts.Alert a) {
        if (a == null) {
            body.getChildren().add(Kept.scope("settled", this::settled));
            body.getChildren().add(Kept.scope("story", this::story));
            return;
        }
        Alerts.Reading r = a.reading();
        body.getChildren().add(Kept.scope("head", () -> head(a)));
        body.getChildren().add(Kept.scope("figures", () -> figures(a)));
        body.getChildren().add(Kept.scope("happening head", () -> sectionHead("WHAT IS HAPPENING", null)));
        body.getChildren().add(Kept.scope("happening", () -> happening(r)));
        if (r.hasFigure()) {
            body.getChildren().add(Kept.scope("trend head", () -> sectionHead("THE LAST TWO YEARS", hint("the dashed lines are the steps it worsens by"))));
            body.getChildren().add(Kept.scope("trend", () -> trend(r, a.standing())));
        }
        body.getChildren().add(Kept.scope("do head", () -> sectionHead("WHAT TO DO", null)));
        body.getChildren().add(Kept.scope("do", () -> whatToDo(r)));
        body.getChildren().add(Kept.scope("away head", () -> sectionHead("DISMISS", null)));
        body.getChildren().add(Kept.scope("away", () -> away(a)));
        body.getChildren().add(Kept.scope("story", this::story));
    }

    /** The alert's mark, its title and since when. */
    private Node head(Alerts.Alert a) {
        String tone = a.isBad() ? Palette.BAD_SOFT : Palette.WARN;
        Region square = Pieces.iconSquare(AlertRow.icon(a.kind()), tone, 38, 20);
        Label title = words(a.title(), Palette.strong(Palette.SIZE_LEAD, Palette.TEXT_HEAD));
        Label since = words((a.isBad() ? "Bad" : "Warning") + " · " + a.kind().label() + (a.count() > 1 ? " · " + a.count() + " of them" : "")
                + " · " + small(AlertRow.since(a)), Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox said = Kept.column(2, title, since);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox row = Kept.row(10, square, said);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 4 0 0 0;");
        return row;
    }

    /** The same words in the middle of a line: the first letter small, a month's name left as it is. */
    private static String small(String said) {
        return Character.toLowerCase(said.charAt(0)) + said.substring(1);
    }

    /** Four tiles: the figure, the step it crossed, the one that would bring it back, and how long it has been open. */
    private Node figures(Alerts.Alert a) {
        Alerts.Reading r = a.reading();
        GridPane grid = Pieces.equalColumns(4, 8);
        String tone = a.isBad() ? Palette.BAD : Palette.WARN;
        grid.add(Kept.scope("now", () -> tile("NOW", r.figure().isEmpty() ? "—" : r.figure(), tone)), 0, 0);
        grid.add(Kept.scope("past", () -> tile("PAST", r.crossedWords().isEmpty() ? "—" : r.crossedWords(), Palette.TEXT_HEAD)), 1, 0);
        grid.add(Kept.scope("worse", () -> tile("WORSE AT", r.nextWords().isEmpty() ? "—" : r.nextWords(), Palette.TEXT_HEAD)), 2, 0);
        int months = Math.max(0, ui.game.getMonth() - a.opened());
        grid.add(Kept.scope("open", () -> tile("OPEN FOR", months == 0 ? "this month" : months == 1 ? "1 month" : months + " months", Palette.TEXT_HEAD)), 3, 0);
        return grid;
    }

    private static Node tile(String name, String value, String colour) {
        Label n = words(name, Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        Label v = words(value, Palette.figure(Palette.SIZE_SECTION, colour));
        VBox box = Kept.column(3, n, v);
        box.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;");
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    /** What it is, with its figures; what that does to the city; and what else the month's notice knew of it. */
    private Node happening(Alerts.Reading r) {
        VBox card = card();
        card.getChildren().add(Kept.scope("line", () -> words(r.line(), Palette.words(13, Palette.TEXT))));
        card.getChildren().add(Kept.scope("means", () -> words(r.kind().means(), Palette.words(12, Palette.TEXT_LABEL))));
        if (!r.said().isEmpty()) {
            card.getChildren().add(Kept.scope("said", () -> {
                VBox said = Kept.column(0);
                said.setStyle("-fx-padding: 4 0 0 0;");
                for (int i = 0; i < r.said().size(); i++) {
                    String line = r.said().get(i);
                    said.getChildren().add(Kept.scope(i, () -> words(line.isEmpty() ? " " : line,
                            "-fx-font-family: " + Palette.mono() + "; -fx-font-size: 11px; -fx-text-fill: " + Palette.TEXT_MUTED + ";")));
                }
                return said;
            }));
        }
        return card;
    }

    /** The figure's months against the steps it has crossed and the next: the game's small chart, its steps dashed. */
    private Node trend(Alerts.Reading r, Alerts.Standing s) {
        VBox card = card();
        double[] values = s.trend();
        int known = 0;
        for (double v : values) if (!Double.isNaN(v)) known++;
        int months = known;
        if (known < 2) {
            card.getChildren().add(Kept.scope("short", () -> hint(months == 0 ? "No month of this has been read yet: its line starts next month."
                    : "One month of this has been read. A line needs two.")));
            return card;
        }
        List<Integer> axis = new ArrayList<>();
        int last = ui.game.getAlerts().takenMonth();
        for (int i = 0; i < values.length; i++) axis.add(last - values.length + 1 + i);
        Alerts.Unit unit = r.unit();
        java.util.function.DoubleFunction<String> reads = v -> Alerts.words(unit, v);
        List<TimeChart.Line> lines = new ArrayList<>();
        lines.add(new TimeChart.Line("value", r.kind().label(), r.bad() ? Palette.BAD : Palette.WARN, 0, values, v -> v, reads, ""));
        int crossed = r.crossed();
        for (int i = Math.max(0, crossed - 1); i < Math.min(r.steps().length, crossed + 1); i++) {
            double[] flat = new double[values.length];
            java.util.Arrays.fill(flat, r.steps()[i]);
            lines.add(new TimeChart.Line("step" + i, i < crossed ? "past" : "worse at", i < crossed ? Palette.TEXT_2 : Palette.BAD_SOFT,
                    0, flat, v -> v, reads, "").asDashed());
        }
        TimeChart chart = TimeChart.kept("alerts:" + r.kind(), ui.historyScreen, null, null, false);
        chart.setData(axis, lines, new TimeChart.Axis((v, step, top) -> unit == Alerts.Unit.MONEY ? HistoryScreen.axisTick("money", v * 1000, step * 1000, top * 1000) : Alerts.words(unit, v), false), null, false, false, null,
                List.of(), List.of(), List.of(), "no months read yet");
        chart.setSize(WIDE - 28, 110);
        card.getChildren().add(chart);
        return card;
    }

    /** The pages that mend it, each a button: what Build would order first where the city builds for it. */
    private Node whatToDo(Alerts.Reading r) {
        VBox list = Kept.column(6);
        BuildAdvice.Suggestion advice = advice(r);
        if (advice != null) {
            BuildAdvice.Category c = BuildAdvice.categoryOf(advice.template());
            String where = c == null ? BuildAdvice.UTILITIES : c.name();
            String words = (advice.paving() ? "Pave " : "Build ") + Money.formatter.format(advice.count()) + " × " + advice.template().getName();
            list.getChildren().add(Kept.scope("advice", () -> door(words, Money.money(advice.price()), Icons.CRANE, true,
                    () -> ui.buildScreen.openOnBuilding(where, advice.template().getName()))));
        }
        List<Alerts.Page> pages = r.pages();
        for (int i = 0; i < pages.size(); i++) {
            Alerts.Page p = pages.get(i);
            boolean first = i == 0 && advice == null;
            list.getChildren().add(Kept.scope(p, () -> door(p.label(), null, iconOf(p), first, () -> go(p, r.kind()))));
        }
        return list;
    }

    /** What Build suggests for the need the alert reads, where the city builds for it; null for none. */
    private BuildAdvice.Suggestion advice(Alerts.Reading r) {
        return r.need() == null || !r.need().cityBuilds() ? null : r.answeredBy(BuildAdvice.suggest(ui.game));
    }

    private static Node door(String words, String right, String svg, boolean first, Runnable go) {
        Label l = words(words, Palette.words(13, first ? "white" : Palette.TEXT));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label r = Kept.label(right == null ? "›" : right + "  ›");
        r.setMinWidth(Region.USE_PREF_SIZE);
        r.setStyle(Palette.words(13, first ? "white" : Palette.TEXT_LABEL));
        HBox row = Kept.row(8, icon(svg, first ? "white" : Palette.TEXT_LABEL, 15), l, gap, r);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        String rest = "-fx-background-color: " + (first ? Palette.CONFIRM : Palette.CONTROL) + "; -fx-background-radius: 8;"
                + " -fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 8 12 8 12; -fx-cursor: hand;";
        String edge = first ? Palette.CONFIRM : Palette.EDGE;
        row.setStyle(rest + " -fx-border-color: " + (row.isHover() ? Palette.TEXT_LABEL : edge) + ";");
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + " -fx-border-color: " + Palette.TEXT_LABEL + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest + " -fx-border-color: " + edge + ";"));
        Kept.give(row.onMouseClickedProperty(), e -> { if (e.getButton() == MouseButton.PRIMARY) go.run(); });
        return row;
    }

    /** The button that puts it away and when it is back; put away, when it was and the way to take that back. */
    private Node away(Alerts.Alert a) {
        Alerts.Reading r = a.reading();
        Alerts.Standing s = a.standing();
        VBox box = Kept.column(6);
        if (s.isDismissed()) {
            box.getChildren().add(Kept.scope("back", () -> door("Put it back on the row", null, Icons.BACK, false, () -> ui.undismissAlert(a.kind()))));
            box.getChildren().add(Kept.scope("said", () -> words("Dismissed in " + CityCalendar.format(s.dismissedMonth()) + ". " + backWhen(a, ui.game.getMonth()),
                    Palette.words(12, Palette.TEXT_MUTED))));
        } else {
            box.getChildren().add(Kept.scope("go", () -> door("Dismiss until it worsens", null, Icons.CLOSE, false, () -> ui.dismissAlert(a.kind()))));
            box.getChildren().add(Kept.scope("said", () -> words(backWhen(a, ui.game.getMonth()), Palette.words(12, Palette.TEXT_MUTED))));
        }
        return box;
    }

    /** "It comes back at 50%, if it turns bad, or in Mar 1908 if it still holds, and goes by itself once it clears.": of one put away, or of one put away now. */
    static String backWhen(Alerts.Alert a, int now) {
        Alerts.Standing s = a.standing();
        boolean away = s != null && s.isDismissed();
        String at = a.reading().pastWords(away ? s.dismissedStep() : a.reading().step());
        boolean turns = away ? !s.dismissedBad() : !a.reading().bad();
        return "It comes back " + (at.isEmpty() ? "" : "at " + at + ", ") + (turns ? "if it turns bad, " : "")
                + (at.isEmpty() && !turns ? "" : "or ") + "in " + CityCalendar.format(away ? s.returnMonth() : now + Alerts.RETURN_MONTHS)
                + " if it still holds, and goes by itself once it clears.";
    }

    /** An alert whose condition has cleared while it was open in the panel. */
    private Node settled() {
        VBox card = card();
        card.getChildren().add(Kept.scope("title", () -> words(kind.label() + ": settled", Palette.strong(Palette.SIZE_LEAD, Palette.GOOD))));
        card.getChildren().add(Kept.scope("line", () -> words("Its condition no longer holds, so its mark has left the row.", Palette.words(13, Palette.TEXT_LABEL))));
        return card;
    }

    /** The alert's own history, the newest line first. */
    private Node story() {
        Inbox.AlertStory s = ui.game.getInbox().story(kind.name());
        VBox box = Kept.column(Palette.GAP_TIGHT);
        if (s == null) return box;
        box.getChildren().add(Kept.scope("head", () -> sectionHead("ITS HISTORY", null)));
        for (int i = s.size() - 1; i >= 0; i--) {
            int at = i;
            box.getChildren().add(Kept.scope(at, () -> words(CityCalendar.format(s.month(at)) + "   " + s.said(at), Palette.words(12, Palette.TEXT_LABEL))));
        }
        return box;
    }

    /* =====================================================================
       THE LISTS
       ===================================================================== */

    /* ----- the Open list's head: how many need acting on, how many to watch, and the oldest ----- */

    /** Three figures: the reds (pressed, the list is the reds), the ambers (the same) and the longest standing. */
    private Node openHead(Alerts.View view) {
        GridPane grid = Pieces.equalColumns(3, 8);
        int reds = view.reds(), ambers = view.ambers(), now = ui.game.getMonth();
        Alerts.Alert oldest = view.oldest();
        grid.add(Kept.scope("act", () -> headTile("TO ACT ON", String.valueOf(reds), Palette.BAD, "red: the city fails someone", Boolean.TRUE.equals(red), () -> filter(true))), 0, 0);
        grid.add(Kept.scope("watch", () -> headTile("TO WATCH", String.valueOf(ambers), Palette.WARN, "amber: a line is near", Boolean.FALSE.equals(red), () -> filter(false))), 1, 0);
        grid.add(Kept.scope("oldest", () -> headTile("THE OLDEST", oldest == null ? "—" : years(now - oldest.opened()), Palette.TEXT_HEAD,
                oldest == null ? "nothing is open" : oldest.title() + ", since " + CityCalendar.yearOf(oldest.opened()), false, null)), 2, 0);
        return grid;
    }

    /** A colour pressed filters the list to it; pressed again, it is both. */
    private void filter(boolean wantsRed) {
        red = Boolean.valueOf(wantsRed).equals(red) ? null : wantsRed;
        unfolded = null;
        show();
    }

    private static Node headTile(String name, String value, String colour, String said, boolean on, Runnable go) {
        Label n = words(name, Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        Label v = words(value, Palette.figure(Palette.SIZE_SECTION, colour));
        Label s = words(said, Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox box = Kept.column(3, n, v, s);
        box.setMaxWidth(Double.MAX_VALUE);
        String rest = "-fx-padding: 8 10 8 10; -fx-background-color: " + (on ? Palette.PINNED : Palette.RAISED) + "; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1;"
                + (go == null ? "" : " -fx-cursor: hand;");
        box.setStyle(rest + " -fx-border-color: " + (on ? Palette.ACCENT : go != null && box.isHover() ? Palette.TEXT_LABEL : Palette.EDGE) + ";");
        if (go != null) {
            Kept.give(box.onMouseEnteredProperty(), e -> box.setStyle(rest + " -fx-border-color: " + (on ? Palette.ACCENT : Palette.TEXT_LABEL) + ";"));
            Kept.give(box.onMouseExitedProperty(), e -> box.setStyle(rest + " -fx-border-color: " + (on ? Palette.ACCENT : Palette.EDGE) + ";"));
            Kept.give(box.onMouseClickedProperty(), e -> {
                if (e.getButton() == MouseButton.PRIMARY) go.run();
            });
        }
        return box;
    }

    /** "200 years", "9 months": how long, in the one unit that reads at a glance. */
    static String years(int months) {
        if (months < 1) return "this month";
        if (months < 12) return months == 1 ? "1 month" : months + " months";
        return months / 12 == 1 ? "1 year" : months / 12 + " years";
    }

    /** "17 years 9 months": how long it ran. */
    static String span(int months) {
        if (months < 12) return years(months);
        return years(months) + (months % 12 == 0 ? "" : months % 12 == 1 ? " 1 month" : " " + months % 12 + " months");
    }

    /* ----- the Open list: grouped by the page that answers it, by age, or the worst first ----- */

    private void open(VBox body, Alerts.View view) {
        if (view.row().isEmpty()) {
            body.getChildren().add(Kept.scope("none", () -> hint("Nothing the game warns of holds now"
                    + (view.dismissed().isEmpty() ? "." : ", but for what you have dismissed."))));
            return;
        }
        boolean any = false;
        if (order == Order.PAGE) {
            for (Alerts.Cluster c : view.groups()) {
                List<Alerts.Alert> shown = tone(c.alerts());
                if (shown.isEmpty()) continue;
                any = true;
                body.getChildren().add(Kept.scope("group:" + c.group(), () -> group(c, shown)));
            }
        } else {
            List<Alerts.Alert> shown = tone(order == Order.AGE ? view.byAge() : view.worstFirst());
            any = !shown.isEmpty();
            for (Alerts.Alert a : shown) body.getChildren().add(Kept.scope(a.kind(), () -> row(a)));
        }
        if (!any) body.getChildren().add(Kept.scope("none", () -> hint("No " + (Boolean.TRUE.equals(red) ? "red" : "amber") + " alert holds now. Press the figure above again for them all.")));
    }

    /** The alerts the colour chosen lets through, in the order they came. */
    private List<Alerts.Alert> tone(List<Alerts.Alert> all) {
        if (red == null) return all;
        List<Alerts.Alert> out = new ArrayList<>();
        for (Alerts.Alert a : all) if (a.isBad() == red) out.add(a);
        return out;
    }

    private Node group(Alerts.Cluster c, List<Alerts.Alert> shown) {
        VBox box = Kept.column(3);
        box.getChildren().add(Kept.scope("head", () -> groupHead(c)));
        for (Alerts.Alert a : shown) box.getChildren().add(Kept.scope(a.kind(), () -> row(a)));
        return box;
    }

    /** A group's head: its icon, its name, how many are red and amber, and the link to the page that answers them. */
    private Node groupHead(Alerts.Cluster c) {
        Alerts.Page home = c.group().home();
        Label name = words(c.group().label(), Palette.strong(12, Palette.TEXT_HEAD));
        name.setWrapText(false);
        name.setMinWidth(Region.USE_PREF_SIZE);
        String counts = (c.reds() > 0 ? c.reds() + " red" : "") + (c.reds() > 0 && c.ambers() > 0 ? " · " : "") + (c.ambers() > 0 ? c.ambers() + " amber" : "");
        Label said = words(counts, Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        said.setWrapText(false);
        said.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label link = words(c.group().label() + " ›", Palette.words(11, Palette.ACCENT));
        link.setWrapText(false);
        link.setMinWidth(Region.USE_PREF_SIZE);
        link.setStyle(Palette.words(11, Palette.ACCENT) + " -fx-cursor: hand;");
        Kept.give(link.onMouseClickedProperty(), e -> go(home, c.alerts().get(0).kind()));
        HBox row = Kept.row(6, icon(iconOf(home), Palette.TEXT_LABEL, 14), name, said, gap, link);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 8 4 2 4;");
        return row;
    }

    /** The width the figure has on a row: "14.7 years" and "−$50.0k" in the figure's own face. */
    private static final double FIGURE = 84;

    /**
     * One open alert: its icon, its figure in its colour, its title and line, since when, and a cross that puts it away. The row
     * opens in place on a press, with the page that answers it and Dismiss; the title opens the alert's own view.
     */
    private Node row(Alerts.Alert a) {
        boolean open = a.kind() == unfolded;
        String colour = a.isBad() ? Palette.BAD : Palette.WARN;
        Label figure = Kept.label(a.reading().figure());
        figure.setMinWidth(FIGURE);
        figure.setPrefWidth(FIGURE);
        figure.setMaxWidth(FIGURE);
        figure.setAlignment(Pos.TOP_RIGHT);
        figure.setStyle(Palette.figure(13, colour));
        Label title = words(a.title() + (a.count() > 1 ? "  ×" + a.count() : ""), Palette.strong(13, Palette.TEXT_HEAD));
        Kept.give(title.onMouseClickedProperty(), e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            e.consume();
            open(a.kind());
        });
        Label line = words(a.line(), Palette.words(12, Palette.TEXT_LABEL));
        VBox text = Kept.column(1, title, line);
        HBox.setHgrow(text, Priority.ALWAYS);
        text.setMinWidth(0);
        Label since = words("since", Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_SPENT));
        Label year = words(String.valueOf(CityCalendar.yearOf(a.opened())), Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        for (Label l : new Label[] {since, year}) {
            l.setWrapText(false);
            l.setMinWidth(Region.USE_PREF_SIZE);
        }
        VBox when = Kept.column(0, since, year);
        when.setAlignment(Pos.TOP_RIGHT);
        when.setMinWidth(Region.USE_PREF_SIZE);
        Label cross = Kept.label("×");
        cross.setMinWidth(Region.USE_PREF_SIZE);
        cross.setStyle(Palette.words(15, Palette.TEXT_SPENT) + " -fx-cursor: hand; -fx-padding: 0 2 0 2;");
        Kept.tip(cross, "Dismiss until it worsens", 600);
        Kept.give(cross.onMouseClickedProperty(), e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            e.consume();
            ui.dismissAlert(a.kind());
        });
        HBox head = Kept.row(8, Pieces.iconSquare(AlertRow.icon(a.kind()), a.isBad() ? Palette.BAD_SOFT : Palette.WARN, 28, 15), figure, text, when, cross);
        head.setAlignment(Pos.TOP_LEFT);
        VBox card = Kept.column(6, head);
        if (open) card.getChildren().add(Kept.scope("more", () -> more(a)));
        String rest = "-fx-padding: 8 10 8 10; -fx-background-color: " + (open ? Palette.PINNED : Palette.RAISED) + "; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-border-width: 1; -fx-cursor: hand;";
        String edge = open ? Palette.ACCENT : Palette.EDGE;
        card.setStyle(rest + " -fx-border-color: " + (!open && card.isHover() ? Palette.TEXT_LABEL : edge) + ";");
        Kept.give(card.onMouseEnteredProperty(), e -> card.setStyle(rest + " -fx-border-color: " + (open ? Palette.ACCENT : Palette.TEXT_LABEL) + ";"));
        Kept.give(card.onMouseExitedProperty(), e -> card.setStyle(rest + " -fx-border-color: " + edge + ";"));
        Kept.give(card.onMouseClickedProperty(), e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            unfolded = open ? null : a.kind();
            show();
        });
        return card;
    }

    /** What a row opens to: since when and what it says, then the page that answers it and Dismiss. */
    private Node more(Alerts.Alert a) {
        VBox box = Kept.column(6);
        box.getChildren().add(Kept.scope("said", () -> words(AlertRow.since(a) + " · " + a.kind().means(), Palette.words(12, Palette.TEXT_LABEL))));
        HBox buttons = Kept.row(6);
        buttons.setAlignment(Pos.CENTER_LEFT);
        List<Node> kids = new ArrayList<>();
        if (!a.reading().pages().isEmpty()) {
            Alerts.Page p = a.reading().pages().get(0);
            kids.add(Kept.scope("page", () -> button(p.label() + " ›", () -> go(p, a.kind()))));
        }
        kids.add(Kept.scope("dismiss", () -> button("Dismiss", () -> ui.dismissAlert(a.kind()))));
        Kept.set(buttons.getChildren(), kids);
        box.getChildren().add(buttons);
        return box;
    }

    /** A chip that does its one thing and does not press the row under it. */
    private static Label button(String words, Runnable go) {
        Label l = chip(words, false, go);
        Kept.give(l.onMouseClickedProperty(), e -> {
            e.consume();
            go.run();
        });
        return l;
    }

    private void dismissed(VBox body, Alerts.View view) {
        if (view.dismissed().isEmpty()) {
            body.getChildren().add(Kept.scope("none", () -> hint("Nothing is dismissed. A right click on a mark puts it away until it worsens.")));
            return;
        }
        for (Alerts.Alert a : view.dismissed()) {
            String said = "Dismissed in " + CityCalendar.format(a.standing().dismissedMonth()) + ". " + backWhen(a, ui.game.getMonth());
            body.getChildren().add(Kept.scope(a.kind(), () -> entry(a, said, "Put back", () -> ui.undismissAlert(a.kind()))));
        }
    }

    /** One alert of a list: its icon, its title and line, its figure, and the one thing to do with it here; a click opens it. */
    private Node entry(Alerts.Alert a, String said, String act, Runnable go) {
        String tone = a.isBad() ? Palette.BAD_SOFT : Palette.WARN;
        Label title = words(a.title() + (a.count() > 1 ? "  ×" + a.count() : ""), Palette.strong(13, Palette.TEXT_HEAD));
        Label line = words(a.line(), Palette.words(12, Palette.TEXT_LABEL));
        Label when = words(said, Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox text = Kept.column(2, title, line, when);
        HBox.setHgrow(text, Priority.ALWAYS);
        Label figure = Kept.label(a.reading().figure());
        figure.setMinWidth(Region.USE_PREF_SIZE);
        figure.setStyle(Palette.figure(Palette.SIZE_SECTION, a.isBad() ? Palette.BAD : Palette.WARN));
        Label put = chip(act, false, go);
        Kept.give(put.onMouseClickedProperty(), e -> {
            e.consume();
            go.run();
        });
        VBox right = Kept.column(6, figure, put);
        right.setAlignment(Pos.TOP_RIGHT);
        right.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(10, Pieces.iconSquare(AlertRow.icon(a.kind()), tone, 32, 17), text, right);
        row.setAlignment(Pos.TOP_LEFT);
        String rest = "-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-border-width: 1; -fx-cursor: hand;";
        row.setStyle(rest + " -fx-border-color: " + (row.isHover() ? Palette.TEXT_LABEL : Palette.EDGE) + ";");
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + " -fx-border-color: " + Palette.TEXT_LABEL + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest + " -fx-border-color: " + Palette.EDGE + ";"));
        Kept.give(row.onMouseClickedProperty(), e -> {
            if (e.getButton() == MouseButton.PRIMARY) open(a.kind());
        });
        return row;
    }

    /* ----- Letters: the notices no alert tells, as the inbox listed them ----- */

    private void letters(VBox body) {
        Inbox inbox = ui.game.getInbox();
        List<Notice> letters = inbox.lettersNewestFirst();
        if (letters.isEmpty()) {
            body.getChildren().add(Kept.scope("none", () -> hint(inbox.recorded() == 0 ? "Nothing has gone wrong yet." : "No letters.")));
            return;
        }
        for (Notice notice : letters) body.getChildren().add(Kept.scope("notice:" + notice.getKey(), () -> ui.noticeRow(notice)));
    }

    /* ----- History: the record as a time line, one bar to an alert ----- */

    /** Three figures of the record: how many alerts it holds, how many are still open and how many settled this year. */
    private Node historyHead(Alerts.View view) {
        Inbox inbox = ui.game.getInbox();
        int now = ui.game.getMonth(), first = inbox.firstOpened(), settled = inbox.settledSince(yearOpened(now));
        GridPane grid = Pieces.equalColumns(3, 8);
        grid.add(Kept.scope("record", () -> headTile("IN THE RECORD", String.valueOf(inbox.recorded()), Palette.TEXT_HEAD,
                first < 0 ? "no alert has opened yet" : "alerts since " + CityCalendar.yearOf(first), false, null)), 0, 0);
        grid.add(Kept.scope("open", () -> headTile("STILL OPEN", String.valueOf(view.open()), view.openReds() > 0 ? Palette.BAD : Palette.WARN,
                view.openReds() + " red · " + view.openAmbers() + " amber", false, null)), 1, 0);
        grid.add(Kept.scope("settled", () -> headTile("SETTLED", String.valueOf(settled), Palette.GOOD, "this year", false, null)), 2, 0);
        return grid;
    }

    /** The month this year opened in: the first of its twelve. */
    static int yearOpened(int month) {
        return month - (CityCalendar.monthOfYear(month) - 1);
    }

    private void history(VBox body, Alerts.View view) {
        Inbox inbox = ui.game.getInbox();
        List<Inbox.AlertStory> shown = shown(inbox);
        if (shown.isEmpty()) {
            body.getChildren().add(Kept.scope("none", () -> hint("No alert has opened yet.")));
            return;
        }
        int now = ui.game.getMonth(), start = start(inbox, now);
        body.getChildren().add(Kept.scope("bars", () -> bars(shown, view, start, now)));
        body.getChildren().add(Kept.scope("sentence", () -> {
            VBox card = card();
            card.getChildren().add(Kept.scope("said", () -> words(record(view), Palette.words(12, Palette.TEXT_LABEL))));
            return card;
        }));
        for (Inbox.AlertStory s : shown) {
            if (!storyKey(s).equals(picked)) continue;
            body.getChildren().add(Kept.scope("card", () -> storyCard(s)));
        }
    }

    /** The month the time line starts at: the first alert's, or as far back as the range goes. */
    int start(Inbox inbox, int now) {
        int first = inbox.firstOpened();
        return range == Range.FIRST ? first : Math.max(first, now - range.months);
    }

    /** The stories the line draws: the newest STORIES of those open or settled since its start, the oldest-opened first. */
    List<Inbox.AlertStory> shown(Inbox inbox) {
        int start = start(inbox, ui.game.getMonth());
        List<Inbox.AlertStory> out = new ArrayList<>();
        for (Inbox.AlertStory s : inbox.storiesNewestFirst()) {
            if (out.size() >= STORIES) break;
            if (s.size() == 0 || s.isSettled() && s.settled() < start) continue;
            out.add(s);
        }
        out.sort(Comparator.comparingInt(Inbox.AlertStory::opened));
        return out;
    }

    static String storyKey(Inbox.AlertStory s) { return s.kind() + "@" + s.opened(); }

    /** The one sentence the record earns, from the inbox's own counts: how many have stood a decade unsettled, and how many settled this year. */
    String record(Alerts.View view) {
        Inbox inbox = ui.game.getInbox();
        int now = ui.game.getMonth(), old = inbox.openBefore(now - LONG_STANDING), settled = inbox.settledSince(yearOpened(now));
        String open = view.open() == 0 ? "Nothing is open now."
                : old == 0 ? "None of the open alerts has stood a decade."
                : old + (old == 1 ? " open alert opened" : " open alerts opened") + " over a decade ago and " + (old == 1 ? "has" : "have") + " never settled.";
        String year = settled == 0 ? "Nothing has settled this year." : settled + " settled this year.";
        return open + " " + year;
    }

    private Node bars(List<Inbox.AlertStory> shown, Alerts.View view, int start, int now) {
        VBox box = Kept.column(2);
        for (Inbox.AlertStory s : shown) box.getChildren().add(Kept.scope(storyKey(s), () -> bar(s, view, start, now)));
        box.getChildren().add(Kept.scope("axis", () -> axis(start, now)));
        return box;
    }

    /** The title column's width: what the time line leaves of the page. */
    private static final double TITLES = WIDE - TRACK - 8 - 12;

    /** One recorded alert: its title and a bar from the month it opened to now, or to the month it settled (grey, with a tick at its end). */
    private Node bar(Inbox.AlertStory s, Alerts.View view, int start, int now) {
        Alerts.Kind k = kindOf(s.kind());
        Alerts.Alert live = k == null || s.isSettled() ? null : view.of(k);
        String colour = s.isSettled() ? Palette.TEXT_SPENT : live != null && live.isBad() ? Palette.BAD : Palette.WARN;
        Label title = words(s.title(), Palette.words(12, s.isSettled() ? Palette.TEXT_LABEL : Palette.TEXT_HEAD));
        title.setMinWidth(TITLES);
        title.setPrefWidth(TITLES);
        title.setMaxWidth(TITLES);
        int from = Math.max(s.opened(), start), end = s.isSettled() ? s.settled() : now;
        double span = Math.max(1, now - start), x = (from - start) / span * TRACK, w = Math.max(3, (end - from) / span * TRACK);
        Region fill = Kept.region();
        fill.setLayoutX(Math.min(x, TRACK - 3));
        fill.setLayoutY(3);
        Pieces.prefSize(fill, Math.min(w, TRACK - Math.min(x, TRACK - 3)), 8);
        fill.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
        List<Node> kids = new ArrayList<>();
        kids.add(fill);
        if (s.isSettled()) {
            kids.add(Kept.scope("tick", () -> {
                Region tick = Kept.region();
                tick.setLayoutX(Math.min(TRACK - 2, x + w - 1));
                tick.setLayoutY(0);
                Pieces.prefSize(tick, 2, 14);
                tick.setStyle("-fx-background-color: " + Palette.TEXT_HEAD + ";");
                return tick;
            }));
        }
        javafx.scene.layout.Pane track = Kept.plain();
        Kept.set(track.getChildren(), kids);
        Pieces.prefSize(track, TRACK, 14);
        boolean on = storyKey(s).equals(picked);
        HBox row = Kept.row(8, title, track);
        row.setId("bar:" + storyKey(s));
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 3 6 3 6; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-width: 1; -fx-cursor: hand; -fx-background-color: "
                + (on ? Palette.PINNED : "transparent") + ";";
        row.setStyle(rest + " -fx-border-color: " + (on ? Palette.ACCENT : row.isHover() ? Palette.EDGE : "transparent") + ";");
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + " -fx-border-color: " + (on ? Palette.ACCENT : Palette.EDGE) + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest + " -fx-border-color: " + (on ? Palette.ACCENT : "transparent") + ";"));
        Kept.give(row.onMouseClickedProperty(), e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            picked = on ? "" : storyKey(s);
            show();
        });
        return row;
    }

    /** Five years under the line, from its start to now. */
    private static Node axis(int start, int now) {
        HBox row = Kept.row(0);
        Region pad = Kept.region();
        Pieces.prefSize(pad, TITLES + 8 + 6, 1);
        List<Node> kids = new ArrayList<>();
        kids.add(pad);
        for (int i = 0; i <= 4; i++) {
            int at = start + (int) Math.round((now - start) * i / 4.0);
            Label l = Kept.label(String.valueOf(CityCalendar.yearOf(at)));
            l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_SPENT));
            l.setMinWidth(Region.USE_PREF_SIZE);
            kids.add(l);
            if (i < 4) {
                Region gap = Kept.region();
                HBox.setHgrow(gap, Priority.ALWAYS);
                kids.add(gap);
            }
        }
        Kept.set(row.getChildren(), kids);
        return row;
    }

    /** The bar pressed: its alert, when it opened and settled, how long it ran, and the page that answers it. */
    private Node storyCard(Inbox.AlertStory s) {
        int now = ui.game.getMonth();
        VBox card = card();
        card.getChildren().add(Kept.scope("title", () -> words(s.title(), Palette.strong(13, Palette.TEXT_HEAD))));
        String ran = s.isSettled() ? "opened " + CityCalendar.format(s.opened()) + " · settled " + CityCalendar.format(s.settled()) + " · ran " + span(s.settled() - s.opened())
                : "opened " + CityCalendar.format(s.opened()) + " · still open, " + span(now - s.opened());
        card.getChildren().add(Kept.scope("ran", () -> words(ran, Palette.words(12, Palette.TEXT_LABEL))));
        Alerts.Kind k = kindOf(s.kind());
        if (k != null) {
            Alerts.Page p = pageOf(k);
            card.getChildren().add(Kept.scope("page", () -> {
                HBox row = Kept.row(6, button(p.label() + " ›", () -> go(p, k)));
                row.setAlignment(Pos.CENTER_LEFT);
                return row;
            }));
        }
        return card;
    }

    /** The page that answers a kind: the first its reading names, or its group's where the reading names none. */
    private Alerts.Page pageOf(Alerts.Kind k) {
        for (Alerts.Reading r : Alerts.measure(ui.game)) if (r.kind() == k && !r.pages().isEmpty()) return r.pages().get(0);
        return Alerts.groupOf(k).home();
    }

    private static Alerts.Kind kindOf(String name) {
        for (Alerts.Kind k : Alerts.Kind.values()) if (k.name().equals(name)) return k;
        return null;
    }

    /* =====================================================================
       THE DOORS: the page that mends an alert, for each Alerts.Page
       ===================================================================== */

    /** A page's icon on its button. */
    private static String iconOf(Alerts.Page p) {
        return switch (p) {
            case UTILITIES -> Icons.UTILITIES;
            case ROADS -> Icons.ROADS;
            case HEALTHCARE -> Icons.HEALTH;
            case EDUCATION -> Icons.EDUCATION;
            case SAFETY -> Icons.SAFETY;
            case HOMES -> Icons.HOMES;
            case SHOPS -> Icons.SHOPS;
            case FOOD_PROMISE, PENSIONS, WAGES, TAXES, MONEY -> Icons.POLICY;
            case LAND, LANDMASS -> Icons.LAND;
            case BUILDERS, CONSTRUCTION -> Icons.CRANE;
            case AUTO_BUILD -> Icons.BUILD;
            case FINANCES, RATE, LADDER -> Icons.FINANCES;
            case BANK, BANK_CAPITAL, LENDING -> Icons.BANK;
            case GOVERNMENT -> Icons.GOVERNMENT;
            case WORK, PEOPLE -> Icons.POPULATION;
            case REPORTS -> Icons.REPORTS;
            case RESERVES, LEAVING, DOLLAR_DEBT -> Icons.TRADE;
            case SAVES -> Icons.SAVE;
            case SERVICES -> Icons.SERVICES;
            case INFRASTRUCTURE -> Icons.INFRASTRUCTURE;
            case SECTORS -> Icons.SECTOR;
        };
    }

    /**
     * The page opened: the doors the needs' rows and the notices' buttons have opened since 0.7.24, one for each page an
     * alert can name. The two the game takes an answer by - the builders letting crews go, the ground that keeps everyone
     * from building - are acknowledged here as the notices' buttons do (UserInterface.deal()).
     */
    void go(Alerts.Page p, Alerts.Kind from) {
        ui.alertRow().unpoint();
        switch (p) {
            case UTILITIES -> ui.buildScreen.openCategory(BuildAdvice.UTILITIES);
            case ROADS -> ui.buildScreen.openCategory(BuildAdvice.ROADS);
            case HEALTHCARE -> ui.buildScreen.openCategory(BuildAdvice.HEALTHCARE);
            case EDUCATION -> ui.buildScreen.openCategory(BuildAdvice.EDUCATION);
            case SAFETY -> ui.buildScreen.openCategory(BuildAdvice.SAFETY);
            case HOMES -> ui.buildScreen.openCategory(BuildAdvice.HOMES);
            case SHOPS -> ui.buildScreen.openCategory(BuildAdvice.SHOPS);
            case FOOD_PROMISE -> ui.policyScreen.open(PolicyScreen.PROMISES, "Food");
            case PENSIONS -> ui.policyScreen.open(PolicyScreen.PROMISES, "Pensions");
            case WAGES -> ui.policyScreen.open(PolicyScreen.WAGES, null);
            case TAXES -> ui.policyScreen.open(PolicyScreen.TAXES, null);
            case MONEY -> ui.policyScreen.open(PolicyScreen.MONEY, null);
            case LAND -> {
                if (from == Alerts.Kind.LAND) ui.game.acknowledgeLandLock();
                ui.landScreen.showLandMenu();
            }
            case LANDMASS -> link();
            case BUILDERS -> {
                if (from == Alerts.Kind.BUILDERS) ui.game.acknowledgeConstructionShedding();
                ui.sectorScreen.openSectorBooks(ui.game.getSectors().construction(), "Investors");
            }
            case CONSTRUCTION -> ui.constructionScreen.show();
            case AUTO_BUILD -> ui.buildScreen.showOverview();
            case FINANCES -> ui.financesScreen.open(null, null, null);
            case RATE -> ui.financesScreen.open("The position", "Your rate", null);
            case LADDER -> ui.financesScreen.open(null, null, FinancesScreen.LADDER);
            case BANK -> ui.bankScreen.openOverview();
            case BANK_CAPITAL -> ui.bankScreen.openPage("Capital & owners");
            case LENDING -> ui.bankScreen.openPage("Lending");
            case GOVERNMENT -> ui.governmentScreen.open(GovernmentScreen.GOV_PAGES[0], null);
            case WORK, PEOPLE -> ui.peopleScreen.showPopulationInfoMenu();
            case REPORTS -> ui.historyScreen.showHistoryMenu();
            case RESERVES -> ui.tradeScreen.openExchange(true);
            case LEAVING -> ui.tradeScreen.open(TradeScreen.RESERVES, TradeScreen.LEAVE);
            case DOLLAR_DEBT -> ui.tradeScreen.open(TradeScreen.CURRENCY, TradeScreen.DEBT);
            case SAVES -> ui.showSavingMenu();
            case SERVICES -> ui.servicesScreen.openPage();
            case INFRASTRUCTURE -> ui.infrastructureScreen.showInfrastructureMenu();
            case SECTORS -> ui.sectorScreen.showSectorMenu();
        }
    }

    /** The first unlinked landmass the city owns ground on: the card of what would link it, or the land office where the shore must be bought first. */
    private void link() {
        for (ham.citybuildersim.Notice n : ui.game.getInbox().newestFirst()) {
            int island = n.isResolved() ? -1 : LandmassView.noticeId(n.getKey());
            if (island < 0) continue;
            ui.openLandmass(island);
            return;
        }
        ui.landScreen.showLandMenu();
    }

    /** One story in a list - the dropped-down inbox's, which KeptBench still draws (UX23): the alert, and its lines, the newest last. */
    static VBox storyRow(Inbox.AlertStory s, Runnable go) {
        Label title = words(s.title(), Palette.strong(12, s.isSettled() ? Palette.TEXT_LABEL : Palette.TEXT_HEAD));
        Label lines = words(storyWords(s), Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox row = Kept.column(2, title, lines);
        row.setStyle("-fx-padding: 6 8 6 10; -fx-border-color: " + (s.isSettled() ? Palette.EDGE : Palette.WARN)
                + "; -fx-border-width: 0 0 0 2; -fx-cursor: hand;");
        Kept.give(row.onMouseClickedProperty(), e -> go.run());
        return row;
    }

    /** "opened Mar 1907 · dismissed May 1907 · settled Jan 1908", the first and the last five of a long one. */
    static String storyWords(Inbox.AlertStory s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.size(); i++) {
            if (s.size() > 6 && i > 0 && i < s.size() - 5) {
                if (i == 1) out.append(" · …");
                continue;
            }
            if (i > 0) out.append(" · ");
            out.append(s.said(i)).append(' ').append(CityCalendar.format(s.month(i)));
        }
        return out.toString();
    }

    /* ----- pieces ----- */

    private static VBox card() {
        VBox card = Kept.column(6);
        card.setStyle("-fx-padding: 12 14 12 14; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8; -fx-border-width: 1;");
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private static Label words(String text, String style) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        l.setStyle(style);
        return l;
    }
}
