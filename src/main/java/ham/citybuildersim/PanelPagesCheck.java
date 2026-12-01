package ham.citybuildersim;

import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.PanelBench;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * People, Services, Infrastructure and the Land office hold in the panel: every page of the four opens beside the map at
 * the panel's width, keeps every word inside it and readable, and says the same of the city as the model does.
 *
 * WHY (UX9, 2026-12-01). Study UX1's audit of the four tabs (docs/studies/ux1/audit-2-map-people-services.md): pages
 * drawn for 1,480 px, alarms 1,470 px down in body text, books pages that were one chart and "details", charts of zeros
 * for a building never built, three build buttons with four sets of words, one street need that lit Utilities' dot, and
 * pages that contradicted themselves. A page in 560 px fails by being cut, not by throwing.
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.PanelBench):
 *
 *   1. EVERY PAGE OPENS IN THE PANEL, at PANEL_WIDTH beside the rail, the outer scroller still (one bar, the body's);
 *      Wide lays it over the map, and Esc folds it back. At 1920 x 1080 and at the laptop's 1536 x 864.
 *
 *   2. IT FITS AND READS, in the panel and wide: nothing past the sheet's side, no words cut to "…", no words over words,
 *      no type under the caption's, none under the label's in a table, none under the body's in a paragraph.
 *
 *   3. ONE BUILD BUTTON: every pill in the building pink says "Build for it".
 *
 *   4. A MONTH LANDS on every page of the four in the panel, and the page still fits.
 *
 * {@code -Dpanel.tabs=services,land} runs the named tabs alone (a slice's own run; the suite runs all four).
 */
public class PanelPagesCheck {

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-120s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** The four tabs, by the walk's names. */
    static final List<String> TABS = List.of("people", "services", "infrastructure", "land");

    /** Two layout positions or sizes are the same to this (px): a layout's rounding. */
    static final double PX = 1.5;

    /** The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. */
    static final double[][] WINDOWS = {{1920, 1080}, {1536, 864}};

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("PanelPagesCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "PanelPagesCheck: all OK" : "PanelPagesCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static Game g;
    static PanelBench b;

    /** The tabs this run holds: all four, or -Dpanel.tabs's. */
    static List<String> tabs() {
        String only = System.getProperty("panel.tabs", "");
        return only.isEmpty() ? TABS : List.of(only.split(","));
    }

    static boolean holds(String tab) { return tabs().contains(tab); }

    /** A month played, its report to the console kept out of the check's. */
    static void month() throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            b.frame.month();
        } finally {
            System.setOut(real);
        }
    }

    static void run() throws Exception {
        GameFiles files = GameFiles.scratch("panelpagescheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            g = ham.citybuildersim.ui.FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            b = new PanelBench(g);
        } finally {
            System.setOut(real);
        }
        out.printf("the playtest's young town at month %d, %d people%n", g.getMonth(), (long) g.getCohorts().total());

        walk();
    }

    /* ===== 1 to 3: every page, in both windows and both forms ===== */

    static void walk() throws Exception {
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            String at = String.format("%.0f x %.0f", w[0], w[1]);
            for (String tab : tabs()) {
                out.println("--- 1. " + tab + " in the panel at " + at + " ---");
                List<String> pages = b.pages(tab);
                check(tab + " has its pages in the walk (" + pages.size() + ")", !pages.isEmpty());
                for (String page : pages) page(page, w);
            }
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        for (String tab : tabs()) {
            out.println("--- 4. a month on " + tab + "'s pages ---");
            for (String page : b.pages(tab)) {
                b.open(page);
                month();
                held(page + " after a month");
            }
        }
    }

    static void page(String page, double[] w) throws Exception {
        b.open(page);
        double[] sheet = b.frame.sheetBox();
        boolean panel = "panel".equals(b.frame.mode());
        check(page + ": opens in the panel, " + (int) FrameBench.panelWidth() + " px beside the rail", panel && sheet != null
                && Math.abs(sheet[0] - FrameBench.rail()) <= PX && Math.abs(sheet[2] - FrameBench.panelWidth()) <= PX,
                b.frame.mode() + " " + (sheet == null ? "no sheet" : String.format("%.0f at %.0f", sheet[2], sheet[0])));
        if (!panel) return;
        double outer = b.outerTravel();
        check(page + ": the page itself does not scroll, its body does", outer <= 1, String.format("the outer scroller travels %.0f px", outer));
        held(page);
        build(page);
        b.wide();
        check(page + ": Wide lays it over the map", "wide".equals(b.frame.mode()), b.frame.mode());
        held(page + " wide");
        build(page + " wide");
        b.frame.key(KeyCode.ESCAPE);
        check(page + ": Esc folds it back to the panel", "panel".equals(b.frame.mode()), b.frame.mode());
    }

    /** Section 2 on the page on show. */
    static void held(String what) throws Exception {
        List<String> faults = b.faults();
        check(what + ": every word is inside it, whole and readable", faults.isEmpty(), faults.size() + " faults: " + first(faults, 4));
    }

    /** Section 3 on the page on show. */
    static void build(String what) throws Exception {
        List<String> other = new ArrayList<>(b.buildButtons());
        other.removeIf(PanelBench.buildFor()::equals);
        check(what + ": every build button says \"" + PanelBench.buildFor() + "\"", other.isEmpty(), other.toString());
    }

    static String first(List<String> lines, int n) {
        return String.join("; ", lines.subList(0, Math.min(n, lines.size())));
    }
}
