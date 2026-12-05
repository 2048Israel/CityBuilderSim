package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.Money;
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
 *      page's words, red only while somebody lies unburied, and with the ovens near full both notices are said; the causes table lists exactly the causes the model says belong to the era (a death of one that does
 *      not belong brings it in); the books page shows its statement's lines with no click, the chart above them; and a
 *      system with nothing spent shows one line and no picture.
 *
 *   6. SERVICES > EDUCATION (slice A2): a city with only its founding schools (EDU2) never says no school stands, nor that a share of no
 *      cost came back; a city with no school at all says "no school stands" in its first figure, in the
 *      bad tone, and in one line on the ladder and the books page, with no chart; "held up by" is said only while a stage is
 *      short and names it; the served ring of a school reads the model's served share; a course where nobody would come has
 *      no build button; the seat's price stands once on Professions; the books' lines are on the page with no click.
 *
 *   7. SERVICES > UTILITIES (slice A3): the road is Infrastructure's - with the streets listed short the Utilities dot is the power's
 *      and water's own and no word of the road is on its pages; a dispatch that left load unserved is one story, the ring the smaller of
 *      the peak hour's share and the share delivered, never "enough" over it, the dispatch's head saying the same; the books' lines are
 *      on the page with no click, named the same in every town, with the sum of both and the $0 sales said.
 *
 *   8. SERVICES > SAFETY (slice A3): the crime figure is not green over Canada's rate, nor "caught, not held", nor the dot; no fraction
 *      of a person; no prison is one line and no chart; the police cost $0 only while the founding constabulary is said to be on shift;
 *      the forecast stands beside the officers' one Build button; many cells and few prisoners say the spare.
 *
 *   9. INFRASTRUCTURE > ROADS, TRANSIT, BOOKS (slice B1): FLOW's note in the first row says the share every business works at,
 *      in the road's tone, in both forms, and no small line under the headline says it again; the second strip is gone and the trips with
 *      nothing in them are one line; the works on site are the body's size; with no transit built the page is exactly one line and the one
 *      build button, no dial and no zeros, and the fare is there once a line is on site or stands; the net has one label with its sign in
 *      the figure, the statement's figures stand at the card's right, and no multiplier is drawn whatever the price level has drifted to; the
 *      Books page says the upkeep of the roads and the lines (the model's one bill, and under transit's net that its repairs are there), transit's
 *      costs and fares, the ports' dues and upkeep and their sum, every line on the page, and Services' books do not say the roads' upkeep.
 *
 *  10. INFRASTRUCTURE > FREIGHT, PORTS (slice B2): Freight's table lists the goods the city can move in its era (FreightView.inPlay: the
 *      town's jet fuel is not there), its heading clear above the first row, in both forms, with no word over word; the division strip is
 *      All, Haulage, Rail and the Ports page has none; no depot and no track are one line and the one build button, no chart of zeros; no sea
 *      terminal is one line, no bars, no berth rows, no table; a first terminal on site is listed with what is on site and no table, and a month's
 *      tonnes with no berth (the last one gone) are its kind's row and the table's; a terminal standing is calm with room, and at its room its kind's name and the
 *      word "full" are the warning's tone in both forms; a kind with no berth and no tonne is not listed; handling billed and dues are two
 *      figures with a label each.
 *
 *  11. PEOPLE (slice C1a): the figures are seven, with going short, orphans and no home beside the five, each the model's figure and its verdict
 *      (living here never red; going short's note short and its split in its tooltip; orphans' note the words of Household money's own row, its
 *      tooltip the voucher and the two constants the unhoused's sickness and mortality are; no home the unhoused sum), in both forms; no
 *      "Nobody feeds" anywhere; WHY PEOPLE COME says every figure of the model's bridge, the formula's chips 10 px or more wide; the four care rings are
 *      Services' own (the model's served figures) with one build button each; a full cemetery is the ground's warning tone with its alert; the
 *      panel's order is the figures, who lives here, this month, why people come, care, then the rest.
 *
 *      PEOPLE, the second half (slice C1b): every household shape of mosaic() is a row of the panel with its count and its whole short name, the
 *      strips a line each, the households' one Open wide and no door to Household money in the card's head; no shown word of either form ends in an
 *      ellipsis, and every shape's name fits two lines at the narrowest tile; "1 flatshare" is never "1 flatshares"; the five outside tiles are rows
 *      whose words are body size; the pool's small lines and the minimum wage's are body size in the panel; the work's five figures are the page's
 *      figures row, every rung of the skill ladder is in the panel with the model's open and queue figures and its chips on its line, and the
 *      work's three tables are one Open wide; wide, the three "details" links stand on one line while all are shut.
 *
 *  12. PEOPLE > HOUSEHOLD MONEY (slice C2a): the figures are five, with without enough (the kinds of working household that end the month in the red, "14 of 40", bad
 *      when any) after income per resident, each the model's, going short's note People's and its tooltip the split in full, in both forms; the verdict is one
 *      sentence under 170 characters with no list of kinds, its chip a label's and its figure the hunger share's; every kind going hungry or on savings is named with its count
 *      (a fold in Wide, two or three across, a row of the retired or the outside in the panel); a pay tier nobody earns in has no column and no row and is named once; every
 *      tier with earners is a row in the panel with the model's wage, kinds short and what its households keep; the retired and the outside are rows each with their count and
 *      month, clickable to their books; a cell opened (a family's, the common one, a retired and two outside) draws its books in both forms with the statement's lines from the
 *      model and nothing out of the panel, the grid's cells and the panel's rows 10 px or more; with none open the panel says where the books will stand and Wide shows
 *      the most common household's, said so, with openCell empty, and a cell whose households have gone is none open in the first draw as in the next; the head is People then Household money with no arrows; and at the highest taxes the figure turns bad and
 *      the verdict says how many kinds are in the red.
 *
 *      HOUSEHOLD MONEY, the lower half (slice C2b): every kind in WHO GOES SHORT is a row with its name, the baskets it got and its voucher, a line
 *      each when all got the same share (said once), the hunger card and its key 10 px or more; the city's month has the model's eighteen lines, the
 *      month's net first in the panel, no line of $0 in the panel and the lines of nothing named once in one line (the month's, and the estates' own), the
 *      chart behind one Open wide; in Wide the chart has no step of $0, those named in one line under it, the statement behind details whole, the zeros too;
 *      WHAT THEY HAVE PUT BY is four figures (saved, owed, dividends, cars) with their notes, one row in the panel, the chips a line each; HOUSEHOLD DEBT's
 *      filters work in both forms (a tier, a stage, per adult, the yearly survey), the three figures after each the model's, the table by kind one Open
 *      wide in the panel and behind details in Wide; every word of the lower half 10 px or more, in the panel inside it.
 *
 *  13. THE LAND OFFICE (slice D1): in the panel the page has no hero map (the canvas stays on the ground beside it), the figures row holds the city's size, the ground free,
 *      the offers on the market and what pays - the model's figures; every side is a tab, every offer that is not mostly sea has its price on its row, the mostly sea ones are
 *      one line, a side with no dry ground says so in words and no cell is a dash; an offer the city cannot pay says "short" by the funding page's figure, and a price is red only
 *      with that said; a click on an offer on the map picks it in the panel (its side, its row), a click on the city's own ground picks none; Wide has the hero and Esc folds
 *      it back; "Pick on the map" lays the map's tools, whose Esc comes back to the panel; and with no ground free the alarm is the sentence above everything, naming who
 *      waits when the model says any does. The offer under the pointer's row is lit on the map and no offer is once the office is off the
 *      screen; the wide table's price column holds its longest "short" under the vault's toggle.
 *
 *  14. OTHER CITIES: every page of the four tabs, in the panel and wide, in the 1900 city and in a city of millions (the young town's
 *      buildings and people TIMES over): section 2's fit and section 3's one build wording, where the words are another era's and the figures long.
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
        fresh();
        out.printf("the playtest's young town at month %d, %d people%n", g.getMonth(), (long) g.getCohorts().total());
        walk();
        if (holds("services")) {
            fresh();
            health();
            fresh();
            education();
            fresh();
            utilities();
            fresh();
            safety();
        }
        if (holds("infrastructure")) {
            fresh();
            infrastructure();
            fresh();
            freightAndPorts();
        }
        if (holds("people")) {
            fresh();
            people();
            fresh();
            household();
        }
        if (holds("land")) {
            fresh();
            land();
        }
        otherCities();
    }

    /** The playtest's young town in a window of its own: each part of the check has its fixtures on a city no other part has moved. */
    static void fresh() throws Exception { fresh(files -> LongPlaytest.probeTodayCity(files, null)); }

    /** ...or another city, founded on the scratch folder it is given. */
    static void fresh(java.util.function.Function<GameFiles, Game> founded) throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = GameFiles.scratch("panelpagescheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            g = ham.citybuildersim.ui.FollowBench.fx(() -> founded.apply(files));
            b = new PanelBench(g);
        } finally {
            System.setOut(real);
        }
    }

    /** The pages whose slice is not done, which open wide and have no panel form yet (Frame.NARROW): the walk leaves them out until it is. */
    static final java.util.Set<String> NOT_YET = java.util.Set.of();

    /** A page this run walks: all of a tab's, or those whose name starts with a -Dpanel.pages prefix (a slice's own run). */
    static boolean wanted(String page) {
        if (NOT_YET.contains(page)) return false;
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
                // What the fit is worth: words held to the width of a letter are a fault to the bench, so a page with no fault is one whose words are whole.
                b.open(pages.get(0));
                check(pages.get(0) + ": words held to a letter's width are seen as cut", b.faultsNarrowed().stream().anyMatch(x -> x.startsWith("cut")), b.faultsNarrowed().toString());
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

    /* ===== 14. the same pages in other cities ===== */

    /** The people a city of millions has at the least. */
    static final double MILLIONS = 1e6;

    /** The multiple of the young town the big one is: its people in the millions and its money with them. */
    static final int TIMES = 10_000;

    /** How many of each of the city's own buildings it has besides. */
    static final int EACH = 400;

    /** Every page of the tabs, in the panel and wide: its words whole, inside it and readable, its build buttons one wording. */
    static void fits(String city) throws Exception {
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        for (String tab : tabs()) {
            out.println("--- 14. " + tab + " in " + city + " ---");
            for (String page : b.pages(tab)) {
                if (!wanted(page)) continue;
                b.open(page);
                held(city + ", " + page);
                build(city + ", " + page);
                b.wide();
                held(city + ", " + page + " wide");
                b.frame.key(KeyCode.ESCAPE);
            }
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    /** The 1900 city, with its era's causes and goods; and a city of millions, the young town's buildings and people TIMES over and EACH of every building of care, school, safety, road, line and port, with the long figures of one. */
    static void otherCities() throws Exception {
        fresh(files -> LongPlaytest.probeCity(files, null));
        check("fixture: the city is founded the 1900 way", g.foundedUnfitted());
        fits("the 1900 city");
        fresh();
        FollowBench.fx(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (TIMES - 1), true);
            for (BuildingsTemplate t : bm.getTemplates()) {
                if (t.getCare() != CareType.NONE || t.getTeaches() != EducationType.NONE || t.getSafety() != SafetyType.NONE
                        || t.getCategory() == BuildingType.INFRASTRUCTURE || t.getCategory() == BuildingType.PORTS) bm.addStack(t, EACH, true);
            }
            PopulationCohorts people = g.getCohorts();
            double[] saved = people.toSaveArray();
            for (int i = 0; i < saved.length; i++) saved[i] *= TIMES;
            people.restore(PopulationCohorts.saveBands(), saved);
            return null;
        });
        month();
        month();
        check("fixture: the city has millions of people (" + Money.people(g.getCohorts().total()) + ") and its treasury " + Money.money(g.getCash()), g.getCohorts().total() >= MILLIONS);
        fits("a city of millions");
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

    /** A building of these stands in the town. */
    static boolean standing(java.util.function.Predicate<BuildingsTemplate> which) {
        for (BuildingsStacks stack : g.getBuildingManager().getStacksView()) if (stack.getQuantity() > 0 && which.test(stack.getBuilding())) return true;
        return false;
    }

    /** The page on show says this in some words, whatever their case (an alert's head is in capitals). */
    static boolean saysAny(String part) throws Exception {
        for (String w : b.words()) if (w.toLowerCase().contains(part)) return true;
        return false;
    }

    /** The dead of the fixtures' months under a full ground. */
    static final double DEAD = 9;

    /** A month's dead under a ground with no plot free, with ovens this share of whose room they are (2: half of them have none). */
    static void ovens(Healthcare hc, double share) throws Exception {
        double plots = g.getBuildingManager().getCareCapacity(CareType.BURIAL);
        FollowBench.fx(() -> {
            hc.advanceMonth(hc.getPayroll(), hc.getUpkeep(), new double[CareType.values().length], null, DEAD, 1, plots, DEAD / share);
            return null;
        });
        b.frame.redraw();
    }

    /** The unburied taken by ovens enough for all of them, then a month with nobody dead: the ground full and quiet. */
    static void quietGround(Healthcare hc) throws Exception {
        for (int m = 0; m < 12 && hc.getUnburied() > 0; m++) ovens(hc, .1);
        careMonth(hc, hc.getPayroll(), hc.getUpkeep(), new double[CareType.values().length], null, 0);
    }

    static void health() throws Exception {
        out.println("--- 5. Services > Health ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        Healthcare hc = g.getHealthcare();
        CausesOfDeath causes = g.getCausesOfDeath();
        int cares = CareType.values().length;
        double[] none = new double[cares], able = new double[cares];
        java.util.Arrays.fill(able, 1);
        String bad = Palette.BAD, warn = Palette.WARN;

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
        String turned = Money.people(hc.getPricedOut(CareType.CHILDCARE)) + " of them priced out";
        check("...and the funnel's short line says how many the fee turned away (" + turned + "), not that many places", saying(turned) == 1
                && b.words().stream().noneMatch(w -> w.startsWith("short by ") && w.endsWith(" places")), b.words().toString());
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
        // MED2 review, P2: the notes follow the model - TB's sick while its 1900 excess can kill, and no "down" note in 1909
        check("wide: the TB sick show while TB kills above today's level, and the diseases of 1900 are not down",
                CausesOfDeath.killsAboveToday(CausesOfDeath.Cause.TB, month) && b.says("Sick of TB a year or more")
                        && !causes.diseasesOf1900Down(month) && !b.says(PanelBench.diseasesGone()));
        b.frame.key(KeyCode.ESCAPE);
        int late = month + 12 * (2100 - CityCalendar.yearOf(month));
        // MED2: today's causes, and the pneumonia, TB and children's diarrhoea of today, are named in the base in every year, so they always belong.
        List<CausesOfDeath.Cause> named = new java.util.ArrayList<>();
        for (CausesOfDeath.Cause c : CausesOfDeath.Cause.values()) if (CausesOfDeath.namedToday(c)) named.add(c);
        check("the rule: at 2100, with nobody dead of them, only the causes named today belong", new CausesOfDeath().belonging(late).equals(named)
                && !CausesOfDeath.canKill(CausesOfDeath.Cause.TYPHOID, late) && CausesOfDeath.canKill(CausesOfDeath.Cause.TYPHOID, month), named.toString());
        double[][] rates = new double[CausesOfDeath.Cause.values().length][AgeBand.values().length];
        double[] dead = new double[AgeBand.values().length];
        rates[CausesOfDeath.Cause.INFLUENZA.ordinal()][AgeBand.ADULT.ordinal()] = 1;
        // MED2: more than any cause's year, so the influenza is the first killer whatever the base named this year
        double most = 0;
        for (CausesOfDeath.Cause c : CausesOfDeath.Cause.values()) most = Math.max(most, causes.getYearDeaths(c));
        dead[AgeBand.ADULT.ordinal()] = 3 + Math.ceil(most);
        FollowBench.fx(() -> { causes.book(month, rates, dead); return null; });
        b.frame.redraw();
        check("fixture: three or more die of the influenza in 1909, more than of any cause this year, and it belongs to the year", causes.belonging(month).contains(CausesOfDeath.Cause.INFLUENZA)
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
        check("...and all of the dead are dealt with, so the ground's colour is the warning's, not red", hc.getDeathCareRatio() == 1 && b.groundFullTone().equals(warn), b.groundFullTone());
        PanelBench.Card card = b.deathCard();
        check("the card: its ring is the dead dealt with, whole, says full in the warning tone, and the words say every plot is taken", b.groundFull() && deathRingFull(card)
                && card.tone().equals(warn) && card.buys().equals("full") && card.buysWords().contains(PanelBench.groundFullWords()), card.toString());
        b.open(OVERVIEW);
        check("overview: the death care card says full in its ring, its words and the figures row, not the dead dealt with", java.util.Collections.frequency(b.words(), "full") >= 3 && b.says(PanelBench.groundFullWords()), String.valueOf(java.util.Collections.frequency(b.words(), "full")));
        check("...and the figures row's GROUND LEFT is full, in the warning tone", b.figureWords().contains("full") && b.figureStyle("full") != null && b.figureStyle("full").contains(warn));
        b.open(DEATH);
        check("death care: the ring, the figure and the notice say the ground is full", java.util.Collections.frequency(b.words(), "full") >= 3 && b.says(PanelBench.groundFullWords())
                && b.says("the ground is full") && b.figureStyle("full") != null && b.figureStyle("full").contains(warn));
        b.wide();
        check("death care wide: the ground's figure and notice say it too", b.words().contains("full") && b.says("the ground is full"));
        b.frame.key(KeyCode.ESCAPE);

        // ...and the ovens near full under it: both words, the ground's and the ovens', on every page that has the notices.
        ovens(hc, Healthcare.STRAINED);
        check("fixture: the ground is full and the ovens take all of the dead at " + Math.round(hc.getCremationUtilisation() * 100) + "%", b.groundFull() && hc.isStrained() && hc.getDeathCareRatio() == 1);
        for (String page : List.of(OVERVIEW, DEATH, "people")) {
            b.open(page);
            for (boolean wide : new boolean[] {false, true}) {
                if (wide) b.wide();
                check(page + (wide ? " wide" : "") + ": a full ground with the ovens at 90% says both, the ground is full and death care is filling up",
                        saysAny("the ground is full") && saysAny("death care is filling up"), b.words().toString());
                held(page + (wide ? " wide" : "") + " with a full ground and the ovens near full");
                if (wide) b.frame.key(KeyCode.ESCAPE);
            }
        }
        // ...and past full: somebody lies unburied, and the same ground is red.
        ovens(hc, 2);
        check("fixture: half of the dead have no oven and no plot", b.groundFull() && hc.getDeathCareRatio() < 1 && hc.getUnburied() > 0, String.valueOf(hc.getDeathCareRatio()));
        card = b.deathCard();
        check("...the ground's colour is red while not all of the dead are dealt with, and so is the card's ring, the share dealt with", b.groundFullTone().equals(bad) && card.tone().equals(bad)
                && Math.abs(card.arc() - hc.getDeathCareRatio()) < 1e-9 && !card.ring().equals("full") && card.warns(), card.toString());
        quietGround(hc);

        // Nothing spent and nothing back: one line, no chart.
        careMonth(hc, 0, 0, none, null, 0);
        check("fixture: Health spends nothing and takes nothing", hc.getGrossCost() <= 0 && hc.getFees() <= 0);
        b.open(BOOKS);
        // ...said as it is: that no care building stands while none does, and that the month cost nothing once one does.
        for (boolean built : new boolean[] {false, true}) {
            if (built) {
                for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                    if (t.getCare() == CareType.GENERAL) { stand(t, 1); break; }
                }
                careMonth(hc, 0, 0, none, null, 0);
            }
            check("fixture: " + (built ? "a care building stands" : "no care building stands") + " and nothing is spent", standing(t -> t.getCare() != CareType.NONE) == built && hc.getGrossCost() <= 0);
            String line = built ? PanelBench.nothingSpent() : PanelBench.noCareBooks(), other = built ? PanelBench.noCareBooks() : PanelBench.nothingSpent();
            b.open(BOOKS);
            check("books: nothing spent is ONE line (\"" + line + "\"), and no picture", java.util.Collections.frequency(b.words(), line) == 1 && !b.says(other)
                    && b.pictures() == 0 && !b.says("Gross cost") && !b.says("it costs"), b.words().toString());
            b.wide();
            check("books wide: the same one line, and no chart of costs", java.util.Collections.frequency(b.words(), line) == 1 && !b.says("it costs"));
            b.frame.key(KeyCode.ESCAPE);
        }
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

        // The founding schools alone (EDU2): every school the city built demolished by the model's own means, and a month for it to measure what is left.
        retire(null);
        double founded = 0;
        for (EducationType t : EducationType.values()) founded += bm.foundingPlaces(t);
        check("fixture: the founding schools' places are all there are, and they cost the city nothing",
                founded > 0 && java.util.Arrays.stream(bm.getBuiltEducationPlaces()).sum() == founded && ed.getGrossCost() <= 0, founded + ", cost " + ed.getGrossCost());
        b.open(E_OVERVIEW);
        check("founding schools: no word says that no school stands, and each stage is a row with who it teaches",
                !b.figureWords().contains(PanelBench.noSchool()) && !b.says("no school stands") && saying("taught ") == stages.length, b.words().toString());
        check("...and the bill's figure, tuition on schools that cost nothing, is never a share come back", ed.getFees() > 0 && !b.says("back in tuition"), b.figureWords().toString());
        b.open(E_BOOKS);
        check("founding schools: the books never say that no school stands, nor that a share of no cost came back, and say what those schools cost the city",
                !b.says("school stands;") && !b.says("comes back in tuition") && b.says("the founding schools cost it nothing"), b.words().toString());
        b.wide();
        check("...nor wide", !b.says("school stands;") && !b.says("comes back in tuition") && b.says("the founding schools cost it nothing"), b.words().toString());
        b.frame.key(KeyCode.ESCAPE);

        // No school standing: a city with no founding school and nobody in class (the save from before both: Education.restore()'s short shape).
        FollowBench.fx(() -> {
            bm.setFoundingSchools(FoundingSchools.NONE);
            ed.restore(java.util.Arrays.copyOf(ed.getState(), ed.getEverGraduated().length + 1));
            return null;
        });
        month();
        b.frame.redraw();
        check("fixture: no seat is built for any course, nobody is in class, and the Alerts raise the schools",
                java.util.Arrays.stream(bm.getBuiltEducationPlaces()).sum() <= 0 && java.util.Arrays.stream(ed.getStudying()).sum() <= 0
                && alertHolds(Alerts.Kind.SCHOOLS), "built " + java.util.Arrays.toString(bm.getBuiltEducationPlaces()));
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
        // ...and the founding schools before a month has billed anybody at them: nothing spent and nothing billed is one line, and it is true of them.
        bm.setFoundingSchools(FoundingSchools.TODAY);
        b.frame.redraw();
        check("books: the founding schools with nothing billed yet are ONE line that says what they cost, not that no school stands",
                saying(PanelBench.foundingBooks()) == 1 && saying(PanelBench.noSchoolBooks()) == 0 && b.pictures() == 0, b.words().toString());
        bm.setFoundingSchools(FoundingSchools.NONE);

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
        check("ladder wide: ...and its table marks no stage, the narrowest neither (amber whatever it served, until UX17)", ladderTone(ed.basicBottleneck()).contains(Palette.TEXT_BODY),
                ladderTone(ed.basicBottleneck()));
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
        CityNeeds.Served stageMet = CityNeeds.verdict(CityNeeds.Kind.BASIC_SCHOOLS, CareType.NONE, ed.getCoverage(ed.basicBottleneck()));
        check("ladder wide: ...and its table has the narrowest stage in its verdict's colour, the schools' circle's (" + stageMet + ")", stageMet.level() == 2
                && ladderTone(ed.basicBottleneck()).contains(toneOf(stageMet.level())) && rowOf(CityNeeds.Kind.BASIC_SCHOOLS).verdictLevel() == stageMet.level(), ladderTone(ed.basicBottleneck()));
        b.frame.key(KeyCode.ESCAPE);
    }

    /* ===== 7. Services > Utilities ===== */

    static final String U_OVERVIEW = "services-utilities-overview", U_BOOKS = "services-utilities-books";

    /** A building of the catalogue stood on the spot by the model's own means (BuildingManager.addStack, no construction), finished, and the page redrawn. */
    static void stand(BuildingsTemplate t, long quantity) throws Exception {
        FollowBench.fx(() -> { g.getBuildingManager().addStack(t, quantity, true); return null; });
        b.frame.redraw();
    }

    /**
     * A month of the model's own crime (Crime.advanceMonth), struck for a town of this many people with this share more of its adults
     * out of work past their EI than Canada's, no cells, the officers the buildings give: the condition caused, not a number set.
     */
    static void crimeMonth(double population, double cover) throws Exception {
        double adults = population * .7;
        Crime.Causes k = Crime.Causes.canadaLike(adults);
        double officers = cover < 0 ? g.getBuildingManager().getStaffedSafetyCapacity(SafetyType.POLICE, g.getPopulationManager().getJobFillRate())
                : cover * population * Crime.FULL_OFFICERS_PER_100K / 100_000;
        FollowBench.fx(() -> { g.getCrime().advanceMonth(k, population, officers, 0, 0, .8); return null; });
        b.frame.redraw();
    }

    /** The page on show says nothing of the road: no word of it, in the panel and wide. */
    static boolean noRoad() throws Exception {
        for (String w : b.words()) if (w.contains("Roads") || w.contains("The road") || w.contains("roads' upkeep") || w.equals("ROADS")) return false;
        return b.figureWords().stream().noneMatch(w -> w.equals("ROADS"));
    }

    /** NEEDS YOU's row of a kind (null: none this month). */
    static CityNeeds.Need rowOf(CityNeeds.Kind kind) throws Exception {
        for (CityNeeds.Need n : needs()) if (n.kind() == kind) return n;
        return null;
    }

    /** The style of a stage's name in the wide ladder page's table, which a fold holds: opened for the reading and shut again. */
    static String ladderTone(EducationType stage) throws Exception {
        String fold = "the ladder as a table, and the diplomas since the founding";
        b.pressRow("details ▸  " + fold);
        List<String> styles = b.stylesOf(stage.getLabel());
        b.pressRow("details ▾  " + fold);
        return styles.isEmpty() ? "none" : styles.get(styles.size() - 1);
    }

    /** The one verdict's colour on a page: Build's, the sidebar's and the alert's (UX17). */
    static String toneOf(int level) { return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.GOOD; }

    static void utilities() throws Exception {
        out.println("--- 7. Services > Utilities ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        UtilitiesHandler uh = g.getServicesManager().getUtilitiesHandler();

        // The streets' need is listed short by NEEDS YOU, and it opens Infrastructure: it does not light Utilities' dot.
        CityNeeds.Need streets = null;
        for (CityNeeds.Need n : needs()) if (n.kind() == CityNeeds.Kind.ROADS && n.verdictLevel() > 0) streets = n;
        CityNeeds.Need own = CityNeeds.least(needs(), n -> n.go() == CityNeeds.Go.UTILITIES);
        int ownLevel = own == null ? 0 : own.verdictLevel();
        check("a month's unserved energy is never a red 0: under half a MWh it is its kWh", PanelBench.energy(320).equals("320 kWh") && PanelBench.energy(0).equals("0 MWh")
                && PanelBench.energy(1_600).equals("2 MWh"), PanelBench.energy(320) + " " + PanelBench.energy(0) + " " + PanelBench.energy(1_600));
        check("fixture: NEEDS YOU lists the streets short, a need that is not the utilities' own", streets != null && streets.go() == CityNeeds.Go.ROADS, String.valueOf(streets));
        check("the Utilities dot is its power's and water's own level (" + ownLevel + "), whatever the streets read (" + (streets == null ? "-" : streets.verdictLevel()) + ")",
                b.areaLevel("Utilities") == ownLevel, String.valueOf(b.areaLevel("Utilities")));
        check("...and its four figures are the power, the water, what the grid left unserved and what they earn: no road", b.kpis("Utilities").stream().map(f -> f.label()).toList()
                .equals(List.of("POWER", "WATER", "UNSERVED", "THEY EARN")), String.valueOf(b.kpis("Utilities")));
        for (String page : List.of(U_OVERVIEW, U_BOOKS)) {
            b.open(page);
            check(page + ": no word of the road, in the panel", noRoad(), b.words().toString());
            b.wide();
            check(page + " wide: nor on the wide page", noRoad());
            b.frame.key(KeyCode.ESCAPE);
        }

        // The books: every line on the page with no click; the names do not change between towns; the sum of both; the $0 sales said.
        b.open(U_BOOKS);
        for (String line : List.of("Electric power", "Sales", "Wages", "Net income", "Both together", "Staff turnout")) {
            check("books: the statement says \"" + line + "\" with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase(line)));
        }
        check("books: the bars are named the same in every town (water: costs, never water: wages), and the sum of both is written", b.says("water: costs") && !b.says("water: wages")
                && b.says("both together, a month") && !b.says("details"), b.words().toString());
        boolean unsold = uh.getElectricityRevenue() == 0 && uh.getBilledElectricityDraw() > 0;
        check("books: power that bills load and sells nothing says why (" + unsold + ")", b.says("cleared at $0") == (unsold && uh.getPricePerWatt() <= 0), b.words().toString());
        b.wide();
        check("books wide: the same lines, the sum of both, and no roads' upkeep", b.words().contains("Net income") && b.says("both together, a month") && noRoad());
        b.frame.key(KeyCode.ESCAPE);

        // The dispatch left load unserved: the book says so (its own fields), and the card, the figure and the dispatch's head tell one story.
        UtilitiesHandler.Book book = uh.getStruckBook();
        for (int s = 0; s < book.unserved.length; s++) book.unserved[s] = Math.max(1000, book.load[s]) * .6;
        book.askedKwh = Math.max(book.askedKwh, 100_000);
        book.servedKwh = book.askedKwh * .4;
        uh.energyRatio = .4;
        b.frame.redraw();
        CityNeeds.Need powerRow = null;
        for (CityNeeds.Need n : needs()) if (n.kind() == CityNeeds.Kind.POWER) powerRow = n;
        check("fixture: the dispatch left load unserved, and the month delivered " + CityNeeds.servedPct(uh.getEnergyRatio()) + " of what was asked",
                uh.getUnservedKwh() > 0 && uh.getEnergyRatio() < 1 && powerRow != null);
        // UX17: the row's own verdict is that smaller share, which the sidebar's circle and the alert's mark read with the page; the peak is its pair's.
        double peak = CityNeeds.servedShare(powerRow.a(), powerRow.b()), ring = Math.min(peak, uh.getEnergyRatio());
        PanelBench.Power p = b.power();
        check("fixture: the peak hour's share is another than the month's", Math.abs(peak - uh.getEnergyRatio()) > .05, peak + " " + uh.getEnergyRatio());
        check("the POWER row's verdict is the smaller of the two, red under half of it, and the Utilities page's ring, dot and the sidebar's circle are its colour (" + powerRow.met() + ")",
                Math.abs(powerRow.met().share() - ring) < 1e-9 && powerRow.verdictLevel() == 2
                        && p.tone().equals(Palette.BAD) && b.areaLevel("Utilities") == 2 && p.figure().equals(powerRow.met().figure())
                        && CityNeeds.ring(CityNeeds.Circle.POWER, powerRow, CityNeeds.PLAIN).met().equals(powerRow.met()), p + " dot " + b.areaLevel("Utilities"));
        check("the ring is the smaller of the peak hour's share and the share delivered (" + CityNeeds.servedPct(ring) + ")", p.left() && p.figure().equals(CityNeeds.servedPct(ring)), p.toString());
        check("...its words never say \"enough\", and name the share delivered once", !p.words().contains("enough") && !p.note().contains("enough")
                && p.words().contains(CityNeeds.servedPct(uh.getEnergyRatio()) + " of the month's load delivered") && !p.tone().equals(Palette.GOOD), p.toString());
        check("the Utilities dot says it too", b.areaLevel("Utilities") > 0 && b.areaLevel("Utilities") >= ownLevel);
        b.open(U_OVERVIEW);
        check("overview: the first figure is that ring, its note is the story's, and the unserved figure is red",
                b.figureWords().contains(p.figure()) && b.figureWords().contains(p.note()) && b.figureStyle(p.figure()) != null && !b.figureStyle(p.figure()).contains(Palette.GOOD)
                        && b.figureWords().stream().noneMatch(w -> w.equals("served, enough at the peak hour")), b.figureWords().toString());
        check("...and the dispatch's head says how much of the load asked was delivered, as the card does", b.says("of the load asked at the grid was delivered") && saying(p.words()) >= 1, b.words().toString());
        b.wide();
        check("overview wide: the same story - the head, the card's words, no \"enough\" over the power", b.says("of the load asked at the grid was delivered") && saying(p.words()) >= 1);
        b.frame.key(KeyCode.ESCAPE);
    }

    /* ===== 8. Services > Safety ===== */

    static final String S_OVERVIEW = "services-safety-overview", S_POLICE = "services-safety-police", S_PRISONS = "services-safety-prisons",
            S_BOOKS = "services-safety-books";

    /** A page's words with a fraction of a person in them ("15.7 caught"). */
    static boolean fractions() throws Exception {
        for (String w : b.words()) if (w.matches("(?s).*\\d\\.\\d+ (caught|killed|sent down|released|in prison).*")) return true;
        return false;
    }

    static void safety() throws Exception {
        out.println("--- 8. Services > Safety ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        Crime crime = g.getCrime();
        BuildingManager bm = g.getBuildingManager();
        String bad = Palette.BAD, warn = Palette.WARN, good = Palette.GOOD;

        // A town of 20,000 with fewer police than full cover, until the crime stands above Canada's rate.
        for (double cover = 1; cover > 0; cover -= .1) {
            crimeMonth(20_000, cover);
            if (crime.getRateVsCanada() > 1.1) break;
        }
        double vs = crime.getRateVsCanada();
        check("fixture: the crime is above Canada's rate and under the step the Alerts raise it red at", vs > CityNeeds.CRIME_BENCHMARK && vs < CityNeeds.CRIME_RED, String.valueOf(vs));
        PanelBench.Fig crimeFigure = b.kpis("Safety").get(0), prison = b.kpis("Safety").get(2);
        check("the crime figure is not green over Canada's rate: it is the warning tone, from the model's own comparison (level " + CityNeeds.crimeLevel(vs) + ")",
                crimeFigure.label().equals("CRIME") && crimeFigure.tone().equals(warn) && !crimeFigure.tone().equals(good), crimeFigure.toString());
        int held = CityNeeds.notHeldLevel(crime.getNotHeld());
        check("fixture: somebody was caught and not held, to the whole person (" + crime.getNotHeld() + ")", held > 0);
        check("caught and not held is the warning tone, and the Safety dot is not green for it", prison.tone().equals(held >= 2 ? bad : warn)
                && b.areaLevel("Safety") >= Math.max(held, CityNeeds.crimeLevel(vs)), prison.toString());
        // UX17: the page's figures, its dot and the sidebar's circle are the rows' one verdict, between Canada's rate and the list's line too.
        CityNeeds.Need crimeRow = rowOf(CityNeeds.Kind.CRIME), cellsRow = rowOf(CityNeeds.Kind.CELLS), safetyRow = CityNeeds.least(needs(), n -> n.go() == CityNeeds.Go.SAFETY);
        check("the page's crime and cells are the rows' verdicts (" + crimeRow.verdictLevel() + ", " + cellsRow.verdictLevel() + "; listed at " + crimeRow.level() + ", " + cellsRow.level()
                        + "), and the Safety dot and the sidebar's circle the worse of them", crimeFigure.tone().equals(toneOf(crimeRow.verdictLevel())) && prison.tone().equals(toneOf(cellsRow.verdictLevel()))
                && b.areaLevel("Safety") == safetyRow.verdictLevel() && CityNeeds.ring(CityNeeds.Circle.SAFETY, safetyRow, CityNeeds.PLAIN).met().level() == b.areaLevel("Safety"),
                crimeFigure + " " + prison + " dot " + b.areaLevel("Safety") + " circle " + safetyRow.met());
        b.open(S_OVERVIEW);
        PanelBench.Ring ours = b.buildRing(BuildAdvice.Measure.of(BuildAdvice.Kind.POLICE)), drawn = b.ringOf("Police");
        check("overview: the Police ring is one reading, Build's own: its figure, its arc and its colour (" + ours + ")", drawn != null && drawn.figure().equals(ours.figure())
                && Math.abs(drawn.arc() - ours.arc()) < 1e-6 && drawn.tone().equalsIgnoreCase(ours.tone()), drawn + " for " + ours);
        check("overview: the figure on the page is in that tone", b.figureStyle(crimeFigure.value()) != null && b.figureStyle(crimeFigure.value()).contains(warn), String.valueOf(b.figureStyle(crimeFigure.value())));
        boolean zero = false;
        for (Crime.Cause c : Crime.Cause.values()) if (crime.getCrimes(c) <= 0) zero = true;
        check("...no fraction of a person on the page, and the reasons at nothing (" + zero + ") are said in one line, not greyed in the key",
                !fractions() && b.says("none: ") == zero, b.words().toString());
        // One reading of the officers: the month's, which the cover is of, not today's staffing beside last month's cover.
        double staffed = bm.getStaffedSafetyCapacity(SafetyType.POLICE, g.getPopulationManager().getJobFillRate());
        String shift = Money.people(crime.getOfficers());
        check("fixture: the officers of the month's crime (" + shift + ") are not today's staffing (" + Money.people(staffed) + ")", !shift.equals(Money.people(staffed)));
        for (String where : List.of(S_OVERVIEW, S_POLICE)) {
            b.open(where);
            check("the officers on shift are the month's " + shift + " in the figures and on " + where + ", nowhere another number",
                    b.figureWords().contains(shift + " officers on shift") && saying(shift + " on shift") >= 1
                    && b.words().stream().filter(w -> w.contains(" on shift")).allMatch(w -> w.contains(shift + " on shift") || w.contains(shift + " officers on shift")
                            || w.contains("founding")), b.words().stream().filter(w -> w.contains("on shift")).toList().toString());
        }
        crimeMonth(20_000, -1);   // the officers the buildings give, as they are: the town's own constabulary

        // No prison stands: one line, no empty track, no chart; and the police cost nothing while the founding constabulary is on shift.
        check("fixture: no prison stands", b.noPrison() && bm.getSafetyCapacity(SafetyType.PRISON) <= 0);
        b.open(S_PRISONS);
        check("prisons: no prison is exactly ONE line (\"" + b.noPrisonWords() + "\"), and no picture on the page", saying(b.noPrisonWords()) == 1 && b.pictures() == 0 && !fractions()
                && !b.says("BY MONTHS SERVED") && !b.says("staffed cells"), b.words().toString());
        b.wide();
        check("prisons wide: the same one line and no chart of zeros", saying(b.noPrisonWords()) == 1 && !b.says("BY MONTHS SERVED") && !b.says("went in this month"));
        b.frame.key(KeyCode.ESCAPE);
        double[] wages = g.getPopulationManager().getWagesPerType(), staffing = g.getPopulationManager().getJobFillRate();
        double policeCost = bm.getSafetyPayroll(SafetyType.POLICE, wages, staffing) + bm.getSafetyUpkeep(SafetyType.POLICE);
        boolean founding = crime.getOfficers() > 0 && policeCost <= 0;
        check("fixture: officers are on shift and the police cost nothing", founding, crime.getOfficers() + " officers, cost " + policeCost);
        String words = b.foundingWords();
        check("the founding constabulary's words stand while the police cost 0 and officers are on shift, in the first row", words != null && words.contains("of the founding constabulary, not on the city's payroll")
                && b.kpis("Safety").get(3).note().equals(b.foundingShort()) && b.figureWords().contains(b.foundingShort())
                && b.foundingShort().contains("not on the payroll"), String.valueOf(words));
        check("fixture: no police station and no prison stands", !standing(t -> t.getSafety() != SafetyType.NONE));
        b.open(S_BOOKS);
        check("books: no police station and no prison is ONE line, with the constabulary said in it, and no chart", saying(PanelBench.safetyBooksNothing()) == 1 && saying("founding constabulary") >= 1
                && b.pictures() == 0 && !b.says("Police wages") && !b.says("it costs"), b.words().toString());
        check("...and what crime took is still there, with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase("Stolen from households")) && !b.says("details"));

        // The police: the forecast stands in the officers' card at body size, beside its one Build button.
        b.open(S_POLICE);
        String forecast = b.forecastWords();
        check("police: the forecast of one more station is on the page, beside the one Build button", forecast != null && saying(forecast) == 1 && b.buildButtons().size() == 1
                && Math.abs(b.downPage(forecast) - b.downPage(PanelBench.buildFor())) < 60, forecast + " " + b.downPage(forecast) + " " + b.downPage(PanelBench.buildFor()));
        b.wide();
        check("police wide: the forecast is in the officers' card too, one Build button", saying(forecast) == 1 && b.buildButtons().size() == 2 && !fractions(), b.buildButtons().toString());
        b.frame.key(KeyCode.ESCAPE);

        // A station standing, a payroll: the constabulary's words are gone with the $0.
        BuildingsTemplate station = bm.getTemplateByName("Police Station");
        stand(station, 1);
        month();
        b.frame.redraw();
        policeCost = bm.getSafetyPayroll(SafetyType.POLICE, wages, staffing) + bm.getSafetyUpkeep(SafetyType.POLICE);
        check("fixture: a police station stands and the police cost something", policeCost > 0, String.valueOf(policeCost));
        check("the founding constabulary's words are gone while the police cost something (" + (b.foundingWords() == null) + ")", b.foundingWords() == null
                && b.kpis("Safety").get(3).note().equals("police and prisons, no fees"), b.kpis("Safety").get(3).note());
        b.open(S_BOOKS);
        check("books: the police cost is a chart and its lines, and nothing of a constabulary not on the payroll", b.pictures() > 0 && b.says("Police wages") && !b.says("founding constabulary")
                && b.words().stream().anyMatch(w -> w.equalsIgnoreCase("Cost to the city")), b.words().toString());
        b.wide();
        check("books wide: the same", b.says("Police wages") && !b.says("founding constabulary"));
        b.frame.key(KeyCode.ESCAPE);

        // Many cells and few prisoners: the supply bar's need mark is the cells needed, and the spare is said.
        BuildingsTemplate prisonTemplate = null;
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getSafety() == SafetyType.PRISON && prisonTemplate == null) prisonTemplate = t;
        stand(prisonTemplate, 30);
        month();
        b.frame.redraw();
        double needed = BuildAdvice.supplyDemand(g, BuildAdvice.Measure.of(BuildAdvice.Kind.CELLS), java.util.Map.of())[1], built = bm.getSafetyCapacity(SafetyType.PRISON);
        check("fixture: far more cells stand than the caught need (" + Math.round(built) + " for " + Math.round(needed) + ")", built > 4 * Math.max(1, needed), built + " " + needed);
        String spare = "spare " + String.format("%,d", Math.round(built - needed));
        b.open(S_PRISONS);
        check("prisons: the cells and the cells needed are one supply bar, and the page says the spare (" + spare + ")", b.says(spare) && b.pictures() > 0 && !b.says(b.noPrisonWords())
                && !fractions(), b.words().toString());
        b.wide();
        check("prisons wide: the spare is said too", b.says(spare) && !fractions());
        b.frame.key(KeyCode.ESCAPE);
    }

    /* ===== 9. Infrastructure > Roads, Transit: the four modes (UX21; the five tiles and the Books are gone) ===== */

    static final String I_ROADS = "infrastructure-roads", I_TRANSIT = "infrastructure-transit";

    /** A share as the pages write it: a whole per cent. */
    static String percent(double share) { return Formats.INSTANCE.percentage(share, "%.0f%%"); }

    /** A multiplier drawn before its figure over a sane size ("x30698.129", "×30.7k"): the price level's drift written as a factor. */
    static boolean rawMultiplier() throws Exception {
        java.util.regex.Pattern raw = java.util.regex.Pattern.compile("(^|\\s)[x×](\\d{3,}|\\d+\\.\\d{3,}|\\d[\\d.]*[kMBT]\\b)");
        for (String w : b.words()) if (raw.matcher(w).find()) return true;
        return false;
    }

    /** A building ordered by the model's own means (Game.buildStack): it is on site until the months finish it. */
    static void order(BuildingsTemplate t, long quantity) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            FollowBench.fx(() -> g.buildStack(t, quantity, false));
        } finally {
            System.setOut(real);
        }
        b.frame.redraw();
    }

    /** The page on show says this line exactly once (the words of a line that wraps are one label). */
    static boolean once(String part) throws Exception { return saying(part) == 1; }

    /** The tone the road's verdict is drawn in, from the model's own verdict on what the road serves. */
    static String roadTone() {
        CityNeeds.Served v = CityNeeds.verdict(CityNeeds.Kind.ROADS, CareType.NONE, g.getInfrastructureManager().getServed());
        return v.level() >= 2 ? Palette.BAD : v.level() == 1 ? Palette.WARN : v.level() == 0 ? Palette.GOOD : Palette.ACCENT;
    }

    /** The sentence the Roads alarm says of the flow, from the model's own: every shop, plant and site works at its share of its output. */
    static String roadAlarm(double flow) { return "Every shop, plant and site works at " + percent(flow) + " of its output"; }

    static void infrastructure() throws Exception {
        out.println("--- 9. Infrastructure > Roads, Transit: the four modes ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        InfrastructureManager roads = g.getInfrastructureManager();
        EconomyManager econ = g.getEconomyManager();
        TaxPolicy policy = econ.getTaxPolicy();
        BuildingManager bm = g.getBuildingManager();
        String minus = "−";

        // THE FRAME: four modes, each a chip with its one figure; the five tiles and the Books gone.
        double flow = roads.getThroughputRatio();
        check("fixture: the road holds traffic back (flow " + percent(flow) + ")", flow < 1, String.valueOf(flow));
        String served = CityNeeds.servedPct(roads.getServed()), every = roadAlarm(flow), tone = roadTone();
        b.open(I_ROADS);
        check("frame: the walk has four pages, Roads, Transit, Freight and Ports, and no Books", b.pages("infrastructure").equals(List.of(I_ROADS, I_TRANSIT, I_FREIGHT, I_PORTS)),
                String.valueOf(b.pages("infrastructure")));
        check("...the five tiles are gone: no figures row and none of their labels", b.figureWords().isEmpty()
                && b.words().stream().noneMatch(w -> List.of("SERVED", "FLOW", "ON TRANSIT", "CARS", "BY RAIL").contains(w)), b.words().toString());
        check("...the Roads chip carries the flow " + percent(flow) + " in the road's verdict tone, and \"flow · " + served + " " + CityNeeds.SERVED + "\"",
                b.says("flow · " + served + " " + CityNeeds.SERVED) && b.styleOf(percent(flow)) != null && b.styleOf(percent(flow)).contains(tone), b.styleOf(percent(flow)) + " / " + tone);
        check("fixture: no transit stands, none rides and none is on site", roads.getTransitCapacity() <= 0 && roads.getTransitRiders() <= 0
                && BuildAdvice.onSite(g, BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT)).isEmpty());
        check("...the Transit chip says none, muted, and that nobody rides", b.says("nobody rides") && b.styleOf("none") != null && b.styleOf("none").contains(Palette.TEXT_MUTED), b.styleOf("none"));
        FreightView.View freightView = FreightView.of(g);
        double moved = freightView.legs().longHaul();
        check("...the Freight chip says the tonnes a month moved (" + String.format("%,.0f t", moved) + ")", moved > 0 ? b.says(String.format("%,.0f t", moved)) : b.says("no tonne crossed"));
        check("...the Ports chip says its berths' use or none (" + freightView.ports().berths() + " berths)", freightView.ports().berths() > 0
                ? b.says(percent(freightView.ports().use()) ) : b.says("no sea terminal"));

        // ROADS: the alarm first, in both forms.
        InfrastructureManager.RoadBreakdown walk = roads.roadBreakdown();
        check("roads: the alarm says \"" + every + "\" once, with the trips against the room",
                once(every) && b.says("The city makes " + PanelBench.people(walk.rawTotal()) + " trips a month; " + PanelBench.people(walk.effective())
                        + " are left for the road, which carries " + PanelBench.people(roads.getFreeFlowLoad()) + " before it slows."), b.words().toString());
        check("...it is above the curve, the bar and the three ways", b.downPage(every) >= 0 && b.downPage(every) < b.downPage("THE ROAD")
                && b.downPage("THE ROAD") < b.downPage("WHAT IS ON IT") && b.downPage("WHAT IS ON IT") < b.downPage("THREE WAYS TO LIFT THE " + percent(flow)));
        CityNeeds.Need streets = null;
        for (CityNeeds.Need n : needs()) if (n.kind() == CityNeeds.Kind.ROADS && n.verdictLevel() > 0) streets = n;
        check("the streets short are an alert: Alerts raises STREETS while NEEDS YOU lists them short (" + (streets != null) + ")", alertHolds(Alerts.Kind.STREETS) == (streets != null));
        check("roads: the trips with nothing in them are ONE line naming them, no empty track", b.words().stream().filter(w -> w.contains("no transit yet") && w.contains("nobody owns a car yet")
                && w.contains("no rail or highways yet")).count() == 1 && !b.says(minus + " on transit") && !b.says("+ the cars"), b.words().toString());
        check("...what is on the road is one bar: \"On the road\", each stream with its trips", b.says("On the road")
                && b.words().stream().filter(w -> w.startsWith("commuters ")).count() == 1, b.words().toString());
        ham.citybuildersim.sectors.Freight rail = g.getSectors().freight();
        ham.citybuildersim.sectors.Freight.FirstStation first = FreightView.firstStation(rail);
        check("...the three ways: more road, a tram line and the railway, each with its words", b.says("More road") && b.says("A tram line") && b.says("A railway for the bulk"), b.words().toString());
        check("...two Build buttons, one for the streets and one for the line", b.buildButtons().equals(List.of(PanelBench.buildFor(), PanelBench.buildFor())), b.buildButtons().toString());
        check("...the railway says " + (first != null ? "why not yet: the freight is " + String.format("%,.0f t", first.carry()) + " from a first station, it wants " + String.format("%,.0f t", first.wants())
                        : "what it carries") + ", the model's own",
                first != null ? b.says(String.format("the freight is %,.0f t a month from a first station (it wants %,.0f t)", first.carry(), first.wants()))
                        : b.says(String.format("carries %,.0f t a month", freightView.rail().carried())), b.words().toString());
        double upkeep = econ.getRoadUpkeep();
        check("...the cost line is ONE line: " + (upkeep > 0 ? "the roads' upkeep " + Money.signedTight(upkeep, true) + " a month" : "nothing kept up"),
                once("What the roads cost the city") && (upkeep > 0 ? b.says(PanelBench.roadsUpkeep()) && b.words().contains(Money.signedTight(upkeep, true)) : b.says("nothing is kept up")), b.words().toString());
        b.wide();
        check("roads wide: the same alarm once, the trips against the room, no tile", once(every) && b.says("The city makes ") && b.figureWords().isEmpty()
                && b.words().stream().noneMatch(w -> List.of("SERVED", "FLOW", "CARS").contains(w)), b.words().toString());
        check("...the trips with nothing are one line, not empty tracks", b.words().stream().filter(w -> w.contains("no transit yet") && w.contains("nobody owns a car yet")
                && w.contains("no rail or highways yet")).count() == 1 && !b.says(minus + " on transit") && !b.says("+ the cars"), b.words().toString());
        check("roads wide: the head's Build for it and the two choices' say \"" + PanelBench.buildFor() + "\", and the history link is a door",
                b.buildButtons().equals(List.of(PanelBench.buildFor(), PanelBench.buildFor(), PanelBench.buildFor())) && b.says("The road over the years"), b.buildButtons().toString());
        check("...the old statement is a fold at the foot, and the cost line is there once", b.says("details") && once("What the roads cost the city"), b.words().toString());
        b.frame.key(KeyCode.ESCAPE);
        check("the Spending door is the cost line's: it opens Government's Spending", spendingDoor(), String.valueOf(b.frame.crumbs()));

        // A highway: the curve and SERVED are the streets', FLOW is every trip's average, and the page says so where the two figures differ.
        b.open(I_ROADS);
        double hw = roads.getHighwayCapacity(), km2 = roads.getBuiltUpKm2(), gate = roads.getGateLoad();
        check("no highway: the page does not speak of two flows", hw <= 0 && !b.says("the curve is the streets'"), String.valueOf(hw));
        FollowBench.fx(() -> {
            roads.setThrough(roads.getCapacity() * .05, km2 * LandManager.SQ_FT_PER_KM2, roads.getEffectiveLoad() * .4);
            return null;
        });
        b.frame.redraw();
        double all = roads.getThroughputRatio();
        String onStreets = percent(InfrastructureManager.throughputAtServed(roads.getServed()));
        check("fixture: with a highway the streets' flow (" + onStreets + ") and every trip's (" + percent(all) + ") read differently", !onStreets.equals(percent(all)), all + " / " + roads.getServed());
        for (int form = 0; form < 2; form++) {
            if (form == 1) b.wide();
            check((form == 0 ? "roads" : "roads wide") + ", a highway: the page says once which flow the curve is (" + onStreets + ") and which the alarm's is (" + percent(all) + ")",
                    saying("the curve is the streets', " + onStreets + " there") == 1 && saying(percent(all) + " over every trip") == 1 && b.says(roadAlarm(all)),
                    b.words().stream().filter(w -> w.contains("flow") || w.contains("curve")).toList().toString());
        }
        b.frame.key(KeyCode.ESCAPE);
        FollowBench.fx(() -> {
            roads.setThrough(hw, km2 * LandManager.SQ_FT_PER_KM2, gate);
            return null;
        });
        b.frame.redraw();

        // Road works on site: their words are the body's size, not a 10 px line.
        BuildAdvice.Measure roadMeasure = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        BuildingsTemplate street = null;
        for (BuildingsTemplate t : bm.getTemplates()) if (street == null && roadMeasure.serves(t) && t.getCategory() == BuildingType.INFRASTRUCTURE && t.getCashCost() > 0) street = t;
        order(street, 2);
        check("fixture: road works are on site (" + street.getName() + ")", !BuildAdvice.onSite(g, roadMeasure).isEmpty());
        b.open(I_ROADS);
        check("roads: the works on site are written at the body's size (" + Palette.SIZE_BODY + " px)", b.typeSize("the hollow dot is where they leave it") >= Palette.SIZE_BODY,
                String.valueOf(b.typeSize("the hollow dot is where they leave it")));

        // TRANSIT with nothing built: one line and Build for it, under the chips; no dial, no zeros.
        BuildingsTemplate bus = bm.getTemplateByName("Bus Network");
        b.open(I_TRANSIT);
        check("transit: no line stands is exactly ONE line, and the one build button", once(PanelBench.noTransit()) && b.buildButtons().equals(List.of(PanelBench.buildFor())), b.words().toString());
        check("...under the chips: the Transit chip says nobody rides above it", b.downPage("nobody rides") >= 0 && b.downPage("nobody rides") < b.downPage(PanelBench.noTransit()));
        check("...no fare dial, no \"what it would do\" of zeros, no ladder, no net of $0, no ceilings", b.sliders() == 0 && !b.says("WHAT IT WOULD DO") && !b.says("THE FARE")
                && !b.says(PanelBench.netLabel()) && !b.says("Riders") && !b.says("THREE CEILINGS"), b.words().toString());
        b.wide();
        check("transit wide: the same one line, no dial, no zeros", once(PanelBench.noTransit()) && b.sliders() == 0 && !b.says("WHAT IT WOULD DO") && !b.says("details"), b.words().toString());
        b.frame.key(KeyCode.ESCAPE);
        b.open(I_ROADS);
        b.frame.pageButton("Transit");
        check("the Transit chip is a door: it opens the page", once(PanelBench.noTransit()) && !b.says("WHAT IS ON IT"), b.words().toString());
        check("open(\"Books\") lands on Roads: Books is not a page any more", "Roads".equals(b.openInfrastructure("Books")) && once("WHAT IS ON IT"), b.words().toString());
        check("...and Transit is a page of the four", "Transit".equals(b.openInfrastructure("Transit")));

        // Roads with a road kept: the upkeep is the model's, in the cost line only (Services' books never say it).
        stand(street, 1);
        b.open(I_ROADS);
        upkeep = econ.getRoadUpkeep();
        check("fixture: the roads cost an upkeep (" + upkeep + ")", upkeep > 0);
        check("roads: the cost line says the upkeep " + Money.signedTight(upkeep, true) + " a month, once, and not that nothing is kept up", once("What the roads cost the city")
                && b.says(PanelBench.roadsUpkeep()) && b.words().contains(Money.signedTight(upkeep, true)) && !b.says("nothing is kept up"), b.words().toString());

        // A line on site: the fare is there to set before anybody rides.
        order(bus, 1);
        check("fixture: a transit line is on site and none stands yet", roads.getTransitCapacity() <= 0 && !BuildAdvice.onSite(g, BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT)).isEmpty());
        b.open(I_TRANSIT);
        check("transit: with a line on site the fare's dial is there", b.sliders() >= 1 && b.says("THE FARE") && !b.says(PanelBench.noTransit()), b.words().toString());
        for (int m = 0; m < 6 && roads.getTransitCapacity() <= 0; m++) month();
        stand(bus, 2);
        month();
        b.frame.redraw();
        check("fixture: transit stands (" + Math.round(roads.getTransitCapacity()) + " seats)", roads.getTransitCapacity() > 0);

        // TRANSIT built: the binding ceiling on top, the commute as one bar with its why, the three ceilings, the fare, the cost line.
        b.open(I_TRANSIT);
        double net = econ.getTransitNet(), bill = econ.getTransitBill(), fares = econ.getTransitFares();
        String netFigure = Money.signedTight(Math.abs(net), net > 0);
        double lowest = roads.getTransitCeiling();
        walk = roads.roadBreakdown();
        check("transit: the ceiling that binds is on top, at the riders it holds them to (" + PanelBench.people(lowest) + "), with Build on the transit ring",
                b.says(" the riders at " + PanelBench.people(lowest)) && b.downPage(" the riders at ") < b.downPage("THREE CEILINGS") && b.buildButtons().contains(PanelBench.buildFor()), b.words().toString());
        check("...the commute is one bar with each reason's figure the model's: ride " + PanelBench.people(roads.getCaptiveRiders()) + ", bus " + PanelBench.people(roads.getChoiceRiders())
                        + ", walk " + PanelBench.people(roads.getWalking()) + ", drive " + PanelBench.people(roads.getDrivers()), b.pictures() >= 1
                        && b.says("no car of their own, in reach of a line") && b.says("with a car, chose the bus") && b.says("no car, no line near them or no seat: walk") && b.says("with a car, chose the car: drive")
                        && b.words().contains(PanelBench.people(roads.getCaptiveRiders())) && b.words().contains(PanelBench.people(roads.getChoiceRiders()))
                        && b.words().contains(PanelBench.people(roads.getWalking())) && b.words().contains(PanelBench.people(roads.getDrivers())), b.words().toString());
        check("...driving, the riders would add " + Money.shortNumber(walk.ridersAsDrivers()) + " trips to the road", b.says("driving, the " + PanelBench.people(roads.getTransitRiders()) + " riders would add "
                + Money.shortNumber(walk.ridersAsDrivers()) + " trips to a road already serving " + CityNeeds.servedPct(roads.getServed())), b.words().toString());
        check("...the three ceilings are lines with the lowest lit once, " + PanelBench.people(roads.getTransitCapacity()) + " the stock, " + PanelBench.people(roads.getTransitRoadCeiling()) + " the road, "
                        + PanelBench.people(roads.getTransitShareCeiling()) + " the share", saying("· lowest") == 1 && saying("Lifting it") + saying("Nothing built lifts it") == 3
                        && b.words().contains(PanelBench.people(roads.getTransitCapacity())) && b.words().contains(PanelBench.people(roads.getTransitRoadCeiling()))
                        && b.words().contains(PanelBench.people(roads.getTransitShareCeiling())), b.words().toString());
        check("transit: the fare's dial is there once there is something to ride", b.sliders() >= 1 && b.says("THE FARE") && b.says("WHAT IT WOULD DO"));
        check("...the cost line is ONE line: the bill " + Money.money(bill) + " less its fares " + Money.money(fares) + ", the net " + netFigure + " under \"" + PanelBench.netLabel() + "\"",
                once("What transit costs the city") && b.says("the bill " + Money.money(bill) + " a month, less its fares " + Money.money(fares)) && saying(PanelBench.netLabel()) == 1
                        && b.words().contains(netFigure) && !b.says("Net cost to the city") && !b.says("Net profit to the city") && b.downPage("What transit costs the city") > b.downPage("THE FARE"), b.words().toString());
        check("...no fare multiplier or old books' lines: no \"Drivers and crews\", no \"ALL TOGETHER\"", !b.says("Drivers and crews") && !b.says("ALL TOGETHER"), b.words().toString());
        double fuel = roads.getFuelPerJourney();
        check("...the ride is written in today's money (" + Money.unitPrice(policy.chargedFare()) + ") and against a drive's fuel in per cent", b.words().contains(Money.unitPrice(policy.chargedFare()) + " a ride")
                && (fuel <= 0 || b.says("a ride costs " + percent(policy.chargedFare() / fuel) + " of a drive's fuel")), b.words().toString());
        double was = policy.getExpectedLevel();
        FollowBench.fx(() -> { policy.setExpectedLevel(30698.129); return null; });
        b.frame.redraw();
        check("...whatever the price level has drifted to (x30698), no multiplier is drawn", !rawMultiplier() && b.words().contains(Money.unitPrice(policy.chargedFare()) + " a ride"), b.words().toString());
        b.wide();
        check("transit wide: the same page - the binding ceiling, the commute, the ceilings with their lifts, the fare's dial, one cost line, no multiplier", !rawMultiplier()
                && b.says(" the riders at " + PanelBench.people(lowest)) && b.says("no car, no line near them or no seat: walk") && saying("· lowest") == 1 && b.sliders() >= 1
                && once("What transit costs the city") && b.words().contains(netFigure) && !b.says("details") && !b.buildButtons().isEmpty() && b.buildButtons().stream().allMatch(PanelBench.buildFor()::equals), b.buildButtons().toString());
        b.frame.key(KeyCode.ESCAPE);
        FollowBench.fx(() -> { policy.setExpectedLevel(was); return null; });
        b.frame.redraw();

        // PORTS with a terminal standing: the chip's figure is the berths' use, the cost line the dues less the upkeep.
        BuildingsTemplate terminal = bm.getTemplateByName("Bulk Terminal");
        stand(terminal, 1);
        month();
        b.frame.redraw();
        double dues = econ.getPortDues(), portUp = econ.getPortUpkeep(), roadUp = econ.getRoadUpkeep(), sum = econ.getInfrastructureNet();
        check("fixture: a terminal stands and costs an upkeep (" + portUp + "), and the transit bill is " + econ.getTransitBill(), portUp > 0 && econ.getTransitBill() > 0);
        check("the model's sum is its parts: fares + dues - roads - transit - ports", Math.abs(sum - (econ.getTransitFares() + dues - roadUp - econ.getTransitBill() - portUp)) < 1e-6, sum + "");
        FreightView.PortsPage ports = FreightView.of(g).ports();
        b.open(I_PORTS);
        double portNet = dues - portUp;
        check("ports: the chip says the berths' use " + percent(ports.use()) + " and the page's cost line is ONE line, the dues " + Money.money(dues) + " less the upkeep " + Money.money(portUp)
                        + ", net " + Money.signedTight(Math.abs(portNet), portNet < 0), ports.berths() > 0 && b.words().contains(percent(ports.use())) && once("What the ports cost the city")
                        && b.says("dues " + Money.money(dues) + " paid to the city, less the ports' upkeep " + Money.money(portUp)) && b.words().contains(Money.signedTight(Math.abs(portNet), portNet < 0)), b.words().toString());

        // Services' books no longer say the roads' upkeep.
        for (String page : List.of(U_BOOKS, "services-health-books")) {
            b.open(page);
            check(page + ": the roads' upkeep is not said here, in the panel", !b.says(PanelBench.roadsUpkeep()) && !b.words().contains(Money.signedTight(roadUp, true)), b.words().toString());
            b.wide();
            check(page + " wide: nor on the wide page", !b.says(PanelBench.roadsUpkeep()) && !b.words().contains(Money.signedTight(roadUp, true)));
            b.frame.key(KeyCode.ESCAPE);
        }
    }

    /** The cost line's door pressed on the Roads page on show: Government's Spending opened. */
    static boolean spendingDoor() throws Exception {
        b.open(I_ROADS);
        b.frame.pageButton("Spending ›");
        return b.frame.crumbs().contains("Spending");
    }

    /* ===== 10. Infrastructure > Freight, Ports (slice B2; UX21 S6b: one Freight page and the Ports) ===== */

    static final String I_FREIGHT = "infrastructure-freight", I_PORTS = "infrastructure-ports";

    /** The month's tonnes of a kind of berth set through the division's own save and restore, the way a load puts them back: the condition at a berth's room, not a figure drawn. */
    static void berthTonnes(Ports.Cargo kind, double tonnes) throws Exception {
        FollowBench.fx(() -> {
            ham.citybuildersim.sectors.PortDivision pd = g.getSectors().freight().portDivision();
            java.util.Map<String, Double> extras = new java.util.HashMap<>();
            pd.save(extras);
            extras.put("port." + kind.name() + ".tonnes", tonnes);
            pd.restore(extras);
            return null;
        });
        b.frame.redraw();
    }

    /** A figure of the month's haulage, read (NaN) or set, as the month strikes it. */
    static double haulField(String name, double to) throws Exception {
        java.lang.reflect.Field f = ham.citybuildersim.sectors.Haulage.class.getDeclaredField(name);
        f.setAccessible(true);
        return FollowBench.fx(() -> {
            ham.citybuildersim.sectors.Haulage h = g.getSectors().freight().haulage();
            if (!Double.isNaN(to)) f.setDouble(h, to);
            return f.getDouble(h);
        });
    }

    /** The kinds of berth the city knows a template of (the kinds ROOM FOR MORE offers a choice for), in the page's order, each with the first template of it. */
    static java.util.Map<Ports.Cargo, BuildingsTemplate> berthTemplates() {
        java.util.Map<Ports.Cargo, BuildingsTemplate> out = new java.util.LinkedHashMap<>();
        for (Ports.Cargo kind : List.of(Ports.Cargo.GENERAL, Ports.Cargo.DRY_BULK, Ports.Cargo.CONTAINER, Ports.Cargo.LIQUID)) {
            for (BuildingsTemplate t : BuildAdvice.templatesOf(BuildAdvice.category(BuildAdvice.ROADS), g.getBuildingManager())) {
                if (t.isPort() && t.berthCargo() == kind) { out.putIfAbsent(kind, t); }
            }
        }
        return out;
    }

    /** The Ports page's words on a berth: the ring's calls line, the tiles' and choices' figures, each the model's (FreightView.PortsPage, Ports). */
    static void portsWords(String form, FreightView.PortsPage p, boolean wide) throws Exception {
        List<String> words = b.words();
        int calls = p.calls();
        check(form + ": the ring says the calls, " + calls, b.says(calls <= 0 ? "no ship called in the month" : String.format("%,d %s called", calls, calls == 1 ? "ship" : "ships")), words.toString());
        int n = berthTemplates().size();
        long builds = b.buildButtons().stream().filter(PanelBench.buildFor()::equals).count();
        check(form + ": ROOM FOR MORE is a choice for each kind the city knows a berth of (" + n + "), each with its Build; the wide head has one more",
                builds == n + (wide ? 1 : 0) && (n == 0 || b.says("ROOM FOR MORE")), builds + " / " + b.buildButtons());
    }

    static void freightAndPorts() throws Exception {
        out.println("--- 10. Infrastructure > Freight, Ports: the one Freight page and the Ports ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        BuildingManager bm = g.getBuildingManager();
        EconomyManager econ = g.getEconomyManager();
        ham.citybuildersim.sectors.Freight rail = g.getSectors().freight();

        // FREIGHT: the goods the city can move in its era; the model's dearest is the market's own, whoever draws it.
        java.util.Set<Good> inPlay = FreightView.inPlay(g);
        List<Good> listed = FreightView.movable(g), left = new ArrayList<>();
        for (Good good : Good.values()) if (good.traded() && good.exportable() && good.importable() && !inPlay.contains(good)) left.add(good);
        check("fixture: the town has goods it can move (" + listed.size() + ") and goods the model leaves out of its era (" + left.size() + ")", !listed.isEmpty() && !left.isEmpty(), left.toString());
        long bulk = listed.stream().filter(x -> x.traffic() == Traffic.BULK).count(), goods = listed.size() - bulk;
        double dearest = FreightView.dearestShare(g), want = 0, maxBulk = 0;
        for (Good good : listed) {
            GoodsMarket m = g.getMarkets().get(good);
            double share = (m.netImportPrice() - m.netExportPrice()) / m.importPrice();
            want = Math.max(want, share);
            if (good.traffic() == Traffic.BULK) maxBulk = Math.max(maxBulk, share);
        }
        check("fixture: the model's dearest good to move adds " + percent(dearest) + ", the market's own delivered gap over its import price", dearest > 0 && Math.abs(dearest - want) < 1e-12, dearest + " / " + want);
        FreightView.View view = FreightView.of(g);
        double truck = rail.getTruckBill(), home = rail.getHaulageBilled(), abroad = rail.getPaidAbroad(), kept = rail.getKept(), longHaul = view.legs().longHaul();
        SectorsView.Row freightRow = null;
        for (SectorsView.Row r : SectorsView.rows(g)) if (r.sector() == rail) freightRow = r;
        double keptMonth = freightRow.kept();
        String carrierKept = Money.signedTight(Math.abs(keptMonth), keptMonth < 0), word = BuildCard.sectorInvestors(g, rail).word();
        FreightView.HaulagePage haul = view.haulage();
        check("fixture: no depot stands (" + haul.depots() + ") and no track is laid (" + rail.trackTonnes() + ")", haul.depots() <= 0 && rail.trackTonnes() <= 0);
        ham.citybuildersim.sectors.Freight.FirstStation first = FreightView.firstStation(rail);
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "freight wide" : "freight";
            b.open(I_FREIGHT);
            if (wide) b.wide();
            List<String> words = b.words();
            // The lead: what moving adds to the dearest good, with the tonnes that crossed.
            check(form + ": the lead says moving adds up to " + percent(dearest) + " to what a good costs, once", once("Moving it adds up to " + percent(dearest) + " to what a good costs"), words.toString());
            check(form + ": ...and the tonnes that crossed: " + String.format("%,.0f t", longHaul), longHaul > 0 ? b.says(String.format("%,.0f t a month cross the edge", longHaul)) : b.says("No tonne crossed the edge last month."));
            // The month's bill, as one bar: paid abroad, kept, billed at home.
            if (truck > 0 && Double.isFinite(abroad) && Double.isFinite(kept)) {
                check(form + ": the bill is its three parts, each the model's: paid abroad " + Money.money(abroad) + ", kept " + Money.money(kept) + ", billed at home " + Money.money(home),
                        once("THE MONTH'S BILL") && b.says(Money.money(truck) + " if all by lorry") && words.contains("paid abroad " + Money.money(abroad)) && words.contains("kept " + Money.money(kept))
                                && words.contains("billed at home " + Money.money(home)) && b.pictures() >= 1, words.toString());
            } else {
                check(form + ": the bill says nothing crossed, or what a save before the split cannot split", truck <= 0 ? b.says("Nothing crossed the boundary last month.") : b.says("paid abroad or kept"), words.toString());
            }
            // The dearest goods, bulk first: the first rows in the panel, every good wide, the heading above them.
            long shownBulk = listed.stream().filter(x -> x.traffic() == Traffic.BULK && words.contains(x.label())).count();
            long shownGoods = listed.stream().filter(x -> x.traffic() != Traffic.BULK && words.contains(x.label())).count();
            check(form + ": the dearest goods list " + (wide ? "every good the city can move (" + listed.size() + ")" : "the first rows of each group, " + Math.min(5, bulk) + " + " + Math.min(3, goods)),
                    wide ? shownBulk == bulk && shownGoods == goods : shownBulk == Math.min(5, bulk) && shownGoods == Math.min(3, goods), shownBulk + " bulk, " + shownGoods + " goods of " + bulk + " + " + goods);
            check(form + ": no good the model leaves out of the era is listed", left.stream().noneMatch(x -> words.contains(x.label())), words.toString());
            String bulkHead = "BULK · RAIL COULD TAKE IT · " + bulk + (bulk == 1 ? " GOOD" : " GOODS");
            int at = words.indexOf(bulkHead);
            Good firstBulk = null;
            if (at >= 0 && at + 1 < words.size()) for (Good good : listed) if (good.label().equals(words.get(at + 1))) firstBulk = good;
            check(form + ": the bulk goods come first, the group says " + bulk + ", and the first row is a dearest one (" + percent(maxBulk) + ")",
                    bulk == 0 || (firstBulk != null && Math.abs((g.getMarkets().get(firstBulk).netImportPrice() - g.getMarkets().get(firstBulk).netExportPrice()) / g.getMarkets().get(firstBulk).importPrice() - maxBulk) < 1e-12), words.toString());
            check(form + ": the goods' group says " + goods, goods == 0 || b.says("GOODS · " + goods), words.toString());
            double head = b.downPage(PanelBench.bandHead()), billAt = b.downPage("THE MONTH'S BILL"), carrierAt = b.downPage("Freight · the city's carrier");
            check(form + ": the heading stands once between the bill and the carrier (" + Math.round(billAt) + " < " + Math.round(head) + " < " + Math.round(carrierAt) + ")",
                    once(PanelBench.bandHead()) && billAt >= 0 && head > billAt && carrierAt > head && b.downPage("BULK ·") > head);
            check(form + ": \"" + listed.size() + " goods in all\" is said once, and the panel with rows left has \"" + PanelBench.openWide() + "\" for the rest",
                    once(listed.size() + " goods in all") && (wide || listed.size() <= 8 || b.says(PanelBench.openWide())) && (!wide || !b.says(PanelBench.openWide())), words.toString());
            check(form + ": the division strip is gone: no \"DIVISION\", no Haulage or Rail chip, and the Ports said once, as the tab", !b.says("DIVISION") && PanelBench.divisions().equals(List.of("All", "Haulage", "Rail"))
                    && java.util.Collections.frequency(words, "Ports") == 1 && java.util.Collections.frequency(words, "Haulage") == 0, words.toString());
            // The Freight sector as the city's carrier: its kept, what it took, its dues, what holds it, its investors' word.
            check(form + ": the carrier card says what Freight kept (" + carrierKept + "), took (" + Money.money(g.getSectorBooks().get(rail).revenue()) + ") and pays the city in port dues (" + Money.money(econ.getPortDues()) + ")",
                    once("Freight · the city's carrier") && words.contains(carrierKept) && b.says("kept, a month") && b.says("took, a month") && words.contains(Money.money(g.getSectorBooks().get(rail).revenue()))
                            && b.says("pays the city in port dues") && words.contains(Money.money(econ.getPortDues())), words.toString());
            check(form + ": ...what holds its plant, worded as the throttles: " + (freightRow.gate() >= 0 ? SectorFlow.THROTTLES[freightRow.gate()] + " " + percent(freightRow.gateRatio()) : "nothing"),
                    freightRow.standing() <= 0 ? b.says("nothing of its own stands yet")
                            : b.says(Money.people(freightRow.workers()) + " workers · running at " + percent(freightRow.runsAt())) && (freightRow.gate() < 0 ? !b.says("held by") : b.says("held by " + SectorFlow.THROTTLES[freightRow.gate()] + " " + percent(freightRow.gateRatio()))),
                    words.toString());
            check(form + ": ...its investors' word, the model's: " + (word.isEmpty() ? "none" : "\"" + word + "\""), word.isEmpty() || words.contains(word), words.toString());
            check(form + ": ...and three ways into its pages", words.contains("The month ›") && words.contains("The books ›") && words.contains("Investors ›"), words.toString());
            // The trucks and the railway: a door each; with nothing built, the one line.
            boolean noTrucks = haul.depots() <= 0 && haul.trucks() <= 0 && haul.legTonnes() <= 0;
            String trucksSays = String.format("%,.0f trucks, room for %,.0f · carried %,.0f t of the city leg's %,.0f t", haul.trucks(), haul.depotRoom(), haul.carried(), haul.legTonnes())
                    + (haul.depots() <= 0 ? " · " + PanelBench.noDepot() : "");
            check(form + ": the trucks' line says " + (noTrucks ? "no depot and no truck" : trucksSays) + ", the model's, with a door to Haulage",
                    once("The city's trucks") && (noTrucks ? b.says("no truck is owned") : b.says(trucksSays)) && words.contains("Haulage ›"), words.toString());
            String railSays = first != null ? String.format("the freight is %,.0f t a month from a first station (it wants %,.0f t)", first.carry(), first.wants()) : PanelBench.noTrack();
            check(form + ": the railway says " + (first != null ? "the freight is " + String.format("%,.0f t", first.carry()) + " a month from a first station, it wants " + String.format("%,.0f t", first.wants()) : "no line is laid") + ", with a door to Rail",
                    once("A railway for the bulk") && b.says(railSays) && words.contains("Rail ›"), words.toString());
            check(form + ": no cost line: Freight is a business, not the city's spending", !b.says("cost the city") && !b.says("Spending"), words.toString());
            held(form);
            build(form);
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }

        // The doors: the carrier's three go to the Freight sector's pages, the trucks' and the railway's to its divisions.
        for (String door : List.of("The month ›", "The books ›", "Investors ›", "Haulage ›", "Rail ›")) {
            b.open(I_FREIGHT);
            b.frame.pageButton(door);
            List<String> crumbs = b.frame.crumbs();
            out.println("    door " + door + " opens " + crumbs);
            check("the door \"" + door + "\" opens the Freight sector: " + crumbs, crumbs.stream().anyMatch(c -> c.contains("Freight")) && crumbs.stream().noneMatch(c -> c.equals("Infrastructure")), crumbs.toString());
        }

        // The division doors: whatever a caller asks for, the one Freight page; the Ports their own.
        for (String division : List.of("All", "Haulage", "Rail")) {
            b.openDivision(division);
            check("openDivision(" + division + ") lands on the one Freight page: the lead, the bill and the dearest, no strip", b.says("to what a good costs") || b.says("No good has a cost of moving it"), b.words().toString());
            check("...with the carrier's card, the trucks and the railway on it", once("Freight · the city's carrier") && once("The city's trucks") && once("A railway for the bulk") && !b.says("DIVISION"), b.words().toString());
        }
        check("open(\"The railway\") is the Freight page", "Freight".equals(b.openInfrastructure("The railway")) && once("A railway for the bulk"), b.words().toString());
        b.openDivision("Ports");
        check("openDivision(Ports) lands on the Ports page", once(PanelBench.noTerminal()), b.words().toString());

        // UX17: the trucks short are the Freight circle's verdict, amber at least; the share and the count were amber beside a red circle.
        ham.citybuildersim.sectors.Haulage haulier = rail.haulage();
        double[] was = {haulField("need", Double.NaN), haulField("share", Double.NaN), haulField("horseShare", Double.NaN)};
        haulField("need", Math.max(was[0], 50_000));
        haulField("horseShare", 0);
        java.util.Set<Integer> freightLevels = new java.util.HashSet<>();
        for (double share : new double[] {.95, .7, .3, 0}) {
            haulField("share", share);
            b.frame.redraw();
            CityNeeds.Need carried = CityNeeds.freight(g);
            freightLevels.add(carried.verdictLevel());
            b.open(I_FREIGHT);
            FreightView.HaulagePage page = FreightView.of(g).haulage();
            String reach = "its trucks reach " + percent(page.share()) + " of the city leg", shortBy = String.format("%,.1f trucks short", page.shortBy());
            check("fixture: the trucks reach " + percent(share) + " of the city leg, " + shortBy, Math.abs(haulier.getShare() - share) < 1e-9 && page.shortBy() > 0);
            check("freight at " + percent(share) + ": the share and the trucks short are the Freight circle's colour (level " + carried.verdictLevel() + ")",
                    String.valueOf(b.styleOf(reach)).contains(toneOf(carried.verdictLevel())) && String.valueOf(b.styleOf(shortBy)).contains(toneOf(carried.verdictLevel())),
                    b.styleOf(reach) + " / " + b.styleOf(shortBy));
        }
        check("fixture: the Freight circle was amber and red", freightLevels.equals(java.util.Set.of(1, 2)), freightLevels.toString());
        haulField("need", was[0]);
        haulField("share", was[1]);
        haulField("horseShare", was[2]);
        b.frame.redraw();

        // A depot stands: the trucks' line says the fleet, its room and what it carried, as FreightView.HaulagePage has them.
        BuildingsTemplate depot = bm.getTemplateByName("Truck Depot");
        stand(depot, 1);
        b.open(I_FREIGHT);
        FreightView.HaulagePage h = FreightView.of(g).haulage();
        check("fixture: a Truck Depot stands (" + h.depots() + ")", h.depots() > 0);
        check("freight with a depot: the trucks' line says " + String.format("%,.0f trucks, room for %,.0f · carried %,.0f t of the city leg's %,.0f t", h.trucks(), h.depotRoom(), h.carried(), h.legTonnes()),
                b.says(String.format("%,.0f trucks, room for %,.0f · carried %,.0f t of the city leg's %,.0f t", h.trucks(), h.depotRoom(), h.carried(), h.legTonnes())) && !b.says("no truck is owned"), b.words().toString());

        // PORTS with no terminal: one line, no berth rows, no ring, no flow, the build button.
        check("fixture: no sea terminal stands", FreightView.of(g).ports().berths() <= 0);
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "ports wide" : "ports";
            b.open(I_PORTS);
            if (wide) b.wide();
            check(form + ": no terminal is exactly ONE line and the one build button, no bars, no ring, no flow, no tiles", once(PanelBench.noTerminal()) && b.pictures() == 0
                    && !b.says("THE MONEY AS IT FLOWS") && !b.says("ITS BERTHS") && !b.says("ROOM FOR MORE") && !b.buildButtons().isEmpty()
                    && b.buildButtons().stream().allMatch(PanelBench.buildFor()::equals) && (wide || b.buildButtons().size() == 1), b.words().toString() + b.buildButtons());
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }

        // A first terminal on site: its kind is a tile with what is on site, nothing billed is drawn; and a month's tonnes with no berth (the last one gone) have the page.
        BuildingsTemplate quay = bm.getTemplateByName("Bulk Terminal");
        FollowBench.fx(() -> { bm.addStack(quay, 1, false); return null; });
        b.frame.redraw();
        FreightView.PortsPage site = FreightView.of(g).ports();
        check("fixture: a terminal is on site and none stands", site.berths() <= 0 && site.onSite() > 0 && site.tonnes() <= 0, String.valueOf(site.onSite()));
        for (boolean wide : new boolean[] {false, true}) {
            String form = "ports with a first terminal on site" + (wide ? " wide" : "");
            b.open(I_PORTS);
            if (wide) b.wide();
            check(form + ": the ring says no berth stands and " + String.format("%,.0f t a month on site", site.onSite()) + ", and the kind's tile says " + String.format("%,.0f t on site", site.onSite()),
                    b.says("No berth stands") && saying(String.format("No sea terminal stands yet · %,.0f t a month on site", site.onSite())) == 1
                            && saying(String.format("%,.0f t on site", site.onSite())) == 1 && !b.says(PanelBench.noTerminal()), b.words().toString());
            check(form + ": the four kinds are tiles, none lit, and no kind is full", b.says("General cargo") && b.says("Dry bulk") && b.says("Containers") && b.says("Liquid bulk")
                    && !b.words().contains(PanelBench.fullWord()), b.words().toString());
            portsWords(form, site, wide);
            held(form);
            build(form);
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }
        Ports.Cargo gone = null;
        for (FreightView.Berth berth : site.kinds()) if (gone == null && berth.onSite() <= 0) gone = berth.kind();
        berthTonnes(gone, 5_000);
        check("fixture: 5,000 t of " + gone.label() + " were handled in the month billed and no berth of it stands", FreightView.of(g).ports().of(gone).tonnes() == 5_000 && FreightView.of(g).ports().of(gone).berths() <= 0);
        for (boolean wide : new boolean[] {false, true}) {
            String form = "ports with the last month's tonnes and no berth" + (wide ? " wide" : "");
            b.open(I_PORTS);
            if (wide) b.wide();
            check(form + ": the ring says the 5,000 t, and the page is not the no-terminal line", saying("5,000 t were handled in the month") == 1 && b.words().contains(gone.label()) && !b.says(PanelBench.noTerminal()), b.words().toString());
            held(form);
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }
        berthTonnes(gone, 0);

        // PORTS with a terminal: with room the kind in use is calm; at its room it is the warning's tone and says full.
        stand(quay, 1);
        FreightView.PortsPage p0 = FreightView.of(g).ports();
        Ports.Cargo kind = null;
        for (FreightView.Berth berth : p0.kinds()) if (kind == null && berth.capacity() > 0) kind = berth.kind();
        check("fixture: a Bulk Terminal stands with room for a month's tonnes (" + kind + ")", kind != null && p0.berths() > 0);
        final Ports.Cargo served = kind;
        double room = p0.of(served).capacity();
        for (boolean full : new boolean[] {false, true}) {
            berthTonnes(served, room * (full ? 1.004 : 0.4));
            FreightView.PortsPage p = FreightView.of(g).ports();
            FreightView.Berth berth = p.of(served);
            double dues = econ.getPortDues(), upkeep = econ.getPortUpkeep(), net = dues - upkeep;
            check("fixture: the " + served.label() + " berths are " + (full ? "over their room (" + Math.round(berth.tonnes()) + " t of " + Math.round(berth.capacity()) + ")" : "at 40% of it"), berth.full() == full);
            for (boolean wide : new boolean[] {false, true}) {
                String form = (full ? "ports full" : "ports with room") + (wide ? " wide" : "");
                b.open(I_PORTS);
                if (wide) b.wide();
                List<String> words = b.words();
                String name = b.styleOf(served.label()), word2 = b.styleOf(PanelBench.fullWord());
                check(form + ": the kind's tile is " + (full ? "in the warning's tone and says \"" + PanelBench.fullWord() + "\"" : "calm and no berth says full"),
                        full ? name != null && name.contains(Palette.WARN) && word2 != null && word2.contains(Palette.WARN) && b.says("berths full")
                                : name != null && !name.contains(Palette.WARN) && !words.contains(PanelBench.fullWord()) && !b.says("berths full"), name + " / " + word2);
                check(form + ": the tile says its berths and use, " + String.format("%,d · %s", berth.berths(), percent(berth.use())) + ", and the ring the berths' use " + percent(p.use()),
                        words.contains(String.format("%,d · %s", berth.berths(), percent(berth.use()))) && java.util.Collections.frequency(words, percent(p.use())) >= 2, words.toString());
                String tonnes = String.format("%,.0f t", berth.tonnes());
                check(form + ": the ring says the tonnes, " + tonnes + ", against the room, " + String.format("%,.0f t", p.capacity()),
                        saying(tonnes + " put across it this month, of the " + String.format("%,.0f t", p.capacity()) + " a month it has room for") == 1, words.toString());
                // The money as it flows: three cells, each the model's, and the doors.
                check(form + ": the money flows from the shippers' handling " + Money.money(p.handlingBilled()) + " to the dues " + Money.money(dues) + " to what the city keeps " + Money.signedTight(Math.abs(net), net < 0),
                        once("THE MONEY AS IT FLOWS") && words.contains("the shippers pay Freight") && words.contains(Money.money(p.handlingBilled())) && words.contains("for handling")
                                && words.contains("Freight pays the city") && words.contains(Money.money(dues)) && words.contains(String.format("in dues, at %.2f×", p.dial()))
                                && words.contains("the city keeps") && words.contains(Money.signedTight(Math.abs(net), net < 0)) && words.contains("after " + Money.money(upkeep) + " upkeep")
                                && words.stream().noneMatch(w -> w.contains("for handling") && w.contains("in dues")), words.toString());
                check(form + ": ...with a door to Policy's port dues and to Freight's books", words.contains("Port dues ›") && words.contains("Freight's books ›"), words.toString());
                // ROOM FOR MORE: a choice for the kind the city has, with the room one more adds, from the template's own tonnes.
                BuildingsTemplate t = berthTemplates().get(served);
                if (t != null) {
                    check(form + ": ...a choice for another " + served.label() + " berth, " + String.format("%,.0f t a month", Ports.berthMonth(t)) + " more room",
                            b.says("Another ") && b.says(String.format("%,.0f t a month more room", Ports.berthMonth(t))) && (full ? b.says("berths are full: ships wait") : b.says("not yet full")), words.toString());
                }
                portsWords(form, p, wide);
                check(form + ": the cost line is ONE line: the dues " + Money.money(dues) + " less the upkeep " + Money.money(upkeep), once("What the ports cost the city")
                        && b.says("dues " + Money.money(dues) + " paid to the city, less the ports' upkeep " + Money.money(upkeep)), words.toString());
                held(form);
                build(form);
                if (wide) b.frame.key(KeyCode.ESCAPE);
            }
        }
        // The doors of the flow: Policy's port dues, and Freight's books.
        berthTonnes(served, room * .4);
        for (String door : List.of("Port dues ›", "Freight's books ›")) {
            b.open(I_PORTS);
            b.frame.pageButton(door);
            List<String> crumbs = b.frame.crumbs();
            out.println("    door " + door + " opens " + crumbs);
            check("the door \"" + door + "\" leaves Infrastructure: " + crumbs, crumbs.stream().noneMatch(c -> c.equals("Infrastructure")) && !crumbs.isEmpty(), crumbs.toString());
        }
        berthTonnes(served, 0);
    }

    /* ===== 11. People ===== */

    /** The cells of People's figures row, by label: the page's seven. */
    static PanelBench.Vital vital(List<PanelBench.Vital> all, String label) {
        for (PanelBench.Vital v : all) if (v.label().equals(label)) return v;
        return null;
    }

    /** Death care's card as Services works it out says full, in the ground's own colour, its ring the dead dealt with. */
    static boolean deathRingFull(PanelBench.Card card) throws Exception {
        return card.ring().equals("full") && card.arc() == g.getHealthcare().getDeathCareRatio() && card.tone().equals(b.groundFullTone()) && card.warns();
    }

    /** Teens to each adult of the town the orphan fixture puts in it: more than its families' shapes hold. */
    static final double TEENS_AN_ADULT = 2;

    /** Puts more teens in the town than its families hold, and lets a sale measure them: the children no family takes are the orphans. */
    static void orphan() throws Exception {
        PopulationCohorts people = g.getCohorts();
        double[] saved = people.toSaveArray();
        saved[AgeBand.TEEN.ordinal()] += TEENS_AN_ADULT * people.get(AgeBand.ADULT);
        people.restore(PopulationCohorts.saveBands(), saved);
        month();
        month();
    }

    /** The head of People's alert on a full ground. */
    static final String GROUND_ALERT = "Every burial plot is taken: the ground is full";

    static void people() throws Exception {
        out.println("--- 11. People ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        String bad = Palette.BAD;
        HouseholdBalance bal = g.getHouseholdBalance();
        orphan();
        double orphans = g.getFamilies().getOrphansTotal();
        check("fixture: the town has an orphan, and Household money has their row", orphans >= .5 && b.orphansRow() != null, String.valueOf(orphans));
        String[] fed = b.orphansRow();
        double unhoused = b.unhoused();

        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "people wide" : "people";
            b.open("people");
            if (wide) b.wide();
            List<PanelBench.Vital> vitals = b.vitals();
            check(form + ": seven figures, the five of today's and orphans and no home", vitals.size() == 7
                    && vitals.get(5).label().equals("ORPHANS") && vitals.get(6).label().equals("NO HOME"), vitals.toString());
            List<String> words = wide ? b.words() : b.figureWords();
            boolean every = true;
            for (PanelBench.Vital v : vitals) every &= words.stream().anyMatch(w -> w.startsWith(v.label())) && words.contains(v.value());
            check(form + ": each figure is on the page with its label and the model's figure", every, words.toString());

            // GOING SHORT: the model's figure and verdict, a note that fits its cell, the split in its tooltip.
            PanelBench.Vital hungry = vital(vitals, "GOING SHORT");
            check(form + ": going short is the model's hunger rate (" + hungry.value() + ") in the model's verdict", hungry.value().equals(String.format("%.1f%%", bal.getHungerRate() * 100))
                    && hungry.tone().equals(PanelBench.goingShortTone(bal.getHungerRate())), hungry.toString());
            check(form + ": ...its note is short and its tooltip has the split in full", hungry.note().length() <= 36 && !hungry.note().contains("of what was asked")
                    && hungry.tip().contains(b.goingShortWords()) && words.contains(hungry.note()), hungry.note() + " | " + hungry.tip());

            // LIVING HERE is a head count: never red.
            PanelBench.Vital here = vital(vitals, "LIVING HERE");
            check(form + ": living here is in the head's colour, never red", here.tone().equals(Palette.TEXT_HEAD) && !here.tone().equals(bad)
                    && (wide || (b.valueStyle("LIVING HERE") != null && b.valueStyle("LIVING HERE").contains(Palette.TEXT_HEAD))), here.toString());

            // ORPHANS: the count, bad from half a person, and what they ate at the sale, the row Household money shows.
            PanelBench.Vital orph = vital(vitals, "ORPHANS");
            check(form + ": orphans is the model's count in the bad tone, and its note is the Household money row's words (" + fed[0] + ")",
                    orph.value().equals(PanelBench.people(orphans)) && orph.tone().equals(orphans >= .5 ? bad : Palette.TEXT_HEAD) && orph.note().equals(fed[0])
                    && words.contains(fed[0]), orph.toString());
            check(form + ": ...its tooltip says what is true: the voucher feeds them, and they get sick and die as the unhoused do (the model's two constants)",
                    orph.tip().equals(b.orphansTip()) && orph.tip().contains(fed[1]) && orph.tip().contains(String.format("%.1f", Unemployment.UNHOUSED_SICKNESS))
                    && orph.tip().contains(String.format("%.1f", Unemployment.UNHOUSED_MORTALITY)) && !orph.tip().contains("Nobody feeds"), orph.tip());
            PanelBench.Vital homeless = vital(vitals, "NO HOME");
            check(form + ": no home is the model's unhoused, bad from half a person, and its tooltip has the two constants", homeless.value().equals(PanelBench.people(unhoused))
                    && homeless.tone().equals(unhoused >= .5 ? bad : Palette.TEXT_HEAD) && homeless.tip().equals(b.unhousedTip())
                    && homeless.tip().contains(String.format("%.1f", Unemployment.UNHOUSED_MORTALITY)), homeless.toString());

            // The red box that said nobody feeds the orphans is gone, and no word of it is left.
            check(form + ": no \"Nobody feeds\" and no alert that the orphans go hungry", !b.says("Nobody feeds") && !b.says("go hungry, get sick and die"), b.words().toString());
            check(form + ": the sentence about the care rings' build action is gone", !b.says("click one to build for it"));

            // WHY PEOPLE COME: every figure the bridge holds, and the bar against the draw.
            check("fixture: the month's draw has been struck", b.drawStruck());
            List<String> figures = b.bridgeFigures();
            boolean all = true;
            for (String f : figures) all &= b.says(f);
            check(form + ": why people come says each figure of the model's bridge " + figures, all && b.says(" living here against the draw · ") && b.says("a city this good draws"), b.words().toString());
            if (wide) {
                for (String chip : List.of("rent and crime ×", "senior care ×", "rent ×", "crime ×", "jobs ", "room for ")) {
                    check(form + ": the formula \"" + chip + "...\" is " + Palette.SIZE_LABEL + " px or more", b.leastType(chip) >= Palette.SIZE_LABEL, String.valueOf(b.leastType(chip)));
                }
            } else {
                check(form + ": the formula stands as lines: jobs, rent and crime, room for, senior care, rent, crime, the draw", b.says("people each × ¾") && b.says("rent and crime")
                        && b.says("room for ") && b.says("senior care") && b.says("= a city this good draws"), b.words().toString());
            }

            // The care: Services' own rings, the model's figures, the one build action.
            for (String[] ring : b.careRings()) {
                check(form + ": " + ring[0] + " says the ring Services says (" + ring[1] + ")", b.says(ring[0]) && b.words().contains(ring[1]), b.words().toString());
            }
            for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
                String ring = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE && n.care() == care).met().figure();
                check(form + ": " + care.getLabel() + "'s ring is the model's served figure (" + ring + ")", b.words().contains(ring));
            }
            check(form + ": the care's build buttons all say \"" + PanelBench.buildFor() + "\", one to a ring and one for the homes", b.buildButtons().size() >= 5, b.buildButtons().toString());
            build(form);
            held(form);
            peopleBelow(wide);
            if (!wide) {
                // The order: who lives here, this month, why people come, the care, then the rest.
                double[] at = {b.downPage("LIVING HERE"), b.downPage("WHO LIVES HERE"), b.downPage("THIS MONTH"), b.downPage("WHY PEOPLE COME"),
                        b.downPage("CARE"), b.downPage("HOMES AND HOUSEHOLDS"), b.downPage("OUTSIDE THE FAMILIES"), b.downPage("is there work, and who can do it")};
                boolean ordered = at[0] >= 0;
                for (int i = 1; i < at.length; i++) ordered &= at[i] > at[i - 1];
                check(form + ": figures, who lives here, this month, why people come, care, homes, outside, work, in that order", ordered, java.util.Arrays.toString(at));
                check(form + ": the head is the two tabs", b.says("People") && b.says("Household money"));
            }
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }

        // The words about the orphans are the same on Household money: the row it ranks them by.
        b.open("people-household");
        check("household money: says what the orphans got at the sale, in the page's words (" + fed[0] + ") and the voucher (" + fed[1] + "), as People's figure does", b.says("Orphans") && b.says(fed[0]) && b.says(fed[1]), b.words().toString());
        b.open("people");

        // A full cemetery is a warning here too: the ring in the ground's tone, said so, an alert of its own.
        Healthcare hc = g.getHealthcare();
        int cares = CareType.values().length;
        double[] none = new double[cares];
        double plots = g.getBuildingManager().getCareCapacity(CareType.BURIAL);
        double left = Healthcare.plotsRemaining(plots, hc.getPlotsUsed());
        careMonth(hc, hc.getPayroll(), hc.getUpkeep(), none, null, left);
        careMonth(hc, hc.getPayroll(), hc.getUpkeep(), none, null, 0);
        check("fixture: every plot is taken", plots > 0 && Healthcare.plotsRemaining(plots, hc.getPlotsUsed()) < .5 && b.groundFull());
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "people wide" : "people";
            b.open("people");
            if (wide) b.wide();
            check(form + ": a full cemetery is the ground's warning tone in the ring, and says every plot is taken, and the alert says the ground is full",
                    deathRingFull(b.deathCard()) && java.util.Collections.frequency(b.words(), "full") >= 2 && b.says(PanelBench.groundFullWords())
                    && b.words().stream().anyMatch(w -> w.toLowerCase().contains("the ground is full")) && !b.says("every funeral has a place"), b.words().toString());
            String alert = b.alertStyle(GROUND_ALERT);
            check(form + ": ...the alert is the warning's colour, as the ring is, while all of the dead are dealt with", hc.getDeathCareRatio() == 1 && alert != null
                    && alert.contains(Palette.WARN) && !alert.contains(Palette.BAD), String.valueOf(alert));
            held(form + " with a full ground");
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }
    }

    /* ===== 12. People > Household money ===== */

    /** What the model says of the kinds of working household: how many have households, and how many end the month short of nothing. */
    static int[] workingKinds() {
        int kinds = 0, shortKinds = 0;
        for (AdultStage stage : AdultStage.values()) for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
                HouseholdAccounts.Statement s = g.getHouseholds().statementFor(g.getFamilies(), shape, PayTier.values()[t], stage);
                if (s.households() < .5) continue;
                kinds++;
                if (s.left() < 0) shortKinds++;
            }
        }
        return new int[] {kinds, shortKinds};
    }

    static void household() throws Exception {
        out.println("--- 12. Household money ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        HouseholdAccounts hh = g.getHouseholds();
        HouseholdBalance bal = g.getHouseholdBalance();
        int body = Palette.SIZE_BODY, label = Palette.SIZE_LABEL;
        List<String> retiredKeys = new ArrayList<>(), outsideKeys = new ArrayList<>();
        for (String[] o : b.others()) (o[4].equals("retired") ? retiredKeys : outsideKeys).add(o[3]);
        List<String> families = b.familyCells();
        check("fixture: the town has working households, retired rows and rows outside the families", families.size() >= 3 && !retiredKeys.isEmpty() && !outsideKeys.isEmpty(),
                families.size() + " " + retiredKeys + " " + outsideKeys);
        PanelBench.Said said = b.said();
        check("fixture: some kind outside the families goes hungry or lives on savings, and a pay tier has no earners", !said.hungry().isEmpty() && !said.savings().isEmpty()
                && b.noEarners() != null, said.hungry() + " " + said.savings() + " " + b.noEarners());

        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "household money wide" : "household money";
            b.open("people-household");
            if (wide) b.wide();
            b.openCell("");
            b.foldWho(false);
            List<String> words = wide ? b.words() : b.figureWords();

            // The head: People, then Household money; no arrows. In the panel the open tab is marked.
            List<Double> people = b.chipsAcross("People"), money = b.chipsAcross("Household money");
            check(form + ": the head has People then Household money, with no arrows", !people.isEmpty() && !money.isEmpty()
                    && people.get(people.size() - 1) < money.get(money.size() - 1) && !b.says("‹") && !b.says("Household money ›"), people + " " + money);
            if (!wide) {
                check(form + ": the open tab, Household money, is marked and People is not", b.stylesOf("Household money").stream().anyMatch(s -> s.contains("-fx-border-color: " + Palette.PEOPLE))
                        && b.stylesOf("People").stream().noneMatch(s -> s.contains("-fx-border-color: " + Palette.PEOPLE)), b.stylesOf("Household money") + " " + b.stylesOf("People"));
            }

            // The five figures are the model's.
            List<PanelBench.Vital> vitals = b.moneyVitals();
            int[] kinds = workingKinds();
            String[][] model = {{"THEY KEEP", String.format("%.1f%%", hh.getSavingRate() * 100)}, {"RENT TAKES", String.format("%.0f%%", hh.getRentBurden() * 100)},
                {"GOING SHORT", String.format("%.1f%%", bal.getHungerRate() * 100)}, {"INCOME PER RESIDENT", Money.tightMoney(Money.toDollars(hh.getIncomePerResident()))},
                {"WITHOUT ENOUGH", kinds[1] + " of " + kinds[0]}};
            boolean five = vitals.size() == 5, every = true;
            StringBuilder absent = new StringBuilder();
            for (int i = 0; five && i < 5; i++) {
                five &= vitals.get(i).label().equals(model[i][0]) && vitals.get(i).value().equals(model[i][1]);
                final int at = i;
                boolean there = words.stream().anyMatch(w -> w.startsWith(model[at][0])) && words.contains(model[at][1]);
                every &= there;
                if (!there) absent.append(model[i][0]).append("; ");
            }
            check(form + ": the five figures are the model's, in order (they keep, rent takes, going short, income per resident, without enough)", five, vitals.toString());
            check(form + ": each of the five is on the page with its label and its figure", every, absent + " " + words);
            PanelBench.Vital hungry = vitals.get(2), without = vitals.get(4);
            check(form + ": going short's note is People's short note and its tooltip has the split in full", hungry.note().equals(b.goingShortNote()) && hungry.note().length() <= 36
                    && hungry.tip().contains(b.goingShortWords()) && words.contains(hungry.note()) && hungry.tone().equals(PanelBench.goingShortTone(bal.getHungerRate())), hungry.toString());
            check(form + ": without enough is " + (kinds[1] > 0 ? "bad: a kind ends the month short" : "good: no kind ends the month short"),
                    without.tone().equals(kinds[1] > 0 ? Palette.BAD : Palette.GOOD) && !without.tip().isEmpty(), without.toString());

            // The verdict: one sentence, the chip, the hunger figure last, no list of kinds.
            said = b.said();
            boolean list = false;
            for (String[] k : said.hungry()) list |= said.words().contains(k[0]);
            for (String[] k : said.savings()) list |= said.words().contains(k[0]);
            check(form + ": the verdict is one sentence under 170 characters with no list of kinds in it and the hunger figure last (" + said.words().length() + ")",
                    said.words().length() < 170 && !list && said.words().endsWith(b.hungerFigure()) && !said.words().contains("Going hungry:") && !said.words().contains(". ")
                    && b.says(said.words()) && b.says(said.word()), said.words());
            check(form + ": ...it is body size or more, its chip a label's", b.leastType(said.words().substring(0, 24)) >= body && b.leastType(said.word()) >= label,
                    b.leastType(said.words().substring(0, 24)) + " " + b.leastType(said.word()));
            if (g.basketYear() != null) check(form + ": the year's basket sentence stays", b.says("The year's basket:"));

            // The strip that says one household or all of them works.
            check(form + ": the strip says One household and All of them", b.says("One household") && b.says("All of them"));
            b.chip("All of them");
            check(form + ": All of them is the view, as the grid counts it", b.perFamily() == false);
            if (!wide) check(form + ": ...and BY PAY TIER says what each tier keeps, no household's", b.says("what each tier keeps") && !b.says("a household keeps"), b.words().toString());
            b.chip("One household");
            check(form + ": One household is the view again", b.perFamily());

            // Who goes hungry or lives on savings: by name with the count.
            if (wide) {
                b.foldWho(true);
                boolean named = true;
                StringBuilder missing = new StringBuilder();
                java.util.Set<Double> across = new java.util.TreeSet<>();
                for (String[] k : concat(said.hungry(), said.savings())) {
                    boolean has = b.words().contains(k[1]);
                    named &= has && b.leastType(k[1]) >= label;
                    if (!has) missing.append(k[1]).append("; ");
                    for (double x : b.chipsAcross(k[1])) across.add((double) Math.round(x));
                }
                check(form + ": every kind going hungry or on savings is in the fold \"who they are\" by name and count, " + label + " px or more", named, missing.toString());
                check(form + ": ...two or three kinds across", across.size() >= 2 && across.size() <= 3, across.toString());
                b.foldWho(false);
            } else {
                boolean rows = true;
                StringBuilder missing = new StringBuilder();
                for (String[] k : concat(said.hungry(), said.savings())) {
                    if (b.rowsHolding(k[0], k[2]) < 1) { rows = false; missing.append(k[0]).append(" ").append(k[2]).append("; "); }
                }
                check(form + ": every kind going hungry or on savings is a row of the retired or the outside with its count", rows, missing.toString());
                check(form + ": no fold of names in the panel", !b.says("who they are"));
            }

            // The grid: no column for a tier nobody earns in, the tiers named once.
            List<String> heads = b.tierHeads(), left = new ArrayList<>(b.everyTier());
            left.removeAll(heads);
            String none = b.noEarners();
            check(form + ": a tier with no earners is named once, in \"" + none + "\"", !left.isEmpty() && java.util.Collections.frequency(b.words(), none) == 1
                    && b.downPageAll("no earners").isEmpty(), left + " " + none);
            if (wide) {
                boolean columns = true;
                List<String> gridWords = b.gridWords();
                for (String t : heads) columns &= gridWords.contains(t);
                for (String t : left) columns &= !gridWords.contains(t);
                check(form + ": the grid has a column for each tier with earners " + heads + " and none for " + left, columns, b.words().toString());
                double cells = b.gridType();
                check(form + ": the grid's cells and heads are " + label + " px or more", cells >= label, String.valueOf(cells));
            } else {
                List<PanelBench.TierFacts> tiers = b.tiers();
                boolean rows = tiers.size() == heads.size() && !tiers.isEmpty();
                StringBuilder lost = new StringBuilder();
                for (PanelBench.TierFacts t : tiers) {
                    boolean has = b.words().contains(t.wage()) && b.words().contains(t.kinds()) && b.words().contains(t.keeps());
                    rows &= has;
                    if (!has) lost.append(t).append("; ");
                }
                check(form + ": every tier with earners is a row with its wage, its kinds short and what its households keep, the model's", rows, lost.toString());
                String keeps = tiers.get(0).keeps();
                check(form + ": ...the figure is toned by the model (" + keeps + ")", !tiers.get(0).any() || b.stylesOf(keeps).stream().anyMatch(s -> s.contains(keeps.startsWith("-") || keeps.startsWith("−") ? Palette.BAD : Palette.GOOD)), b.stylesOf(keeps).toString());
                List<Double> wides = b.downPageAll(PanelBench.openWide());
                check(form + ": the table is one Open wide, worded \"" + PanelBench.gridWide() + "\"", b.says(PanelBench.gridWide()) && !wides.isEmpty(), wides.toString());
                double type = b.leastTypeBetween("BY PAY TIER", "WHO GOES SHORT");
                check(form + ": the tiers, the retired and the outside rows are " + label + " px or more", type >= label, String.valueOf(type));
            }

            // The retired and the outside: a row each with count and month, clickable to its books.
            boolean others = true;
            StringBuilder lost = new StringBuilder();
            for (String[] o : b.others()) {
                boolean has = wide ? b.words().contains(o[0]) && b.words().contains(o[1]) && b.words().contains(o[2]) : b.rowsHolding(o[0], o[1]) >= 1 && b.words().contains(o[2]);
                others &= has;
                if (!has) lost.append(o[0]).append("; ");
            }
            check(form + ": the retired and the outside are rows, each with its count and its month, the model's", others, lost.toString());
            String[] first = b.others().get(0);
            String press = wide ? first[1] : first[0];
            if (wide && java.util.Collections.frequency(b.words(), press) != 1) {
                for (String[] o : b.others()) if (java.util.Collections.frequency(b.words(), o[1]) == 1) { first = o; press = o[1]; break; }
            }
            b.pressRow(press);
            check(form + ": a click on " + first[0] + " opens its books (" + first[3] + ")", b.openKey().equals(first[3]), b.openKey());
            b.pressRow(press);
            check(form + ": ...and a second click closes them", b.openKey().isEmpty(), b.openKey());

            // With no cell open: the panel says where the books will be; Wide shows the common household's, said so, and writes nothing.
            if (wide) {
                String common = b.commonCell();
                List<String> said2 = b.statementWords(common);
                check(form + ": with no cell open the books are the most common household's (" + common + "), said so, and openCell stays empty",
                        !common.isEmpty() && b.openKey().isEmpty() && b.says(PanelBench.commonHousehold()) && b.words().containsAll(said2), said2 + " " + b.words());
            } else {
                check(form + ": with no cell open there is no books card, and one line says where they will stand", !b.says("× close") && b.says("Click a household below"), b.words().toString());
            }

            // A cell opened of each kind draws its books: the statement's lines from the model, nothing out of the panel.
            for (String key : List.of(families.get(0), b.commonCell(), retiredKeys.get(0), outsideKeys.get(0), outsideKeys.get(outsideKeys.size() - 1))) {
                b.openCell(key);
                List<String> lines = b.statementWords(key);
                check(form + ": the books of " + key + " say the statement's lines the model has " + lines, b.words().containsAll(lines) && b.openKey().equals(key), b.words().toString());
                held(form + " with " + key + " open");
                if (!wide) {
                    double type = b.leastTypeBetween("× close", "BY PAY TIER");
                    check(form + ": ...the books are " + label + " px or more, the notes " + body + " (" + key + ")", type >= label, String.valueOf(type));
                    check(form + ": ...the flow bar's key and every line of the books are inside the panel", b.ellipses().isEmpty(), b.ellipses().toString());
                }
            }
            b.frame.pageButton(wide ? b.others().get(0)[1] : "× close");
            if (!wide) check(form + ": \"× close\" clears the open cell", b.openKey().isEmpty() && !b.says("× close"), b.openKey());
            // A cell open whose households have gone (and a key that is no cell) is no cell open, in the draw that finds it and the next one.
            for (String key : b.emptyCells()) {
                b.openCell(key);
                List<String> at = b.words();
                boolean open = b.openKey().isEmpty(), shut = wide ? b.says(PanelBench.commonHousehold()) && !b.says(PanelBench.quietBooks()) : b.says("Click a household below") && !b.says("× close");
                b.redraw();
                check(form + ": the cell " + key + ", with no household in it, is no cell open, and the page is the one with none, the same drawn again", open && shut && b.words().equals(at),
                        "open \"" + b.openKey() + "\" " + at);
            }
            b.openCell("");
            held(form);
            if (wide) b.frame.key(KeyCode.ESCAPE);
            householdLower(wide);
        }

        // Money and food say one thing: a month at the highest taxes leaves kinds in the red, the figure turns bad and the verdict says how many.
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        tax.setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        tax.setContributionRate(TaxPolicy.MAX_CONTRIBUTION);
        tax.setEiPremiumRate(TaxPolicy.MAX_EI_PREMIUM);
        for (int m = 0; m < 4 && workingKinds()[1] == 0; m++) month();
        int[] kinds = workingKinds();
        check("fixture: taxes at their highest leave a kind of working household in the red", kinds[1] > 0, kinds[0] + " kinds, " + kinds[1] + " short");
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "household money wide" : "household money";
            b.open("people-household");
            if (wide) b.wide();
            PanelBench.Said red = b.said();
            PanelBench.Vital without = b.moneyVitals().get(4);
            check(form + ": with " + kinds[1] + " of " + kinds[0] + " kinds short the figure is bad and says so, and so does the verdict (" + red.words() + ")",
                    without.value().equals(kinds[1] + " of " + kinds[0]) && without.tone().equals(Palette.BAD) && red.word().equals("short") && red.tone().equals(Palette.BAD)
                    && red.words().startsWith(kinds[1] + " of " + kinds[0] + " kinds of working household end the month in the red") && red.words().length() < 170
                    && b.says(red.words()), without + " " + red);
            held(form + " with kinds in the red");
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }
    }

    /**
     * Section 12, slice C2b: Household money's lower half in one form (the page is opened here): who goes short and why, the city's month, what they
     * have put by, and the household debt with its filters.
     */
    static void householdLower(boolean wide) throws Exception {
        String form = wide ? "household money wide" : "household money";
        HouseholdAccounts hh = g.getHouseholds();
        HouseholdBalance bal = g.getHouseholdBalance();
        int label = Palette.SIZE_LABEL;
        b.open("people-household");
        if (wide) b.wide();
        b.openCell("");
        b.fold("statement", false);
        b.fold("debt", false);
        List<String> words = b.words();

        // WHO GOES SHORT: the hunger card, then every kind with its baskets and its voucher.
        List<PanelBench.ShortFact> rows = b.shortRows();
        boolean shown = !rows.isEmpty();
        StringBuilder lost = new StringBuilder();
        for (PanelBench.ShortFact r : rows) {
            boolean ok = words.contains(r.name()) && words.contains(r.gotWords()) && words.contains(r.chip());
            shown &= ok;
            if (!ok) lost.append(r.name()).append(": ").append(r.gotWords()).append(" ").append(r.chip()).append("; ");
        }
        check(form + ": every kind in WHO GOES SHORT (" + rows.size() + ") is a row with its name, the baskets it got and its voucher, the model's", shown, lost + " " + words);
        boolean same = true;
        for (PanelBench.ShortFact r : rows) same &= r.gotWords().equals(rows.get(0).gotWords());
        if (!wide) {
            check(form + ": " + (same && rows.size() > 1 ? "every kind got the same share (" + rows.get(0).gotWords() + "), which is said once and each row is a line" : "the kinds got different shares, and no line says they got the same"),
                    b.says(PanelBench.sameShare()) == (same && rows.size() > 1), String.valueOf(rows));
        }
        check(form + ": the hunger card, its key and the rows are " + label + " px or more", b.leastTypeBetween("WHO GOES SHORT", "THE CITY'S MONTH") >= label,
                String.valueOf(b.leastTypeBetween("WHO GOES SHORT", "THE CITY'S MONTH")));

        // THE CITY'S MONTH: the model's figures, the net first, the lines of nothing named once.
        List<PanelBench.MonthFact> facts = b.monthLines();
        double[] want = {hh.getWages(), -hh.getWageTax(), -hh.getContributions(), hh.getPensions(), -hh.getEiPremiums(), -hh.getHealthPremiums(), hh.getEiBenefits(),
            hh.getStudentGrants(), hh.getDisposableIncome(), -hh.getRent(), -hh.getHealthcare(), -hh.getTuition(), -hh.getFares(), -hh.getFuel(), -hh.getInterest(),
            -hh.getAccountFees(), -hh.getShopping(), hh.getNetSaving()};
        boolean model = facts.size() == want.length;
        for (int i = 0; model && i < want.length; i++) {
            double dollars = Money.toDollars(want[i]);
            model &= Math.abs(facts.get(i).dollars() - dollars) <= 1e-6 * Math.max(1, Math.abs(dollars)) && facts.get(i).total() == (i == 8 || i == 17);
        }
        check(form + ": the city's month has the model's " + want.length + " lines, wages to saved, with take-home and saved the totals", model, facts.toString());
        List<String> month = b.wordsBetween("THE CITY'S MONTH", "WHAT THEY HAVE PUT BY");
        int estates = month.indexOf("Estates and investment taxes this month");
        check(form + ": the city's month and the estates and investment taxes are on the page", estates > 0, month.toString());
        List<String> statementWords = month.subList(0, Math.max(0, estates)), estateWords = month.subList(Math.max(0, estates), month.size());
        List<String> zeroNames = new ArrayList<>();
        for (PanelBench.MonthFact f : facts) if (f.nothing()) zeroNames.add(f.shortName());
        List<Object[]> life = b.lifeMoney();
        List<String> zeroLife = new ArrayList<>();
        for (Object[] l : life) if (Math.abs((double) l[2]) < .5) zeroLife.add((String) l[1]);
        if (!wide) {
            List<String> dollarsZero = new ArrayList<>();
            for (String w : month) if (w.matches("[-−+]?\\$0")) dollarsZero.add(w);
            check(form + ": no line of the city's month or of the estates says $0", dollarsZero.isEmpty(), dollarsZero.toString());
            boolean every = true;
            StringBuilder absent = new StringBuilder();
            for (PanelBench.MonthFact f : facts) {
                if (f.nothing()) continue;
                boolean ok = statementWords.contains(f.label()) && statementWords.contains(Money.tightMoney(f.dollars()));
                every &= ok;
                if (!ok) absent.append(f.label()).append("; ");
            }
            check(form + ": every line of the month with something in it is there with the model's figure", every, absent + " " + statementWords);
            PanelBench.MonthFact net = facts.get(facts.size() - 1);
            String firstLine = null;
            for (PanelBench.MonthFact f : facts) if (!f.nothing() && !f.total()) { firstLine = f.label(); break; }
            check(form + ": the month's net (" + net.label() + " " + Money.tightMoney(net.dollars()) + ") is the first line, before " + firstLine,
                    firstLine != null && !statementWords.isEmpty() && statementWords.indexOf(net.label()) >= 0 && statementWords.indexOf(net.label()) < statementWords.indexOf(firstLine)
                    && statementWords.indexOf(Money.tightMoney(net.dollars())) < statementWords.indexOf(firstLine), statementWords.toString());
            boolean founding = hh.isLivingBeyondIncome() || (statementWords.contains("Saved since founding") && statementWords.contains(Money.tightMoney(Money.toDollars(hh.getCumulativeSaving()))));
            check(form + ": what was saved since the founding is a line with the model's figure", founding, statementWords.toString());
            check(form + ": the chart of the month is one Open wide (\"" + PanelBench.monthWide() + "\") and no chart is drawn", b.says(PanelBench.monthWide()) && b.chartSteps().isEmpty(), month.toString());
            boolean lifeShown = true;
            for (Object[] l : life) {
                if (Math.abs((double) l[2]) < .5) continue;
                lifeShown &= estateWords.contains((String) l[0]) && estateWords.contains(Money.tightMoney((double) l[2]));
            }
            check(form + ": every estates and investment tax line with something in it is there with the model's figure", lifeShown, estateWords.toString());
        } else {
            List<String[]> steps = b.chartSteps();
            int zeroSteps = 0, whole = b.monthSteps();
            for (String[] s : steps) if (s[2].isEmpty() && Math.abs(Double.parseDouble(s[1])) < .5) zeroSteps++;
            List<String> nothing = b.nothingSteps();
            check(form + ": the chart of the month has no step of $0: " + steps.size() + " of the model's " + whole + ", the " + nothing.size() + " left out are the statement's lines of nothing",
                    !steps.isEmpty() && zeroSteps == 0 && steps.size() + nothing.size() == whole && nothing.size() == zeroNames.size(), steps.size() + " " + whole + " " + nothing + " " + zeroNames);
            String under = null;
            for (String w : statementWords) if (w.startsWith(PanelBench.nothingWords())) { under = w; break; }
            check(form + ": the steps left out are named in one line under the chart: " + nothing, nothing.isEmpty() ? under == null : (nothing.size() == 0 || under != null && under.equals(PanelBench.nothingWords() + " " + String.join(", ", nothing))),
                    String.valueOf(under));
            boolean lifeShown = true;
            for (Object[] l : life) {
                if (Math.abs((double) l[2]) < .5) continue;
                lifeShown &= estateWords.contains((String) l[0]) && estateWords.contains(Money.tightMoney((double) l[2]));
            }
            check(form + ": every estates and investment tax line with something in it is there with the model's figure", lifeShown, estateWords.toString());
            b.fold("statement", true);
            List<String> st = b.words();
            boolean whole2 = true;
            for (PanelBench.MonthFact f : facts) whole2 &= st.contains(f.label()) && st.contains(Money.tightMoney(f.dollars()));
            check(form + ": the statement behind details stays whole, the lines of $0 too", whole2, st.toString());
            b.fold("statement", false);
        }
        String lifeLine = null;
        for (String w : estateWords) if (w.startsWith(PanelBench.nothingWords())) { lifeLine = w; break; }
        check(form + ": the estates' lines of $0 are named once, in one line: " + zeroLife, zeroLife.isEmpty() ? lifeLine == null
                : lifeLine != null && lifeLine.equals(PanelBench.nothingWords() + " " + String.join(", ", zeroLife)), String.valueOf(lifeLine));
        if (!wide) {
            String line = null;
            for (String w : statementWords) if (w.startsWith(PanelBench.nothingWords())) { line = w; break; }
            check(form + ": the month's lines of $0 are named once, in one line: " + zeroNames, zeroNames.isEmpty() ? line == null
                    : line != null && line.equals(PanelBench.nothingWords() + " " + String.join(", ", zeroNames)), String.valueOf(line));
        }
        double monthType = b.leastTypeBetween("THE CITY'S MONTH", "WHAT THEY HAVE PUT BY");
        check(form + ": the month, its chart's words and its notes are " + label + " px or more", monthType >= label, String.valueOf(monthType));

        // WHAT THEY HAVE PUT BY: four figures with their notes, and the chips.
        List<String[]> put = b.putBy();
        String[] figures = {Money.tightMoney(Money.toDollars(bal.totalSavings())), Money.tightMoney(Money.toDollars(bal.totalDebt())),
            Money.tightMoney(Money.toDollars(bal.totalDividends())), Money.formatter.format(Math.round(bal.totalCars()))};
        String[] labels = {"SAVED", "OWED", "DIVIDENDS THIS MONTH", "CARS"};
        boolean four = put.size() == 4;
        StringBuilder off = new StringBuilder();
        for (int i = 0; four && i < 4; i++) {
            String[] cell = b.cellOf(labels[i]);
            boolean ok = put.get(i)[0].equals(labels[i]) && put.get(i)[1].equals(figures[i]) && cell != null && cell[0].equals(figures[i]) && cell[1].equals(put.get(i)[2]);
            four &= ok;
            if (!ok) off.append(labels[i]).append(" ").append(java.util.Arrays.toString(cell)).append("; ");
        }
        check(form + ": SAVED, OWED, DIVIDENDS THIS MONTH and CARS are the model's figures " + java.util.Arrays.toString(figures) + " with their notes", four, off + " " + put.stream().map(java.util.Arrays::toString).toList());
        check(form + ": ...the notes say the interest, the city's lifetime dividends and the share with a car",
                put.get(1)[2].contains(Money.tightMoney(Money.toDollars(bal.totalInterest()))) && put.get(2)[2].contains(Money.tightMoney(Money.toDollars(g.getEquity().getLifetimeDividendsHome())))
                && put.get(3)[2].contains(String.format("%.0f%% of households", bal.carsPerHousehold() * 100)), put.get(1)[2] + " | " + put.get(2)[2] + " | " + put.get(3)[2]);
        if (!wide) {
            List<Double> across = new ArrayList<>();
            for (String l : labels) across.add(b.downPage(l));
            boolean level = true;
            for (double y : across) level &= Math.abs(y - across.get(0)) < PX && y >= 0;
            check(form + ": the four figures are one row", level, across.toString());
        }
        List<String> chips = b.putByChips();
        boolean chipsShown = true;
        for (String c : chips) chipsShown &= words.contains(c);
        if (!wide) for (int i = 1; i < chips.size(); i++) chipsShown &= b.downPage(chips.get(i)) > b.downPage(chips.get(i - 1)) + 10;
        check(form + ": the chips under the figures (" + chips.size() + ") " + (wide ? "are there" : "are a line each"), chipsShown, chips + " " + words);
        double putType = b.leastTypeBetween("WHAT THEY HAVE PUT BY", "HOUSEHOLD DEBT");
        check(form + ": what they have put by, its notes and its chips are " + label + " px or more", putType >= label, String.valueOf(putType));

        // HOUSEHOLD DEBT: the filters one by one, the three figures after each the model's.
        boolean filters = true;
        for (String f : List.of("Per household", "Per adult", "Current month", "Latest yearly survey", "Pay tier", "Stage", "All tiers", "Untiered", "All stages", "Outside families")) filters &= b.says(f);
        for (PayTier t : PayTier.values()) filters &= b.says(t.getLabel());
        check(form + ": the filters are there: the unit and the month or survey, the pay tiers and the stages, each under its caption", filters, b.words().toString());
        String tier0 = PayTier.values()[0].getLabel();
        String[][] presses = {{"tier", "Untiered"}, {"tier", tier0}, {"stage", "Young"}, {"stage", "Outside families"}, {"basis", "Per adult"}, {"year", "Latest yearly survey"}};
        for (String[] press : presses) {
            b.chip(press[1]);
            List<String> state = b.debtState();
            String expectState = switch (press[0]) {
                case "tier" -> state.get(0);
                case "stage" -> state.get(1);
                case "basis" -> state.get(2).equals("adult") ? "Per adult" : "Per household";
                default -> state.get(3).equals("annual") ? "Latest yearly survey" : "Current month";
            };
            String[] model2 = b.debtFigures();
            String[] page = {"HOLDING A CARD BALANCE", "DEBT SERVICE RATIO", "LATE CARD BALANCES"};
            boolean same2 = model2.length == 3 && expectState.equals(press[1]);
            StringBuilder diff = new StringBuilder();
            for (int i = 0; same2 && i < 3; i++) {
                String[] cell = b.cellOf(page[i]);
                boolean ok = cell != null && cell[0].equals(model2[i]);
                same2 &= ok;
                if (!ok) diff.append(page[i]).append(" ").append(java.util.Arrays.toString(cell)).append(" vs ").append(model2[i]).append("; ");
            }
            check(form + ": after \"" + press[1] + "\" the filter stands " + state + " and the three debt figures are the model's " + java.util.Arrays.toString(model2), same2, diff + " " + state);
            if (press[0].equals("year")) {
                check(form + ": ...the yearly survey " + (b.hasSurvey() ? "on file is the one shown" : "not yet on file is said so"), b.says("no yearly survey yet") == !b.hasSurvey(), b.words().toString());
            }
        }
        for (String back : new String[] {"All tiers", "All stages", "Per household", "Current month"}) b.chip(back);
        check(form + ": the filters put back to all tiers, all stages, per household and the current month", b.debtState().equals(List.of("All tiers", "All stages", "household", "month")), b.debtState().toString());
        if (wide) {
            b.fold("debt", true);
            check(form + ": the debt by kind is behind its details, whole (" + "Credit cards" + ")", b.says("Credit cards") && b.says("Mortgages") && b.says("Debt kind"), b.words().toString());
            b.fold("debt", false);
        } else {
            check(form + ": the debt by kind is one Open wide (\"" + PanelBench.debtWide() + "\") and no table is drawn", b.says(PanelBench.debtWide()) && !b.says("Credit cards"), b.words().toString());
        }
        double debtType = b.leastTypeBetween("HOUSEHOLD DEBT", "\u0000");
        check(form + ": the debt filters, figures and line are " + label + " px or more", debtType >= label, String.valueOf(debtType));
        held(form + " lower half");
        if (wide) b.frame.key(KeyCode.ESCAPE);
    }


    static List<String[]> concat(List<String[]> a, List<String[]> c) {
        List<String[]> all = new ArrayList<>(a);
        all.addAll(c);
        return all;
    }

    /** Section 11, slice C1b: People's households, outside, pool and work in one form, on the page on show. */
    static void peopleBelow(boolean wide) throws Exception {
        String form = wide ? "people wide" : "people";
        int body = Palette.SIZE_BODY, label = Palette.SIZE_LABEL;

        // No word ends in an ellipsis; every shape's short name fits the narrowest tile in two lines.
        check(form + ": no shown word ends in an ellipsis", b.ellipses().isEmpty(), b.ellipses().toString());
        StringBuilder tall = new StringBuilder();
        for (String name : PanelBench.everyShapeName()) if (PanelBench.tileLines(name) > 2) tall.append(name).append(": ").append(PanelBench.tileLines(name)).append("; ");
        check(form + ": every shape's name fits two lines at the narrowest tile", tall.length() == 0, tall.toString());
        List<Double> doors = b.downPageAll("Household money"), card = b.downPageAll("HOUSEHOLDS");
        check(form + ": no door to Household money inside the households card (the page's head has its own)", !card.isEmpty() && doors.stream().allMatch(y -> y < card.get(0)), doors + " " + card);
        check(form + ": \"1 flatshare\" is not \"1 flatshares\", and 2 are flatshares", PanelBench.flatshares(1).equals("1 flatshare")
                && PanelBench.flatshares(2).equals("2 flatshares") && !b.says("1 flatshares") && !b.says("1 households are flatshares"), b.words().toString());

        // The outside tiles: the split in words of body size in the panel, a label's in Wide.
        List<String[]> tiles = b.outsideTiles();
        check("fixture: the town has people outside the families", tiles.size() >= 2, tiles.size() + " tiles");
        boolean outsideType = true;
        StringBuilder small = new StringBuilder();
        for (String[] t : tiles) {
            double size = b.typeOfSplit(t[0], t[1]);
            if (size < (wide ? label : body)) { outsideType = false; small.append(t[0]).append(' ').append(size).append("; "); }
        }
        check(form + ": the outside tiles' words are " + (wide ? label : body) + " px or more", outsideType, small.toString());

        // The pool and the minimum wage: body size in the panel and in Wide (the minimum wage a label's in Wide).
        StringBuilder poolSmall = new StringBuilder();
        for (String start : b.poolSmallWords()) {
            if (start.isEmpty()) continue;
            double size = b.leastType(start);
            if (size < body) poolSmall.append('"').append(start).append("\" ").append(size).append("; ");
        }
        check(form + ": the pool's small lines are " + body + " px or more", poolSmall.length() == 0, poolSmall.toString());
        double wage = b.leastType("Minimum wage ");
        check(form + ": the minimum wage's words are " + (wide ? label : body) + " px or more", wage >= (wide ? label : body), String.valueOf(wage));

        // The skill ladder: every rung with the model's open and queue figures, its chance and its pay.
        boolean rungs = true;
        StringBuilder lost = new StringBuilder();
        List<String> words = b.words();
        java.util.Map<String, Integer> figures = new java.util.HashMap<>();
        for (String[] r : b.rungs()) {
            figures.merge(r[1], 1, Integer::sum);
            for (int i = 0; i < r.length; i++) if (i != 1 && !words.contains(r[i])) { rungs = false; lost.append(r[i]).append("; "); }
        }
        for (java.util.Map.Entry<String, Integer> e : figures.entrySet()) {
            if (java.util.Collections.frequency(words, e.getKey()) < e.getValue()) { rungs = false; lost.append(e.getKey()).append("; "); }
        }
        check(form + ": every rung of the skill ladder is on the page with the model's open and queue figures, its chance and its pay", rungs && !figures.isEmpty(), lost.toString());

        // Work's five figures.
        PopulationManager pm = g.getPopulationManager();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;
        List<String> work = wide ? words : b.figureWords();
        String[][] five = {{"WORKERS", PanelBench.people(pm.getWorkforce())}, {"POSTS", PanelBench.people(pm.getTotalJobs())},
            {"UNFILLED", PanelBench.people(unfilled)}, {"IN A JOB", PanelBench.people(pm.getJobsFilled())}, {"LOOKING", PanelBench.people(pm.getUnemployed())}};
        boolean fives = true;
        for (String[] f : five) fives &= work.contains(f[0]) && work.contains(f[1]);
        check(form + ": work's five figures are the model's" + (wide ? "" : ", in the page's figures row"), fives, work.toString());

        if (wide) {
            // The three details links stand on one line while all are shut.
            List<Double> a = b.downPageAll("details ▸  the skill ladder as a table"), p = b.downPageAll("details ▸  the licensed professions"),
                    c = b.downPageAll("details ▸  every post in the city");
            check(form + ": the three tables' links stand on one line", a.size() == 1 && p.size() == 1 && c.size() == 1
                    && Math.abs(a.get(0) - p.get(0)) <= 3 && Math.abs(a.get(0) - c.get(0)) <= 3, a + " " + p + " " + c);
            return;
        }

        // Households in the panel: a row to a shape, a line to a strip, one Open wide.
        StringBuilder missing = new StringBuilder();
        List<PanelBench.HouseholdShape> shapes = b.shapes();
        check("fixture: the town has households of several shapes", shapes.size() >= 3, shapes.toString());
        for (PanelBench.HouseholdShape s : shapes) if (b.rowsHolding(s.name(), s.count()) < 1) missing.append(s).append("; ");
        check(form + ": every household shape of the mosaic is a row with its count and its whole short name", missing.length() == 0, missing.toString());
        check(form + ": the strips are a line each", b.says("Retired") && b.says("Families") && b.says("Outside") && b.says("click one for its books"), words.toString());
        double households = b.downPageAll("HOUSEHOLDS").get(0), outside = b.downPage("OUTSIDE THE FAMILIES");
        double workHead = b.downPage("is there work, and who can do it");
        List<Double> wides = b.downPageAll(PanelBench.openWide());
        long inHouseholds = wides.stream().filter(y -> y > households && y < outside).count();
        long inWork = wides.stream().filter(y -> y > workHead).count();
        check(form + ": the households have exactly one Open wide, worded \"" + PanelBench.householdsWide() + "\"", inHouseholds == 1 && b.says(PanelBench.householdsWide()), wides.toString());
        check(form + ": the work has exactly one Open wide, for its three tables", inWork == 1 && b.says(PanelBench.workWide()) && !b.says("details ▸"), wides.toString());
        // A rung is two lines: its figures and its chips on the one, and the ladder's key under the rungs.
        boolean beside = true;
        for (String[] r : b.rungs()) {
            List<Double> ys = b.downPageAll(r[1]), cs = b.downPageAll(r[2]);
            beside &= ys.stream().anyMatch(y -> cs.stream().anyMatch(c -> Math.abs(c - y) <= 6));
        }
        check(form + ": each rung's figures and its chips are on one line", beside);
        List<String[]> ladder = b.rungs();
        check(form + ": the ladder's key is under the rungs", b.downPage("open: posts this band can be put into") > b.downPageAll(ladder.get(ladder.size() - 1)[1]).get(0));
    }

    /* ===== 13. The Land office ===== */

    /** The offers of every side, as the market lists them. */
    static List<LandParcel> offers() {
        List<LandParcel> all = new ArrayList<>();
        for (int s = 0; s < CityLand.SIDES; s++) all.addAll(g.getLandManager().getMarket().offersOn(s));
        return all;
    }

    /** "short US$98.4k": the longest a row's gap is, in characters. */
    static final int GAP_CHARACTERS = 14;

    static void land() throws Exception {
        out.println("--- 13. the Land office ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        LandManager land = g.getLandManager();
        LandMarket market = land.getMarket();
        String bad = Palette.BAD;
        b.open("land");
        check("fixture: the town has offers on the market to read", !offers().isEmpty(), String.valueOf(offers().size()));

        // No hero: the map is the ground's, beside the page.
        check("land: in the panel the map is on the ground and no canvas is in the page", "panel".equals(b.frame.mode()) && b.frame.grounded()
                && b.frame.canvasOnGround() != null && !b.frame.canvasInHero(), b.frame.mode());

        // The figures row: the model's size, ground free, offers on the market and who pays.
        List<String> figures = b.figureWords();
        String size = PanelBench.km2(g.getCityLand().totalKm2(CityLand.TOTAL)), free = LandManager.areaWords(land.getAvailableSqFt());
        String listed = String.valueOf(offers().size()), treasury = Money.money(g.getCash());
        // UX21 S7b (mockup 13): the ground free first, with the houses it has room for; then the city, the cheapest dry ground (of the offers listed) and what pays.
        check("land: the figures row holds the ground free first (" + free + ", with the room it has), the city's size (" + size + "), the cheapest and the treasury (" + treasury + ")",
                figures.contains(size) && figures.contains(free) && figures.contains("THE CHEAPEST") && figures.contains("TREASURY") && figures.contains(treasury)
                        && figures.indexOf("GROUND FREE") == 0 && figures.indexOf("CITY") > 0 && figures.stream().anyMatch(w -> w.startsWith("room for ") && w.contains(" house")), figures.toString());
        check("land: the cheapest says how many plots are offered (" + listed + ")", figures.stream().anyMatch(w -> w.contains("of " + listed + " plot")), figures.toString());

        // Every side is a tab and its offers are reachable: each price that is not a mostly sea offer's is on its row; a side with no dry ground says so; no dash.
        List<String> labels = b.sideLabels();
        check("land: four sides, a tab each", labels.size() == CityLand.SIDES && b.words().containsAll(labels), labels + " in " + b.words());
        for (int s = 0; s < CityLand.SIDES; s++) {
            b.pressRow(labels.get(s));
            List<String> words = b.words();
            String name = CityLand.sideName(s);
            List<LandParcel> on = market.offersOn(s);
            StringBuilder missing = new StringBuilder();
            for (LandParcel p : on) if (!p.isMostlySea() && !words.contains(b.priceWords(p))) missing.append(p.where()).append(" ").append(b.priceWords(p)).append("; ");
            check("land " + name + ": every offer that is not mostly sea has its price on its row", missing.length() == 0, missing.toString());
            boolean sea = on.stream().anyMatch(LandParcel::isMostlySea);
            boolean seaLine = words.stream().anyMatch(w -> w.contains(" mostly sea: from ")), seaRows = on.stream().filter(LandParcel::isMostlySea).allMatch(p -> words.contains(b.priceWords(p)));
            check("land " + name + ": the mostly sea offers are one line (or each its own row, tagged)", !sea || seaLine || seaRows, words.toString());
            boolean dry = on.stream().anyMatch(p -> p.getDryKm2() > 0);
            check("land " + name + ": " + (dry ? "its chip has the cheapest dry ground" : "no dry ground is said in words"), dry || words.contains("no dry ground"), words.toString());
            check("land " + name + ": no cell is a dash", !words.contains("–") && !words.contains("—"));
            StringBuilder redUnsaid = new StringBuilder();
            for (LandParcel p : on) {
                boolean red = b.stylesOf(b.priceWords(p)).stream().anyMatch(st -> st.contains(bad));
                if (!p.isMostlySea() && red && !words.contains("short " + b.gapWords(p))) redUnsaid.append(p.where()).append("; ");
            }
            check("land " + name + ": a price is red only with its \"short\" said", redUnsaid.length() == 0, redUnsaid.toString());
        }
        held("land");

        // D2: THE BEST OFFERS - the heading, the stepper's real buttons moving N and the total by the model's own next(), and the button with next's words.
        String[] best = b.best();
        int count = Integer.parseInt(best[0]), listedN = Integer.parseInt(best[1]);
        List<String> listing = b.words();
        check("land: THE BEST OFFERS is a heading, the count (" + count + "), the total (" + best[2] + ") and the other money (" + best[3] + ") are the model's",
                listing.contains("THE BEST OFFERS") && listing.contains(String.valueOf(count)) && listing.contains(best[2]) && listing.contains(best[3]), listing.toString());
        check("...and the button says " + best[4], listing.contains(best[4]), listing.toString());
        double[] plus = b.buttonSize("+"), minus = b.buttonSize("−");
        check("land: the stepper's buttons are bordered buttons 26 px or more each way", plus != null && minus != null && plus[0] >= 26 && plus[1] >= 26 && minus[0] >= 26 && minus[1] >= 26,
                plus == null || minus == null ? "no + or −" : plus[0] + "x" + plus[1] + " " + minus[0] + "x" + minus[1]);
        if (count < listedN) {
            b.chip("+");
            String[] up = b.best();
            check("land: + moves the best N to " + (count + 1) + " and the page says the model's total " + up[2] + " and button " + up[4],
                    Integer.parseInt(up[0]) == count + 1 && b.words().contains(up[2]) && b.words().contains(up[4]) && b.words().contains(String.valueOf(count + 1)), java.util.Arrays.toString(up));
            b.chip("−");
            String[] down = b.best();
            check("land: − brings it back to " + count + " and the total to " + best[2], Integer.parseInt(down[0]) == count && b.words().contains(best[2]), java.util.Arrays.toString(down));
        }
        // The ground at the panel's width: its words, the model's; the strip's three figures with the ones the figures row has not.
        String[] ground = b.groundWords();
        List<String> said = b.words();
        check("land: the ground says " + ground[0] + " and " + ground[1] + (ground[2].isEmpty() ? "" : ", then " + ground[2] + " and " + ground[3]),
                said.contains(ground[0]) && (ground[1].isEmpty() || said.contains(ground[1])) && (ground[2].isEmpty() || said.contains(ground[2]) && said.contains(ground[3])), said.toString());
        List<String> strip = b.stripWords();
        check("land: the strip's other figures are a second row: " + strip, said.containsAll(strip), said.toString());
        // What the ground is worth: every figure the model gives for the cards; a card with nothing in it one line.
        List<String> worth = b.worthWords();
        check("land: the worth cards' figures are on the page: " + worth, said.containsAll(worth), worth.stream().filter(w -> !said.contains(w)).toList().toString());
        boolean noOre = b.oreEmpty(), nobodyWaits = b.waiting().isEmpty();
        check("land: " + (noOre ? "no ore is owned: one line, \"Ore and oil: none owned\"" : "ore is owned: the Ore card, with its heading"),
                noOre ? said.contains("Ore and oil: none owned") && !said.contains("oil: none owned") : said.contains("Ore and oil") && !said.contains("Ore and oil: none owned"), said.toString());
        check("land: " + (nobodyWaits ? "nobody waits: one line, \"Waiting on ground: every sector has room to build\"" : "sectors wait: the Waiting card, with its heading"),
                nobodyWaits ? said.contains("Waiting on ground: every sector has room to build") : said.contains("Waiting on ground") && !said.contains("Waiting on ground: every sector has room to build"), said.toString());
        check("land: Margin and On top of the build are cards of the page", said.contains("Margin") && said.contains("On top of the build") && said.contains("WHAT THE GROUND IS WORTH"), said.toString());
        // The shares in words of every row add to 100%.
        StringBuilder off = new StringBuilder();
        for (String w : said) {
            if (!w.matches("<?\\d+% (dry|fresh|sea)( · <?\\d+% (dry|fresh|sea))*")) continue;
            int sum = 0;
            boolean tiny = w.contains("<1%");
            for (String part : w.split(" · ")) if (!part.startsWith("<")) sum += Integer.parseInt(part.substring(0, part.indexOf('%')));
            if (!tiny && sum != 100) off.append(w).append("; ");
        }
        check("land: the shares in words of a row add to 100%", off.length() == 0, off.toString());
        held("land (the best offers, the ground, what it is worth)");

        // UX21 S7b (mockup 13): the line on top, the best buy as the first card, the ground the best offers add as a bar inside them, the side's plots cheapest first with the best green.
        if (nobodyWaits) {
            check("land: nobody waits, and the line on top says it with what the best offers add to the room (the head's, above the pay toggle)",
                    said.stream().anyMatch(w -> w.startsWith("No sector waits on ground.")) && b.downPage("No sector waits on ground.") < b.downPage("From the vault"), said.toString());
        }
        LandParcel top = g.landShelf().get(0);
        String topWhere = "Plot " + LandMap.placeLabel(top) + ", the " + CityLand.sideName(top.getSide()).toLowerCase(java.util.Locale.ROOT);
        double cardAt = b.downPage(topWhere);
        check("land: the best buy is a card of its own, \"" + topWhere + "\", tagged BEST VALUE, with its price " + b.priceWords(top) + ", above THE BEST OFFERS",
                cardAt >= 0 && cardAt < b.downPage("THE BEST OFFERS") && said.contains("BEST VALUE") && said.contains(b.priceWords(top)), said.toString());
        double barAt = b.downPage(ground[0]);
        check("land: the ground the best offers add is their bar, inside them: the ground's words come after THE BEST OFFERS and before the sides", barAt > b.downPage("THE BEST OFFERS") && barAt < b.downPage("BY SIDE"),
                barAt + " " + b.downPage("THE BEST OFFERS") + " " + b.downPage("BY SIDE"));
        b.pressRow(labels.get(top.getSide()));
        List<LandParcel> cheapestFirst = market.offersOn(top.getSide()).stream().filter(p -> !p.isMostlySea()).sorted(java.util.Comparator.comparingDouble(LandParcel::getPriceUsd)).toList();
        double lastAt = -1;
        String lastPrice = null;
        boolean ordered = true;
        for (LandParcel p : cheapestFirst) {
            // Plots at one price (the same words) stand side by side in either order; the others each below the one before.
            String words = b.priceWords(p);
            double at = java.util.Collections.max(b.downPageAll(words));
            ordered &= words.equals(lastPrice) || at > lastAt;
            lastAt = Math.max(at, lastAt);
            lastPrice = words;
        }
        check("land " + CityLand.sideName(top.getSide()) + ": its plots' rows are cheapest first (by price)", ordered && !cheapestFirst.isEmpty(), cheapestFirst.toString());
        String topNumber = String.valueOf(LandParcel.number(top.getSide(), top.getPlace()));
        check("land: the best plot's row is green (its number), as its card is", b.stylesOf(topNumber).stream().anyMatch(st -> st.contains(Palette.GOOD)), b.stylesOf(topNumber).toString());

        // A click on an offer on the map picks it in the panel; the city's own ground picks none.
        int[] target = null;
        for (int s = 0; s < CityLand.SIDES && target == null; s++) {
            for (int at = 0; at < LandMarket.OFFERS_A_SIDE; at++) {
                LandParcel p = market.offerIn(s, at);
                if (p != null && !p.isMostlySea() && !(b.picked()[0] == s && b.picked()[1] == at)) { target = new int[] {s, at}; break; }
            }
        }
        check("fixture: an offer to click", target != null);
        if (target != null) {
            boolean took = b.clickOffer(target[0], target[1]);
            int[] now = b.picked();
            String number = String.valueOf(LandParcel.number(target[0], target[1]));
            check("land: a click on offer " + number + " on the map picks it: its side and place are the office's", took && now[0] == target[0] && now[1] == target[1], now[0] + "," + now[1]);
            check("...its row is lit (its number in the building pink)", b.stylesOf(number).stream().anyMatch(st -> st.contains(Palette.BUILDING)), b.stylesOf(number).toString());
            check("...and the panel is still the panel, the map on the ground", "panel".equals(b.frame.mode()) && b.frame.grounded() && !b.frame.canvasInHero(), b.frame.mode());
            // The offer under the pointer's row is lit on the map, and on no other page: the page torn down under the pointer hears no exit.
            b.enterRow(number);
            int[] lit = b.litOffer();
            check("land: the pointer on offer " + number + "'s row lights it on the map", lit[0] == target[0] && lit[1] == target[1], lit[0] + "," + lit[1]);
            b.frame.rail("population");
            lit = b.litOffer();
            check("land: ...and the next page has no offer lit", lit[0] == -1 && lit[1] == -1, lit[0] + "," + lit[1]);
            b.open("land");
            lit = b.litOffer();
            check("land: ...nor the office opened again, the pointer on no row", lit[0] == -1 && lit[1] == -1, lit[0] + "," + lit[1]);
            b.pressRow(number);
            check("land: a click on the city's own ground picks no offer", !b.clickCity() && b.picked()[0] == now[0] && b.picked()[1] == now[1]);
        }

        // What the city cannot pay says "short" by the funding page's figure, with the one pill outlined; from the vault the same, in dollars.
        FollowBench.fx(() -> { g.subtractCash(g.getCash() + 1); return null; });
        b.frame.redraw();
        LandParcel dear = null;
        for (LandParcel p : offers()) if (!p.isMostlySea()) { dear = p; break; }
        check("fixture: the treasury is empty and an offer needs funding", dear != null && g.landNeedsFunding(List.of(dear.getId())), String.valueOf(g.getCash()));
        if (dear != null) {
            b.pressRow(labels.get(dear.getSide()));
            String short1 = "short " + b.gapWords(dear);
            List<String> words = b.words();
            check("land: an offer the city cannot pay says " + short1 + " and its pill says " + PanelBench.fundIt(), words.contains(short1) && words.contains(PanelBench.fundIt()), words.toString());
            check("land: its price is red and says why, the money held being " + Money.money(g.getCash()), b.stylesOf(b.priceWords(dear)).stream().anyMatch(st -> st.contains(bad)), b.stylesOf(b.priceWords(dear)).toString());
            // The vault is spent to nothing, so from it the same offer is short of its dollars.
            FollowBench.fx(() -> { g.getForeignAccounts().spendReservesOnLand(g.getForeignAccounts().getReservesUsd()); return null; });
            b.chip("From the vault");
            check("fixture: the vault is empty and the offer needs funding from it", g.isLandPaidFromVault() && g.landVaultGapUsd(List.of(dear.getId())) > 0,
                    String.valueOf(g.getForeignAccounts().getReservesUsd()));
            String vault = "short " + b.gapWords(dear);
            check("land: from the vault the figure is the vault's, in dollars (" + vault + "), and the figures row says VAULT", g.isLandPaidFromVault()
                    && b.words().contains(vault) && b.figureWords().contains("VAULT") && !b.figureWords().contains("TREASURY"), b.words().toString());
            // ...and the wide table's own column holds it: the widest the gap is (a sign of three characters or a two-letter dollar's, 14 of the mono).
            b.wide();
            String widest = "";
            for (String w : b.words()) if (w.startsWith("short ") && w.length() > widest.length()) widest = w;
            check("fixture: a row of the wide table is short of the vault by a figure as long as they are (" + widest + ")", widest.length() >= GAP_CHARACTERS, b.words().toString());
            held("land wide, from the vault");
            b.frame.key(KeyCode.ESCAPE);
            b.frame.change(() -> g.setLandPaidFromVault(false));
        }

        // UX21 S7b: the funding is no page of its own - it unfolds where the plots are: the best five's under THE BEST OFFERS, one plot's in its own row (the model's calls, as the funding page had them).
        List<Integer> five = b.funding(5);
        check("fixture: the best five need funding", g.landNeedsFunding(five), String.valueOf(g.getCash()));
        if (g.landNeedsFunding(five)) {
            List<String> facts = b.fundingFacts(five), fw = b.words();
            check("land funding: the door opens the office itself, drawn in the panel, the map on the ground", "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                    && b.frame.grounded() && !b.frame.canvasInHero(), b.frame.screen() + " " + b.frame.mode());
            check("land funding: it says the gap, " + facts.get(0), fw.contains("short by " + facts.get(0)) && fw.contains("short " + facts.get(0)), fw.toString());
            StringBuilder missing = new StringBuilder();
            for (String name : facts.subList(1, facts.size())) if (!fw.contains(name)) missing.append(name).append("; ");
            check("land funding: every offer's name is on it (" + (facts.size() - 1) + "): " + facts.subList(1, facts.size()), facts.size() > 1 && missing.length() == 0, missing + fw.toString());
            check("land funding: no page of its own (no Funding in the path line), and Cancel is on it, under THE BEST OFFERS and over the sides", !b.frame.pathWords().contains("Funding") && fw.contains("Cancel")
                    && b.downPage("Cancel") > b.downPage("THE BEST OFFERS") && b.downPage("Cancel") < b.downPage("BY SIDE"), b.frame.pathWords() + " " + b.downPage("Cancel"));
            check("land funding: the office says it is unfolded and the best offers keep their stepper and button", b.landSays()[1] && fw.contains(b.best()[4]), java.util.Arrays.toString(b.landSays()));
            held("land funding");
            b.chip("Cancel");
            check("land funding: Cancel folds it, the office stays in the panel, the map on the ground", "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                    && b.frame.grounded() && !b.frame.canvasInHero() && !b.says("Cancel") && !b.landSays()[1], b.frame.screen() + " " + b.frame.mode());
        }
        List<Integer> onlyOne = b.funding(1);
        check("fixture: the best plot needs funding", g.landNeedsFunding(onlyOne), String.valueOf(g.getCash()));
        if (g.landNeedsFunding(onlyOne)) {
            LandParcel plot = market.find(onlyOne.get(0));
            String plotNumber = String.valueOf(LandParcel.number(plot.getSide(), plot.getPlace()));
            List<String> facts = b.fundingFacts(onlyOne), fw = b.words();
            check("land funding: one plot's funding is in its own row - its side and place picked, the gap " + facts.get(0) + " under its number " + plotNumber,
                    b.picked()[0] == plot.getSide() && b.picked()[1] == plot.getPlace() && fw.contains("short by " + facts.get(0))
                            && b.downPage("Cancel") > java.util.Collections.min(b.downPageAll(plotNumber)) && b.downPage("Cancel") > b.downPage("BY SIDE"), b.picked()[0] + "," + b.picked()[1] + " " + b.downPage("Cancel"));
            for (String name : facts.subList(1, facts.size())) check("land funding: the row's offer " + name + " is there", fw.contains(name));
            b.chip("Cancel");
            check("land funding: Cancel folds the row's funding", !b.says("Cancel") && !b.landSays()[1]);
        }

        // UX21 S7b: a buy that fell short is the page's red line (it was the Not bought page): the door shows the office with it, it stays through a draw, and the next buy or the month lets it go.
        b.landShort("20-year bond", 2, 5);
        List<String> shortWords = b.words();
        check("land short: the old door shows the office with the red line - the same words, 2 of 5 plots bought - and no page of its own", "showLandMenu".equals(b.frame.screen())
                && shortWords.contains("THE MONEY IS IN, THE LAND IS NOT") && shortWords.stream().anyMatch(w -> w.contains("2 of 5 plots bought") && w.contains("The 20-year bond was issued"))
                && !shortWords.contains("Back to the land office") && b.landSays()[0], shortWords.toString());
        check("land short: it is under THE BEST OFFERS, over the sides", b.downPage("THE MONEY IS IN, THE LAND IS NOT") > b.downPage("THE BEST OFFERS") && b.downPage("THE MONEY IS IN, THE LAND IS NOT") < b.downPage("BY SIDE"));
        b.frame.redraw();
        check("land short: a draw again keeps it", b.says("THE MONEY IS IN, THE LAND IS NOT"));
        b.landSettled();
        check("land short: let go, it is gone", !b.says("THE MONEY IS IN, THE LAND IS NOT") && !b.landSays()[0]);

        // Wide is today's page: the hero map in it; Esc folds it back.
        b.wide();
        check("land wide: the hero holds the map and nothing is on the ground", "wide".equals(b.frame.mode()) && b.frame.canvasInHero() && !b.frame.grounded(), b.frame.mode());
        held("land wide");
        b.frame.key(KeyCode.ESCAPE);
        check("land: Esc folds it to the panel, the map on the ground again", "panel".equals(b.frame.mode()) && b.frame.grounded() && b.frame.canvasOnGround() != null && !b.frame.canvasInHero(), b.frame.mode());

        // Pick on the map: the map's tools over the ground, and Esc back to the panel.
        b.frame.pageButton(PanelBench.mapDoor());
        check("land: Pick on the map lays the map's buying tools over the ground", b.frame.landTools() && "ground".equals(b.frame.mode()), b.frame.mode());
        b.frame.key(KeyCode.ESCAPE);
        check("land: Esc takes the tools away, to the office in the panel with the map on the ground", "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                && !b.frame.landTools() && b.frame.grounded() && !b.frame.canvasInHero(), b.frame.screen() + " " + b.frame.mode());
        b.frame.rail("population");
        check("land: the next page has the map on the ground", b.frame.grounded() && b.frame.canvasOnGround() != null && !b.frame.canvasInHero(), b.frame.mode());

        // The office's two tabs (S7a): Zoning by its own door - the ground's page, and a zone's - each with the strip of the two tabs; Buy ground is the page above, drawn again.
        b.landZoning(null);
        check("land zoning: the tab opens in the office, the strip of the two tabs over it", "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                && b.says("Buy ground") && b.says("Zoning") && !b.says("THE BEST OFFERS"), b.frame.screen() + " " + b.words());
        b.landZoning("zone:Agriculture");
        check("land zoning: a zone's page is the same tab with its way back (‹ Zoning), the strip still over it", b.says("‹ Zoning") && b.says("Buy ground"), b.words().toString());
        b.chip("Buy ground");
        check("land zoning: Buy ground draws the page again, its best offers and its sides", "showLandMenu".equals(b.frame.screen()) && b.says("THE BEST OFFERS") && b.says("BY SIDE") && b.says("Zoning"), b.words().toString());

        // No ground free: the alarm is the first sentence, the figure is bad, and who waits is named when the model has any.
        land.allocate(land.getAvailableSqFt());
        check("fixture: no ground is free", land.getAvailableSqFt() <= 0, String.valueOf(land.getAvailableSqFt()));
        b.open("land");
        check("land: with no ground free the figure is bad and the alarm is a sentence", b.figureStyle(LandManager.areaWords(land.getAvailableSqFt())) != null
                && b.figureStyle(LandManager.areaWords(land.getAvailableSqFt())).contains(bad) && b.says("No ground is free"), b.figureWords().toString());
        check("...and it stands above the pay toggle", b.downPage("No ground is free") >= 0 && b.downPage("No ground is free") < b.downPage("From the vault"));
        check("land: the alarm is the ground's own verdict, red, as its circle and the Land alert are", landAlarm().contains(bad) && reading(Alerts.Kind.LAND).bad()
                && CityNeeds.ground(g, CityNeeds.PLAIN).verdictLevel() == 2, landAlarm());
        List<String> waiting = b.waiting();
        for (String who : waiting) check("land: " + who + " waits for ground and the alarm names it", b.says(who));
        if (waiting.isEmpty()) check("land: nobody waits, and the alarm names nobody", !b.says("Waiting for room"));

        // UX17: a sector waiting while ground is free and its circle green: the alarm, the figure, the row and the card are amber, as the Land alert is; they were red beside both.
        land.release(10 * CityNeeds.GROUND_YELLOW);
        String waiter = waits(true);
        CityNeeds.Need clear = CityNeeds.ground(g, CityNeeds.PLAIN);
        Alerts.Reading mark = reading(Alerts.Kind.LAND);
        check("fixture: ground is free, the Land circle is green and " + waiter + " waits: the Land alert is open and amber", clear.verdictLevel() == 0 && b.waiting().contains(waiter)
                && mark.holds() && !mark.bad(), clear.reading() + " " + mark);
        b.open("land");
        check("land: the alarm that it waits is amber, as its mark is", landAlarm().contains(Palette.WARN), landAlarm());
        check("land: ...and the figure that counts it, its row and its card's mark", valueOf("WAITING ON GROUND").contains(Palette.WARN)
                && String.valueOf(b.styleOf(waiter + "  ›")).contains(Palette.WARN), valueOf("WAITING ON GROUND") + " " + b.styleOf(waiter + "  ›"));
        waits(false);
        land.allocate(10 * CityNeeds.GROUND_YELLOW);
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

    /** The Alerts model's reading of a kind now, or null. */
    static Alerts.Reading reading(Alerts.Kind kind) throws Exception {
        return FollowBench.fx(() -> {
            for (Alerts.Reading r : Alerts.measure(g)) if (r.kind() == kind) return r;
            return null;
        });
    }

    /** The style of the Land office's alarm sentence, or "none". */
    static String landAlarm() throws Exception {
        for (String w : b.words()) if (w.startsWith("No ground is free") || w.startsWith("Waiting for room")) return String.valueOf(b.styleOf(w));
        return "none";
    }

    /** The style of a figures cell's figure, or "none". */
    static String valueOf(String cell) throws Exception { return String.valueOf(b.valueStyle(cell)); }

    /** The landlords are put on the month's list of who waits for ground (Game.getLandBlockedSectors(), which a month's plans fill), or the list is emptied, and the inbox takes the month: the name it is said by. */
    static String waits(boolean on) throws Exception {
        java.lang.reflect.Field f = Game.class.getDeclaredField("landBlockedSectors");
        f.setAccessible(true);
        FollowBench.fx(() -> {
            @SuppressWarnings("unchecked") java.util.Set<String> blocked = (java.util.Set<String>) f.get(g);
            blocked.clear();
            if (on) blocked.add(Sectors.REAL_ESTATE);
            g.getInbox().takeMonth(g);
            return null;
        });
        b.frame.redraw();
        return on ? b.waiting().get(0) : "";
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
