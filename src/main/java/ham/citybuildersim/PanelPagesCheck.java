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
 *   6. SERVICES > EDUCATION (slice A2): a city whose schools are all gone says "no school stands" in its first figure, in the
 *      bad tone, and in one line on the ladder and the books page, with no chart; "held up by" is said only while a stage is
 *      short and names it; the served ring of a school reads the model's served share; a course where nobody would come has
 *      no build button; the seat's price stands once on Professions; the books' lines are on the page with no click.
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
        if (holds("services")) {
            health();
            education();
        }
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

    /* ===== 6. Services > Education ===== */

    static final String E_OVERVIEW = "services-education-overview", E_LADDER = "services-education-basic-ladder",
            E_COLLEGE = "services-education-college", E_UNIVERSITY = "services-education-university",
            E_PROFESSIONS = "services-education-professions", E_BOOKS = "services-education-books";

    /** Every school of this kind (any, with null) the city can build, from the model's own list of buildings. */
    static List<BuildingsTemplate> schools(EducationType only) {
        List<BuildingsTemplate> out = new ArrayList<>();
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            EducationType teaches = t.getTeaches();
            if (teaches != null && teaches != EducationType.NONE && (only == null || teaches == only)) out.add(t);
        }
        return out;
    }

    /** Every school of this kind (any, with null) demolished by the model's own means (BuildingManager.retire), then a month, so the model measures what is left. */
    static void retire(EducationType only) throws Exception {
        BuildingManager bm = g.getBuildingManager();
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            FollowBench.fx(() -> {
                for (BuildingsTemplate t : schools(only)) {
                    long n = bm.getQuantity(t.getId());
                    if (n > 0) bm.retire(t, n);
                }
                return null;
            });
        } finally {
            System.setOut(real);
        }
        month();
        b.frame.redraw();
    }

    /** How many words on the page on show hold this part. */
    static long saying(String part) throws Exception {
        return b.words().stream().filter(w -> w.contains(part)).count();
    }

    /** The served share the model reads of a school, written as the page writes it. */
    static String served(EducationType t) throws Exception {
        return CityNeeds.servedPct(BuildAdvice.shown(g, BuildAdvice.Measure.school(t), needs()).share());
    }

    /** A school of this kind built on the spot (no construction), the treasury filled for it, quietly. */
    static void raise(EducationType kind, long quantity) throws Exception {
        BuildingsTemplate school = schools(kind).get(0);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            FollowBench.fx(() -> { g.setCashForTest(1e12); return g.buildStack(school, quantity, true); });
        } finally {
            System.setOut(real);
        }
    }

    static void education() throws Exception {
        out.println("--- 6. Services > Education ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        BuildingManager bm = g.getBuildingManager();
        Education ed = g.getEducation();
        String build = PanelBench.buildFor(), bad = Palette.BAD;
        EducationType[] stages = {EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH};
        EducationType[] pros = {EducationType.MEDICAL, EducationType.LAW, EducationType.BUSINESS, EducationType.ENGINEERING};

        // No school standing: every school the city has demolished by the model's own means, and a month for it to measure what is left.
        retire(null);
        check("fixture: no seat is built for any course, and the Alerts raise the schools",
                java.util.Arrays.stream(bm.getBuiltEducationPlaces()).sum() <= 0 && alertHolds(Alerts.Kind.SCHOOLS), "built " + java.util.Arrays.toString(bm.getBuiltEducationPlaces()));
        b.open(E_OVERVIEW);
        String served = CityNeeds.servedPct(ed.basicCoverage());
        check("no school: the first figure's note says \"" + PanelBench.noSchool() + "\", the ladder in the bad tone",
                b.figureWords().contains(PanelBench.noSchool()) && b.figureStyle(served) != null && b.figureStyle(served).contains(bad), b.figureWords().toString());
        check("...and it is the first thing on the page, above the ladder's rows", b.downPage(PanelBench.noSchool()) >= 0 && b.downPage(PanelBench.noSchool()) < b.downPage("THE BASIC LADDER"));
        check("...and no stage of the ladder is a ring of 0%", !b.says("taught 0"), b.words().toString());
        b.open(E_LADDER);
        check("ladder: no school is one line, with no bar of a stage", saying(b.noLadder()) == 1 && b.pictures() == 0 && !b.says("to teach") && !b.says("seats ·"), b.words().toString());
        b.wide();
        check("ladder wide: the same one line, no empty track, and the first figure says no school stands", saying(b.noLadder()) == 1 && !b.says("to teach") && b.says(PanelBench.noSchool()));
        b.frame.key(KeyCode.ESCAPE);
        b.open(E_BOOKS);
        check("books: no school and nothing spent is ONE line, and no picture", saying(PanelBench.noSchoolBooks()) == 1 && b.pictures() == 0
                && !b.says("Gross cost") && !b.says("they cost"), b.words().toString());
        b.wide();
        check("books wide: the same one line, and no chart of costs", saying(PanelBench.noSchoolBooks()) == 1 && !b.says("they cost") && !b.says("Gross cost"));
        b.frame.key(KeyCode.ESCAPE);

        // The three stages built, so every stage is served; no school above them, and a college would be full where a university would not.
        for (EducationType t : stages) raise(t, 1);
        month();
        month();
        b.frame.redraw();
        boolean wouldCollege = CityNeeds.wouldCome(g, EducationType.COLLEGE) >= .5, wouldUniversity = CityNeeds.wouldCome(g, EducationType.UNIVERSITY) >= .5;
        check("fixture: three stages stand and are all served, no college stands, a college would be full and a university would not",
                ed.basicCoverage() >= 1 && bm.getBuiltEducationPlaces()[EducationType.COLLEGE.ordinal()] <= 0 && wouldCollege && !wouldUniversity,
                String.format("coverage %.2f, college would come %.1f, university %.1f", ed.basicCoverage(),
                        CityNeeds.wouldCome(g, EducationType.COLLEGE), CityNeeds.wouldCome(g, EducationType.UNIVERSITY)));

        // "Held up by" is said only while a stage is short.
        b.open(E_OVERVIEW);
        check("overview: every stage is served, so no word says what holds the ladder up", b.figureWords().stream().noneMatch(w -> w.contains("held up by")) && !b.says("held up by"));
        for (EducationType t : stages) {
            check("overview: " + t.getLabel() + "'s ring says what the model serves (" + served(t) + ")", b.words().contains(served(t)));
        }
        int doors = 3, courses = 0;
        for (EducationType t : EducationType.values()) if (t.isAdult() && CityNeeds.wouldCome(g, t) >= .5) courses++;
        check("overview: a build button for each stage and each school somebody would come to (" + (doors + courses) + "), none where nobody would",
                java.util.Collections.frequency(b.buildButtons(), build) == doors + courses && b.says("nobody would come"), b.buildButtons().toString());
        b.open(E_LADDER);
        check("ladder: every stage is served, so it does not say it is held up", !b.says("held up by"));
        b.wide();
        check("ladder wide: nor does the wide page", !b.says("held up by") && !b.says("the narrowest stage"));
        b.frame.key(KeyCode.ESCAPE);

        // A course where nobody would come: the sentence first, and no build button beside "teaches nobody".
        b.open(E_COLLEGE);
        check("college: somebody would come, so it has its build button, and the seat's price is in the first card, above the sentence",
                java.util.Collections.frequency(b.buildButtons(), build) == 1 && b.downPage("a seat") >= 0 && b.downPage("a seat") < b.downPage("The city has not built one"),
                b.buildButtons() + " " + b.downPage("a seat") + " " + b.downPage("The city has not built one"));
        int collegeHeads = heads(E_COLLEGE);
        b.open(E_UNIVERSITY);
        check("university: nobody would come, so it says so first and has no build button",
                b.buildButtons().isEmpty() && b.downPage("would teach nobody") >= 0 && b.downPage("would teach nobody") < b.downPage("The city has not built one"),
                b.buildButtons() + " " + b.downPage("would teach nobody"));
        b.wide();
        check("university wide: no build button in the card, only the head's own (the college's card has its door beside it)", b.buildButtons().size() == 1 && b.says("would teach nobody") && collegeHeads == 2, b.buildButtons().toString());
        b.frame.key(KeyCode.ESCAPE);

        // The professions: the seat's price and what the gauges are stand once, and "not built" once to a school.
        String gauges = PanelBench.gaugesWords().substring(0, 40);
        b.open(E_PROFESSIONS);
        check("professions: the seat's price stands once", saying("a seat ") == 1, String.valueOf(saying("a seat ")));
        check("...and so does what the gauges are, and each of the four says it is not built once", saying(gauges) == 1
                && saying("not built") == pros.length && !b.says("The city has not built one"), saying(gauges) + " " + saying("not built"));
        b.wide();
        check("professions wide: the seat's price stands once, and what the gauges are", saying("a seat ") == 1 && saying(gauges) == 1, saying("a seat ") + " " + saying(gauges));
        check("...and each school says it is not built once, not again in a sentence", saying("not built") == pros.length && !b.says("The city has not built one"), String.valueOf(saying("not built")));
        b.frame.key(KeyCode.ESCAPE);

        // The books: the statement's lines are on the page with no click, the chart above them.
        b.open(E_BOOKS);
        for (String line : List.of("What tuition raises", "Billed in tuition", "Teachers", "Buildings", "Gross cost", "Tuition collected", "Net cost to the city", "Which schools the money goes on")) {
            check("books: the statement says \"" + line + "\" with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase(line)));
        }
        check("...the chart is above the statement, and nothing hides behind \"details\"", b.pictures() > 0 && b.downPage("they cost") < b.downPage("Gross cost") && !b.says("details"));
        b.wide();
        check("books wide: the statement's lines are there too", b.words().contains("Gross cost") && b.words().contains("Net cost to the city") && !b.says("details"));
        b.frame.key(KeyCode.ESCAPE);

        // A college built: its card is a ring row, and the ring says what the model serves.
        raise(EducationType.COLLEGE, 1);
        month();
        b.frame.redraw();
        String collegeRing = served(EducationType.COLLEGE);
        b.open(E_OVERVIEW);
        check("fixture: a college stands", bm.getBuiltEducationPlaces()[EducationType.COLLEGE.ordinal()] > 0);
        check("overview: the college's ring says what the model serves of it (" + collegeRing + "), and it is no longer a row of \"not built\"",
                b.words().contains(collegeRing) && saying("not built") == 5, b.words().toString());

        // One stage gone: the ladder is held up by it, and the strip and the ladder's heading say which.
        retire(EducationType.HIGH);
        check("fixture: the high schools are gone, and the narrowest stage is the high school, short",
                ed.basicCoverage() < 1 && ed.basicBottleneck() == EducationType.HIGH, ed.basicCoverage() + " " + ed.basicBottleneck());
        String held = "held up by " + EducationType.HIGH.getLabel().toLowerCase();
        b.open(E_OVERVIEW);
        check("overview: a stage is short, so the strip says what holds the ladder up, naming it", b.figureWords().stream().anyMatch(w -> w.contains(held)), b.figureWords().toString());
        b.open(E_LADDER);
        check("ladder: ...and so does the page's heading", b.says(held), b.words().toString());
        b.wide();
        check("ladder wide: ...and the wide page", b.says(held));
        b.frame.key(KeyCode.ESCAPE);
    }

    /** How many build buttons a page shows wide, in the head and in its cards; the page is left folded back to the panel. */
    static int heads(String page) throws Exception {
        b.frame.key(KeyCode.ESCAPE);
        b.open(page);
        b.wide();
        int n = b.buildButtons().size();
        b.frame.key(KeyCode.ESCAPE);
        return n;
    }

    /** Whether the Alerts model holds this kind of alert now. */
    static boolean alertHolds(Alerts.Kind kind) throws Exception {
        return FollowBench.fx(() -> {
            for (Alerts.Reading r : Alerts.measure(g)) if (r.kind() == kind && r.holds()) return true;
            return false;
        });
    }

    static String first(List<String> lines, int n) {
        return String.join("; ", lines.subList(0, Math.min(n, lines.size())));
    }
}
