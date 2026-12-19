package ham.citybuildersim.ui;

import ham.citybuildersim.Game;
import ham.citybuildersim.Alerts;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.layout.Pane;

/**
 * The Alerts page in the game's own window, for AlertsCheck's drawn sections: a tab opened by the screen's own door, a row, a tile, a chip,
 * a cross or a bar pressed as a player's hand presses it, the page's words in the order they are drawn, and what does not fit in the width it
 * has.
 *
 * <p>WHY. A row drawn under the wrong group, a bar from the wrong month or an envelope that counts the wrong letters throws nothing and fits as
 * well as the right one, and KeptBench, which compares a page with itself, sees none of it. The page's measure is MoneyBench's (faults(), which
 * this bench holds and does not change) and the window is its FrameBench's, as RankingsBench's are; what is the model's the check asks the model.
 */
public final class AlertsBench {

    /** The Bank's bench, held for its measure of a page (faults(), words(), monthKeeps()): its window is this bench's. */
    public final MoneyBench money;
    public final FrameBench frame;

    public AlertsBench(Game g) throws Exception {
        money = new MoneyBench(g);
        frame = money.frame;
    }

    /* ----- where the page stands ----- */

    /** The screen's own names for its tabs, and its two words for a span of months. */
    public static final String OPEN = AlertsScreen.ALL, LETTERS = AlertsScreen.LETTERS, DISMISSED = AlertsScreen.DISMISSED, HISTORY = AlertsScreen.HISTORY;

    public static String amberName(Alerts.Reading r) { return AlertRow.shortName(new Alerts.Alert(r, null)); }

    public static String warning(Alerts.Reading r) { return Tour.warningWords(new Alerts.Alert(r, null)); }

    public static String wealthBand(String band) { return AlertRow.shortName(Alerts.Kind.WEALTH, "Government wealth: " + band); }

    public static String years(int months) { return AlertsScreen.years(months); }

    public static String span(int months) { return AlertsScreen.span(months); }

    /** The month this year opened in, as History's SETTLED counts from. */
    public static int yearOpened(int month) { return AlertsScreen.yearOpened(month); }

    /** The time line's width in px, and how many months an open alert has stood to be long-standing. */
    public static double track() { return AlertsScreen.TRACK; }

    public static int longStanding() { return AlertsScreen.LONG_STANDING; }

    /** The alert opened in the panel by its own view, by kind name, or "" for a list. */
    public String kind() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.kind() == null ? "" : frame.ui.alertsScreen.kind().name()); }

    /** One bar as it is drawn: where it starts and how wide it is in px, where its settling tick stands (-1 for none) and its tone, "red", "amber" or "grey". */
    public record Bar(double x, double width, double tick, String tone) { }

    /** The bar of the story with this key ("KIND@month", as barKeys() has it), or null: a title is not one, an alert that opens twice has two bars. */
    public Bar bar(String key) throws Exception {
        return FollowBench.fx(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (at[0] == null && ("bar:" + key).equals(n.getId())) at[0] = n;
            });
            Node row = at[0];
            if (!(row instanceof javafx.scene.layout.HBox h) || h.getChildren().size() < 2 || !(h.getChildren().get(1) instanceof Pane track) || track.getChildren().isEmpty()) return null;
            javafx.scene.layout.Region fill = (javafx.scene.layout.Region) track.getChildren().get(0);
            String style = fill.getStyle();
            String tone = style.contains(Palette.BAD) ? "red" : style.contains(Palette.WARN) ? "amber" : "grey";
            return new Bar(fill.getLayoutX(), fill.getPrefWidth(), track.getChildren().size() > 1 ? track.getChildren().get(1).getLayoutX() : -1, tone);
        });
    }

    /** Whether the Alerts page is the one on show. */
    public boolean shown() throws Exception { return FollowBench.fx(() -> AlertsScreen.SCREEN.equals(frame.ui.currentScreen)); }

    /** The tab the page is on: AlertsScreen's own name for it. */
    public String tab() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.tab()); }

    /** The order the Open list is in, by its name (AlertsScreen.Order). */
    public String order() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.order.name()); }

    /** The colour the Open list is filtered to: "red", "amber" or "both". */
    public String tone() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.red == null ? "both" : frame.ui.alertsScreen.red ? "red" : "amber"); }

    /** The kind opened in place on the Open list, by name, or "". */
    public String unfolded() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.unfolded == null ? "" : frame.ui.alertsScreen.unfolded.name()); }

    /** The bar History has open, as AlertsScreen keys it ("KIND@month"), or "". */
    public String picked() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.picked); }

    /** How far back History draws, by its name (AlertsScreen.Range). */
    public String range() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.range.name()); }

    /** The month the History's time line starts at, as the screen has it. */
    public int start() throws Exception { return FollowBench.fx(() -> frame.ui.alertsScreen.start(frame.ui.game.getInbox(), frame.ui.game.getMonth())); }

    /** The key of every bar the time line draws, in the order it draws them. */
    public List<String> barKeys() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            for (ham.citybuildersim.Inbox.AlertStory s : frame.ui.alertsScreen.shown(frame.ui.game.getInbox())) out.add(AlertsScreen.storyKey(s));
            return out;
        });
    }

    /** The mail chip's count: the badge on the strip's envelope, "" where it has none. */
    public String chip() throws Exception {
        return FollowBench.fx(() -> {
            String[] said = {""};
            FrameBench.walk(frame.ui.inboxHolder, n -> {
                if (n instanceof Label l && l.getText() != null && !l.getText().isBlank()) said[0] = l.getText();
            });
            return said[0];
        });
    }

    /** Whether the page's own tabs and the head show: every word on the page, in the order it is drawn. */
    public List<String> words() throws Exception { return money.words(); }

    /** What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). */
    public List<String> faults() throws Exception { return money.faults(); }

    /** How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. */
    public int[] monthKeeps() throws Exception { return money.monthKeeps(); }

    /** Where the page is scrolled to: the frame's scroller, {px from the top, its run, its window}; null with none. */
    public double[] scroll() throws Exception { return frame.scroll(); }

    public void scrollTo(double px) throws Exception { frame.scrollTo(px); }

    /* ----- doors ----- */

    /** A tab opened by the screen's own hand: its tab name. */
    public void open(String tab) throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.alertsScreen.openTab(tab);
        });
    }

    /** The list as the city's chip of ambers opens it. */
    public void openWatch() throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.alertsScreen.openWatch();
        });
    }

    /** The mail chip pressed, as the strip's envelope is. */
    public boolean pressChip() throws Exception {
        boolean[] done = {false};
        frame.act(() -> FrameBench.walk(frame.ui.inboxHolder, n -> {
            if (!done[0] && n.getOnMouseClicked() != null) {
                done[0] = true;
                FrameBench.click(n);
            }
        }));
        return done[0];
    }

    /** A month played and the page drawn again, as the clock does. */
    public void month() throws Exception { frame.month(); }

    /** The window made this size. */
    public void size(double width, double height) throws Exception { frame.size(width, height); }

    /** Esc: the wide sheet folds to the panel. */
    public void fold() throws Exception { money.panel(); }

    /* ----- hands ----- */

    /** The clickable box that holds a label starting so, pressed: a row, a tile, a bar or a chip, as a hand presses the box and not the words in it. False with none. */
    public boolean pressBox(String starts) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Node box = boxOf(starts);
            if (box == null) return;
            FrameBench.click(box);
            done[0] = true;
        });
        return done[0];
    }

    /** The cross of the row whose title starts so, pressed; false with none. */
    public boolean pressCross(String title) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Node row = boxOf(title);
            if (row == null) return;
            FrameBench.walk(row, n -> {
                if (!done[0] && n instanceof Labeled l && "×".equals(l.getText()) && n.getOnMouseClicked() != null) {
                    done[0] = true;
                    FrameBench.click(n);
                }
            });
        });
        return done[0];
    }

    /** The label starting so, pressed itself (a row's title opens the alert's own view; a link opens its page). False with none. */
    public boolean pressWords(String starts) throws Exception { return money.press(starts); }

    /** Whether a label starting so is on the page. */
    public boolean has(String starts) throws Exception {
        return FollowBench.fx(() -> {
            boolean[] found = {false};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (n instanceof Labeled l && PagePictures.shown(n) && l.getText() != null && l.getText().startsWith(starts)) found[0] = true;
            });
            return found[0];
        });
    }

    /** The row's own node by its title, to see it kept; null with none. */
    public Object nodeOf(String title) throws Exception { return FollowBench.fx(() -> boxOf(title)); }

    /** Presses the bar of the story with this key, whichever of its title's bars it is. False with none. */
    public boolean pressBar(String key) throws Exception {
        boolean[] done = {false};
        frame.act(() -> FrameBench.walk(frame.ui.frame.sheet, n -> {
            if (!done[0] && ("bar:" + key).equals(n.getId())) {
                done[0] = true;
                FrameBench.click(n);
            }
        }));
        return done[0];
    }

    /* ----- the city's alert row and strip (UX23) ----- */

    /** A mark as drawn: the words it says, its box and its icon's and its figure's boxes (null where it has none), and whether any of its words is cut. */
    public record Mark(List<String> words, double[] box, double[] icon, double[] figure, boolean cut) { }

    /** Every child of the row as drawn, the marks first and the chip of ambers last. */
    public List<Mark> marksDrawn() throws Exception {
        return frame.read(() -> {
            List<Mark> out = new ArrayList<>();
            for (Node n : frame.ui.frame.alerts.row.getChildren()) {
                List<String> words = new ArrayList<>();
                boolean[] cut = {false};
                FrameBench.walk(n, k -> {
                    if (k instanceof Labeled l && l.getText() != null && !l.getText().isBlank() && PagePictures.shown(k)) {
                        words.add(l.getText());
                        if (l.getWidth() < l.prefWidth(-1) - .5 && l.getTextOverrun() != javafx.scene.control.OverrunStyle.ELLIPSIS) cut[0] = true;
                    }
                });
                double[] icon = null, figure = null;
                if (n instanceof Pane p && !p.getChildren().isEmpty() && p.getChildren().get(0) instanceof Pane inside && !inside.getChildren().isEmpty()) {
                    icon = FrameBench.box(inside.getChildren().get(0));
                    if (inside.getChildren().size() > 1) figure = FrameBench.box(inside.getChildren().get(1));
                }
                out.add(new Mark(words, FrameBench.box(n), icon, figure, cut[0]));
            }
            return out;
        });
    }

    /** The ambers' chip as drawn: every name it was given, its box, whether its names gave way, the words it shows, and whether those are whole names (a first few of them, then "and N more", or none). */
    public record Chip(String names, double[] box, boolean ellipsis, String shown, boolean whole) { }

    /** The ambers' chip as drawn, read off its names label (AlertRow.Names); null with no chip. */
    public Chip chipDrawn() throws Exception {
        return frame.read(() -> {
            if (frame.ui.frame.alerts.ambers().isEmpty() || frame.ui.frame.alerts.row.getChildren().isEmpty()) return null;
            Node chip = frame.ui.frame.alerts.row.getChildren().get(frame.ui.frame.alerts.row.getChildren().size() - 1);
            AlertRow.Names[] list = {null};
            FrameBench.walk(chip, k -> { if (k instanceof AlertRow.Names n) list[0] = n; });
            if (list[0] == null) return new Chip("", FrameBench.box(chip), false, "", true);
            List<String> all = list[0].all();
            String full = String.join(", ", all), shown = list[0].getText() == null ? "" : list[0].getText();
            boolean whole = shown.equals(full) || shown.isEmpty();
            for (int k = 1; k < all.size() && !whole; k++) whole = shown.equals(String.join(", ", all.subList(0, k)) + " and " + (all.size() - k) + " more");
            return new Chip(full, FrameBench.box(chip), !shown.equals(full), shown, whole);
        });
    }

    /** Whether the row is drawn compact now: the reds' figures alone, where the marks whole would not fit. */
    public boolean compact() throws Exception { return frame.read(() -> frame.ui.frame.alerts.compact()); }

    /** The row's shrink past its room (AlertRow.shrinkToFit()), across and down: 1 and 1 while its marks fit. */
    public double[] rowShrink() throws Exception {
        return frame.read(() -> {
            double x = 1, y = 1;
            for (javafx.scene.transform.Transform t : frame.ui.frame.alerts.row.getTransforms())
                if (t instanceof javafx.scene.transform.Scale s) { x *= s.getX(); y *= s.getY(); }
            return new double[] {x, y};
        });
    }

    /** Everything one unchanged window redraw does to the settled alert row, including intermediate draws. */
    public record RowRedraw(long made, long draws, int children, KeptBench.Sets sets) { }

    /** No layout pass is run inside the observers: the caller first lets the window settle as FrameBench does. */
    public RowRedraw redrawRow() throws Exception {
        return frame.read(() -> {
            AlertRow alerts = frame.ui.frame.alerts;
            long made = alerts.pool.madeTotal(), draws = alerts.pool.totalDraws();
            int[] children = {0};
            List<Runnable> off = new ArrayList<>();
            FrameBench.walk(alerts.row, n -> {
                if (n instanceof Parent p) {
                    javafx.collections.ListChangeListener<Node> listener = c -> children[0]++;
                    p.getChildrenUnmodifiable().addListener(listener);
                    off.add(() -> p.getChildrenUnmodifiable().removeListener(listener));
                }
            });
            try {
                KeptBench.Sets sets = KeptBench.redrawSets(alerts.row, () -> frame.ui.redraw(), java.util.Set.of());
                return new RowRedraw(alerts.pool.madeTotal() - made, alerts.pool.totalDraws() - draws, children[0], sets);
            } finally {
                for (Runnable remove : off) remove.run();
            }
        });
    }

    /** The needs bar's box, where it stands over the map. */
    public double[] needsBox() throws Exception { return frame.read(() -> FrameBench.box(frame.ui.frame.needs.box)); }

    /** The screen on show, by its name. */
    public String screen() throws Exception { return FollowBench.fx(() -> String.valueOf(frame.ui.currentScreen)); }

    /** The tile the model's table says an alert's kind is about, by its name; "" for none (HeadlineTile.ABOUT). */
    public static String tileOf(ham.citybuildersim.Alerts.Kind kind) {
        HeadlineTile.Tile t = HeadlineTile.ABOUT.get(kind);
        return t == null ? "" : t.name();
    }

    /** The kinds the map names, for the check to hold against its own list. */
    public static java.util.Set<ham.citybuildersim.Alerts.Kind> tiled() { return HeadlineTile.ABOUT.keySet(); }

    /** The colours a foot comes in. */
    public static String footRed() { return Palette.BAD; }
    public static String footAmber() { return Palette.WARN; }

    /** The Building chip's words, in order ("Building", the count, "· 14 mo"). */
    public List<String> buildingChip() throws Exception {
        return frame.read(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.constructionTab, k -> { if (k instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) out.add(l.getText()); });
            return out;
        });
    }

    /** What the Building chip says of its queue, as the screen prints it, for a game. */
    public static String queueWords(Game g) { return ConstructionScreen.queueWords(g); }

    /** The boxes of the place labels the map's last draw wrote (the trade arrows' names, the nations'), in the window; empty with no map or none drawn. */
    public List<double[]> placeLabels() throws Exception {
        return frame.read(() -> {
            MapView map = frame.ui.game == null ? null : frame.ui.landScreen.mapView();
            return map == null ? List.<double[]>of() : map.placeLabelBoxes();
        });
    }

    /** Where a label's top may stand over the map: MapView's rule for the alert row's band (a top above the band is pushed down to it). */
    public static double clearOfRow(double top) { return MapView.clearOfRow(top); }

    /** Orders put on site until the queue stands about this many months at home (the builders' own bookkeeping, as ConstructionPageCheck's pump does). */
    public void queueUp(double months) throws Exception {
        frame.change(() -> {
            ham.citybuildersim.BuildingManager bm = frame.ui.game.getBuildingManager();
            ham.citybuildersim.BuildingsTemplate t = bm.getTemplateByName("Gravel Road");
            double atEveryPost = frame.ui.game.getBuildingOutputAtEveryPost();
            for (int rounds = 0; rounds < 40 && bm.foreignTradeOn() && bm.monthsQueued() <= months; rounds++) {
                long more = Math.max(1, (long) Math.ceil((months - bm.monthsQueued()) * atEveryPost / Math.max(1, t.getConstructionPoints())));
                bm.addStack(t, more, false);
                bm.bookContract(t, "City", 1, more * t.getCashCost(), 0, 0);
                bm.noteContractPoints(t, "City", more * t.getConstructionPoints());
            }
        });
    }

    /** The first box of the page that takes a click and holds a label starting so. */
    private Node boxOf(String starts) {
        Node[] at = {null};
        FrameBench.walk(frame.ui.frame.sheet, n -> {
            if (at[0] == null && n instanceof Pane p && p.getOnMouseClicked() != null && PagePictures.shown(p) && labelsOf(p).stream().anyMatch(t -> t.startsWith(starts))) at[0] = p;
        });
        return at[0];
    }

    private static List<String> labelsOf(Node under) {
        List<String> out = new ArrayList<>();
        FrameBench.walk(under, n -> {
            if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank() && PagePictures.shown(n)) out.add(l.getText());
        });
        return out;
    }
}
