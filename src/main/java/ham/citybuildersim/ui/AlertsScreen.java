package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.ChartModel;
import ham.citybuildersim.CityCalendar;
import ham.citybuildersim.Inbox;
import ham.citybuildersim.LandmassView;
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
 */
final class AlertsScreen {

    /** Its screen's name. */
    static final String SCREEN = "showAlerts";

    static final String ALL = "All open", DISMISSED = "Dismissed", HISTORY = "History";

    /** The page's column: the panel's width less its margins; wide, the same column. */
    static final double WIDE = Frame.PANEL_WIDTH - 36;

    /** How many settled and open stories the history lists. */
    static final int STORIES = 60;

    private final UserInterface ui;
    final Kept.Pool pool = new Kept.Pool();

    /** The alert open, or null for a list; and the list's tab. */
    private Alerts.Kind kind;
    private String tab = ALL;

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
    void openList() { openTab(ALL); }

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
        page.getChildren().add(Kept.scope("tabs", () -> tabs(view)));
        String key = one != null ? "alert:" + one : "list:" + tab;
        page.getChildren().add(Kept.scope(key, () -> {
            VBox body = Kept.column(Palette.GAP);
            if (one != null) alert(body, view.of(one));
            else if (DISMISSED.equals(tab)) dismissed(body, view);
            else if (HISTORY.equals(tab)) history(body);
            else open(body, view);
            return body;
        }));
        ui.setPage(page);
    }

    /** The page's own chips: the alert open, then the three lists. */
    private Node tabs(Alerts.View view) {
        HBox row = Kept.row(6);
        row.setAlignment(Pos.CENTER_LEFT);
        List<Node> kids = new ArrayList<>();
        if (kind != null) kids.add(Kept.scope("this", () -> chip("This alert", true, () -> { })));
        int open = view.row().size(), away = view.dismissed().size();
        kids.add(Kept.scope(ALL, () -> chip(ALL + (open == 0 ? "" : " · " + open), kind == null && ALL.equals(tab), () -> openTab(ALL))));
        kids.add(Kept.scope(DISMISSED, () -> chip(DISMISSED + (away == 0 ? "" : " · " + away), kind == null && DISMISSED.equals(tab), () -> openTab(DISMISSED))));
        kids.add(Kept.scope(HISTORY, () -> chip(HISTORY, kind == null && HISTORY.equals(tab), () -> openTab(HISTORY))));
        Kept.set(row.getChildren(), kids);
        return row;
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
        TimeChart chart = Kept.of(TimeChart.class, () -> new TimeChart(new ChartModel(), Set.of(), false));
        chart.setData(axis, lines, new TimeChart.Axis((v, span) -> Alerts.words(unit, v), false), null, false, false, null,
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
        if (r.need() == null || !r.need().cityBuilds()) return null;
        for (BuildAdvice.Suggestion s : BuildAdvice.suggest(ui.game)) {
            if (s.need() != null && s.need().kind() == r.need().kind()) return s;
        }
        return null;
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

    private void open(VBox body, Alerts.View view) {
        if (view.row().isEmpty()) {
            body.getChildren().add(Kept.scope("none", () -> hint("Nothing the game warns of holds now"
                    + (view.dismissed().isEmpty() ? "." : ", but for what you have dismissed."))));
            return;
        }
        for (Alerts.Alert a : view.row()) {
            body.getChildren().add(Kept.scope(a.kind(), () -> entry(a, AlertRow.since(a), "Dismiss", () -> ui.dismissAlert(a.kind()))));
        }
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

    private void history(VBox body) {
        List<Inbox.AlertStory> stories = ui.game.getInbox().storiesNewestFirst();
        if (stories.isEmpty()) {
            body.getChildren().add(Kept.scope("none", () -> hint("No alert has opened yet.")));
            return;
        }
        for (int i = 0; i < Math.min(STORIES, stories.size()); i++) {
            Inbox.AlertStory s = stories.get(i);
            body.getChildren().add(Kept.scope(s.kind() + "@" + s.month(0) + "#" + i, () -> storyRow(s, () -> {
                for (Alerts.Kind k : Alerts.Kind.values()) if (k.name().equals(s.kind())) open(k);
            })));
        }
    }

    /** One story in a list - the inbox's too: the alert, and its lines, the newest last. */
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
