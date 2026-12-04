package ham.citybuildersim.ui;

import ham.citybuildersim.Game;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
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
