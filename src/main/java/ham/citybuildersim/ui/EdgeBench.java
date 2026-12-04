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

    /** The window's stage: its size {w, h}. */
    public static double[] stage(FrameBench b) throws Exception {
        return b.read(() -> new double[] {stagePane(b).getWidth(), stagePane(b).getHeight()});
    }

    /** The toasts' corner in the window: its left edge's x (the widest toast's) and its right edge's (UserInterface.TOAST_WIDTH, TOAST_RIGHT). */
    public static double[] toastColumn(FrameBench b) throws Exception {
        return b.read(() -> {
            double w = stagePane(b).getWidth();
            return new double[] {w - UserInterface.TOAST_RIGHT - UserInterface.TOAST_WIDTH, w - UserInterface.TOAST_RIGHT};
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
}
