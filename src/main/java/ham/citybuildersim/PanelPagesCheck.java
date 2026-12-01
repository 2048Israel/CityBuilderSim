package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.PanelBench;
import ham.citybuildersim.ui.Palette;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * People, Services, Infrastructure and the Land office hold in the panel: every page of the four opens beside the map at
 * the panel's width, keeps every word inside it and readable, and says the same of the city as the model does.
 *
 * WHY (UX9, 2026-12-01). Study UX1's audit of the four tabs (docs/studies/ux1/audit-2-people-services.md): pages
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
 *   5. SERVICES > HEALTH (slice A1): the figures row holds the served share of the least served care, a care at 1% is in it
 *      in the bad tone and again in its page's first card; a full cemetery is a warning in the card, the figure and the
 *      page's words; the causes table lists exactly the causes the model says belong to the era (a death of one that does
 *      not belong brings it in); the books page shows its statement's lines with no click, the chart above them; and a
 *      system with nothing spent shows one line and no picture.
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
        if (holds("services")) health();
    }

    /** A page this run walks: all of a tab's, or those whose name starts with a -Dpanel.pages prefix (a slice's own run). */
    static boolean wanted(String page) {
        String only = System.getProperty("panel.pages", "");
        if (only.isEmpty()) return true;
        for (String p : only.split(",")) if (page.startsWith(p)) return true;
        return false;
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
                for (String page : pages) if (wanted(page)) page(page, w);
            }
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        for (String tab : tabs()) {
            out.println("--- 4. a month on " + tab + "'s pages ---");
            for (String page : b.pages(tab)) {
                if (!wanted(page)) continue;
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

    /* ===== 5. Services > Health ===== */

    static final String OVERVIEW = "services-health-overview", GENERAL = "services-health-general-care",
            CHILDCARE = "services-health-childcare", DEATH = "services-health-death-care", BOOKS = "services-health-books";

    static List<CityNeeds.Need> needs() throws Exception {
        return FollowBench.fx(() -> CityNeeds.measure(g, CityNeeds.PLAIN));
    }

    /** One of the model's months of care: payroll and upkeep as they stand, the dead and the plots as given, nobody turned away. */
    static void careMonth(Healthcare hc, double payroll, double upkeep, double[] offered, double[] affordable, double dead) throws Exception {
        double plots = g.getBuildingManager().getCareCapacity(CareType.BURIAL);
        FollowBench.fx(() -> {
            hc.advanceMonth(payroll, upkeep, offered, affordable, dead, 1, plots, hc.getCremationCapacity());
            return null;
        });
        b.frame.redraw();
    }

    static void health() throws Exception {
        out.println("--- 5. Services > Health ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        Healthcare hc = g.getHealthcare();
        CausesOfDeath causes = g.getCausesOfDeath();
        int cares = CareType.values().length;
        double[] none = new double[cares], able = new double[cares];
        java.util.Arrays.fill(able, 1);
        String bad = Palette.BAD;

        // The figures row holds the served share of the least served care, before the page's sections.
        b.open(OVERVIEW);
        CityNeeds.Need least = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE);
        String served = least.met().figure();
        check("overview: the figures row holds the served share of the least served care (" + served + ")",
                b.figureWords().contains("LEAST SERVED") && b.figureWords().contains(served), b.figureWords().toString());
        check("...and it is first on the page, above the sick rate's bar", b.downPage("LEAST SERVED") >= 0
                && b.downPage("LEAST SERVED") < b.downPage("WHERE THE SICK RATE COMES FROM"));
        for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
            String ring = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE && n.care() == care).met().figure();
            check("overview: " + care.getLabel() + "'s card says what the model serves (" + ring + ")", b.words().contains(ring));
        }

        // A care at 1% is the page's figure: in the figures row in its tone, and again in the page's first card.
        double need = CareType.CHILDCARE.populationServed(g.getCohorts());
        double[] offered = none.clone(), pays = able.clone();
        offered[CareType.CHILDCARE.ordinal()] = need;
        pays[CareType.CHILDCARE.ordinal()] = .01;
        careMonth(hc, hc.getPayroll(), hc.getUpkeep(), offered, pays, 0);
        CityNeeds.Need thin = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE);
        String one = thin.met().figure();
        check("fixture: childcare's fee turns nearly everybody away, and it is the least served, in the bad tone",
                thin.care() == CareType.CHILDCARE && thin.met().share() < .05 && thin.met().level() == 2, thin.toString());
        b.open(CHILDCARE);
        String style = b.figureStyle(one);
        check("childcare: its " + one + " is in the figures row, in the bad tone", b.figureWords().contains(one) && style != null && style.contains(bad), String.valueOf(style));
        check("...and the page's first card says it again", java.util.Collections.frequency(b.words(), one) >= 2, b.words().toString());
        check("...and no page line says there are enough places while the ring is short", !b.says("enough places for everyone"));
        b.open(OVERVIEW);
        check("overview: the thinnest care is in the figures row in the bad tone too", b.figureStyle(one) != null && b.figureStyle(one).contains(bad));

        // The causes of death: exactly the causes that belong to the era, in the table (wide) and its line (panel).
        int month = g.getMonth();
        List<CausesOfDeath.Cause> era = causes.belonging(month);
        check("fixture: the young town's era leaves a cause out (the influenza is nine years off)", era.size() < CausesOfDeath.Cause.values().length && !era.isEmpty(), era.toString());
        b.open(OVERVIEW);
        b.wide();
        for (CausesOfDeath.Cause c : CausesOfDeath.Cause.values()) {
            check("wide: the table " + (era.contains(c) ? "lists " : "leaves out ") + c.label(), b.words().contains(c.label()) == era.contains(c));
        }
        b.frame.key(KeyCode.ESCAPE);
        int late = month + 12 * (2100 - CityCalendar.yearOf(month));
        check("the rule: at 2100, with nobody dead of them, no cause belongs", new CausesOfDeath().belonging(late).isEmpty()
                && !CausesOfDeath.canKill(CausesOfDeath.Cause.TYPHOID, late) && CausesOfDeath.canKill(CausesOfDeath.Cause.TYPHOID, month));
        double[][] rates = new double[CausesOfDeath.Cause.values().length][AgeBand.values().length];
        double[] dead = new double[AgeBand.values().length];
        rates[CausesOfDeath.Cause.INFLUENZA.ordinal()][AgeBand.ADULT.ordinal()] = 1;
        dead[AgeBand.ADULT.ordinal()] = 3;
        FollowBench.fx(() -> { causes.book(month, rates, dead); return null; });
        b.frame.redraw();
        check("fixture: three die of the influenza in 1909, and it belongs to the year", causes.belonging(month).contains(CausesOfDeath.Cause.INFLUENZA)
                && causes.killers().get(0) == CausesOfDeath.Cause.INFLUENZA, causes.killers().toString());
        check("overview: the line names the cause that killed, and counts the table's causes", b.says(CausesOfDeath.Cause.INFLUENZA.label())
                && b.says(causes.belonging(month).size() + " causes in a table of"));
        b.wide();
        check("wide: the table lists it now", b.words().contains(CausesOfDeath.Cause.INFLUENZA.label()));
        b.frame.key(KeyCode.ESCAPE);

        // The books: the chart, then the statement's lines with no click.
        b.open(BOOKS);
        for (String line : List.of("Treatment fees", "Funeral fees", "Fees collected", "Wages", "Buildings", "Gross cost", "Fees back", "Net cost to the city")) {
            check("books: the statement says \"" + line + "\" with no click", b.words().contains(line));
        }
        check("...the chart is above the statement, and nothing hides behind \"details\"", b.pictures() > 0 && b.downPage("it costs") < b.downPage("Wages")
                && !b.says("details"));
        b.wide();
        check("books wide: the statement's lines are there too", b.words().contains("Gross cost") && b.words().contains("Net cost to the city") && !b.says("details"));
        b.frame.key(KeyCode.ESCAPE);

        // A full cemetery: every plot taken, then a quiet month with nobody buried, so no months of ground are counted.
        double plots = g.getBuildingManager().getCareCapacity(CareType.BURIAL);
        double left = Healthcare.plotsRemaining(plots, hc.getPlotsUsed());
        careMonth(hc, hc.getPayroll(), hc.getUpkeep(), none, null, left);
        careMonth(hc, hc.getPayroll(), hc.getUpkeep(), none, null, 0);
        boolean row = false;
        for (CityNeeds.Need n : needs()) if (n.kind() == CityNeeds.Kind.PLOTS) row = true;
        check("fixture: every plot is taken and nobody was buried this month, so NEEDS YOU counts no months of ground and lists no plots row",
                plots > 0 && Healthcare.plotsRemaining(plots, hc.getPlotsUsed()) < .5 && hc.getBurials() == 0 && !row);
        check("...the model's own step for no months of ground is red", CityNeeds.level(0, CityNeeds.PLOTS_YELLOW, CityNeeds.PLOTS_RED, false) == 2
                && PanelBench.groundFullTone().equals(bad));
        PanelBench.Card card = b.deathCard();
        check("the card: its ring is the ground's, empty, in the warning tone, and says the plots are full", b.groundFull() && card.ring().equals("full")
                && card.arc() == 0 && card.tone().equals(bad) && card.warns() && card.buys().equals("full")
                && card.buysWords().contains(PanelBench.groundFullWords()), card.toString());
        b.open(OVERVIEW);
        check("overview: the death care card says full in its ring, its words and the figures row, not the dead dealt with", java.util.Collections.frequency(b.words(), "full") >= 3 && b.says(PanelBench.groundFullWords()), String.valueOf(java.util.Collections.frequency(b.words(), "full")));
        check("...and the figures row's GROUND LEFT is full, in the warning tone", b.figureWords().contains("full") && b.figureStyle("full") != null && b.figureStyle("full").contains(bad));
        b.open(DEATH);
        check("death care: the ring, the figure and the notice say the ground is full", java.util.Collections.frequency(b.words(), "full") >= 3 && b.says(PanelBench.groundFullWords())
                && b.says("the ground is full") && b.figureStyle("full") != null && b.figureStyle("full").contains(bad));
        b.wide();
        check("death care wide: the ground's figure and notice say it too", b.words().contains("full") && b.says("the ground is full"));
        b.frame.key(KeyCode.ESCAPE);

        // Nothing spent and nothing back: one line, no chart.
        careMonth(hc, 0, 0, none, null, 0);
        check("fixture: Health spends nothing and takes nothing", hc.getGrossCost() <= 0 && hc.getFees() <= 0);
        b.open(BOOKS);
        check("books: nothing spent is ONE line, and no picture", java.util.Collections.frequency(b.words(), PanelBench.nothingSpent()) == 1
                && b.pictures() == 0 && !b.says("Gross cost") && !b.says("it costs"), b.words().toString());
        b.wide();
        check("books wide: the same one line, and no chart of costs", java.util.Collections.frequency(b.words(), PanelBench.nothingSpent()) == 1 && !b.says("it costs"));
        b.frame.key(KeyCode.ESCAPE);
    }

    static String first(List<String> lines, int n) {
        return String.join("; ", lines.subList(0, Math.min(n, lines.size())));
    }
}
