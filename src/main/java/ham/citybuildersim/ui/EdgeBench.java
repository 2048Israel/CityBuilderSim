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
            double[] e = c.plotEdges();
            List<Word> out = new ArrayList<>();
            for (TimeChart.Drawn d : c.drawnWords()) out.add(new Word(d.what(), d.text(), d.whole(), d.at(), d.x(), d.y(), d.w(), d.h()));
            return new Chart(c.chartKey(), e[0], e[1], e[2], e[3], e[4], out);
        });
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
                    if (n instanceof javafx.scene.control.Labeled l && l.getText() != null && !l.getText().isEmpty()) {
                        javafx.scene.text.Text t = null;
                        for (Node k : l.getChildrenUnmodifiable()) if (k instanceof javafx.scene.text.Text x) t = x;
                        if (t != null && !t.getText().equals(l.getText())
                                && (t.getText().isEmpty() || t.getText().endsWith(l.getEllipsisString()) || t.getText().endsWith("…"))) {
                            out.add(part + ": cut: \"" + t.getText() + "\" for \"" + l.getText() + "\"");
                        }
                    }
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

    /** Whether a node stands in a scroller, which shows only part of what it holds. */
    private static boolean scrolled(Node n) {
        for (Node p = n.getParent(); p != null; p = p.getParent()) if (p instanceof javafx.scene.control.ScrollPane) return true;
        return false;
    }
}
