package ham.citybuildersim.ui;

import ham.citybuildersim.Game;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;

/**
 * The construction page in the game's own window, for ConstructionPageCheck: the page opened by the doors it has, the four figures, the
 * queue's gauge, the list's groups and rows, the finish bars on their one time line and Pull down's list read off the nodes as they are
 * drawn, a button pressed as a player's hand presses it, and what does not fit on the page in the width it has.
 *
 * <p>WHY. A tag that says City for a site the foreign crews alone are on, a finish bar drawn to the wrong month or on its own axis, a row in
 * the wrong group, throw nothing and fit as well as the right ones, and KeptBench, which compares a page with itself, sees none of them. The
 * measure of a page is MoneyBench's (its faults(), which this bench holds and does not change) and the window is its FrameBench's, as
 * RankingsBench's are; what is the model's is left to the check, which calls the model itself. The nodes carry what a bench reads them by
 * (ConstructionScreen.ROW, GROUP, HEAD, TAG, FINISH, AXIS, MARK, MARK_MONTHS), set on every draw.
 */
public final class ConstructionBench {

    /** One row of the list as drawn: its site, its group (city, theirs or shells), its name, its tags with the colour each is drawn in, its finish. */
    public record RowView(String key, String group, String name, List<String> tags, List<String> tagColours, String barColour, double months,
                          double axis, double barWidth, double paneWidth, int arrows, String rank, List<String> buttons, List<String> words) { }

    /** A mark of the gauge as drawn: which, the months it was told, the months its place on the bar reads as, and the bar's end. */
    public record MarkView(String name, double told, double read, double end) { }

    /** The queue's gauge: its marks, and the words on it. */
    public record GaugeView(List<MarkView> marks, List<String> words) { }

    /** The time line's years over the finish bars: its end in months, and each mark's words and months. */
    public record AxisView(double end, List<String> words, List<Double> months) { }

    /** The Bench's window: this bench holds the Bank's (MoneyBench) for its measure of a page. */
    public final MoneyBench money;
    public final FrameBench frame;

    public ConstructionBench(Game g) throws Exception {
        money = new MoneyBench(g);
        frame = money.frame;
    }

    /* ----- where the window stands ----- */

    /** Whether the construction page is the page on show. */
    public boolean shown() throws Exception {
        return FollowBench.fx(() -> ConstructionScreen.SCREEN.equals(frame.ui.currentScreen));
    }

    /** How the sheet is laid now: "panel", "wide", "ground" or "menu". */
    public String mode() throws Exception { return frame.mode(); }

    /** The level the screen is on, as it holds it: Sites or Pull down once the page has drawn (an old name is read as homeOf() reads it). */
    public String tab() throws Exception { return FollowBench.fx(() -> frame.ui.constructionScreen.tab); }

    /** The site the page was opened at, or null. */
    public String focus() throws Exception { return FollowBench.fx(() -> frame.ui.constructionScreen.focus); }

    /** The words on the path line's crumbs. */
    public List<String> crumbs() throws Exception { return frame.crumbs(); }

    /** The words of the path line as drawn, buttons included. */
    public List<String> pathWords() throws Exception { return frame.pathWords(); }

    /** What a name of the old tabs lands on. */
    public static String homeOf(String tab) { return ConstructionScreen.homeOf(tab); }

    public static String list() { return ConstructionScreen.LIST; }

    public static String pullDown() { return ConstructionScreen.PULL_DOWN; }

    /** The colours a figure is drawn in: bad (a stalled queue), amber (past the knee) and plain. */
    public static String toneBad() { return Palette.BAD; }

    public static String toneWarn() { return Palette.WARN; }

    public static String toneHead() { return Palette.TEXT_HEAD; }

    /** The longest the time line runs, in months. */
    public static double timelineMax() { return ConstructionScreen.TIMELINE_MAX; }

    /** How far past its ticks and the queue the gauge's bar runs, and the end it has for these. */
    public static double gaugeEnd(double queue, double knee, double foreign) { return ConstructionScreen.gaugeEnd(queue, knee, foreign); }

    /** The years the time line marks for an axis of this many months. */
    public static int[] marksOf(double axis) { return ConstructionScreen.marksOf(axis); }

    /** A place in a list as the order says it. */
    public static String ordinal(int n) { return ConstructionScreen.ordinal(n); }

    /** Whether the model's payers make a site the city's (ConstructionScreen.citysByPayers()), and the groups the page makes of the sites on. */
    public static boolean citysByPayers(ham.citybuildersim.BuildingManager bm, String key) { return ConstructionScreen.citysByPayers(bm, key); }

    /** The sites the page lists, by group: the city's in the order its crews serve them, the city's that only the foreign crews are on, and the others. */
    public static List<List<String>> groups(ham.citybuildersim.BuildingManager bm) {
        ConstructionScreen.Groups g = ConstructionScreen.groupsOf(bm);
        return List.of(g.ordered(), g.abroad(), g.others());
    }

    /* ----- doors ----- */

    /** The page opened by the screen's own hand, as a link to it does (a press on the rail would open Build). */
    public void open() throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.constructionScreen.show();
        });
    }

    /** The page opened at a site, as a build card's "N on site" does. */
    public void openSite(String key) throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.constructionScreen.showSite(key);
        });
    }

    /** The page opened on a tab by name, as the screen's own showTab does ("Sites", "Timeline", "Demolish", "Pull down"). */
    public void openTab(String name) throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.constructionScreen.showTab(name);
        });
    }

    /** The screen left on an old tab's name, as an old state is (KeptBench sets the field), and the page drawn. */
    public void leftOn(String name) throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.constructionScreen.tab = name;
            frame.ui.constructionScreen.focus = null;
            frame.ui.redraw();
        });
    }

    /** Nothing picked, the find box empty and no site open: the page as a new city has it. */
    public void fresh() throws Exception {
        frame.change(() -> {
            ConstructionScreen s = frame.ui.constructionScreen;
            s.forget();
            s.leaveCity();
            s.tab = ConstructionScreen.LIST;
        });
    }

    /** The path line's button with these words clicked ("Pull down", "Wide"). */
    public void pathButton(String words) throws Exception { frame.pathButton(words); }

    /** A crumb of the path line clicked. */
    public void crumb(String words) throws Exception { frame.crumb(words); }

    /** The window made this size. */
    public void size(double width, double height) throws Exception { frame.size(width, height); }

    /** A month played and the page drawn again, as the clock does. */
    public void month() throws Exception { frame.month(); }

    /** The sheet folded back to the panel. */
    public void fold() throws Exception { money.panel(); }

    /** The sheet made wide, as the path line's Wide does. */
    public void wide() throws Exception { money.wide(); }

    /* ----- what the page says ----- */

    /** Every word on the page, in order. */
    public List<String> words() throws Exception { return money.words(); }

    /** What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). */
    public List<String> faults() throws Exception { return money.faults(); }

    /** ...the same with the page's first long words held to a letter's width: what the fault finder must see. */
    public List<String> faultsNarrowed() throws Exception { return money.faultsNarrowed(); }

    /** The four figures of the strip, each its label, its value and its note. */
    public List<String[]> figures() throws Exception {
        return FollowBench.fx(() -> {
            List<String[]> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (!Boolean.TRUE.equals(n.getProperties().get(PanelPieces.FIGURES_ROW)) || !PagePictures.shown(n)) return;
                for (Node cell : ((javafx.scene.Parent) n).getChildrenUnmodifiable()) {
                    List<String> said = labelsOf(cell);
                    out.add(said.toArray(new String[0]));
                }
            });
            return out;
        });
    }

    /** The tone a figure's value is drawn in, by the figure's label: the colour its style names. */
    public String figureStyle(String label) throws Exception {
        return FollowBench.fx(() -> {
            String[] style = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (!Boolean.TRUE.equals(n.getProperties().get(PanelPieces.FIGURES_ROW)) || !PagePictures.shown(n)) return;
                for (Node cell : ((javafx.scene.Parent) n).getChildrenUnmodifiable()) {
                    List<Label> labels = new ArrayList<>();
                    FrameBench.walk(cell, k -> { if (k instanceof Label l) labels.add(l); });
                    if (labels.size() > 1 && label.equals(labels.get(0).getText())) style[0] = labels.get(1).getStyle();
                }
            });
            return style[0];
        });
    }

    /** The queue's gauge as drawn: where each mark stands on the bar, in months. */
    public GaugeView gauge() throws Exception {
        return FollowBench.fx(() -> {
            List<MarkView> marks = new ArrayList<>();
            List<String> words = new ArrayList<>();
            Pane[] pane = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                Object mark = n.getProperties().get(ConstructionScreen.MARK);
                if (!(mark instanceof String name) || !PagePictures.shown(n) || !(n.getParent() instanceof Pane p)) return;
                double end = (Double) p.getProperties().get(ConstructionScreen.AXIS);
                double told = (Double) n.getProperties().get(ConstructionScreen.MARK_MONTHS);
                double at = n.getLayoutX() + n.getLayoutBounds().getWidth() / 2;
                marks.add(new MarkView(name, told, p.getWidth() > 0 ? at / p.getWidth() * end : Double.NaN, end));
                pane[0] = p;
            });
            if (pane[0] != null) for (Node k : pane[0].getChildren()) if (k instanceof Label l && PagePictures.shown(k) && !l.getText().isBlank()) words.add(l.getText());
            return new GaugeView(marks, words);
        });
    }

    /** The years written over the finish bars, or null where no site is on. */
    public AxisView axis() throws Exception {
        return FollowBench.fx(() -> {
            AxisView[] out = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (out[0] != null || !(n instanceof Pane p) || !PagePictures.shown(n) || !n.getProperties().containsKey(ConstructionScreen.AXIS)
                        || n.getProperties().containsKey(ConstructionScreen.FINISH) || p.getChildren().isEmpty() || !(p.getChildren().get(0) instanceof Label)) return;
                List<String> words = new ArrayList<>();
                List<Double> months = new ArrayList<>();
                for (Node k : p.getChildren()) {
                    words.add(((Label) k).getText());
                    months.add((Double) k.getProperties().get(ConstructionScreen.MARK_MONTHS));
                }
                out[0] = new AxisView((Double) n.getProperties().get(ConstructionScreen.AXIS), words, months);
            });
            return out[0];
        });
    }

    /** The page's heads and rows in the order they are on it: "head:city", "head:theirs", "head:shells", then "row:" and a site's key. */
    public List<String> order() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (!PagePictures.shown(n)) return;
                Object head = n.getProperties().get(ConstructionScreen.HEAD), row = n.getProperties().get(ConstructionScreen.ROW);
                if (head != null) out.add("head:" + head);
                else if (row != null && n.getProperties().containsKey(ConstructionScreen.GROUP)) out.add("row:" + row);
            });
            return out;
        });
    }

    /** The words of a head of the list, by its kind (city, theirs, shells), or null where the page has none. */
    public String head(String kind) throws Exception {
        return FollowBench.fx(() -> {
            String[] out = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (out[0] == null && kind.equals(n.getProperties().get(ConstructionScreen.HEAD)) && n instanceof Labeled l && PagePictures.shown(n)) out[0] = l.getText();
            });
            return out[0];
        });
    }

    /** Every site row on the page, in order. */
    public List<RowView> rows() throws Exception {
        return FollowBench.fx(() -> {
            List<RowView> out = new ArrayList<>();
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                if (PagePictures.shown(n) && n.getProperties().containsKey(ConstructionScreen.GROUP)) out.add(view(n));
            });
            return out;
        });
    }

    /** The row of a site, or null. */
    public RowView row(String key) throws Exception {
        for (RowView r : rows()) if (r.key().equals(key)) return r;
        return null;
    }

    private static RowView view(Node row) {
        List<String> tags = new ArrayList<>(), colours = new ArrayList<>(), buttons = new ArrayList<>();
        String[] name = {null}, rank = {null}, bar = {null};
        double[] finish = {Double.NaN, 12, 0, 0};
        int[] arrows = {0};
        FrameBench.walk(row, n -> {
            if (!PagePictures.shown(n)) return;
            if (n.getProperties().containsKey(ConstructionScreen.NAME) && n instanceof Label l) name[0] = l.getText();
            if (n.getProperties().containsKey(ConstructionScreen.TAG) && n instanceof Label l) {
                tags.add(l.getText());
                colours.add(l.getStyle().contains(Palette.MONEY) ? "MONEY" : l.getStyle().contains(Palette.BUSINESS) ? "BUSINESS" : "other");
            }
            if (n instanceof Button b && b.getText() != null) buttons.add(b.getText());
            if (n instanceof Label l && ("▲".equals(l.getText()) || "▼".equals(l.getText()))) arrows[0]++;
            if (n instanceof Label l && l.getText() != null && l.getText().matches("\\d+(st|nd|rd|th)")) rank[0] = l.getText();
            if (n.getProperties().containsKey(ConstructionScreen.FINISH) && n instanceof Pane p) {
                finish[0] = (Double) p.getProperties().get(ConstructionScreen.FINISH);
                finish[1] = (Double) p.getProperties().get(ConstructionScreen.AXIS);
                Region r = (Region) p.getProperties().get(ConstructionScreen.BAR);
                finish[2] = r.isVisible() ? r.getWidth() : 0;
                finish[3] = p.getWidth();
                String style = r.getStyle();
                bar[0] = style.contains(Palette.MONEY) ? "MONEY" : style.contains(Palette.BUSINESS) ? "BUSINESS" : "other";
            }
        });
        return new RowView((String) row.getProperties().get(ConstructionScreen.ROW), (String) row.getProperties().get(ConstructionScreen.GROUP), name[0], tags, colours,
                bar[0], finish[0], finish[1], finish[2], finish[3], arrows[0], rank[0], buttons, labelsOf(row));
    }

    /** The node of a site's row, to see it kept. */
    public Object rowNode(String key) throws Exception {
        return FollowBench.fx(() -> {
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> { if (at[0] == null && key.equals(n.getProperties().get(ConstructionScreen.ROW))) at[0] = n; });
            return at[0];
        });
    }

    /** A button of a site's row, by its words, pressed as a player's hand presses it; false with none. */
    public boolean pressIn(String key, String words) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Node row = null;
            Node[] at = {null};
            FrameBench.walk(frame.ui.frame.sheet, n -> { if (at[0] == null && key.equals(n.getProperties().get(ConstructionScreen.ROW))) at[0] = n; });
            row = at[0];
            if (row == null) return;
            Button[] hit = {null};
            FrameBench.walk(row, n -> { if (hit[0] == null && n instanceof Button b && PagePictures.shown(n) && words.equals(b.getText())) hit[0] = b; });
            // Pressed after the walk: the press draws the page again, and a tree is not walked while it changes.
            if (hit[0] != null) {
                done[0] = true;
                hit[0].fire();
            }
        });
        return done[0];
    }

    /** The nearest clickable node at or above the words, pressed. False with none. */
    public boolean press(String starts) throws Exception { return money.press(starts); }

    /* ----- Pull down ----- */

    /** Pull down's list as drawn, in order: each head's kind and words, and each row's kind, name and count as written. */
    public List<String[]> picker() throws Exception {
        return FollowBench.fx(() -> {
            List<String[]> out = new ArrayList<>();
            walkPage(n -> {
                if (!PagePictures.shown(n)) return;
                Object head = n.getProperties().get(ConstructionScreen.HEAD), row = n.getProperties().get(ConstructionScreen.ROW);
                if (head != null && n instanceof Labeled l) out.add(new String[] {"head", String.valueOf(head), l.getText()});
                else if (row instanceof String key && (key.startsWith("building:") || key.startsWith("shell:"))) {
                    List<String> said = labelsOf(n);
                    out.add(new String[] {key.startsWith("shell:") ? "shell" : "building", key.substring(key.indexOf(':') + 1), said.get(said.size() - 1)});
                }
            });
            return out;
        });
    }

    /** The line a Pull down row of a standing kind says about the ones kept back ("17 of 18 can go: the last one builds"), or null where it says none. */
    public String heldLine(String name) throws Exception {
        return FollowBench.fx(() -> {
            String[] said = {null};
            walkPage(n -> {
                if (said[0] != null || !("building:" + name).equals(n.getProperties().get(ConstructionScreen.ROW)) || !PagePictures.shown(n)) return;
                FrameBench.walk(n, k -> { if (said[0] == null && PagePictures.shown(k) && k.getProperties().containsKey(ConstructionScreen.HELD) && k instanceof Labeled l) said[0] = l.getText(); });
            });
            return said[0];
        });
    }

    /** A row of Pull down's list picked as a click on it picks it (a shell's with shell); false with none. */
    public boolean pickRow(String name, boolean shell) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Node[] hit = {null};
            walkPage(n -> {
                if (hit[0] == null && (shell ? "shell:" : "building:").concat(name).equals(n.getProperties().get(ConstructionScreen.ROW)) && PagePictures.shown(n)) hit[0] = n;
            });
            if (hit[0] != null) {
                done[0] = true;
                FrameBench.click(hit[0]);
            }
        });
        return done[0];
    }

    /** What is picked now, and whether it is a shell. */
    public String picked() throws Exception { return FollowBench.fx(() -> frame.ui.constructionScreen.pick); }

    /** The find box's node, to see it kept; null where the page has none. */
    public TextField find() throws Exception {
        return FollowBench.fx(() -> {
            TextField[] at = {null};
            walkPage(n -> { if (at[0] == null && n instanceof TextField f && PagePictures.shown(n)) at[0] = f; });
            return at[0];
        });
    }

    /** Words typed in the find box, as the player's typing makes them; false where the page has none. */
    public boolean type(String text) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            TextField[] hit = {null};
            walkPage(n -> { if (hit[0] == null && n instanceof TextField f && PagePictures.shown(n)) hit[0] = f; });
            if (hit[0] != null) {
                hit[0].setText(text);
                done[0] = true;
            }
        });
        return done[0];
    }

    /** The text in the find box now, or null with none. */
    public String found() throws Exception {
        return FollowBench.fx(() -> {
            String[] out = {null};
            walkPage(n -> { if (out[0] == null && n instanceof TextField f && PagePictures.shown(n)) out[0] = f.getText(); });
            return out[0];
        });
    }

    /** A button of the page with these words, fired as its action is (Discard, Demolish 1); false with none. */
    public boolean pressButton(String words) throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            Button[] hit = {null};
            walkPage(n -> { if (hit[0] == null && n instanceof Button b && PagePictures.shown(n) && words.equals(b.getText())) hit[0] = b; });
            if (hit[0] != null) {
                done[0] = true;
                hit[0].fire();
            }
        });
        return done[0];
    }

    /** The words of the page's buttons, in order. */
    public List<String> buttons() throws Exception {
        return FollowBench.fx(() -> {
            List<String> out = new ArrayList<>();
            walkPage(n -> { if (n instanceof Button b && PagePictures.shown(n) && b.getText() != null) out.add(b.getText()); });
            return out;
        });
    }

    /** The page's nodes as the player sees it: the panel's sheet and, while Pull down is docked beside it (UX23, slice 18), the dock's cards. */
    private void walkPage(java.util.function.Consumer<Node> each) {
        FrameBench.walk(frame.ui.frame.sheet, each);
        if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, each);
    }

    /** The page whose cards are docked beside the panel (the dock's own key), or null with none. */
    public String docked() throws Exception { return money.docked(); }

    /** The dock's page keys: Pull down's picker, and its staging card. */
    public static final String PULL_DOCK = ConstructionScreen.PULL_DOCK, STAGED_DOCK = ConstructionScreen.STAGED_DOCK;

    /** What the path line's button reads while Pull down is docked, and puts it away. */
    public static String away() { return ConstructionScreen.AWAY; }

    /** Every word of the docked cards, in order; none with nothing docked. */
    public List<String> dockedWords() throws Exception { return money.dockedWords(); }

    /** The dock's head, its first words ("Construction › Pull down"); "" with none docked. */
    public String dockHead() throws Exception {
        return FollowBench.fx(() -> {
            String[] at = {""};
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> { if (at[0].isEmpty() && n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()) at[0] = l.getText(); });
            return at[0];
        });
    }

    /** The dock's × pressed, as a hand presses it; false with none docked. */
    public boolean closeDock() throws Exception {
        boolean[] done = {false};
        frame.act(() -> {
            if (!frame.ui.frame.dock.showing()) return;
            FrameBench.walk(frame.ui.frame.dock.box, n -> {
                if (!done[0] && n instanceof Labeled l && "×".equals(l.getText()) && l.getOnMouseClicked() != null) {
                    done[0] = true;
                    FrameBench.click(l);
                }
            });
        });
        return done[0];
    }

    /** Where the dock is scrolled to: {px from the top, its run, its window}; null with none docked. */
    public double[] dockScroll() throws Exception {
        return FollowBench.fx(() -> {
            PageDock dock = frame.ui.frame.dock;
            if (!dock.showing()) return null;
            double run = Math.max(0, dock.box.getHeight() - dock.scroller.getViewportBounds().getHeight());
            return new double[] {dock.scroller.getVvalue() * run, run, dock.scroller.getViewportBounds().getHeight()};
        });
    }

    /** The dock scrolled to a pixel (as the wheel does: its value is a fraction of the run), and laid out. */
    public void dockScrollTo(double px) throws Exception {
        frame.act(() -> {
            PageDock dock = frame.ui.frame.dock;
            double run = Math.max(1, dock.box.getHeight() - dock.scroller.getViewportBounds().getHeight());
            dock.scroller.setVvalue(Math.max(0, Math.min(1, px / run)));
        });
    }

    /** The dock's nodes that monthKeeps() found new, each as its class, its text and its style classes: what a failed count says it was. */
    private List<String> newInDock = List.of();

    /** The dock's nodes the last monthKeeps() found were not there before the month. */
    public List<String> newInDock() { return newInDock; }

    /** How many nodes are the ones they had across a month played and drawn: {the panel's, those kept, the dock's, those kept}; newInDock() names the dock's new ones. */
    public int[] monthKeeps() throws Exception {
        java.util.Set<Node> before = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        frame.act(() -> walkPage(before::add));
        frame.act(() -> {
            frame.ui.game.toggleNextMonth();
            frame.ui.redraw();
        });
        int[] out = {0, 0, 0, 0};
        frame.act(() -> {
            FrameBench.walk(frame.ui.frame.sheet, n -> {
                out[0]++;
                if (before.contains(n)) out[1]++;
            });
            List<String> made = new ArrayList<>();
            if (frame.ui.frame.dock.showing()) FrameBench.walk(frame.ui.frame.dock.box, n -> {
                out[2]++;
                if (before.contains(n)) out[3]++;
                else made.add(n.getClass().getSimpleName() + (n instanceof Labeled l && l.getText() != null ? " \"" + l.getText() + "\"" : "")
                        + (n.getStyleClass().isEmpty() ? "" : " " + n.getStyleClass()));
            });
            newInDock = made;
        });
        return out;
    }

    /** The map card's Pull down for a kind, as the card presses it (ConstructionScreen.pullDownOn): the kind picked and staged, nothing pulled down. */
    public void pullDownOn(String kind) throws Exception {
        frame.change(() -> {
            frame.ui.frame.file();
            frame.ui.constructionScreen.pullDownOn(frame.ui.game.getBuildingManager().getTemplateByName(kind));
        });
    }

    /** The screen's own pick set, as the row's click sets it, and the page drawn. */
    public void pick(String name, boolean shell, long count) throws Exception {
        frame.change(() -> {
            ConstructionScreen s = frame.ui.constructionScreen;
            s.pick = name;
            s.pickShell = shell;
            s.count = count;
        });
    }

    /* ----- the page's place ----- */

    /** The page's scroller: its place in pixels, its run and its window's height, or null. */
    public double[] scroll() throws Exception { return frame.scroll(); }

    /** The page scrolled to this many pixels from its top. */
    public void scrollTo(double px) throws Exception { frame.scrollTo(px); }

    private static List<String> labelsOf(Node under) {
        List<String> out = new ArrayList<>();
        FrameBench.walk(under, n -> {
            if (n instanceof Labeled l && l.getText() != null && !l.getText().isBlank() && PagePictures.shown(n)) out.add(l.getText());
        });
        return out;
    }

}
