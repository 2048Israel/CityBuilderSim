package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;

/**
 * The drawn edges read in the real window, for DrawnEdgeCheck (UXE1): every chart on show, its words as its last frame drew them
 * against its plot, and the toasts against the bottom console.
 * WHY. Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and sometimes outside, which is
 * unprofessional". UX22's pictures found a chart's flag words cut at its right edge ("Bough...", "Bought $3.22B...", a mark's "ba")
 * and the toast "The bank failed, and the city took it over" over the console's figures; neither can be seen off the window.
 */
public final class EdgeBench {
    private EdgeBench() { }

    /** The stage the toasts and the console stand in: the toasts' own parent (UserInterface's stagePane). */
    private static javafx.scene.layout.Region stagePane(FrameBench b) { return (javafx.scene.layout.Region) b.ui().toastStack.getParent(); }

    /** One word a chart drew: what it belongs to ("flag", "mark", "band"), the words drawn ("" for a bare flag) and the whole, its stem's x, and its box on the canvas. */
    public record Word(String what, String text, String whole, double at, double x, double y, double w, double h) { }

    /** One chart on show: its key, its plot's left and right edges, its canvas, its flag lane's scale, and its words. */
    public record Chart(String key, double left, double right, double width, double height, double r, List<Word> words) { }

    /** Every chart on show in the window, as its last frame drew it. */
    public static List<Chart> charts(FrameBench b) throws Exception {
        return b.read(() -> {
            List<Chart> out = new ArrayList<>();
            FrameBench.walk(b.ui().toastStack.getScene().getRoot(), n -> {
                if (!(n instanceof TimeChart c) || !PagePictures.shown(n)) return;
                double[] e = c.plotEdges();
                List<Word> words = new ArrayList<>();
                for (TimeChart.Drawn d : c.drawnWords()) words.add(new Word(d.what(), d.text(), d.whole(), d.at(), d.x(), d.y(), d.w(), d.h()));
                out.add(new Chart(c.chartKey(), e[0], e[1], e[2], e[3], e[4], words));
            });
            return out;
        });
    }

    /** The months of byHand()'s chart; its second band starts BAND_LATE before the last, too near the edge for its name. */
    public static final int BY_HAND_MONTHS = 120, BAND_LATE = 3;

    /**
     * A big chart made by hand, `width` wide, over months 1 to BY_HAND_MONTHS shown whole, and drawn once: one line, a recession band
     * mid-plot (room for its name) and one starting BAND_LATE months before the end (none), the basket's mark at the last month and a
     * decision's flag there, its words `words` - each word at the right edge, where the city's pages need not put one. Read as
     * charts() reads a chart on show.
     */
    public static Chart byHand(double width, String words) throws Exception {
        return ChartBench.fx(() -> {
            TimeChart c = handChart(width, words);
            double[] e = c.plotEdges();
            List<Word> out = new ArrayList<>();
            for (TimeChart.Drawn d : c.drawnWords()) out.add(new Word(d.what(), d.text(), d.whole(), d.at(), d.x(), d.y(), d.w(), d.h()));
            return new Chart(c.chartKey(), e[0], e[1], e[2], e[3], e[4], out);
        });
    }

    /**
     * byHand()'s chart drawn, and its flag's pennant read as the pointer finds it (UXE1, the review's N1): {the flag's month, 1 if its
     * pennant is turned to the left, the month the pointer at the pennant's tip finds or -1}.
     */
    public static int[] byHandTip(double width, String words) throws Exception {
        return ChartBench.fx(() -> {
            TimeChart c = handChart(width, words);
            return new int[] {BY_HAND_MONTHS, c.flagTurned(BY_HAND_MONTHS) ? 1 : 0, c.foundAtPennantTip(BY_HAND_MONTHS)};
        });
    }

    /** byHand()'s chart, made and drawn once, on the FX thread. */
    private static TimeChart handChart(double width, String words) {
        int n = BY_HAND_MONTHS;
        TimeChart c = new TimeChart("edgebench:byhand", null, new ham.citybuildersim.ChartModel(), new java.util.HashSet<>(), true);
        List<ham.citybuildersim.YearBook.Band> bands = List.of(new ham.citybuildersim.YearBook.Band(n / 2, n / 2 + 10, -2, n / 2 + 4, null),
                new ham.citybuildersim.YearBook.Band(n - BAND_LATE, n, -1, n - 1, null));
        List<ham.citybuildersim.ChartModel.Flag> flags = List.of(new ham.citybuildersim.ChartModel.Flag(n,
                List.of(new ham.citybuildersim.DecisionLog.Entry(n, "FUND", words))));
        c.setData(ChartBench.months(n), List.of(ChartBench.ruled("a", "percent", Palette.MONEY, ChartBench.ramp(n, 2, 3))), null, null,
                false, false, null, bands, List.of(), flags, List.of(new ham.citybuildersim.ChartModel.Mark(n, "basket")), "");
        c.window().setExact(1, n);
        c.setSize(width, 300);
        c.draw();
        return c;
    }

    /** The placement the charts draw by, for the check's own flags: {drawn, mirrored, x} each (TimeChart.placeFlagWords()). */
    public static double[][] placeFlagWords(double[] xs, double[] ws, double left, double right, double r) {
        TimeChart.FlagPlace[] p = TimeChart.placeFlagWords(xs, ws, left, right, r);
        double[][] out = new double[p.length][];
        for (int i = 0; i < p.length; i++) out[i] = new double[] {p[i].drawn() ? 1 : 0, p[i].mirrored() ? 1 : 0, p[i].x()};
        return out;
    }

    /** The chart's dials the check asserts against: {EDGE_PAD, FLAG_WORDS_GAP, PENNANT, WORDS_OFF}. */
    public static double[] flagDials() {
        return new double[] {TimeChart.EDGE_PAD, TimeChart.FLAG_WORDS_GAP, TimeChart.PENNANT, TimeChart.WORDS_OFF};
    }

    /** Each toast on show: its box in the window {x, y, w, h}. */
    public static List<double[]> toasts(FrameBench b) throws Exception {
        return b.read(() -> {
            List<double[]> out = new ArrayList<>();
            for (Node n : b.ui().toastStack.getChildren()) {
                double[] box = FrameBench.box(n);
                if (box != null) out.add(box);
            }
            return out;
        });
    }

    /** The console's shell in the window {x, y, w, h}, or null while it is not on show. */
    public static double[] console(FrameBench b) throws Exception {
        return b.read(() -> FrameBench.box(b.ui().frame.console.shell));
    }

    /** The console's open card in the window, or null while none is. */
    public static double[] consoleCard(FrameBench b) throws Exception {
        return b.read(() -> FrameBench.box(b.ui().frame.console.card));
    }

    /** The console's card opened, as its door does ("quick", "lenses", "money-left"...), or closed (null). */
    public static void consoleOpen(FrameBench b, String surface) throws Exception {
        b.act(() -> { if (surface == null) b.ui().frame.console.escape(); else b.ui().frame.console.open(surface); });
    }

    /** Whether the console stands folded; fold() turns it. */
    public static boolean consoleFolded(FrameBench b) throws Exception { return b.read(() -> b.ui().frame.console.folded); }

    /** The console folded or unfolded, as its knob does. */
    public static void consoleFold(FrameBench b) throws Exception { b.act(() -> b.ui().frame.console.fold()); }

    /** The stage the toasts stand in (the window's middle, right of the rail and under the strip): its box in the window {x, y, w, h}. */
    public static double[] stage(FrameBench b) throws Exception {
        return b.read(() -> FrameBench.box(stagePane(b)));
    }

    /** The toasts' corner in the window: its left edge's x (the widest toast's) and its right edge's (UserInterface.TOAST_WIDTH, TOAST_RIGHT). */
    public static double[] toastColumn(FrameBench b) throws Exception {
        return b.read(() -> {
            double[] s = FrameBench.box(stagePane(b));
            double right = s[0] + s[2] - UserInterface.TOAST_RIGHT;
            return new double[] {right - UserInterface.TOAST_WIDTH, right};
        });
    }

    /** How far over the stage's foot the toasts stand lifted (UserInterface.toastsLifted()). */
    public static double toastsLifted(FrameBench b) throws Exception { return b.read(() -> b.ui().toastsLifted()); }

    /** The console's shell's height unfolded (BottomConsole.CROWN): what the toasts stand over where it reaches them. */
    public static final double CROWN = BottomConsole.CROWN;

    /** The stack cleared and one toast up as a notice's is, kept: its notice taken off it (a redraw leaves it) and its fade stopped (the check outlasts TOAST_SECONDS). */
    public static void raise(FrameBench b, ham.citybuildersim.Notice notice) throws Exception {
        b.act(() -> {
            javafx.scene.control.Label t = b.ui().toast(notice);
            t.setUserData(null);
            if (t.getProperties().get(UserInterface.TOAST_LIFE) instanceof javafx.animation.Animation life) life.stop();
            b.ui().toastStack.getChildren().setAll(t);
        });
    }

    /**
     * The words cut in the frame every screen shares - the strip, the rail, the needs bar, the alerts' row, the console and the
     * toasts - each a line: a control drawing less than its words (its own ellipsis, or nothing where not even that fits; PanelBench's
     * rule for a page), or words standing past the window's edge (but in a scroller, whose words go out of sight by design). The
     * page itself is PanelBench.faults()'s.
     */
    public static List<String> frameCuts(FrameBench b) throws Exception {
        return b.read(() -> {
            List<String> out = new ArrayList<>();
            UserInterface ui = b.ui();
            javafx.geometry.Bounds window = ui.toastStack.getScene().getRoot().getLayoutBounds();
            Node[] parts = {ui.header, ui.tabRail, ui.frame.needs.box, ui.frame.alerts.row, ui.frame.console.box, ui.toastStack};
            String[] names = {"the strip", "the rail", "the needs bar", "the alerts' row", "the console", "the toasts"};
            for (int i = 0; i < parts.length; i++) {
                String part = names[i];
                if (parts[i] == null || !PagePictures.shown(parts[i])) continue;
                FrameBench.walk(parts[i], n -> {
                    if (!PagePictures.shown(n)) return;
                    String cut = cutOf(n);
                    if (cut != null) out.add(part + ": cut: \"" + cut + "\" for \"" + ((javafx.scene.control.Labeled) n).getText() + "\"");
                    if (n instanceof javafx.scene.text.Text t && !t.getText().isEmpty() && !scrolled(t)) {
                        javafx.geometry.Bounds s = t.localToScene(t.getLayoutBounds());
                        if (s.getMinX() < window.getMinX() - .5 || s.getMaxX() > window.getMaxX() + .5 || s.getMaxY() > window.getMaxY() + .5) {
                            out.add(String.format(java.util.Locale.ROOT, "%s: past the window: \"%s\" [%.0f, %.0f] to %.0f", part, t.getText(), s.getMinX(), s.getMaxX(), s.getMaxY()));
                        }
                    }
                });
            }
            return out;
        });
    }

    /** A control's words as drawn where they are less than its own (its ellipsis, or nothing where not even that fits), else null. */
    static String cutOf(Node n) {
        if (!(n instanceof javafx.scene.control.Labeled l) || l.getText() == null || l.getText().isEmpty()) return null;
        javafx.scene.text.Text t = null;
        for (Node k : l.getChildrenUnmodifiable()) if (k instanceof javafx.scene.text.Text x) t = x;
        return t != null && !t.getText().equals(l.getText())
                && (t.getText().isEmpty() || t.getText().endsWith(l.getEllipsisString()) || t.getText().endsWith("…")) ? t.getText() : null;
    }

    /* ----- the console's wings (UXE1; Jerus's 1928 city, 2026-12-04) ----- */

    /** Quick build in the left wing (or the right) and the city's paper in the other, the console drawn again (the player's wing chooser). */
    public static void quickOn(FrameBench b, boolean left) throws Exception {
        b.act(() -> {
            b.ui().prefs.setConsoleWing(left, ham.citybuildersim.GamePrefs.ConsoleWing.QUICK_BUILD);
            b.ui().prefs.setConsoleWing(!left, ham.citybuildersim.GamePrefs.ConsoleWing.DEBT);
            b.ui().frame.console.draw();
        });
    }

    /** Quick build with these kinds as the advice's picks and as YOUR LAST (null: the city's own), drawn again (BottomConsole.quickAs()). */
    public static void quickAs(FrameBench b, List<String> advice, List<String> last) throws Exception {
        b.act(() -> b.ui().frame.console.quickAs(kinds(b, advice), kinds(b, last)));
    }

    private static List<ham.citybuildersim.BuildingsTemplate> kinds(FrameBench b, List<String> names) {
        if (names == null) return null;
        List<ham.citybuildersim.BuildingsTemplate> out = new ArrayList<>();
        for (String name : names) out.add(b.ui().game.getBuildingManager().getTemplateByName(name));
        return out;
    }

    /** The player's kinds (not a sector's) that Build has a tile for in this city, in the templates' order: what quick build can show. */
    public static List<String> tiledKinds(FrameBench b) throws Exception {
        return b.read(() -> {
            ham.citybuildersim.Game g = b.ui().game;
            List<ham.citybuildersim.CityNeeds.Need> needs = ham.citybuildersim.CityNeeds.measure(g, SummaryScreen.WORDS);
            java.util.Map<String, BuildTiles.Page> pages = new java.util.HashMap<>();
            List<String> out = new ArrayList<>();
            for (ham.citybuildersim.BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                if (t.isOwnedBySector()) continue;
                ham.citybuildersim.BuildAdvice.Category c = ham.citybuildersim.BuildAdvice.categoryOf(t);
                if (pages.computeIfAbsent(c.name(), k -> BuildTiles.of(g, c, needs)).tile(t.getName()) != null) out.add(t.getName());
            }
            return out;
        });
    }

    /** What quick build's wing shows: {the advice's tiles, YOUR LAST's tiles} (BottomConsole.quickShown()). */
    public static int[] quickShown(FrameBench b) throws Exception { return b.read(() -> b.ui().frame.console.quickShown()); }

    /** The two wings' boxes in the window, the left's then the right's, while the console is unfolded. */
    public static List<double[]> wings(FrameBench b) throws Exception {
        return b.read(() -> {
            List<double[]> out = new ArrayList<>();
            for (Node w : b.ui().frame.console.wings.getChildren()) out.add(FrameBench.box(w));
            return out;
        });
    }

    /** UXE3: actual figure minima and allocations at the fit boundary, on each tested device grid. */
    public record DebtFit(double scale, double pixel, double boxWidth, double minimum, int full,
            double room, int fit, boolean rateFits, double smallerRoom, int smaller, boolean rateSmaller,
            double available, long minimumPixels, long roomPixels, long smallerPixels) { }

    public static List<DebtFit> debtFitThresholds(FrameBench b) throws Exception {
        return b.read(() -> {
            BottomConsole c = b.ui().frame.console;
            javafx.stage.Window window = c.box.getScene().getWindow();
            double oldX = window.getRenderScaleX(), oldY = window.getRenderScaleY();
            boolean integer = window.isForceIntegerRenderScale();
            double oldWidth = c.box.getWidth(), oldHeight = c.box.getHeight();
            var construction = b.ui().constructionPanel;
            boolean constructionVisible = construction.isVisible();
            double constructionWidth = construction.getPrefWidth();
            List<DebtFit> out = new ArrayList<>();
            try {
                window.setForceIntegerRenderScale(false);
                for (double scale : new double[] {1, 1.25, 1.5}) {
                    window.setRenderScaleX(scale);
                    window.setRenderScaleY(scale);
                    debtFitSize(c, 2200);
                    List<javafx.scene.layout.Region> all = debtCells(c);
                    double minimum = all.stream().mapToDouble(n -> n.minWidth(-1)).sum();
                    // Ask each actual cell to snap its complete minimum; the oracle does not call the pack's converter.
                    long minimumPixels = all.stream().mapToLong(n -> Math.round(n.snapSizeX(n.minWidth(-1)) * scale)).sum();
                    double heading = c.shell.snapSpaceX(BottomConsole.HEAD_EASE);
                    double ideal = (2 * (minimum + heading) + 2 * BottomConsole.INSET + 2 * BottomConsole.SEAM) / BottomConsole.SHARE;
                    double width = scale == 1 ? 1466 : scale == 1.5
                            ? 1600
                            : Math.floor(ideal * scale) / scale;
                    if (scale == 1.5) {
                        // The share multiplication skips literal 353.4; use the existing free-width constraint instead.
                        construction.setVisible(true);
                        construction.setPrefWidth(width - Frame.GUTTER - 2 * BottomConsole.SIDE
                                - (2 * 353.4 + 2 * BottomConsole.INSET + 2 * BottomConsole.SEAM));
                    }
                    if (scale == 1.25) {
                        // Find the allocation, never the figure count: a failed pack cannot move this premise.
                        for (int offset = -4; offset <= 4; offset++) {
                            debtFitSize(c, width + offset / scale);
                            if (debtRoomPixels(c, scale) == minimumPixels) { width += offset / scale; break; }
                        }
                    }
                    debtFitSize(c, width);
                    double room = debtRoom(c), pixel = c.shell.snapSizeX(.1);
                    long roomPixels = debtRoomPixels(c, scale);
                    double available = ((javafx.scene.layout.Region) c.wings.getChildren().get(0)).getPrefWidth();
                    int fit = debtCells(c).size();
                    boolean rateFits = debtHasRate(c);
                    for (int step = 1; step <= 16; step++) {
                        debtFitResize(c, width - step / scale);
                        if (debtRoomPixels(c, scale) < roomPixels) break;
                    }
                    out.add(new DebtFit(scale, pixel, width, minimum, all.size(), room, fit, rateFits,
                            debtRoom(c), debtCells(c).size(), debtHasRate(c), available,
                            minimumPixels, roomPixels, debtRoomPixels(c, scale)));
                }
            } finally {
                construction.setVisible(constructionVisible);
                construction.setPrefWidth(constructionWidth);
                window.setRenderScaleX(oldX);
                window.setRenderScaleY(oldY);
                window.setForceIntegerRenderScale(integer);
                c.box.resize(oldWidth, oldHeight);
                c.box.requestLayout(); c.box.layout(); c.draw(); c.wings.layout();
            }
            return out;
        });
    }

    private static void debtFitSize(BottomConsole c, double width) {
        debtFitResize(c, width);
        c.draw(); c.box.applyCss(); c.wings.layout();
    }

    private static void debtFitResize(BottomConsole c, double width) {
        c.box.resize(width, c.box.getHeight());
        c.box.requestLayout(); c.box.layout();
        c.box.applyCss(); c.wings.layout();
    }

    private static List<javafx.scene.layout.Region> debtCells(BottomConsole c) {
        List<javafx.scene.layout.Region> out = new ArrayList<>();
        FrameBench.walk(c.wings.getChildren().get(0), n -> {
            if (n instanceof BottomConsole.Lines) out.add((javafx.scene.layout.Region) n.getParent());
        });
        return out;
    }

    private static double debtRoom(BottomConsole c) {
        javafx.scene.layout.Region wing = (javafx.scene.layout.Region) c.wings.getChildren().get(0);
        return wing.getWidth() - wing.snapSpaceX(wing.getInsets().getLeft()) - wing.snapSpaceX(wing.getInsets().getRight());
    }

    private static long debtRoomPixels(BottomConsole c, double scale) {
        return Math.round(c.shell.snapSizeX(debtRoom(c)) * scale);
    }

    private static boolean debtHasRate(BottomConsole c) {
        boolean[] found = {false};
        FrameBench.walk(c.wings.getChildren().get(0), n -> {
            if (n instanceof javafx.scene.control.Label l && "YOUR RATE".equals(l.getText())) found[0] = true;
        });
        return found[0];
    }

    /**
     * What the console's wings hold that stands where it must not, each a line, none when clean: a word, an icon or a control
     * past its own wing's left or right edge, an icon or control over words that are not its own, or words cut (cutOf(), as in
     * frameCuts(): a row too wide for its wing squeezes a caption to its ellipsis before anything passes the edge). An icon is an
     * SVGPath; a control a node a click answers or that wears the console's look (a tile's square, a door, a chooser). A control's
     * own words are those inside the outermost control it stands in (a tile's name and count, a door's words); the wing itself,
     * which a click opens, is none. Up and down, the wing's 12 px caption line holds its 16 px chooser by design (UX27): the shell
     * holds those PAD clear (BottomConsole.pastInset(), ConsoleBench).
     */
    public static List<String> wingFaults(FrameBench b) throws Exception {
        return b.read(() -> {
            List<String> out = new ArrayList<>();
            BottomConsole c = b.ui().frame.console;
            if (!PagePictures.shown(c.wings)) return out;
            List<Node> words = new ArrayList<>(), controls = new ArrayList<>();
            java.util.Map<Node, Node> wingOf = new java.util.HashMap<>();
            List<Node> wings = c.wings.getChildren();
            for (int i = 0; i < wings.size(); i++) {
                Node wing = wings.get(i);
                String side = i == 0 ? "the left wing" : "the right wing";
                javafx.geometry.Bounds w = wing.localToScene(wing.getLayoutBounds());
                FrameBench.walk(wing, n -> {
                    if (n == wing || !PagePictures.shown(n)) return;
                    String cut = cutOf(n);
                    if (cut != null) out.add(side + ": cut: \"" + cut + "\" for \"" + ((javafx.scene.control.Labeled) n).getText() + "\" " + at(n.localToScene(n.getLayoutBounds())));
                    boolean word = n instanceof javafx.scene.text.Text t && t.getText() != null && !t.getText().isBlank();
                    boolean control = n instanceof javafx.scene.shape.SVGPath || n.getOnMouseClicked() != null
                            || n.getProperties().containsKey(BottomConsole.LOOK);
                    if (!word && !control) return;
                    (word ? words : controls).add(n);
                    wingOf.put(n, wing);
                    javafx.geometry.Bounds s = word ? ink((javafx.scene.text.Text) n) : n.localToScene(n.getLayoutBounds());
                    if (s.getMinX() < w.getMinX() - .5 || s.getMaxX() > w.getMaxX() + .5) {
                        out.add(side + ": " + named(n) + " " + at(s) + " past the wing " + at(w));
                    }
                });
            }
            for (Node k : controls) {
                Node own = k;
                for (Node p = k.getParent(); p != null && p != wingOf.get(k); p = p.getParent()) {
                    if (p.getOnMouseClicked() != null || p.getProperties().containsKey(BottomConsole.LOOK)) own = p;
                }
                javafx.geometry.Bounds kb = k.localToScene(k.getLayoutBounds());
                for (Node t : words) {
                    if (inside(t, own)) continue;
                    javafx.geometry.Bounds tb = ink((javafx.scene.text.Text) t);
                    double dx = Math.min(kb.getMaxX(), tb.getMaxX()) - Math.max(kb.getMinX(), tb.getMinX());
                    double dy = Math.min(kb.getMaxY(), tb.getMaxY()) - Math.max(kb.getMinY(), tb.getMinY());
                    if (dx > .5 && dy > .5) out.add(named(k) + " " + at(kb) + " over " + named(t) + " " + at(tb));
                }
            }
            return out;
        });
    }

    /**
     * A word's ink in the scene: its glyphs' box (VISUAL bounds), not its line's (LOGICAL, the font's ascent and descent beside
     * them): a chooser 16 px tall on a 12 px caption line reaches the line box of the figure's caption under it, never its letters.
     */
    private static javafx.geometry.Bounds ink(javafx.scene.text.Text t) {
        javafx.scene.text.Text m = new javafx.scene.text.Text(t.getText());
        m.setFont(t.getFont());
        m.setTextOrigin(t.getTextOrigin());
        m.setWrappingWidth(t.getWrappingWidth());
        m.setTextAlignment(t.getTextAlignment());
        m.setLineSpacing(t.getLineSpacing());
        m.setX(t.getX());
        m.setY(t.getY());
        m.setBoundsType(javafx.scene.text.TextBoundsType.VISUAL);
        return t.localToScene(m.getLayoutBounds());
    }

    /** Whether n stands in (or is) the node `in`. */
    private static boolean inside(Node n, Node in) {
        for (Node at = n; at != null; at = at.getParent()) if (at == in) return true;
        return false;
    }

    /** A node as a fault names it: a word by its words, a control by what it says to a reader, else its kind. */
    private static String named(Node n) {
        if (n instanceof javafx.scene.text.Text t) return "\"" + t.getText().replace('\n', ' ') + "\"";
        for (Node at = n; at != null; at = at.getParent()) if (at.getAccessibleText() != null) return (at == n ? "" : n.getClass().getSimpleName() + " of ") + at.getAccessibleText();
        return n.getClass().getSimpleName();
    }

    private static String at(javafx.geometry.Bounds s) {
        return String.format(java.util.Locale.ROOT, "[%.0f, %.0f, %.0f x %.0f]", s.getMinX(), s.getMinY(), s.getWidth(), s.getHeight());
    }

    /** The window as it stands, written to `file` as a PNG (PagePictures.png()). */
    public static void picture(FrameBench b, java.io.File file) throws Exception {
        b.read(() -> {
            javafx.scene.Scene sc = b.ui().toastStack.getScene();
            sc.getRoot().applyCss();
            sc.getRoot().layout();
            PagePictures.png(sc.snapshot(null), file);
            return null;
        });
    }

    /** Whether a node stands in a scroller, which shows only part of what it holds. */
    private static boolean scrolled(Node n) {
        for (Node p = n.getParent(); p != null; p = p.getParent()) if (p instanceof javafx.scene.control.ScrollPane) return true;
        return false;
    }
}
