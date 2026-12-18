package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.Icons;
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
 *   5. SERVICES > HEALTH (slice A1, rewritten for UX20's mockups 4 and 5 by H-B): each page is opened by its screen's own door and fits, in both
 *      windows, in the panel and wide; each page's head says the model's own figures (the getter in each label: the sick rate, the least served
 *      care, the ground, the bill, what fees give back; Sickness', Healthcare's); a care at 1% is the head's big figure in the bad tone and the
 *      Health tab's worst figure; a full cemetery is a warning in the card, the head, the alarm and the notices, red only while somebody lies
 *      unburied, and with the ovens near full both facts are said (People says them by its worst three alarms and its care line); the causes
 *      table lists exactly the causes the model says belong to the era; Health has no Books tab: its sheet is opened wide by the overview's
 *      last line, "The books, wide" (and by the old door Health > Books), with the chart above the statement's lines and no click; and a
 *      system with nothing spent shows one line and no picture below the sheet's tabs.
 *
 *   6. SERVICES > EDUCATION (slice A2, rewritten for UX20's mockup 6 by H-B): each page (Overview, Schools, After school) is opened by its
 *      own door and fits; the old doors (Basic ladder, College, University, Professions, Books) open their new homes and Policy > Wages has
 *      no "The ladder"; each step of the basic ladder is its own seat's price (Education.feeFor()) split households and city by the subsidy's
 *      dial; After school's posts are People > Work's and its "openings for graduates" are CityNeeds.hires(); the bill is getGrossCost(), the
 *      tuition getFees() and the net's word follows its sign, in the money line and on the sheet, whose "tuition back" bar holds only the
 *      households' share; a city with only its founding schools (EDU2) never says no school stands, nor that a share of no cost came back; a
 *      city with no school at all says "no school stands" in the head, in the bad tone, and in one line on Schools and the sheet, with no
 *      chart; "held up by" is said only while a stage is short and names it; a school somebody would come to has its Build and one nobody
 *      would says so; the sheet's lines are there with no click.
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
 *  11. PEOPLE (UX20, slice H-A1; mockup 1): the head's five figures are the model's (the count, working age, households, each 100 working, those outside a family); the
 *      alarms are the worst three of the town's, red before amber, each with its figure (the model's getter), its words, its icon and the door that mends it, and a door
 *      lands where it mends; "Nothing needs you here" is said only with no alarm; the six groups (who lives here, this month, why they come, homes and households,
 *      work, outside the families) each carry their icon and stand in that order with the care line last; the care line says the four rings Services says and
 *      its door opens Services > Health; "light the homes on the map" lights exactly the buildings with a housing recipe and its legend leads back; the EI line's door
 *      is Policy > Transfers > Out of work; Wide's seven folds open today's cards (the seven figures, the three tables' links, the formula's chips, the pool's lines);
 *      a full cemetery is an alarm in the ground's tone and the care line says death full. Kept from slice C1: no "Nobody feeds", the orphans' and the unhoused's
 *      tooltips, no shown word ends in an ellipsis, every shape's name fits two lines, "1 flatshare", the outside tiles' and the minimum wage's type, every rung
 *      of the skill ladder with its figures and chips on a line. Work's five tiles, the six largest household shapes as chips and the one door to every shape are the
 *      model's. Every assertion that moved or was retired is in target/ux20/H-A1-moved.md.
 *
 *  12. PEOPLE > HOUSEHOLD MONEY (UX20, slice H-A1; mockups 11 and 13): the head's going short, without enough, the retired's pension, what they keep and what rent
 *      takes are the model's, going short's note People's and its tooltip the split in full; the verdict is one sentence under 170 characters; the matrix has a column to
 *      each tier with earners (its icon, its wage), a row to each family shape in the two bands with its icon, and every cell is the month statementFor(...stage) leaves,
 *      blank where nobody lives and red or green by its sign; the "every household" row foots each column as the tier's row says, never $0 under a tier nobody earns in;
 *      the retired are cell(retiredShape, tier); each tile outside the families its model's figure; the switch to Months of cover shows monthsOfCover(...stage) per cell
 *      ("never short", blank) and stays across a month; a click on a cell opens its flow (HouseholdFlow.of), "Every number" says every line of statementFor() with the
 *      fee parts of Statement.feeParts(), a tier's head opens HouseholdFlow.ofTier's, a second click closes; the books' type is 10 px or more outside the flow's drawing; every
 *      FamilyStructure and PayTier has an icon (Icons.ofShape, ofTier); with none open the panel says where the books will stand, Wide shows the common household's.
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

    /** A door stands on a drawn alarm's row when it is within this of the alarm's line down the page (px): an alarm row's height. */
    static final double ALARM_ROW = 40;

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

    /* ===== 5. Services > Health (UX20: mockups 4 and 5; Health has no Books tab, its sheet is the overview's last line) ===== */

    static final String OVERVIEW = "services-health-overview", GENERAL = "services-health-general-care",
            CHILDCARE = "services-health-childcare", SENIOR = "services-health-senior-care", DEATH = "services-health-death-care";

    /** Health's pages: the walk's name and the page the system's own strip names. */
    static final String[][] HEALTH_PAGES = {{OVERVIEW, "Overview"}, {GENERAL, "General care"}, {CHILDCARE, "Childcare"}, {SENIOR, "Senior care"}, {DEATH, "Death care"}};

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

    /** Money as Services writes it in a head or a line: thousands of the model's, in dollars. */
    static String dollars(double thousands) { return Money.tightMoney(Money.toDollars(thousands)); }

    /**
     * The money a figure leads with ("$4,235 (US$3,000)": 4235), in dollars, and half the worth of its last digit, what its rounding may
     * hide; null where it leads with none.
     */
    static double[] leadingMoney(String figure) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^([-−])?\\$([0-9,]*)(\\.([0-9]+))?([kMB])?").matcher(figure == null ? "" : figure.trim());
        if (!m.find() || m.group(2).isEmpty() && m.group(3) == null) return null;
        double times = m.group(5) == null ? 1 : m.group(5).equals("k") ? 1e3 : m.group(5).equals("M") ? 1e6 : 1e9;
        String whole = m.group(2).replace(",", "");
        double v = Double.parseDouble((whole.isEmpty() ? "0" : whole) + (m.group(3) == null ? "" : m.group(3))) * times;
        return new double[] {m.group(1) != null ? -v : v, .5 * times * Math.pow(10, -(m.group(4) == null ? 0 : m.group(4).length()))};
    }

    /** A flow as Services writes it ("under 1", "3"). */
    static String flow(double v) { return ham.citybuildersim.ui.Pieces.flowText(v); }

    /** The ground as Services words it (Healthcare.plotsRemaining(), getBurials(), monthsOfPlotsLeft()): a figure for the head's BURIAL GROUND and Death care's big figure. */
    static String groundFigure() {
        Healthcare hc = g.getHealthcare();
        double plots = g.getBuildingManager().getCareCapacity(CareType.BURIAL);
        double months = hc.monthsOfPlotsLeft(plots);
        if (plots <= 0) return "no ground";
        if (Healthcare.plotsRemaining(plots, hc.getPlotsUsed()) < .5) return "full";
        if (!(hc.getBurials() > 0) || months > 1e9) return "not in use";
        return months >= 1200 ? "100+ years" : String.format("%,.0f mo", months);
    }

    /** A system's pages, each opened by its screen's own door, in both windows, in the panel and Wide: each is the page the strip names and every word of it fits (MoneyPagesCheck's fits). */
    static void pagesFit(String area, String[][] pages) throws Exception {
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            String at = String.format("%.0f x %.0f", w[0], w[1]);
            for (String[] p : pages) {
                b.open(p[0]);
                String[] now = b.servicesAt();
                check(area + " > " + p[1] + ": the screen's own door opens it, in the panel at " + at, now[1].equals(area) && now[2].equals(p[1]) && b.inPanel(), java.util.Arrays.toString(now));
                held(area + " > " + p[1] + " in the panel at " + at);
                b.wide();
                held(area + " > " + p[1] + " wide at " + at);
                b.frame.key(KeyCode.ESCAPE);
            }
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    /** A system's books sheet by its own door: its overview's last line, "Accounts", pressed; the sheet opens wide. */
    static void booksOf(String overview) throws Exception {
        b.open(overview);
        b.pressStarting("Accounts");
    }

    static void health() throws Exception {
        out.println("--- 5. Services > Health ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        Healthcare hc = g.getHealthcare();
        CausesOfDeath causes = g.getCausesOfDeath();
        Sickness sick = g.getSickness();
        int cares = CareType.values().length;
        double[] none = new double[cares], able = new double[cares];
        java.util.Arrays.fill(able, 1);
        String bad = Palette.BAD, warn = Palette.WARN;

        // Every page is opened by its own door and fits, in both windows, in the panel and Wide.
        pagesFit("Health", HEALTH_PAGES);

        // Each page's head says the model's own figures, each by its getter.
        b.open(OVERVIEW);
        List<String> words = b.words();
        check("overview: the head's OFF SICK is the sick rate (Health.getSickRate())", String.format("%.1f%%", g.getHealth().getSickRate() * 100).equals(after(words, "OFF SICK")), String.valueOf(after(words, "OFF SICK")));
        check("overview: the head's BURIAL GROUND is the ground in months (Healthcare.monthsOfPlotsLeft(), " + groundFigure() + ")", groundFigure().equals(after(words, "BURIAL GROUND")), String.valueOf(after(words, "BURIAL GROUND")));
        check("overview: the head's COST is what health costs the city as spending (Healthcare.getGrossCost(), " + dollars(-hc.getGrossCost()) + "), as Education's and Safety's",
                dollars(-hc.getGrossCost()).equals(after(words, "COST")), String.valueOf(after(words, "COST")));
        String healthNet = Money.toDollars(Math.abs(hc.getNetCost())) >= 1 ? netWord(hc.getNetCost()) + " " + dollars(Math.abs(hc.getNetCost())) + " a month" : "Break-even";
        check("overview: ...and under it the net by its sign (Healthcare.getNetCost(), \"" + healthNet + "\")",
                words.indexOf("COST") >= 0 && healthNet.equals(words.get(words.indexOf("COST") + 2)), words.indexOf("COST") < 0 ? "no COST" : String.valueOf(words.get(words.indexOf("COST") + 2)));
        check("overview: the head's FEES RECOVERED is the share of the cost fees cover (Healthcare.getCostRecovery(), " + PanelBench.pct(hc.getCostRecovery()) + ") and its note the fees (Healthcare.getFees(), " + dollars(hc.getFees()) + ")",
                PanelBench.pct(hc.getCostRecovery()).equals(after(words, "FEES RECOVERED")) && words.indexOf("FEES RECOVERED") >= 0 && dollars(hc.getFees()).equals(words.get(words.indexOf("FEES RECOVERED") + 2)), String.valueOf(after(words, "FEES RECOVERED")));
        for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
            boolean shortOf = !CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE && n.care() == care).met().enough();
            String who = care == CareType.CHILDCARE ? "Childcare coverage" : care == CareType.SENIOR ? "Senior care coverage" : "General care coverage";
            check("overview: " + care.getLabel() + " is an alarm with its Build exactly while the model says it is short (CityNeeds' served verdict, " + (shortOf ? "short" : "enough") + ")", b.says(who) == shortOf, words.toString());
        }
        // The bill's line says the books' own wages and buildings: a month of care with a payroll and an upkeep that differ, and no fee back.
        careMonth(hc, 7, 3, none, null, 0);
        b.open(OVERVIEW);
        words = b.words();
        check("fixture: the month's wages and buildings differ and no fee came back", hc.getPayroll() > 0 && hc.getUpkeep() > 0 && hc.getPayroll() != hc.getUpkeep() && hc.getFees() <= 0,
                hc.getPayroll() + " " + hc.getUpkeep() + " " + hc.getFees());
        check("overview: the bill is the last line, its wages, buildings and fees the books' (Healthcare.getPayroll(), getUpkeep(), getFees()), and \"Accounts\" is its door",
                b.says(dollars(hc.getPayroll()) + " wages, " + dollars(hc.getUpkeep()) + " buildings, " + dollars(hc.getFees()) + " back in fees (" + PanelBench.pct(hc.getCostRecovery()) + ")")
                && b.downPage("Accounts") > b.downPage("CAUSES OF DEATH") && b.downPage("Accounts") > b.downPage("CARE COVERAGE"), words.toString());
        b.open(GENERAL);
        words = b.words();
        String generalRing = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE && n.care() == CareType.GENERAL).met().figure();
        check("general care: the head's ring is the served share the model gives (" + generalRing + ") and its companions are Sickness' own: SICK peopleSick(), RECOVERED getLastRecovery(), ILL TWO MONTHS peoplePastTwoMonths(), DIED OF IT getLastDeaths()",
                generalRing.equals(after(words, "GENERAL CARE")) && Money.people(sick.peopleSick(g.getCohorts())).equals(after(words, "SICK"))
                && PanelBench.pct(sick.getLastRecovery()).equals(after(words, "RECOVERED")) && Money.people(sick.peoplePastTwoMonths(g.getCohorts())).equals(after(words, "ILL TWO MONTHS"))
                && flow(sick.getLastDeaths()).equals(after(words, "DIED OF IT")), words.toString());
        check("general care: its fee is the model's (Healthcare.feeNow(GENERAL), " + Money.cash(hc.feeNow(CareType.GENERAL)) + " a visit), under a fold", b.says("fees · " + Money.cash(hc.feeNow(CareType.GENERAL)) + " a visit"), words.toString());
        double childCover = hc.getCoverage(CareType.CHILDCARE), seniorCover = hc.getCoverage(CareType.SENIOR);
        b.open(CHILDCARE);
        words = b.words();
        check("childcare: the head's companions are the model's: INFANT DEATHS Healthcare.mortalityFactor(BABY), BIRTHS Healthcare.birthFactor(), A PLACE'S FEE Healthcare.feeNow(CHILDCARE)",
                PanelBench.times(Healthcare.mortalityFactor(AgeBand.BABY, childCover, .5, 0)).equals(after(words, "INFANT DEATHS"))
                && PanelBench.times(Healthcare.birthFactor(childCover)).equals(after(words, "BIRTHS")) && Money.cash(hc.feeNow(CareType.CHILDCARE)).equals(after(words, "A PLACE'S FEE")), words.toString());
        b.open(SENIOR);
        words = b.words();
        check("senior care: the head's companions are the model's: SENIOR DEATHS Healthcare.mortalityFactor(SENIOR), MIGRATION · HOUSING EFFECT Migration.seniorCarePull()",
                PanelBench.times(Healthcare.mortalityFactor(AgeBand.SENIOR, 0, .5, seniorCover)).equals(after(words, "SENIOR DEATHS"))
                && String.format("%+.1f%%", (Migration.seniorCarePull(seniorCover) - 1) * 100).equals(after(words, "MIGRATION · HOUSING EFFECT")), words.toString());
        b.open(DEATH);
        words = b.words();
        check("death care: the head's big figure is the ground (" + groundFigure() + "), its companions Healthcare.getCremationUtilisation() and getFuneralFees()",
                groundFigure().equals(after(words, "DEATH CARE")) && PanelBench.pct(hc.getCremationUtilisation()).equals(after(words, "CREMATORIA"))
                && dollars(hc.getFuneralFees()).equals(after(words, "FUNERAL FEES")), words.toString());

        // The head's LEAST SERVED companion holds the served share of the least served care, before the page's sections.
        b.open(OVERVIEW);
        String served = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE).met().figure();
        check("overview: the head's LEAST SERVED companion holds the served share of the least served care (" + served + ", CityNeeds.least(): the verdict's figure)",
                served.equals(after(b.words(), "LEAST SERVED")), String.valueOf(after(b.words(), "LEAST SERVED")));
        check("...and it is first on the page, above the sick rate's bar", b.downPage("LEAST SERVED") >= 0
                && b.downPage("LEAST SERVED") < b.downPage("CAUSES OF ILLNESS"));
        for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
            String ring = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE && n.care() == care).met().figure();
            check("overview: " + care.getLabel() + "'s card says what the model serves (" + ring + ")", b.words().contains(ring));
        }

        // A care at 1% is the page's figure: the head's big figure in its tone, and the Health tab's worst figure.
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
        List<String> styles = b.stylesOf(one);
        check("childcare: its " + one + " is the head's big figure, in the bad tone", one.equals(after(b.words(), "CHILDCARE")) && !styles.isEmpty() && styles.get(0).contains(bad), styles.toString());
        check("...and the Health tab says it again, as the worst figure (\"" + one + " · short\")", b.words().stream().anyMatch(w -> w.startsWith(one) && w.endsWith("short")), b.words().toString());
        check("...and no page line says there are enough places while the ring is short", !b.says("Full coverage"));
        String turned = Money.people(hc.getPricedOut(CareType.CHILDCARE)) + " of them priced out";
        check("...and the funnel's short line says how many the fee turned away (" + turned + ", Healthcare.getPricedOut(CHILDCARE))", saying(turned) == 1, b.words().toString());
        check("...and the chip says the places it is short of, with the page's Build", b.words().stream().anyMatch(w -> w.startsWith("short by ") && w.endsWith(" places"))
                && java.util.Collections.frequency(b.buildButtons(), PanelBench.buildFor()) >= 1, b.buildButtons().toString());
        b.open(OVERVIEW);
        check("overview: the thinnest care is the head's LEAST SERVED companion, in the bad tone too", one.equals(after(b.words(), "LEAST SERVED")) && b.styleOf(one) != null && b.styleOf(one).contains(bad));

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
                CausesOfDeath.killsAboveToday(CausesOfDeath.Cause.TB, month) && b.says("TB · 1 year or longer")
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

        // The books: today's sheet, kept as it was, opened wide by the overview's last line (Health has no Books tab), the chart then the statement's lines.
        booksOf(OVERVIEW);
        String[] sheet = b.servicesAt();
        check("books: \"Accounts\" opens Health's Books sheet, and wide", sheet[1].equals("Health") && sheet[2].equals("Books") && !b.inPanel(), java.util.Arrays.toString(sheet));
        for (String line : List.of("What care charges for", "Treatment fees", "Funeral fees", "Fees collected", "What it costs", "Wages", "Buildings", "Gross cost", "Fees back", "Net cost to the city",
                "Which kind of care the money goes on")) {
            check("books wide: the statement says \"" + line + "\" with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase(line)));
        }
        check("books wide: Treatment fees, Funeral fees and Fees collected are the model's (Healthcare.getTreatmentFees(), getFuneralFees(), getFees())",
                b.words().contains(dollars(hc.getTreatmentFees())) && b.words().contains(dollars(hc.getFuneralFees())) && b.words().contains(dollars(hc.getFees())), b.words().toString());
        check("...the chart is above the statement, and nothing hides behind \"details\"", b.pictures() > 0 && b.downPage("it costs") < b.downPage("Wages")
                && !b.says("details"));
        check("books wide: the statement's lines are there too", b.words().contains("Gross cost") && b.words().contains("Net cost to the city") && !b.says("details"));
        held("books wide (Health)");
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        held("books wide (Health) at " + WINDOWS[1][0] + " x " + WINDOWS[1][1]);
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        // ...and the old doors, a page named Books and the strip's, open the same sheet.
        b.open(OVERVIEW);
        b.openServices("Health", "Books");
        check("the old door Health > Books lands on the Books sheet", b.servicesAt()[1].equals("Health") && b.servicesAt()[2].equals("Books") && b.says("Gross cost"), java.util.Arrays.toString(b.servicesAt()));
        b.open(OVERVIEW);
        check("Health's strip has no Books tab: its pages are the five", b.pages("services").stream().filter(p -> p.startsWith("services-health-")).count() == HEALTH_PAGES.length
                && b.pages("services").stream().noneMatch(p -> p.equals("services-health-books")));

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
        check("overview: the death care card, the ground alarm and the head's BURIAL GROUND say full, not the dead dealt with", java.util.Collections.frequency(b.words(), "full") >= 3 && b.says(PanelBench.groundFullWords()), String.valueOf(java.util.Collections.frequency(b.words(), "full")));
        check("...and the head's BURIAL GROUND is full, in the warning tone", "full".equals(after(b.words(), "BURIAL GROUND")) && b.styleOf("full") != null && b.styleOf("full").contains(warn));
        b.open(DEATH);
        check("death care: the head's figure and the notice say the ground is full", java.util.Collections.frequency(b.words(), "full") >= 1 && saysAny("every burial plot is taken")
                && b.says("the ground is full") && "full".equals(after(b.words(), "DEATH CARE")) && b.styleOf("full") != null && b.styleOf("full").contains(warn), b.words().toString());
        b.wide();
        check("death care wide: the ground's figure and notice say it too", b.words().contains("full") && b.says("the ground is full"));
        b.frame.key(KeyCode.ESCAPE);

        // ...and the ovens near full under it: both words, the ground's and the ovens', on every Health page that has the notices.
        ovens(hc, Healthcare.STRAINED);
        check("fixture: the ground is full and the ovens take all of the dead at " + Math.round(hc.getCremationUtilisation() * 100) + "%", b.groundFull() && hc.isStrained() && hc.getDeathCareRatio() == 1);
        for (String page : List.of(OVERVIEW, DEATH)) {
            b.open(page);
            for (boolean wide : new boolean[] {false, true}) {
                if (wide) b.wide();
                // The overview's one ground alarm says both facts in its own words (every plot taken, the crematoria's use); Death care keeps its two notices.
                check(page + (wide ? " wide" : "") + ": a full ground with the ovens at 90% says both, the ground is full and death care is filling up",
                        page.equals(OVERVIEW) ? saysAny("every burial plot is taken") && saysAny("the crematoria at " + PanelBench.pct(hc.getCremationUtilisation()).toLowerCase())
                        : saysAny("the ground is full") && saysAny("death care is filling up"), b.words().toString());
                held(page + (wide ? " wide" : "") + " with a full ground and the ovens near full");
                if (wide) b.frame.key(KeyCode.ESCAPE);
            }
        }
        // People says it by its worst three alarms and its one care line (UX20: People's alarms are the three worst, and the care line says "death full").
        for (boolean wide : new boolean[] {false, true}) {
            b.open("people");
            if (wide) b.wide();
            List<PanelBench.AlarmFacts> al = b.alarms();
            int groundAt = -1, fillingAt = -1;
            for (int i = 0; i < al.size(); i++) {
                if (al.get(i).kind().equals("ground")) groundAt = i;
                if (al.get(i).kind().equals("filling")) fillingAt = i;
            }
            String form = "people" + (wide ? " wide" : "");
            check(form + ": a full ground with the ovens at 90%: the care line says death full, and each of the ground's and the ovens' alarms is drawn exactly while it is among the worst three (the ground is " + (groundAt + 1) + ", filling up " + (fillingAt + 1) + " of " + al.size() + ")",
                    groundAt >= 0 && fillingAt >= 0 && b.says("death " + b.careRings().get(3)[1]) && b.careRings().get(3)[1].equals("full")
                    && b.says(al.get(groundAt).line()) == (groundAt < 3) && b.says(al.get(fillingAt).line()) == (fillingAt < 3)
                    && al.get(groundAt).line().contains("the ground is full") && al.get(fillingAt).figure().equals(PanelBench.pct(hc.getCremationUtilisation())), al.toString());
            held(form + " with a full ground and the ovens near full");
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }
        // ...and past full: somebody lies unburied, and the same ground is red.
        ovens(hc, 2);
        check("fixture: half of the dead have no oven and no plot", b.groundFull() && hc.getDeathCareRatio() < 1 && hc.getUnburied() > 0, String.valueOf(hc.getDeathCareRatio()));
        card = b.deathCard();
        check("...the ground's colour is red while not all of the dead are dealt with, and so is the card's ring, the share dealt with", b.groundFullTone().equals(bad) && card.tone().equals(bad)
                && Math.abs(card.arc() - hc.getDeathCareRatio()) < 1e-9 && !card.ring().equals("full") && card.warns(), card.toString());
        b.open(OVERVIEW);
        check("overview: somebody lies unburied, so the head's UNBURIED is the model's count (Healthcare.getUnburied(), " + Money.people(hc.getUnburied()) + ") in the bad tone, and no BURIAL GROUND companion",
                Money.people(hc.getUnburied()).equals(after(b.words(), "UNBURIED")) && b.styleOf(Money.people(hc.getUnburied())) != null && b.styleOf(Money.people(hc.getUnburied())).contains(bad)
                && !b.words().contains("BURIAL GROUND"), b.words().toString());
        quietGround(hc);

        // Nothing spent and nothing back: one line, no chart.
        careMonth(hc, 0, 0, none, null, 0);
        check("fixture: Health spends nothing and takes nothing", hc.getGrossCost() <= 0 && hc.getFees() <= 0);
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
            b.open(OVERVIEW);
            check("overview: the bill is ONE line (\"" + line + "\"), and no other", java.util.Collections.frequency(b.words(), line) == 1 && !b.says(other), b.words().toString());
            booksOf(OVERVIEW);
            check("books: nothing spent is ONE line (\"" + line + "\"), and no picture", java.util.Collections.frequency(b.words(), line) == 1 && !b.says(other)
                    && b.picturesBelow("Overview") == 0 && !b.says("Gross cost") && !b.says("it costs"), String.valueOf(b.picturesBelow("Overview")));
            check("books wide: the same one line, and no chart of costs", java.util.Collections.frequency(b.words(), line) == 1 && !b.says("it costs") && !b.inPanel());
            b.frame.key(KeyCode.ESCAPE);
        }
    }

    /* ===== 6. Services > Education (UX20: mockup 6; Education has no Books tab, its sheet is the overview's last line) ===== */

    static final String E_OVERVIEW = "services-education-overview", E_SCHOOLS = "services-education-schools", E_AFTER = "services-education-after-school";

    /** Education's pages: the walk's name and the page the system's own strip names. */
    static final String[][] EDUCATION_PAGES = {{E_OVERVIEW, "Overview"}, {E_SCHOOLS, "Schools"}, {E_AFTER, "After school"}};

    /** The words of a stage's step on the ladder from its name: who it teaches, out of how many, its seat's price, what that is, who pays it (seven words with the name). */
    static List<String> stepOf(List<String> words, EducationType stage) {
        int i = words.indexOf(stage.getLabel());
        return i < 0 ? List.of() : words.subList(i, Math.min(words.size(), i + 7));
    }

    /** One complete notice on each eligible rung, no second or partial notice anywhere else on the page. */
    static void unbuiltNotices(String form, List<EducationType> nobody) throws Exception {
        List<String> words = b.words();
        String notice = "Unbuilt · No expected enrolment";
        java.util.function.Predicate<String> unbuilt = w -> w.contains("Unbuilt") || w.contains("No expected enrolment");
        List<String> all = words.stream().filter(unbuilt).toList();
        var rows = g.getEducation().schoolingLadder(g.getLabourMarket(), AdultStage.YOUNG).rows();
        List<EducationType> right = new ArrayList<>();
        int cursor = 0;
        for (int i = 0; i < rows.size(); i++) {
            SchoolingLadder.Row row = rows.get(i);
            if (!row.qualification().isAdult()) continue;
            int start = words.subList(cursor, words.size()).indexOf(row.label());
            if (start < 0) break;
            cursor += start + 1;
            List<String> rest = words.subList(cursor, words.size());
            int limit = i + 1 < rows.size() ? rest.indexOf(rows.get(i + 1).label()) : rest.size();
            if (limit < 0) break;
            if (rest.subList(0, limit).stream().filter(unbuilt).toList().equals(List.of(notice))) right.add(row.qualification());
        }
        check("WRD1-C 17 " + form + " exactly one unbuilt notice for each course with no expected enrolment (" + nobody.size() + ")",
                all.equals(java.util.Collections.nCopies(nobody.size(), notice)) && right.containsAll(nobody),
                "expected " + nobody + ", once on " + right + ", all notices " + all);
    }

    /** A school of the adult courses the city has none of (no seat, nobody in class), and whether somebody would come to one built today. */
    static List<EducationType> unbuiltCourses(boolean wouldCome) {
        List<EducationType> out = new ArrayList<>();
        for (EducationType t : EducationType.values()) {
            if (!t.isAdult() || g.getBuildingManager().getBuiltEducationPlaces()[t.ordinal()] > 0 || g.getEducation().getEnrolled(t) > 0) continue;
            if ((CityNeeds.wouldCome(g, t) >= .5) == wouldCome) out.add(t);
        }
        return out;
    }

    /** The adult courses the city has built (a seat, or somebody in class). */
    static int coursesBuilt() {
        int n = 0;
        for (EducationType t : EducationType.values()) {
            if (t.isAdult() && (g.getBuildingManager().getBuiltEducationPlaces()[t.ordinal()] > 0 || g.getEducation().getEnrolled(t) > 0)) n++;
        }
        return n;
    }

    /** The posts a step of the qualification ladder says, the figure People > Work shows: the band's open posts, a licence's own posts. */
    static double peopleWorkPosts(SchoolingLadder.Row row) throws Exception {
        return row.qualification().isProfessional() ? g.getPopulationManager().getJobs()[row.job().ordinal()] : b.peopleWorkOpen(WageBand.of(row.job()));
    }

    /** After school's lines, one to a step of the ladder, in the ladder's order ("pays $190 · 60 months · fees ... · 117 posts · 125 holders"). */
    static List<String> stepLines() throws Exception {
        return b.words().stream().filter(w -> w.startsWith("pays ")).toList();
    }

    /** The month's books put as the model's own restore takes them: payroll, upkeep, what the city forgave and the tuition collected, in thousands; the pipeline left as it stands. */
    static void books(Education ed, double payroll, double upkeep, double forgave, double tuition) throws Exception {
        double[] state = ed.getState().clone();
        int at = 1 + ed.getEverGraduated().length;
        for (EducationType t : EducationType.values()) at += ed.cohortsInFlight(t).length;
        state[at] = payroll;
        state[at + 1] = upkeep;
        state[at + 2] = forgave;
        state[at + 3] = tuition;
        FollowBench.fx(() -> { ed.restore(state); return null; });
        b.frame.redraw();
    }

    /** The words from the first that reads exactly this up to the first that reads exactly that, in the page's own order (the legend of a bar stands under its figure). */
    static List<String> inOrder(List<String> words, String from, String to) {
        int a = words.indexOf(from), z = words.indexOf(to);
        return a < 0 || z < a ? List.of() : words.subList(a, z);
    }

    /** The word the net of the schools gets by its sign. */
    static String netWord(double net) {
        double d = Money.toDollars(net);
        return d >= 1 ? "net cost" : d <= -1 ? "net surplus" : "net nothing";
    }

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
        PanelBench.serviceReadings(PanelPagesCheck::check);
        out.println("--- 6. Services > Education ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        BuildingManager bm = g.getBuildingManager();
        Education ed = g.getEducation();
        PopulationManager pm = g.getPopulationManager();
        String build = PanelBench.buildFor(), bad = Palette.BAD;
        EducationType[] stages = {EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH};
        EducationType[] pros = {EducationType.MEDICAL, EducationType.LAW, EducationType.BUSINESS, EducationType.ENGINEERING};

        // Every page is opened by its own door and fits, in both windows, in the panel and Wide; the old pages' doors open their new homes.
        pagesFit("Education", EDUCATION_PAGES);
        for (String[] door : new String[][] {{"Basic ladder", "Schools"}, {"College", "After school"}, {"University", "After school"}, {"Professions", "After school"}}) {
            b.openServices("Education", door[0]);
            check("the old door Education > " + door[0] + " lands on " + door[1], b.servicesAt()[1].equals("Education") && b.servicesAt()[2].equals(door[1]), java.util.Arrays.toString(b.servicesAt()));
        }
        b.openServices("Education", "Books");
        check("the old door Education > Books lands on the Books sheet", b.servicesAt()[1].equals("Education") && b.servicesAt()[2].equals("Books") && b.says("Gross cost"), java.util.Arrays.toString(b.servicesAt()));
        b.open(E_OVERVIEW);
        check("Education's strip is its three pages: no Books tab and none of Basic ladder, College, University or Professions", b.pages("services").stream().filter(p -> p.startsWith("services-education-")).toList()
                .equals(List.of(E_OVERVIEW, E_SCHOOLS, E_AFTER)), b.pages("services").toString());
        b.open(E_AFTER);
        check("Policy > Wages has no \"The ladder\" page, and After school has the ladder", !PanelBench.policyWagePages().contains("The ladder") && b.says("QUALIFICATIONS"), PanelBench.policyWagePages().toString());

        // The overview's head and the ladder's steps say the model's own figures; each step is priced as its own seat.
        b.open(E_OVERVIEW);
        List<String> words = b.words();
        double diplomas = ed.getNewDiplomas();
        check("overview: the head's big figure is the basic ladder served (Education.basicCoverage(), " + CityNeeds.servedPct(ed.basicCoverage()) + ")",
                CityNeeds.servedPct(ed.basicCoverage()).equals(after(words, "SCHOOL COVERAGE")), String.valueOf(after(words, "SCHOOL COVERAGE")));
        check("overview: the head's companions are the model's: DIPLOMAS Education.getNewDiplomas(), ADULTS IN CLASS getStudying(), NEW LICENCES getLicences(), TUITION IN getFees()",
                (Double.isFinite(diplomas) ? flow(diplomas) : "—").equals(after(words, "DIPLOMAS"))
                && Money.people(java.util.Arrays.stream(ed.getStudying()).sum()).equals(after(words, "ADULTS IN CLASS"))
                && (Double.isFinite(diplomas) ? flow(java.util.Arrays.stream(ed.getLicences()).sum()) : "—").equals(after(words, "NEW LICENCES"))
                && ((ed.getFees() > 0 ? "+" : "") + dollars(ed.getFees())).equals(after(words, "TUITION IN")), words.toString());
        check("fixture: the three stages have prices of their own, and the dial is neither all nor nothing", ed.feeFor(EducationType.HIGH) != ed.feeFor(EducationType.ELEMENTARY)
                && ed.getTuitionSubsidy() > 0 && ed.getTuitionSubsidy() < 1, ed.feeFor(EducationType.HIGH) + " " + ed.feeFor(EducationType.ELEMENTARY));
        for (EducationType stage : stages) {
            List<String> step = stepOf(words, stage);
            check("overview: " + stage.getLabel() + "'s step has its own seat's price (Education.feeFor(" + stage + "), " + Money.cash(ed.feeFor(stage)) + "), the household's share (outOfPocket(), "
                    + Money.cash(ed.outOfPocket(stage)) + ") and the city's, the subsidy's dial (getTuitionSubsidy(), " + PanelBench.pct(ed.getTuitionSubsidy()) + ")",
                    step.size() == 7 && step.get(3).equals(Money.cash(ed.feeFor(stage))) && step.get(5).equals("Household " + Money.cash(ed.outOfPocket(stage)))
                    && step.get(6).equals("City " + PanelBench.pct(ed.getTuitionSubsidy())), step.toString());
            check("overview: " + stage.getLabel() + "'s seat split is the dial's: the household's share and the city's make the price (Education.outOfPocket() = feeFor() x (1 - getTuitionSubsidy()))",
                    Math.abs(ed.outOfPocket(stage) - ed.feeFor(stage) * (1 - ed.getTuitionSubsidy())) < 1e-9);
        }
        check("overview: the high school's price is not every step's (each step is its own seat)", !stepOf(words, EducationType.ELEMENTARY).get(3).equals(stepOf(words, EducationType.HIGH).get(3)), words.toString());
        double dial = ed.getTuitionSubsidy();
        FollowBench.fx(() -> { ed.setTuitionSubsidy(.25); return null; });
        b.frame.redraw();
        List<String> moved = b.words();
        check("fixture: the subsidy is moved to a quarter, and every step says the city pays it and the household the rest",
                stages.length == java.util.Arrays.stream(stages).filter(s -> stepOf(moved, s).size() == 7 && stepOf(moved, s).get(6).equals("City " + PanelBench.pct(.25))
                        && stepOf(moved, s).get(5).equals("Household " + Money.cash(ed.outOfPocket(s)))).count(), moved.toString());
        FollowBench.fx(() -> { ed.setTuitionSubsidy(dial); return null; });
        b.frame.redraw();
        b.open(E_AFTER);
        words = b.words();
        int builtNow = coursesBuilt(), adults = (int) java.util.Arrays.stream(EducationType.values()).filter(EducationType::isAdult).count();
        check("after school: the head's big figure counts the schools above the ladder that stand (" + builtNow + " of " + adults + ")", (builtNow == 0 ? "none" : String.valueOf(builtNow)).equals(after(words, "AFTER SCHOOL")), String.valueOf(after(words, "AFTER SCHOOL")));
        check("after school: the head's companions are the model's: DIPLOMA-HOLDERS Education.eligibleFor(COLLEGE), SEAT SUBSIDY getTuitionSubsidy()",
                Money.people(ed.eligibleFor(EducationType.COLLEGE, pm)).equals(after(words, "DIPLOMA-HOLDERS")) && PanelBench.pct(ed.getTuitionSubsidy()).equals(after(words, "SEAT SUBSIDY")), words.toString());
        SchoolingLadder.View view = ed.schoolingLadder(g.getLabourMarket(), AdultStage.YOUNG);
        List<String> lines = stepLines();
        check("fixture: After school has one line to each step of the ladder (" + view.rows().size() + ")", lines.size() == view.rows().size(), lines.toString());
        for (int i = 0; i < view.rows().size() && i < lines.size(); i++) {
            SchoolingLadder.Row row = view.rows().get(i);
            double posts = peopleWorkPosts(row);
            String said = Money.people(posts) + (Math.round(posts) == 1 ? " post" : " posts");
            check("after school: " + row.label() + "'s posts are People > Work's (" + (row.qualification().isProfessional() ? "PopulationManager.getJobs(), the profession table's" : "PopulationManager.staffablePostsByBand(), the skill ladder's open")
                    + ", " + said + "), its fees the model's (SchoolingLadder.Row.fees(), " + Money.money(row.fees()) + ")", lines.get(i).contains(" · " + said + " · ")
                    && (row.months() == 0 || lines.get(i).contains("fees " + Money.money(row.fees()))), lines.get(i));
        }
        check("after school: no step says \"posts for graduates\" for what a school's graduates would fill", !b.says("posts for graduates"));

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
        check("...and the overview's money line says what those schools cost: nothing, the tuition billed and what the city forgave (Education.getFees(), getSubsidy())",
                b.says("Founding schools · No cost · Tuition " + dollars(ed.billedAt(ed::getTuitionScaleOf)) + " · Households " + dollars(ed.getFees()) + " · Subsidy " + dollars(ed.getSubsidy())), b.words().toString());
        booksOf(E_OVERVIEW);
        check("founding schools: the books never say that no school stands, nor that a share of no cost came back, and say what those schools cost the city",
                !b.says("school stands;") && !b.says("comes back in tuition") && b.says("the founding schools cost it nothing") && b.servicesAt()[2].equals("Books") && !b.inPanel(), b.words().toString());
        check("...and the sheet's net is a surplus here, worded so (Education.getNetCost() < 0: tuition on schools that cost nothing)", ed.getNetCost() < 0 && b.words().contains("Net surplus to the city") && !b.words().contains("Net cost to the city"), b.words().toString());
        b.open(E_OVERVIEW);
        b.wide();
        b.pressStarting("Accounts");
        check("...nor from Wide's own overview", !b.says("school stands;") && !b.says("comes back in tuition") && b.says("the founding schools cost it nothing"), b.words().toString());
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
        check("no school: the head's big figure is the ladder served (" + served + "), in the bad tone, and its sentence says \"" + b.noLadder() + "\"",
                served.equals(after(b.words(), "SCHOOL COVERAGE")) && b.styleOf(served) != null && b.styleOf(served).contains(bad) && b.says(b.noLadder()), b.words().toString());
        check("...and it is the first thing on the page, above the ladder's group", b.downPage(b.noLadder()) >= 0 && b.downPage(b.noLadder()) < b.downPage("SCHOOLS"));
        check("...and no stage of the ladder is a ring of 0%", !b.says("taught 0"), b.words().toString());
        b.open(E_SCHOOLS);
        check("schools: no school is one line, with no bar of a stage", saying(b.noLadder()) == 1 && b.pictures() == 0 && !b.says("to teach") && !b.says("seats ·"), b.words().toString());
        b.wide();
        check("schools wide: the same one line, no empty track, and the line says no school stands", saying(b.noLadder()) == 1 && !b.says("to teach") && saysAny(PanelBench.noSchool().toLowerCase()));
        b.frame.key(KeyCode.ESCAPE);
        booksOf(E_OVERVIEW);
        check("books: no school and nothing spent is ONE line, and no picture (below the sheet's tabs: the figures row above them draws its own)", saying(PanelBench.noSchoolBooks()) == 1 && b.picturesBelow("Overview") == 0
                && !b.says("Gross cost") && !b.says("they cost"), b.words().toString());
        check("books wide: the same one line, and no chart of costs", saying(PanelBench.noSchoolBooks()) == 1 && !b.says("they cost") && !b.says("Gross cost") && !b.inPanel());
        b.frame.key(KeyCode.ESCAPE);
        b.open(E_OVERVIEW);
        check("overview: the money line is that one line (\"" + PanelBench.noSchoolBooks() + "\")", saying(PanelBench.noSchoolBooks()) == 1, b.words().toString());
        // ...and the founding schools before a month has billed anybody at them: nothing spent and nothing billed is one line, and it is true of them.
        bm.setFoundingSchools(FoundingSchools.TODAY);
        b.frame.redraw();
        check("overview: the founding schools with nothing billed yet are ONE line that says what they cost, not that no school stands",
                saying(PanelBench.foundingBooks()) == 1 && saying(PanelBench.noSchoolBooks()) == 0, b.words().toString());
        booksOf(E_OVERVIEW);
        check("books: the founding schools with nothing billed yet are ONE line that says what they cost, not that no school stands, and no picture (below the sheet's tabs: the figures row above them draws its own)",
                saying(PanelBench.foundingBooks()) == 1 && saying(PanelBench.noSchoolBooks()) == 0 && b.picturesBelow("Overview") == 0, b.words().toString());
        b.frame.key(KeyCode.ESCAPE);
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
        List<EducationType> wanted = unbuiltCourses(true), nobody = unbuiltCourses(false);
        int rows = Math.min(PanelBench.wouldComeRows(), wanted.size());
        check("overview: a build button for each school somebody would come to (" + rows + " of " + wanted.size() + ", the most the group draws is " + PanelBench.wouldComeRows() + "), none for a stage that is served and none where nobody would",
                java.util.Collections.frequency(b.buildButtons(), build) == rows && wanted.contains(EducationType.COLLEGE), b.buildButtons().toString());
        List<String> groupWords = b.words();
        check("...and each school nobody would come to is in the group's one line, as \"nobody\"", nobody.stream().allMatch(t -> groupWords.stream().anyMatch(w -> w.contains(t.getLabel() + " nobody"))), groupWords.toString());
        b.open(E_SCHOOLS);
        check("schools: every stage is served, so it does not say it is held up", !b.says("held up by"));
        b.wide();
        check("schools wide: nor does the wide page", !b.says("held up by") && !b.says("the narrowest stage"));
        check("schools wide: ...and its table marks no stage, the narrowest neither (amber whatever it served, until UX17)", ladderTone(ed.basicBottleneck()).contains(Palette.TEXT_BODY),
                ladderTone(ed.basicBottleneck()));
        b.frame.key(KeyCode.ESCAPE);

        // The courses above the ladder are rungs of After school: a course somebody would come to says how many and has its Build, one nobody would says so and has none.
        b.open(E_AFTER);
        SchoolingLadder.Row collegeRow = ed.schoolingLadder(g.getLabourMarket(), AdultStage.YOUNG).row(EducationType.COLLEGE);
        double openings = CityNeeds.hires(g, EducationType.COLLEGE, 1);
        String openingsWords = Money.people(openings) + (Math.round(openings) == 1 ? " opening for graduates" : " openings for graduates");
        check("after school: the college somebody would come to has its Build and says how many would come (CityNeeds.wouldCome(), " + Money.people(CityNeeds.wouldCome(g, EducationType.COLLEGE)) + ") and its seat's price (SchoolingLadder.Row.fees(), " + Money.money(collegeRow.fees()) + ")",
                java.util.Collections.frequency(b.buildButtons(), build) == wanted.size() && b.says(Money.people(CityNeeds.wouldCome(g, EducationType.COLLEGE)) + " would come")
                && b.says("fees " + Money.money(collegeRow.fees())), b.buildButtons() + " " + b.words());
        check("after school: the college's graduates are \"" + openingsWords + "\" (CityNeeds.hires()), never posts", b.says(" · " + openingsWords) && !b.says(Money.people(openings) + " posts for"), b.words().toString());
        List<String> universityRung = b.wordsBetween("University", "Medical school");
        check("after school: the university, which nobody would come to, says so and has no Build in its rung", universityRung.contains("Unbuilt · No expected enrolment") && !universityRung.contains(build), universityRung.toString());
        check("after school: the unbuilt courses without enrolment include all professions", nobody.containsAll(java.util.Arrays.asList(pros)));
        unbuiltNotices("panel", nobody);
        check("after school: the seat's price stands once to a step with a course", stepLines().stream().filter(w -> w.contains(" · fees ")).count() == (int) ed.schoolingLadder(g.getLabourMarket(), AdultStage.YOUNG).rows().stream().filter(r -> r.months() > 0).count(), stepLines().toString());
        b.wide();
        check("after school wide: the same rungs, the college's Build and the university's none (and the page's own head Build besides)", java.util.Collections.frequency(b.buildButtons(), build) == wanted.size() + 1 && b.says("Unbuilt · No expected enrolment"), b.buildButtons().toString());
        unbuiltNotices("wide", nobody);
        b.frame.key(KeyCode.ESCAPE);

        // The books: today's sheet, wide, by the overview's last line; the statement's lines are on it with no click, the chart above them.
        booksOf(E_OVERVIEW);
        String netLabel = ed.getNetCost() > 0 ? "Net cost to the city" : "Net surplus to the city";
        for (String line : List.of("What tuition raises", "Billed in tuition", "Households paid", "The city forgave", "What it costs", "Teachers", "Buildings", "Gross cost", "Tuition collected", netLabel, "Which schools the money goes on")) {
            check("books wide: the statement says \"" + line + "\" with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase(line)));
        }
        check("books wide: Gross cost, Tuition collected and the net are the model's (Education.getGrossCost(), getFees(), getNetCost())",
                b.words().contains(dollars(-ed.getGrossCost())) && b.words().contains(dollars(ed.getFees())) && b.words().contains(dollars(-ed.getNetCost())), b.words().toString());
        check("...the chart is above the statement, and nothing hides behind \"details\"", b.pictures() > 0 && b.downPage("they cost") < b.downPage("Gross cost") && !b.says("details"));
        check("books wide: the statement's lines are there too", b.words().contains("Gross cost") && b.words().contains(netLabel) && !b.says("details"));
        check("fixture: the city forgave some of the tuition, and the sheet is wide", ed.getSubsidy() > 0 && !b.inPanel(), String.valueOf(ed.getSubsidy()));
        List<String> back = inOrder(b.words(), "tuition back", ed.getNetCost() > 0 ? "net cost to the city a month" : "net surplus to the city a month");
        check("books wide: the \"tuition back\" bar holds only the households' share (Education.getFees(), " + dollars(ed.getFees()) + ", never getFees() + getSubsidy() = " + dollars(ed.getFees() + ed.getSubsidy()) + ")",
                dollars(ed.getFees()).equals(after(b.words(), "tuition back")) && back.contains("households paid") && !back.contains(dollars(ed.getFees() + ed.getSubsidy()))
                && back.stream().noneMatch(w -> w.toLowerCase().contains("forgave") || w.equalsIgnoreCase("the city")), back.toString() + " " + after(b.words(), "tuition back"));
        held("books wide (Education)");
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        held("books wide (Education) at " + WINDOWS[1][0] + " x " + WINDOWS[1][1]);
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.frame.key(KeyCode.ESCAPE);

        // The money by its sign: the bill is Education.getGrossCost(), the tuition getFees(), and the net is a cost or a surplus as it is one.
        // The month's books put as the model's own restore takes them (a cost that tuition does not meet; tuition that is more than the cost), the pipeline as it stands.
        java.util.Set<String> signs = new java.util.HashSet<>();
        for (double[] bk : new double[][] {{10, 5, 3, 1}, {1, .5, 3, 5}}) {
            books(ed, bk[0], bk[1], bk[2], bk[3]);
            double net = ed.getNetCost();
            String word = netWord(net);
            signs.add(word);
            b.open(E_OVERVIEW);
            check("overview: with the books at a bill of " + dollars(ed.getGrossCost()) + " and tuition of " + dollars(ed.getFees()) + ", the money line says the bill (Education.getGrossCost()), the tuition in (getFees()) and the net by its sign (" + word + ")",
                    b.says("Cost " + dollars(ed.getGrossCost()) + " · Teachers " + dollars(ed.getPayroll()) + " · Buildings " + dollars(ed.getUpkeep()) + " · Fees " + dollars(ed.getFees()))
                    && b.says(word + " " + Money.tightMoney(Math.abs(Money.toDollars(net))) + " a month") && !b.says(word.equals("net cost") ? "net surplus" : "net cost"), b.words().toString());
            check("overview: ...and the money group's own figure is the net in the money's sign (Education.getNetCost(), " + (net > 0 ? "" : "+") + dollars(-net) + ")", b.says((net > 0 ? "" : "+") + dollars(-net) + " a month"), b.words().toString());
            booksOf(E_OVERVIEW);
            String sheetNet = net > 0 ? "Net cost to the city" : "Net surplus to the city";
            check("books wide: with those books the sheet's net is worded by its sign (" + sheetNet + ") and not the other", b.words().contains(sheetNet)
                    && !b.words().contains(net > 0 ? "Net surplus to the city" : "Net cost to the city"), b.words().toString());
            List<String> bar = inOrder(b.words(), "tuition back", net > 0 ? "net cost to the city a month" : "net surplus to the city a month");
            check("books wide: ...and its bar says \"" + (net > 0 ? "net cost" : "net surplus") + " to the city a month\" by that sign, the tuition back being only the households' share (Education.getFees())",
                    dollars(ed.getFees()).equals(after(b.words(), "tuition back")) && bar.contains("households paid"), bar.toString());
            b.frame.key(KeyCode.ESCAPE);
        }
        check("fixture: both signs were met, a net cost and a net surplus", signs.contains("net cost") && signs.contains("net surplus"), signs.toString());
        month();
        b.frame.redraw();

        // A college built: its rung says built (it was a row of "would come"), and the overview no longer lists it.
        raise(EducationType.COLLEGE, 1);
        month();
        b.frame.redraw();
        b.open(E_OVERVIEW);
        check("fixture: a college stands", bm.getBuiltEducationPlaces()[EducationType.COLLEGE.ordinal()] > 0);
        check("overview: the college is no row of the unbuilt schools any more, and the one line of those nobody would come to does not name it",
                !b.words().contains(EducationType.COLLEGE.getLabel()) && b.words().stream().noneMatch(w -> w.contains(EducationType.COLLEGE.getLabel() + " ")), b.words().toString());
        b.open(E_AFTER);
        List<String> collegeRung = b.wordsBetween("College", "University");
        check("after school: a college that stands says built, with no Build and no \"would come\"", collegeRung.contains("built") && !collegeRung.contains(build) && collegeRung.stream().noneMatch(w -> w.endsWith("would come")), collegeRung.toString());
        unbuiltNotices("after building the college", unbuiltCourses(false));

        // One stage gone: the ladder is held up by it, and the head, the alarm and the stages' heading say which.
        retire(EducationType.HIGH);
        check("fixture: the high schools are gone, and the narrowest stage is the high school, short",
                ed.basicCoverage() < 1 && ed.basicBottleneck() == EducationType.HIGH, ed.basicCoverage() + " " + ed.basicBottleneck());
        String held = "held up by " + EducationType.HIGH.getLabel().toLowerCase();
        b.open(E_OVERVIEW);
        check("overview: a stage is short, so the head's sentence names the stage that holds the ladder up",
                b.words().stream().anyMatch(w -> w.startsWith("Limiting stage · " + EducationType.HIGH.getLabel() + " ")), b.words().toString());
        check("overview: ...and the alarm names it, in its seats against who it has to teach, with its Build", b.says("in " + EducationType.HIGH.getLabel().toLowerCase() + ", for ")
                && java.util.Collections.frequency(b.buildButtons(), build) >= 1, b.words().toString());
        b.open(E_SCHOOLS);
        check("schools: ...and the stages' heading says it (\"" + held + "\")", b.says(held), b.words().toString());
        b.wide();
        check("schools wide: ...and the wide page", b.says(held));
        CityNeeds.Served stageMet = CityNeeds.verdict(CityNeeds.Kind.BASIC_SCHOOLS, CareType.NONE, ed.getCoverage(ed.basicBottleneck()));
        check("schools wide: ...and its table has the narrowest stage in its verdict's colour, the schools' circle's (" + stageMet + ")", stageMet.level() == 2
                && ladderTone(ed.basicBottleneck()).contains(toneOf(stageMet.level())) && rowOf(CityNeeds.Kind.BASIC_SCHOOLS).verdictLevel() == stageMet.level(), ladderTone(ed.basicBottleneck()));
        b.frame.key(KeyCode.ESCAPE);
    }

    /* ===== 7. Services > Utilities ===== */

    static final String U_OVERVIEW = "services-utilities-overview", U_POWER = "services-utilities-power", U_WATER = "services-utilities-water";

    /** The sheet's name in a label: Utilities has no Books page of the walk, it is opened by the money line's "Accounts" (booksOf). */
    static final String U_BOOKS = "services-utilities-books";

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
        String fold = "Enrolment and diplomas";
        b.pressRow("details ▸  " + fold);
        List<String> styles = b.stylesOf(stage.getLabel());
        b.pressRow("details ▾  " + fold);
        return styles.isEmpty() ? "none" : styles.get(styles.size() - 1);
    }

    /** The one verdict's colour on a page: Build's, the sidebar's and the alert's (UX17). */
    static String toneOf(int level) { return level >= 2 ? Palette.BAD : level == 1 ? Palette.WARN : Palette.GOOD; }

    /** Utilities' pages: the walk's name and the page the system's own strip names. */
    static final String[][] UTILITIES_PAGES = {{U_OVERVIEW, "Overview"}, {U_POWER, "Power"}, {U_WATER, "Water"}};

    /** The word after the n-th (from 0) of a label in a page's words, or null. */
    static String afterNth(List<String> words, String label, int n) {
        int seen = 0;
        for (int i = 0; i + 1 < words.size(); i++) if (words.get(i).equals(label) && seen++ == n) return words.get(i + 1);
        return null;
    }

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
                .equals(List.of("POWER", "WATER", "UNSERVED", "NET INCOME")), String.valueOf(b.kpis("Utilities")));
        // Every page is opened by its own door and fits, in both windows, in the panel and Wide; the old Books page's door opens the sheet.
        pagesFit("Utilities", UTILITIES_PAGES);
        check("Utilities' strip is its three pages: no Books tab", b.pages("services").stream().filter(p -> p.startsWith("services-utilities-")).toList()
                .equals(List.of(U_OVERVIEW, U_POWER, U_WATER)), b.pages("services").toString());
        b.openServices("Utilities", "Books");
        check("the old door Utilities > Books lands on the Books sheet", b.servicesAt()[1].equals("Utilities") && b.servicesAt()[2].equals("Books") && b.says("both together, a month"),
                java.util.Arrays.toString(b.servicesAt()));
        for (String page : List.of(U_OVERVIEW, U_POWER, U_WATER)) {
            b.open(page);
            check(page + ": no word of the road, in the panel", noRoad(), b.words().toString());
            b.wide();
            check(page + " wide: nor on the wide page", noRoad());
            b.frame.key(KeyCode.ESCAPE);
        }

        // Each page's head says the model's own figures, each by its getter.
        b.open(U_OVERVIEW);
        List<String> words = b.words();
        PowerView.View grid = PowerView.of(g);
        CityNeeds.Need powerNow = rowOf(CityNeeds.Kind.POWER), waterNow = rowOf(CityNeeds.Kind.WATER);
        double net = g.getServicesManager().getServiceNetIncome();
        check("overview: the head's POWER DELIVERED is the share of the load asked that the month delivered (UtilitiesHandler.getEnergyRatio(), " + CityNeeds.servedPct(uh.getEnergyRatio()) + ")",
                CityNeeds.servedPct(uh.getEnergyRatio()).equals(after(words, "POWER DELIVERED")), String.valueOf(after(words, "POWER DELIVERED")));
        check("overview: the head's POWER is the served share the model gives at the peak (CityNeeds' POWER row, " + (powerNow == null ? "none" : powerNow.met().figure()) + ")",
                powerNow != null && powerNow.met().figure().equals(after(words, "POWER")), String.valueOf(after(words, "POWER")));
        check("overview: the head's WATER is the served share the model gives (CityNeeds' WATER row, " + (waterNow == null ? "none" : waterNow.met().figure()) + ")",
                waterNow != null && waterNow.met().figure().equals(after(words, "WATER")), String.valueOf(after(words, "WATER")));
        check("overview: the head's UNSERVED is the month's unserved energy (UtilitiesHandler.getUnservedKwh(), " + PanelBench.energy(uh.getUnservedKwh()) + ") of the load asked (PowerView.askedKwh(), "
                + PanelBench.energy(grid.askedKwh()) + ")", PanelBench.energy(uh.getUnservedKwh()).equals(after(words, "UNSERVED")) && words.contains("of " + PanelBench.energy(grid.askedKwh()) + " asked"), words.toString());
        check("overview: the head's NET INCOME is what the two plants net together (ServicesManager.getServiceNetIncome(), " + dollars(net) + ")", dollars(net).equals(after(words, "NET INCOME")),
                String.valueOf(after(words, "NET INCOME")));
        b.open(U_POWER);
        words = b.words();
        check("power: the head's PLANTS is what the plants make now (UtilitiesHandler.getProduction(), " + Money.power(uh.getProduction()) + "), at full staff getBaseProduction() (" + Money.power(uh.getBaseProduction())
                + "), and ASKED what the city asks (getConsumption(), " + Money.power(uh.getConsumption()) + ")", Money.power(uh.getProduction()).equals(after(words, "PLANTS"))
                && words.contains("at full staff " + Money.power(uh.getBaseProduction())) && Money.power(uh.getConsumption()).equals(after(words, "ASKED")), words.toString());
        check("power: what power earns is the book's: sales getElectricityRevenue() (" + dollars(uh.getElectricityRevenue()) + "), wages getElectricityPayroll() (" + dollars(-uh.getElectricityPayroll()) + ")",
                dollars(uh.getElectricityRevenue()).equals(after(words, "sales to business")) && dollars(-uh.getElectricityPayroll()).equals(after(words, "wages")), words.toString());
        b.open(U_WATER);
        words = b.words();
        check("water: the head's MADE is what the works make now (UtilitiesHandler.getWaterProduction(), " + Money.people(uh.getWaterProduction()) + " units), at full staff getWaterAtFullStaff() ("
                + Money.people(uh.getWaterAtFullStaff()) + "), and ASKED what the city asks (getWaterConsumption(), " + Money.people(uh.getWaterConsumption()) + " units)",
                (Money.people(uh.getWaterProduction()) + " units").equals(after(words, "MADE")) && words.contains("at full staff " + Money.people(uh.getWaterAtFullStaff()))
                && (Money.people(uh.getWaterConsumption()) + " units").equals(after(words, "ASKED")), words.toString());
        check("water: what water earns is the book's: sales getWaterRevenue() (" + dollars(uh.getWaterRevenue()) + "), wages getWaterPayroll() (" + dollars(-uh.getWaterPayroll()) + ")",
                dollars(uh.getWaterRevenue()).equals(after(words, "sales to business")) && dollars(-uh.getWaterPayroll()).equals(after(words, "wages")), words.toString());

        // The books: today's sheet, by the money line's "Accounts" (Utilities has no Books tab): every line on it with no click; the names do not change between towns; the sum of both; the $0 sales said.
        booksOf(U_OVERVIEW);
        String[] sheet = b.servicesAt();
        check("books: \"Accounts\" opens Utilities' Books sheet, and wide", sheet[1].equals("Utilities") && sheet[2].equals("Books") && !b.inPanel(), java.util.Arrays.toString(sheet));
        check(U_BOOKS + " (by its door, opened wide): no word of the road", noRoad(), b.words().toString());
        for (String line : List.of("Electric power", "Sales to business", "Wages", "Net income", "Both together", "Staff turnout", "Net income, outside the city", "Water", "Revenue", "Payroll")) {
            check("books: the statement says \"" + line + "\" with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase(line)));
        }
        check("books: the bars are named the same in every town (water: costs, never water: wages), and the sum of both is written", b.says("water: costs") && !b.says("water: wages")
                && b.says("both together, a month") && !b.says("details"), b.words().toString());
        boolean unsold = uh.getElectricityRevenue() == 0 && uh.getBilledElectricityDraw() > 0;
        check("books: power that bills load and sells nothing says why (" + unsold + ")", b.says("cleared at $0") == (unsold && uh.getPricePerWatt() <= 0), b.words().toString());
        held("books wide (Utilities)");
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        held("books wide (Utilities) at " + WINDOWS[1][0] + " x " + WINDOWS[1][1]);
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.frame.key(KeyCode.ESCAPE);
        b.open(U_OVERVIEW);
        b.wide();
        b.pressStarting("Accounts");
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
        List<String> head = b.words();
        List<String> beside = b.stylesOf(p.figure());
        check("overview: the head's POWER is that ring, its words are the story's (the card says them), and the head's figure is not green over a short power",
                p.figure().equals(after(head, "POWER")) && saying(p.note()) >= 1 && !beside.isEmpty() && beside.stream().noneMatch(s -> s.contains(Palette.GOOD))
                        && b.words().stream().noneMatch(w -> w.equals("served, enough at the peak hour")), head.toString());
        check("...and the head's UNSERVED is red (" + PanelBench.energy(uh.getUnservedKwh()) + ")", PanelBench.energy(uh.getUnservedKwh()).equals(after(head, "UNSERVED")) && b.styleOf(PanelBench.energy(uh.getUnservedKwh())) != null
                && b.styleOf(PanelBench.energy(uh.getUnservedKwh())).contains(Palette.BAD), String.valueOf(b.styleOf(PanelBench.energy(uh.getUnservedKwh()))));
        String delivered = CityNeeds.servedPct(uh.getEnergyRatio()) + " · Unserved " + PanelBench.energy(uh.getUnservedKwh());
        check("...and the head's sentence says how much of the load asked was delivered (UtilitiesHandler.getEnergyRatio(), getUnservedKwh()), as the card does", b.says(delivered) && saying(p.words()) >= 1, b.words().toString());
        b.wide();
        check("overview wide: the same story - the head, the card's words, no \"enough\" over the power", b.says(delivered) && saying(p.words()) >= 1
                && b.words().stream().noneMatch(w -> w.equals("served, enough at the peak hour")));
        b.frame.key(KeyCode.ESCAPE);

        // The sale of power to the city's own water works: one internal transfer, in a town where the water works pay for power.
        fresh();
        transfer();
    }

    /**
     * The water works' power, which the water's books pay the power's (UtilitiesHandler.getWaterPowerPaid()): a coal plant and twelve water
     * treatment works stood in the young town, and the model's own months run until the works have paid for a priced grid's power - the condition
     * caused, not set. The page leads each book with its outside figure, shows the payment as ONE internal-transfer line, and "Both together"
     * shows it as +X and -X that net to nothing.
     */
    static void transfer() throws Exception {
        out.println("--- 7b. Services > Utilities: power sold to the city's own water works is one internal transfer ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        UtilitiesHandler uh = g.getServicesManager().getUtilitiesHandler();
        ServicesManager services = g.getServicesManager();
        check("fixture: in the young town the water works pay the power's nothing", uh.getWaterPowerPaid() == 0, String.valueOf(uh.getWaterPowerPaid()));
        booksOf(U_OVERVIEW);
        check("books with no sale to the water works: no line of internal transfer, in either book or together", !b.says("nternal transfer"), b.words().toString());
        b.open(U_OVERVIEW);
        check("overview with no sale to the water works: the money line says no transfer", !b.says("nternal transfer"), b.words().toString());
        BuildingsTemplate coal = g.getBuildingManager().getTemplateByName("Coal Power Plant"), works = g.getBuildingManager().getTemplateByName("Water Treatment Plant");
        stand(coal, 1);
        stand(works, 12);
        for (int m = 0; m < 4 && !(uh.getWaterPowerPaid() > 0); m++) month();
        b.frame.redraw();
        double paid = uh.getWaterPowerPaid(), powerBook = uh.getElectricityIncome(), waterBook = uh.getWaterIncome(), net = services.getServiceNetIncome();
        double powerOut = powerBook - paid, waterOut = waterBook + paid;
        check("fixture: the grid is priced and twelve water works draw power, so the water's books paid the power's " + dollars(paid) + " (UtilitiesHandler.getWaterPowerPaid())",
                paid > 0 && uh.getPricePerWatt() > 0 && uh.getWaterWorksDraw() > 0, paid + " " + uh.getPricePerWatt() + " " + uh.getWaterWorksDraw());
        check("the books' nets carry it (power's gains it, water's loses it) and together they are the services' net (getElectricityIncome() + getWaterIncome() = getServiceNetIncome())",
                Math.abs(powerBook + waterBook - net) <= 1e-9 * Math.max(1, Math.abs(net)) && Math.abs(powerBook - powerOut - paid) < 1e-9 * Math.max(1, paid), powerBook + " " + waterBook + " " + net);
        // REV-UX20 (P3): the outside figures are the model's getters, the screen's arithmetic no longer.
        double powerGot = uh.getPowerNetOutside(), waterGot = uh.getWaterNetOutside();
        check("UtilitiesHandler.getPowerNetOutside() is the power's net less the payment (" + dollars(powerOut) + "), getWaterNetOutside() the water's with it put back (" + dollars(waterOut) + "), and the two together the services' net",
                Math.abs(powerGot - powerOut) <= 1e-9 * Math.max(1, Math.abs(powerOut)) && Math.abs(waterGot - waterOut) <= 1e-9 * Math.max(1, Math.abs(waterOut))
                        && Math.abs(powerGot + waterGot - net) <= 1e-9 * Math.max(1, Math.abs(net)), powerGot + " " + waterGot + " " + net);

        booksOf(U_OVERVIEW);
        List<String> w = b.words();
        check("books: each book leads with its outside figure: power's is its net less the payment (" + dollars(powerOut) + "), water's its net with the payment put back (" + dollars(waterOut) + ")",
                dollars(powerOut).equals(afterNth(w, "Net income, outside the city", 0)) && dollars(waterOut).equals(afterNth(w, "Net income, outside the city", 1)), w.toString());
        check("...and the nets that carry the payment (" + dollars(powerBook) + ", " + dollars(waterBook) + ") are on no line of the sheet", !w.contains(dollars(powerBook)) && !w.contains(dollars(waterBook)), w.toString());
        List<String> lines = List.of("Waterworks transfer", "Power transfer at market price",
                "Power sold to waterworks", "Power bought from grid");
        check("books: the transfer is ONE line in the power's book (" + dollars(paid) + ") and ONE in the water's (" + dollars(-paid) + "), each said once",
                dollars(paid).equals(after(w, lines.get(0))) && dollars(-paid).equals(after(w, lines.get(1))) && java.util.Collections.frequency(w, lines.get(0)) == 1
                        && java.util.Collections.frequency(w, lines.get(1)) == 1, w.toString());
        check("books, both together: the transfer is +" + dollars(paid) + " and " + dollars(-paid) + ", and the transfer together is " + dollars(0),
                dollars(paid).equals(after(w, lines.get(2))) && dollars(-paid).equals(after(w, lines.get(3))) && dollars(paid - paid).equals(after(w, "The transfer, together"))
                        && java.util.Collections.frequency(w, lines.get(2)) == 1 && java.util.Collections.frequency(w, lines.get(3)) == 1, w.toString());
        check("books, both together: the net is the services' net (" + dollars(net) + "), the two outside figures added, with the transfer in neither",
                dollars(net).equals(after(w, "Net income")) && Math.abs(powerOut + waterOut - net) <= 1e-9 * Math.max(1, Math.abs(net)), String.valueOf(after(w, "Net income")));
        held("books wide (Utilities, with the transfer)");
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        held("books wide (Utilities, with the transfer) at " + WINDOWS[1][0] + " x " + WINDOWS[1][1]);
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.frame.key(KeyCode.ESCAPE);

        b.open(U_OVERVIEW);
        String money = "External net income · Power " + dollars(powerOut) + " · Water " + dollars(waterOut) + " · Waterworks " + dollars(paid)
                + " internal · " + dollars(0) + " combined · Net " + dollars(net);
        check("overview: the money line says each plant's outside net, the sale as an internal transfer worth " + dollars(0) + " together, and the two together", b.says(money), b.words().toString());
        check("overview: the head's NET INCOME is the services' net (" + dollars(net) + ")", dollars(net).equals(after(b.words(), "NET INCOME")), String.valueOf(after(b.words(), "NET INCOME")));
        b.open(U_POWER);
        check("power: its earnings lead with the outside figure (" + dollars(powerOut) + ") and the sale is the one transfer line under it (" + dollars(paid) + ")",
                dollars(powerOut).equals(after(b.words(), "External net income")) && dollars(paid).equals(after(b.words(), "Waterworks transfer")), b.words().toString());
        check("power: its wages are the book's (UtilitiesHandler.getElectricityPayroll(), " + dollars(-uh.getElectricityPayroll()) + "), and there are wages here", uh.getElectricityPayroll() > 0 && dollars(-uh.getElectricityPayroll()).equals(after(b.words(), "wages")), b.words().toString());
        b.open(U_WATER);
        check("water: its wages are the book's (UtilitiesHandler.getWaterPayroll(), " + dollars(-uh.getWaterPayroll()) + "), and there are wages here", uh.getWaterPayroll() > 0 && dollars(-uh.getWaterPayroll()).equals(after(b.words(), "wages")), b.words().toString());
        check("water: its earnings lead with the outside figure (" + dollars(waterOut) + ") and the power it buys is the one transfer line under it (" + dollars(-paid) + ")",
                dollars(waterOut).equals(after(b.words(), "External net income")) && dollars(-paid).equals(after(b.words(), "Power transfer")), b.words().toString());
    }

    /* ===== 8. Services > Safety ===== */

    static final String S_OVERVIEW = "services-safety-overview";

    /** Safety is one page (UX20): the names of its old Police, Prisons and Books pages stand for their old doors, which open the overview and the sheet. */
    static final String S_POLICE = "services-safety-police", S_PRISONS = "services-safety-prisons", S_BOOKS = "services-safety-books";

    /** Safety's pages: the walk's name and the page the system's own strip names. */
    static final String[][] SAFETY_PAGES = {{S_OVERVIEW, "Overview"}};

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
        // Safety is one page: opened by its own door it fits, in both windows, in the panel and Wide; the old pages' doors open its overview and its sheet.
        pagesFit("Safety", SAFETY_PAGES);
        check("Safety's strip is its one page: no Police, Prisons or Books tab", b.pages("services").stream().filter(p -> p.startsWith("services-safety-")).toList()
                .equals(List.of(S_OVERVIEW)), b.pages("services").toString());
        for (String door : List.of("Police", "Prisons")) {
            b.openServices("Safety", door);
            check("the old door Safety > " + door + " lands on the Overview", b.servicesAt()[1].equals("Safety") && b.servicesAt()[2].equals("Overview"), java.util.Arrays.toString(b.servicesAt()));
        }
        b.openServices("Safety", "Books");
        check("the old door Safety > Books lands on the Books sheet", b.servicesAt()[1].equals("Safety") && b.servicesAt()[2].equals("Books") && b.says("Stolen from households"),
                java.util.Arrays.toString(b.servicesAt()));
        b.open(S_OVERVIEW);
        List<String> words = b.words();
        List<String> bigStyle = b.stylesOf(flow(crime.getCrimes()));
        check("overview: the head's big figure is the month's crimes (Crime.getCrimes(), " + flow(crime.getCrimes()) + "), in the crime verdict's warning tone",
                flow(crime.getCrimes()).equals(after(words, "CRIME")) && !bigStyle.isEmpty() && bigStyle.get(0).contains(warn) && !bigStyle.get(0).contains(good), bigStyle.toString());
        double without = crime.crimesWithoutPolice();
        String[] cover = {PanelBench.pct(crime.getCoverage()), Money.people(crime.getOfficers()) + " on shift"};
        check("overview: the head's POLICE COVER is the month's coverage (Crime.getCoverage(), " + cover[0] + ") and its note the officers on shift (Crime.getOfficers(), " + cover[1] + ")",
                cover[0].equals(after(words, "POLICE COVER")) && words.indexOf("POLICE COVER") >= 0 && cover[1].equals(words.get(words.indexOf("POLICE COVER") + 2)), words.toString());
        String takenOff = without > 0 ? PanelBench.pct(1 - crime.getCrimes() / without) : "—";
        check("overview: the head's PREVENTED is what the police take off the crimes with none (1 - Crime.getCrimes() / crimesWithoutPolice(), " + takenOff + ", of " + flow(without) + ")",
                takenOff.equals(after(words, "PREVENTED")) && words.contains("of " + flow(without)), words.toString());
        String letGoNote = crime.getNotHeld() >= .5 ? Money.people(crime.getNotHeld()) + " caught but not held" : "All held";
        check("overview: the head's IN PRISON is the prisoners (Crime.prisoners(), " + Money.people(crime.prisoners()) + ") and its note the caught let go (Crime.getNotHeld(), " + letGoNote + ")",
                Money.people(crime.prisoners()).equals(after(words, "IN PRISON")) && letGoNote.equals(words.get(words.indexOf("IN PRISON") + 2)), words.toString());
        check("overview: the head's COST is what safety costs the city as spending (Crime.getGrossCost(), " + dollars(-crime.getGrossCost()) + ")",
                dollars(-crime.getGrossCost()).equals(after(words, "COST")), String.valueOf(after(words, "COST")));
        String full = Money.people(BuildAdvice.supplyDemand(g, BuildAdvice.Measure.of(BuildAdvice.Kind.POLICE), java.util.Map.of())[1]);
        check("overview: the police group's head says the cover (" + cover[0] + " of full cover) and its line the officers on shift, the stations' and full cover's (BuildingManager.getSafetyCapacity(), BuildAdvice.supplyDemand())",
                b.says(cover[0] + " of full cover") && b.says(cover[1] + " · " + Money.people(bm.getSafetyCapacity(SafetyType.POLICE)) + " capacity · " + full + " for full coverage"), words.toString());
        check("overview: the police group's chips are the crimes with none and with these police (Crime.crimesWithoutPolice(), getCrimes())",
                b.says("no police: " + String.format("%,.1f", without) + " a month") && b.says("these police: " + String.format("%,.1f", crime.getCrimes())), words.toString());
        check("overview: what it did - the tiles are the violent, killed and property crimes (Crime.getViolent(), getKilled(), getProperty()) and the chips the caught and the held (Crime.getCaught(), prisoners())",
                flow(crime.getViolent()).equals(after(words, "Violent")) && flow(crime.getKilled()).equals(after(words, "Killed")) && flow(crime.getProperty()).equals(after(words, "Property"))
                        && b.says(flow(crime.getCaught()) + " sentenced · " + String.format("%.1f", 100 * Crime.caughtShare(crime.getCoverage())) + "% of crimes")
                        && b.says(Money.people(crime.prisoners()) + " held"), words.toString());
        boolean zero = false;
        for (Crime.Cause c : Crime.Cause.values()) if (crime.getCrimes(c) <= 0) zero = true;
        check("...no fraction of a person on the page, and the reasons at nothing (" + zero + ") are said in one line, not greyed in the key",
                !fractions() && b.says("none: ") == zero, b.words().toString());
        double staffed = bm.getStaffedSafetyCapacity(SafetyType.POLICE, g.getPopulationManager().getJobFillRate());
        String shift = Money.people(crime.getOfficers());
        check("fixture: the officers of the month's crime (" + shift + ") are not today's staffing (" + Money.people(staffed) + ")", !shift.equals(Money.people(staffed)));
        // One reading of the officers: the month's, which the cover is of, not today's staffing beside last month's cover.
        for (String where : List.of(S_OVERVIEW, S_POLICE)) {
            if (where.equals(S_POLICE)) b.openServices("Safety", "Police");
            else b.open(where);
            check("the officers on shift are the month's " + shift + " in the head and on " + where + ", nowhere another number",
                    b.words().contains(shift + " on shift") && saying(shift + " on shift") >= 1
                    && b.words().stream().filter(w -> w.contains(" on shift")).allMatch(w -> w.contains(shift + " on shift") || w.contains(shift + " officers on shift")
                            || w.contains("founding")), b.words().stream().filter(w -> w.contains("on shift")).toList().toString());
        }
        crimeMonth(20_000, -1);   // the officers the buildings give, as they are: the town's own constabulary
        // No prison stands: the page says it once, in the alarm that counts the caught let go, and has nothing else of prisons; the police cost nothing while the founding constabulary is on shift.
        check("fixture: no prison stands", b.noPrison() && bm.getSafetyCapacity(SafetyType.PRISON) <= 0);
        String letGoWords = "caught this month, and let go: no prison stands";
        b.open(S_OVERVIEW);
        words = b.words();
        check("overview: no prison stands: the page says it once, in the alarm that counts the caught let go (" + flow(crime.getNotHeld()) + ", Crime.getNotHeld()), and nothing else of prisons",
                saying(letGoWords) == 1 && words.indexOf(letGoWords) > 0 && flow(crime.getNotHeld()).equals(words.get(words.indexOf(letGoWords) - 1)) && !fractions()
                        && !b.says("BY MONTHS SERVED") && !b.says("staffed cells"), words.toString());
        b.wide();
        check("overview wide: the same one alarm and no chart of zeros", saying(letGoWords) == 1 && !b.says("BY MONTHS SERVED") && !b.says("went in this month"));
        b.frame.key(KeyCode.ESCAPE);
        double[] wages = g.getPopulationManager().getWagesPerType(), staffing = g.getPopulationManager().getJobFillRate();
        double policeCost = bm.getSafetyPayroll(SafetyType.POLICE, wages, staffing) + bm.getSafetyUpkeep(SafetyType.POLICE);
        boolean founding = crime.getOfficers() > 0 && policeCost <= 0;
        check("fixture: officers are on shift and the police cost nothing", founding, crime.getOfficers() + " officers, cost " + policeCost);
        String founded = b.foundingWords();
        check("the founding constabulary's words stand while the police cost 0 and officers are on shift, in the police group", founded != null && founded.contains("· Founding constabulary · Off payroll")
                && b.kpis("Safety").get(3).note().equals(b.foundingShort()) && b.foundingShort().contains("not on the payroll")
                && b.words().contains(founded + ".") && b.says(Money.people(crime.getOfficers()) + " officers · Founding constabulary · Off payroll"), String.valueOf(founded));
        check("fixture: no police station and no prison stands", !standing(t -> t.getSafety() != SafetyType.NONE));
        b.open(S_OVERVIEW);
        check("overview: nothing spent is the bill's ONE line, with the constabulary said in it", saying(PanelBench.safetyBooksNothing()) == 1 && saying("Founding constabulary") >= 1 && !b.says("Police wages"), b.words().toString());
        booksOf(S_OVERVIEW);
        check("books: \"Accounts\" opens Safety's Books sheet, and wide", b.servicesAt()[1].equals("Safety") && b.servicesAt()[2].equals("Books") && !b.inPanel(), java.util.Arrays.toString(b.servicesAt()));
        check("books: no police station and no prison is ONE line, with the constabulary said in it, and no chart", saying(PanelBench.safetyBooksNothing()) == 1 && saying("Founding constabulary") >= 1
                && b.picturesBelow(PanelBench.safetyBooksNothing()) == 0 && !b.says("Police wages") && !b.says("it costs"), b.words().toString());
        check("...and the figures row says the founding officers (" + b.foundingShort() + ")", b.says(b.foundingShort()));
        check("...and what crime took is still there, with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase("Stolen from households")) && !b.says("details"));
        for (String line : List.of("What crime cost the city's people", "Stolen from households", "Stolen from businesses", "...handed to the offenders' households")) {
            check("books: the statement says \"" + line + "\" with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase(line)));
        }
        held("books wide (Safety)");
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        held("books wide (Safety) at " + WINDOWS[1][0] + " x " + WINDOWS[1][1]);
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.frame.key(KeyCode.ESCAPE);

        // The police: the forecast of one more station is the model's (Crime.oneMoreStation()), a chip beside the page's Build button; its sentence is the chip's hover.
        b.open(S_OVERVIEW);
        Crime.Forecast more = crime.oneMoreStation(bm.getTemplateByName("Police Station").getCapacity());
        String forecast = b.forecastWords();
        String sentence = more == null ? null : String.format("One more police station: coverage %.0f%% → %.0f%%, crimes a month %,.1f → %,.1f", more.coverageNow() * 100, more.coverageWith() * 100, more.crimesNow(), more.crimesWith());
        String chip = more == null ? null : String.format("Station · %,.1f → %,.1f", more.crimesNow(), more.crimesWith());
        check("fixture: one more station would raise the cover and take crime off (" + chip + ")", more != null && more.coverageWith() > more.coverageNow() && more.crimesWith() < more.crimesNow(), String.valueOf(sentence));
        check("police: the forecast's words are Crime.oneMoreStation()'s figures (" + sentence + ")", sentence != null && sentence.equals(forecast), String.valueOf(forecast));
        double chipAt = chip == null ? -1 : b.downPage(chip);
        check("police: the forecast is the chip \"" + chip + "\" on the page once, beside a Build button", chip != null && saying(chip) == 1
                && b.downPageAll(PanelBench.buildFor()).stream().anyMatch(y -> Math.abs(y - chipAt) < 60), b.downPageAll(PanelBench.buildFor()) + " " + chipAt);
        b.wide();
        double chipWide = chip == null ? -1 : b.downPage(chip);
        check("police wide: the chip is on the page too, once, beside a Build button", chip != null && saying(chip) == 1 && !fractions()
                && b.downPageAll(PanelBench.buildFor()).stream().anyMatch(y -> Math.abs(y - chipWide) < 60), b.downPageAll(PanelBench.buildFor()) + " " + chipWide);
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
        b.open(S_OVERVIEW);
        check("overview: the founding constabulary is said nowhere while the police cost something, and the bill is the police's and the prisons' (" + dollars(-crime.getGrossCost()) + ")",
                !b.says("Founding constabulary") && b.says("Monthly cost " + dollars(-crime.getGrossCost()) + " · Police and prisons · No fees"), b.words().toString());
        check("overview: with a station paid, the head's COST is what safety costs (Crime.getGrossCost(), " + dollars(-crime.getGrossCost()) + ")", dollars(-crime.getGrossCost()).equals(after(b.words(), "COST")), String.valueOf(after(b.words(), "COST")));
        booksOf(S_OVERVIEW);
        check("books: what crime took is the crime's, and something was taken (Crime.getStolenFromHouseholds() " + dollars(-crime.getStolenFromHouseholds()) + ", getStolenFromBusinesses() " + dollars(-crime.getStolenFromBusinesses())
                + ", getStolen() " + dollars(crime.getStolen()) + ")", crime.getStolenFromHouseholds() > 0 && dollars(-crime.getStolenFromHouseholds()).equals(after(b.words(), "Stolen from households"))
                && dollars(-crime.getStolenFromBusinesses()).equals(after(b.words(), "Stolen from businesses")) && dollars(crime.getStolen()).equals(after(b.words(), "...handed to the offenders' households")), b.words().toString());
        check("books: the police cost is a chart and its lines, and nothing of a constabulary not on the payroll", b.pictures() > 0 && b.says("Police wages") && !b.says("Founding constabulary")
                && b.words().stream().anyMatch(w -> w.equalsIgnoreCase("Cost to the city")), b.words().toString());
        double[] wagesNow = g.getPopulationManager().getWagesPerType(), staffingNow = g.getPopulationManager().getJobFillRate();
        check("books: what it costs is the books' (BuildingManager.getSafetyPayroll(POLICE) " + dollars(-bm.getSafetyPayroll(SafetyType.POLICE, wagesNow, staffingNow)) + ", getSafetyUpkeep(POLICE) "
                + dollars(-bm.getSafetyUpkeep(SafetyType.POLICE)) + ", Crime.getGrossCost() " + dollars(-crime.getGrossCost()) + ")",
                dollars(-bm.getSafetyPayroll(SafetyType.POLICE, wagesNow, staffingNow)).equals(after(b.words(), "Police wages")) && dollars(-bm.getSafetyUpkeep(SafetyType.POLICE)).equals(after(b.words(), "Police buildings"))
                        && dollars(-crime.getGrossCost()).equals(after(b.words(), "Cost to the city")), b.words().toString());
        for (String line : List.of("What it costs", "Police wages", "Police buildings", "Prison wages", "Prison upkeep, food included", "Cost to the city")) {
            check("books: the statement says \"" + line + "\" with no click", b.words().stream().anyMatch(w -> w.equalsIgnoreCase(line)));
        }
        check("books wide: the same", b.says("Police wages") && !b.says("Founding constabulary"));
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
        b.open(S_OVERVIEW);
        check("overview: the cells and the cells needed are one supply bar, and the page says the spare (" + spare + ")", b.says(spare) && b.pictures() > 0 && !b.says(b.noPrisonWords())
                && !fractions(), b.words().toString());
        b.wide();
        check("overview wide: the spare is said too", b.says(spare) && !fractions());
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
        for (String[] sheet : new String[][] {{U_BOOKS, U_OVERVIEW}, {"services-health-books", OVERVIEW}}) {
            booksOf(sheet[1]);
            check(sheet[0] + " (by its door, opened wide): the roads' upkeep is not said here", !b.says(PanelBench.roadsUpkeep()) && !b.words().contains(Money.signedTight(roadUp, true)), b.words().toString());
            b.frame.key(KeyCode.ESCAPE);
            b.open(sheet[1]);
            b.wide();
            b.pressStarting("Accounts");
            check(sheet[0] + " wide (from Wide's own overview): nor on the wide page", !b.says(PanelBench.roadsUpkeep()) && !b.words().contains(Money.signedTight(roadUp, true)));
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

    /** True where `label` is followed by `figure` somewhere in the words: a row's name and its figure, wherever else the name stands. */
    static boolean pair(List<String> words, String label, String figure) {
        for (int i = 0; i + 1 < words.size(); i++) if (words.get(i).equals(label) && words.get(i + 1).equals(figure)) return true;
        return false;
    }

    /** The word after the first word that reads exactly this: a head's caption and its figure, a tile's name and its figure; null for none. */
    static String after(List<String> words, String label) {
        int i = words.indexOf(label);
        return i < 0 || i + 1 >= words.size() ? null : words.get(i + 1);
    }

    /** What an alarm's door says on the page, by the door the alarm names (PeopleScreen.alarmDoor). */
    static String doorWords(String door) {
        if (door.equals("build")) return PanelBench.buildFor();
        if (door.startsWith("who:")) return "Who they are";
        return switch (door) {
            case "schools" -> "Schools";
            case "death" -> "Death care";
            case "health" -> "Services › Health";
            default -> "Household money";
        };
    }

    /** The groups' heads in the page's order, each with the icon the page gives it. */
    static final String[][] GROUPS = {{"POPULATION BY AGE", Icons.POPULATION}, {"THIS MONTH", Icons.ARRIVE}, {"MIGRATION", Icons.MAGNET},
        {"HOMES AND HOUSEHOLDS", Icons.HOMES}, {"WORK", Icons.BRIEFCASE}, {"OUTSIDE THE FAMILIES", Icons.FLAG}};

    /** The line People draws when no alarm stands. */
    static final String NOTHING_NEEDS = "Nothing needs you here";

    /** The page's door pressed, and where it landed read by `lands`; the page is opened again as it was. */
    static boolean door(String form, boolean wide, String words, java.util.function.BooleanSupplier lands) throws Exception {
        b.pressStarting(words);
        boolean ok = lands.getAsBoolean();
        b.open("people");
        if (wide) b.wide();
        return ok;
    }

    static void people() throws Exception {
        out.println("--- 11. People ---");
        FollowBench.fx(() -> { PanelBench.peopleReadings(PanelPagesCheck::check); return null; });
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        String bad = Palette.BAD;
        HouseholdBalance bal = g.getHouseholdBalance();
        PopulationManager pm = g.getPopulationManager();
        PopulationCohorts cohorts = g.getCohorts();
        FamilyModel families = g.getFamilies();
        orphan();
        double orphans = g.getFamilies().getOrphansTotal();
        check("fixture: the town has an orphan, and Household money has their row", orphans >= .5 && b.orphansRow() != null, String.valueOf(orphans));
        String[] fed = b.orphansRow();
        // SCW1 (BSK1): what they got, in words a player reads - "fed .00 of a basket" until then, the zero cut and nothing a share.
        double orphansGot = b.orphansGot();
        String orphansWant = !(orphansGot > 0) ? "got no basket" : orphansGot >= .995 ? "got every basket"
                : orphansGot < .005 ? "got almost no basket" : "got " + String.format("%.2f", orphansGot) + " of a basket";
        check("the orphans' row says what they got as the model has it (" + orphansGot + "): no basket for nothing, a share with its leading zero",
                fed[0].equals(orphansWant), fed[0] + " not " + orphansWant);
        check("a share of a basket keeps its zero, nothing is no basket, and a share too small for two places is said in words",
                PanelBench.basketShare(0).equals("got no basket") && PanelBench.basketShare(.58).equals("got 0.58 of a basket")
                        && PanelBench.basketShare(.003).equals("got almost no basket") && PanelBench.basketShare(1).equals("got every basket"),
                PanelBench.basketShare(0) + " / " + PanelBench.basketShare(.58) + " / " + PanelBench.basketShare(.003));
        double unhoused = b.unhoused();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;

        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "people wide" : "people";
            b.open("people");
            if (wide) b.wide();
            List<PanelBench.Vital> vitals = b.vitals();
            check(form + ": seven figures, the five of today's and orphans and no home", vitals.size() == 7
                    && vitals.get(5).label().equals("ORPHANS") && vitals.get(6).label().equals("NO HOME"), vitals.toString());
            List<String> words = b.words();

            // THE HEAD (UX20): the head count and four companions, each the model's own figure.
            double outsideFamily = families.getOutsideAdults() + families.getOutsideDependantsTotal() + families.getOrphansTotal();
            String[][] head = {
                {"LIVING HERE", PanelBench.people(pm.getPopulation()), "PopulationManager.getPopulation()", null},
                {"WORKING AGE", PanelBench.people(cohorts.workingAge()), "PopulationCohorts.workingAge()", String.format("%.0f%%", cohorts.workingAge() / cohorts.total() * 100)},
                {"HOUSEHOLDS", PanelBench.people(families.totalHouseholds()), "FamilyModel.totalHouseholds()", String.format("%.2f per household", families.averageHouseholdSize())},
                {"DEPENDENCY RATIO", String.format("%.0f", cohorts.dependencyRatio()), "PopulationCohorts.dependencyRatio()", null},
                {"LIVE OUTSIDE A FAMILY", PanelBench.people(outsideFamily),
                    "the sum of FamilyModel.getOutsideAdults(), getOutsideDependantsTotal() and getOrphansTotal(): the model has no total", null}};
            for (String[] h : head) {
                check(form + ": the head's " + h[0] + " is " + h[1] + ", " + h[2] + (h[3] == null ? "" : ", its note " + h[3]),
                        h[1].equals(after(words, h[0])) && (h[3] == null || h[3].equals(after(words, h[1]))), String.valueOf(after(words, h[0])));
            }
            String livingStyle = String.join(" ", b.stylesOf(vital(vitals, "LIVING HERE").value()));
            check(form + ": living here is the head's count in the head's colour, never red", livingStyle.contains(Palette.TEXT_HEAD) && !livingStyle.contains(bad), livingStyle);

            // The seven's figures, where the page holds them: LIVING HERE in the head, SPARE HOMES, ORPHANS and NO HOME as tiles. OUT OF WORK, OFF SICK and
            // GOING SHORT are an alarm's figure only while the page raises that alarm (asserted against their getters below).
            boolean held = true;
            StringBuilder lost = new StringBuilder();
            for (PanelBench.Vital v : vitals) {
                String place = switch (v.label()) {
                    case "LIVING HERE" -> "LIVING HERE";
                    case "ORPHANS" -> "Orphans";
                    case "NO HOME" -> "No home";
                    case "SPARE HOMES" -> "Spare";
                    default -> null;
                };
                if (place == null) continue;
                boolean has = v.value().equals(after(words, place));
                held &= has;
                if (!has) lost.append(place).append(" ").append(v.value()).append("; ");
            }
            check(form + ": each of the seven the page holds is on it with its label and the model's figure (living here, spare homes, orphans, no home)", held, lost + " " + words);
            PanelBench.Vital hungry = vital(vitals, "GOING SHORT");
            PanelBench.Vital orph = vital(vitals, "ORPHANS");
            check(form + ": ...the orphans' tile says the model's count (FamilyModel.getOrphansTotal(), " + orph.value() + "), in the bad tone while any is counted",
                    orph.value().equals(PanelBench.people(orphans)) && orph.value().equals(after(words, "Orphans")) && orph.tone().equals(orphans >= .5 ? bad : Palette.TEXT_HEAD), orph.toString());

            // THE ALARMS: the worst ones, each with its figure, its words and its door; "Nothing needs you here" when none.
            List<PanelBench.AlarmFacts> alarms = b.alarms();
            int drawn = Math.min(3, alarms.size());
            boolean sorted = true;
            for (int i = 1; i < alarms.size(); i++) sorted &= alarms.get(i - 1).level() >= alarms.get(i).level();
            check("fixture: the town has alarms (" + alarms.stream().map(PanelBench.AlarmFacts::kind).toList() + ")", alarms.size() >= 3, alarms.toString());
            check(form + ": the alarms stand worst first, red before amber", sorted, alarms.toString());
            boolean shown = true, iconed = true;
            StringBuilder missing = new StringBuilder();
            for (int i = 0; i < alarms.size(); i++) {
                PanelBench.AlarmFacts a = alarms.get(i);
                boolean on = words.contains(a.figure()) && words.contains(a.line()) && words.stream().anyMatch(w -> w.startsWith(doorWords(a.door())));
                if (i < drawn) {
                    shown &= on;
                    iconed &= b.iconsBeside(a.line(), false).contains(a.icon());
                    if (!on) missing.append(a.kind()).append("; ");
                } else {
                    shown &= a.level() <= alarms.get(drawn - 1).level() && !words.contains(a.line());
                    if (words.contains(a.line())) missing.append("beyond the three: ").append(a.kind()).append("; ");
                }
            }
            check(form + ": the page draws the worst " + drawn + " of the town's " + alarms.size() + " alarms, each with its figure, its words and its door, and no other", shown, missing + " " + words);
            check(form + ": ...each alarm has its icon", iconed, alarms.toString());
            check(form + ": ...and with an alarm standing the page does not say \"" + NOTHING_NEEDS + "\"", alarms.isEmpty() == words.contains(NOTHING_NEEDS), words.toString());
            boolean figures = true;
            StringBuilder wrong = new StringBuilder();
            for (PanelBench.AlarmFacts a : alarms) {
                String model = switch (a.kind()) {
                    case "orphans" -> PanelBench.people(orphans);
                    case "nohome" -> PanelBench.people(unhoused);
                    case "hunger" -> String.format("%.1f%%", bal.getHungerRate() * 100);
                    case "sick" -> String.format("%.1f%%", g.getHealth().getSickRate() * 100);
                    case "idle" -> pm.getUnemploymentRate() >= CityNeeds.JOBLESS_SHORT ? String.format("%.1f%%", pm.getUnemploymentRate() * 100) : PanelBench.people(unfilled);
                    default -> a.figure();
                };
                if (!a.figure().equals(model)) { figures = false; wrong.append(a.kind()).append(" ").append(a.figure()).append(" not ").append(model).append("; "); }
            }
            check(form + ": every alarm's figure is the model's: orphans FamilyModel.getOrphansTotal(), no home the unhoused, hunger HouseholdBalance.getHungerRate(), sick Health.getSickRate(), idle PopulationManager.getUnemploymentRate() or the posts' vacancies",
                    figures, wrong.toString());
            PanelBench.AlarmFacts orphanAlarm = alarms.stream().filter(a -> a.kind().equals("orphans")).findFirst().orElse(null);
            check(form + ": the orphans' alarm is amber and says what they got at the sale, in the mockup's word \"fed\" for the Household money row's \"got\" (" + fed[0] + ")",
                    orphanAlarm != null && orphanAlarm.tone().equals(Palette.WARN) && orphanAlarm.line().endsWith(fed[0].replaceFirst("^got ", "fed ")) && !orphanAlarm.line().contains("Nobody feeds"),
                    String.valueOf(orphanAlarm));
            PanelBench.AlarmFacts hungerAlarm = alarms.stream().filter(a -> a.kind().equals("hunger")).findFirst().orElse(null);
            check(form + ": going short is an alarm only while amber or red (" + hungry.tone() + "), with the short note (36 characters or fewer) under it",
                    (hungerAlarm != null) == (bal.isHungerMeasured() && bal.getHungryPeople() >= .5 && (hungry.tone().equals(Palette.WARN) || hungry.tone().equals(bad)))
                    && (hungerAlarm == null || hungerAlarm.why().equals(hungry.note()) && hungry.note().length() <= 36), String.valueOf(hungerAlarm) + " " + hungry);

            // The doors of the alarms drawn land where they mend.
            String before = b.frame.screen();
            for (int i = 0; i < drawn; i++) {
                PanelBench.AlarmFacts a = alarms.get(i);
                if (a.door().equals("books")) continue;
                String door = doorWords(a.door());
                boolean lands = door(form, wide, door, () -> {
                    try {
                        return switch (a.door()) {
                            case "schools" -> "Education".equals(b.servicesAt()[1]) && EDUCATION_PAGES[1][1].equals(b.servicesAt()[2]);
                            case "death" -> "Health".equals(b.servicesAt()[1]) && "Death care".equals(b.servicesAt()[2]);
                            case "health" -> "Health".equals(b.servicesAt()[1]) && PanelBench.overviewPage().equals(b.servicesAt()[2]);
                            default -> a.door().startsWith("who:") ? b.openKey().startsWith("OUT:") : !before.equals(b.frame.screen());
                        };
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                });
                check(form + ": the " + a.kind() + " alarm's door \"" + door + "\" lands where it mends", lands, b.frame.screen() + " " + a.door());
            }

            // The groups: each headed by its icon, in the page's order (the panel), the care last.
            for (String[] grp : GROUPS) {
                check(form + ": the group " + grp[0] + " is headed by its icon", b.iconsBeside(grp[0], false).contains(grp[1]), b.iconsBeside(grp[0], false).toString());
            }
            check(form + ": ...and the care line by Health's", b.iconsBeside("Care", false).contains(Icons.HEALTH), b.iconsBeside("Care", false).toString());
            if (!wide) {
                List<Double> at = new ArrayList<>();
                at.add(b.downPage("LIVING HERE"));
                at.add(alarms.isEmpty() ? b.downPage(NOTHING_NEEDS) : b.downPage(alarms.get(0).line()));
                for (String[] grp : GROUPS) at.add(grp[0].equals("WORK") ? b.downPageAll("WORK").get(0) : b.downPage(grp[0]));
                at.add(b.downPageAll("Care").get(0));
                boolean ordered = at.get(0) >= 0;
                for (int i = 1; i < at.size(); i++) ordered &= at.get(i) > at.get(i - 1);
                check(form + ": head, alarms, who lives here, this month, why they come, homes and households, work, outside the families, then the care line, in that order", ordered, at.toString());
                check(form + ": the head is the two tabs", b.says("People") && b.says("Household money"));
            }

            // The care is one line: the four rings' figures, Services' own (ServicesScreen.careWords), and the door to Services > Health.
            List<String[]> rings = b.careRings();
            String line = "general " + rings.get(0)[1] + " · childcare " + rings.get(1)[1] + " · senior " + rings.get(2)[1] + " · death " + rings.get(3)[1];
            check(form + ": the care line says the four rings Services says (" + line + ")", b.says(line), words.toString());
            String[] careWord = {"general", "childcare", "senior"};
            CareType[] careKind = {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR};
            for (int i = 0; i < 3; i++) {
                final CareType care = careKind[i];
                String ring = CityNeeds.least(needs(), n -> n.kind() == CityNeeds.Kind.CARE && n.care() == care).met().figure();
                check(form + ": " + care.getLabel() + "'s ring is the model's served figure (" + ring + "), in the care line", b.says(careWord[i] + " " + ring));
            }
            check(form + ": the care line's door \"Services › Health\" opens Services' Health overview", door(form, wide, "Services › Health ›",
                    () -> { try { return "Health".equals(b.servicesAt()[1]) && PanelBench.overviewPage().equals(b.servicesAt()[2]); } catch (Exception e) { throw new IllegalStateException(e); } }));
            long homesAlarms = alarms.stream().limit(drawn).filter(a -> a.door().equals("build")).count();
            check(form + ": the page's one build button is the homes alarm's (the care rings' went to Services > Health): " + homesAlarms + ", saying \"" + PanelBench.buildFor() + "\"",
                    b.buildButtons().size() == homesAlarms, b.buildButtons().toString());
            build(form);
            held(form);

            // MIGRATION: every figure the bridge holds, in three rows.
            check("fixture: the month's draw has been struck", b.drawStruck());
            List<String> figures2 = b.bridgeFigures();
            boolean all = true;
            for (String f : figures2) all &= b.says(f);
            List<String> migration = b.words();
            check("WRD1-C 2 " + form + " shows the housing multiplier for arrivals",
                    migration.contains("Housing multiplier for arrivals")
                            && migration.contains(String.format("%.0f%%", g.getMigration().getLastCrowding() * 100)), migration.toString());
            check("WRD1-C 22 " + form + " shows each figure of the migration model " + figures2 + " and compares potential with residents",
                    all && migration.contains("against " + vital(vitals, "LIVING HERE").value() + " living here")
                            && migration.contains("Population potential") && migration.contains("Jobs and housing"), migration.toString());
            if (wide) {
                for (String chip : List.of("rent and crime ×", "senior care ×", "jobs ", "room for ")) {
                    check(form + ": the formula \"" + chip + "...\" is " + Palette.SIZE_LABEL + " px or more", b.leastType(chip) >= Palette.SIZE_LABEL, String.valueOf(b.leastType(chip)));
                }
                check(form + ": \"senior care ×\" says \"rent ×\" and \"crime ×\" after it, in the same label (its two bare chips are in the label)", b.says("senior care ×") && b.says(" · rent ×") && b.says(" · crime ×"));
            } else {
                check(form + ": the formula stands as rows: jobs and their people, rent and crime, room for, senior care, population potential", b.says(" people · ¾") && b.says("rent and crime")
                        && b.says("room for ") && b.says("senior care") && migration.contains("Population potential"), migration.toString());
            }
            peopleBelow(wide);
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }

        // "Show homes on map" lights exactly the buildings with a housing recipe, and its legend leads back to People.
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "people wide" : "people";
            b.open("people");
            if (wide) b.wide();
            b.pressStarting("Show homes on map");
            MapBuildings.Lit lit = b.litNow();
            StringBuilder stray = new StringBuilder();
            int housing = 0;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                boolean has = t.getHousingRecipe() != null;
                if (has && g.getBuildingManager().getQuantity(t.getId()) > 0) housing++;
                boolean isLit = lit != null && lit.has(t.getId());
                if ((isLit && !has) || (has && g.getBuildingManager().getQuantity(t.getId()) > 0 && !isLit)) stray.append(t.getId()).append("; ");
            }
            check(form + ": \"Show homes on map\" lights exactly the buildings with a housing recipe (" + housing + " kinds stand), nothing else", lit != null && housing > 0 && stray.length() == 0, stray + " " + lit);
            check(form + ": ...and its legend leads back to People", b.legendWords().stream().anyMatch(w -> w.contains("People")), b.legendWords().toString());
            b.open("people");
        }

        // The EI line's door is the EI dial on Policy > Transfers > Out of work.
        b.open("people");
        check("people: the EI dial's door opens Policy > Transfers > Out of work", door("people", false, "the EI dial", () -> {
            try { return b.policyAt()[0].contains("Policy") && "Transfers".equals(b.policyAt()[1]) && "Out of work".equals(b.policyAt()[2]); } catch (Exception e) { throw new IllegalStateException(e); }
        }));

        // The words about the orphans are the same on Household money: the row it ranks them by.
        b.open("people-household");
        check("household money: says what the orphans got at the sale, in the page's words (" + fed[0] + ") and the voucher (" + fed[1] + "), as People's figure does", b.says("Orphans") && b.says(fed[0]) && b.says(fed[1]), b.words().toString());
        b.open("people");

        // WIDE'S FOLDS: today's cards stand behind "details", shut, and open as they were.
        b.open("people");
        b.wide();
        int shut = b.words().size();
        for (String fold : List.of("who", "month", "why", "homes", "work", "outside", "vitals")) {
            b.foldPeople("today-" + fold, true);
            int open = b.words().size();
            check("people wide: the fold today-" + fold + " opens today's card (" + shut + " words, now " + open + ")", open > shut, b.words().toString());
            shut = open;
        }
        List<String> everything = b.words();
        List<PanelBench.Vital> sevens = b.vitals();
        boolean every = true;
        for (PanelBench.Vital v : sevens) every &= everything.stream().anyMatch(w -> w.startsWith(v.label())) && everything.contains(v.value());
        check("people wide: each of the seven figures is on the page with its label and the model's figure, in the fold today-vitals", every, everything.toString());
        List<Double> one = b.downPageAll("details ▸  Jobs by qualification"), two = b.downPageAll("details ▸  Licensed occupations"), three = b.downPageAll("details ▸  All positions");
        check("people wide: the three tables' links stand on one line, in the fold today-work", one.size() == 1 && two.size() == 1 && three.size() == 1
                && Math.abs(one.get(0) - two.get(0)) <= 3 && Math.abs(one.get(0) - three.get(0)) <= 3, one + " " + two + " " + three);
        for (String chip : List.of("rent ×", "crime ×")) {
            check("people wide: the formula \"" + chip + "...\" is " + Palette.SIZE_LABEL + " px or more, in the fold today-why", b.leastType(chip) >= Palette.SIZE_LABEL, String.valueOf(b.leastType(chip)));
        }
        StringBuilder poolSmall = new StringBuilder();
        for (String start : b.poolSmallWords()) {
            if (start.isEmpty()) continue;
            double size = b.leastType(start);
            if (size < Palette.SIZE_BODY) poolSmall.append('"').append(start).append("\" ").append(size).append("; ");
        }
        check("people wide: the pool's small lines are " + Palette.SIZE_BODY + " px or more, in the fold today-outside", poolSmall.length() == 0 && !b.poolSmallWords().isEmpty(), poolSmall.toString());
        held("people wide with every fold open");
        b.frame.key(KeyCode.ESCAPE);

        // A full cemetery is a warning here too: an alarm in the ground's tone, and the care line says death full.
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
            List<PanelBench.AlarmFacts> al = b.alarms();
            int at = -1;
            for (int i = 0; i < al.size(); i++) if (al.get(i).kind().equals("ground")) at = i;
            PanelBench.AlarmFacts ground = at < 0 ? null : al.get(at);
            check(form + ": a full cemetery is an alarm in the ground's warning tone (Services' groundFullTone), \"Full\", saying every plot is taken and the ground is full",
                    ground != null && ground.tone().equals(b.groundFullTone()) && ground.figure().equals("Full") && ground.line().contains("every burial plot is taken")
                    && ground.line().contains("the ground is full") && ground.door().equals("death"), String.valueOf(ground));
            check(form + ": ...it is one of the worst three only while fewer than three worse alarms stand (it is number " + (at + 1) + " of " + al.size() + ")",
                    ground != null && b.says(ground.line()) == (at < 3), String.valueOf(ground));
            check(form + ": ...the care line says death full, as the ring did, and the warning's colour is the ground's while all of the dead are dealt with",
                    b.says("death " + b.careRings().get(3)[1]) && b.careRings().get(3)[1].equals("full") && hc.getDeathCareRatio() == 1 && ground != null && ground.tone().equals(Palette.WARN)
                    && (at >= 3 || b.stylesOf(ground.figure()).stream().anyMatch(s -> s.contains(Palette.WARN) && !s.contains(bad))), b.careRings().toString());
            held(form + " with a full ground");
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }

        // THE ALARMS' ORDER, on a city with a red alarm and amber ones (the 1900 city, founded): red before amber, the worst three drawn, "Nothing needs you here" not said.
        // (No city of this check has none: the line is asserted for the rule, with an alarm standing, here and above.)
        fresh(files -> LongPlaytest.probeCity(files, null));
        // Simulate a loss of jobs large enough for a red unemployment alarm. The founding jobs mix need not cause one.
        PopulationManager earlyJobs = g.getPopulationManager();
        long[] posts = earlyJobs.getJobs().clone();
        long posted = java.util.Arrays.stream(posts).sum();
        long enoughForRed = Math.max(0, (long) Math.floor(earlyJobs.getLabourForce() * (1 - CityNeeds.JOBLESS_FAR)) - 1);
        if (posted > enoughForRed) {
            for (int j = 0; j < posts.length; j++) posts[j] = posts[j] * enoughForRed / posted;
            earlyJobs.updateJobs(posts);
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "people wide" : "people";
            b.open("people");
            if (wide) b.wide();
            List<PanelBench.AlarmFacts> early = b.alarms();
            List<String> page = b.words();
            check("fixture: the 1900 city has a red alarm and amber ones (" + early.stream().map(a -> a.kind() + a.level()).toList() + ")",
                    earlyJobs.getUnemploymentRate() > CityNeeds.JOBLESS_FAR
                    && early.stream().anyMatch(a -> a.kind().equals("idle") && a.level() == 2)
                    && early.stream().anyMatch(a -> a.level() == 1) && early.size() > 3, early.toString());
            boolean order = true, topThree = true;
            for (int i = 1; i < early.size(); i++) order &= early.get(i - 1).level() >= early.get(i).level();
            for (int i = 0; i < early.size(); i++) topThree &= (page.contains(early.get(i).line()) && page.contains(early.get(i).figure())) == (i < 3);
            check(form + ": in the 1900 city the alarms stand worst first (a red one before the amber) and the page draws the worst three, no other", order && topThree, early + " " + page);
            check(form + ": ...with an alarm standing the page does not say \"" + NOTHING_NEEDS + "\"", !page.contains(NOTHING_NEEDS), page.toString());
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

    /** The tiers the matrix draws as columns, by index: those with earners or households, and any a retired household retired from. */
    static List<Integer> matrixTiers() {
        HouseholdAccounts hh = g.getHouseholds();
        List<Integer> out = new ArrayList<>();
        for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
            if (hh.wagePerEarner(g.getFamilies(), PayTier.values()[t]) > 0 || hh.getRowHouseholds(t) >= .5) { out.add(t); continue; }
            for (FamilyStructure shape : FamilyStructure.values()) {
                Household c = shape.isRetired() ? g.getHouseholdBalance().cell(shape, PayTier.values()[t]) : null;
                if (c != null && c.households() >= .5) { out.add(t); break; }
            }
        }
        return out;
    }

    /** The labels of the nodes a household's flow (HouseholdFlow.of) or a tier's (HouseholdFlow.ofTier) draws, by the cell's key. */
    static List<String> flowLabels(String key) {
        Sankey flow = flowOf(key);
        List<String> out = new ArrayList<>();
        for (Sankey.Node n : flow.nodes()) if (flow.drawn(n.key())) out.add(n.label());
        return out;
    }

    /** The month's flow of a family's cell or of a tier ("tier:N"), as the books draw it: HouseholdFlow.of() or ofTier(). */
    static Sankey flowOf(String key) {
        HouseholdAccounts hh = g.getHouseholds();
        double unit = g.getDenomination().getUnit();
        if (key.startsWith("tier:")) return HouseholdFlow.month(HouseholdFlow.ofTier(hh, Integer.parseInt(key.substring(5)), unit));
        String[] p = key.split(":");
        AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
        FamilyStructure shape = FamilyStructure.valueOf(p[1]);
        PayTier tier = PayTier.values()[Integer.parseInt(p[0])];
        HouseholdAccounts.Statement statement = hh.statementFor(g.getFamilies(), shape, tier, stage);
        return HouseholdFlow.month(HouseholdFlow.of(statement, shape, tier, unit));
    }

    /** The hub carries gross income or the costs including the shortfall. It must never claim to know how a shortfall was funded. */
    static void flowNamed(String key, String what) throws Exception {
        Sankey flow = flowOf(key);
        boolean shortMonth = flow.drawn(HouseholdFlow.SHORT);
        List<String> words = b.dockWords();
        check("dock: " + what + ": the middle band includes the shortfall only in a short month and says what it carries",
                (shortMonth ? words.contains(HouseholdFlow.COST_WORDS) && words.contains(HouseholdFlow.SHORT_WORDS)
                        : words.contains("Comes in") && !words.contains(HouseholdFlow.COST_WORDS))
                        && !words.contains("Take-home") && words.stream().noneMatch(x -> x.contains("savings or loans")), words.toString());
    }

    /** The eight fee parts of a statement (the homes' power the eighth since PW8, 2026-12-08), by the line each is printed as, from HouseholdAccounts.Statement.feeParts(); the care and school fees are always a line, the others when they cost anything. */
    static List<Object[]> feeLines(HouseholdAccounts.FeeParts f) {
        return List.of(new Object[] {"Commuting fuel", f.fuel(), false}, new Object[] {"Transit fares", f.fares(), false},
            new Object[] {"Healthcare and school fees", f.careAndSchool(), true}, new Object[] {"Bank fees", f.bankFees(), false},
            new Object[] {"Interest on what they owe", f.interest(), false}, new Object[] {"Lamp oil and coal for the home", f.homeFuel(), false},
            new Object[] {"Parking bays they lease", f.parking(), false},
            new Object[] {"Power for the home", f.power(), false});
    }

    /** What a household's statement half must say of the model's HouseholdAccounts.statementFor() and Statement.feeParts(): every line's name and figure, the eight fee parts and what is left. */
    static List<String> statementExpect(String key) throws Exception {
        String[] p = key.split(":");
        AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
        FamilyStructure shape = FamilyStructure.valueOf(p[1]);
        PayTier tier = PayTier.values()[Integer.parseInt(p[0])];
        HouseholdAccounts hh = g.getHouseholds();
        HouseholdAccounts.Statement s = hh.statementFor(g.getFamilies(), shape, tier, stage);
        List<String> out = new ArrayList<>(List.of("Income", "Wage tax at"));
        for (HouseholdAccounts.Receipt receipt : s.receipts()) {
            if (receipt.amount() == 0 && !receipt.key().equals(HouseholdFlow.WAGES)) continue;
            if (receipt.key().equals(HouseholdFlow.BENEFITS)) out.add("EI, an adult at the table out of work");
            if (receipt.supplement()) out.add(receipt.label());
            out.add(bookDollars(receipt.amount()));
        }
        out.add(b.costWords(Money.toDollars(hh.wageTaxOf(s, tier))));
        double contributions = Money.toDollars(hh.contributionsOf(s, tier));
        if (contributions > 0) out.add(b.costWords(contributions));
        if (s.deductions().ei() > 0) out.addAll(List.of("EI premiums", b.costWords(Money.toDollars(s.deductions().ei()))));
        if (s.deductions().health() > 0) out.addAll(List.of("Health premiums", b.costWords(Money.toDollars(s.deductions().health()))));
        out.addAll(List.of("Take-home", bookDollars(s.takeHome()), "Monthly costs", s.boardPaid() > 0 ? "Rent and board" : "Rent",
                b.costWords(Money.toDollars(s.rent())), "The shopping basket", b.costWords(Money.toDollars(s.shopping()))));
        for (Object[] line : feeLines(s.feeParts())) {
            double part = (double) line[1];
            if (part > 0 || (boolean) line[2]) out.addAll(List.of((String) line[0], b.costWords(Money.toDollars(part))));
        }
        if (s.payments() > 0) out.addAll(List.of("Card and student loan charges", b.costWords(Money.toDollars(s.payments()))));
        if (s.ownership() > 0) out.addAll(List.of("Mortgage and other ownership costs", b.costWords(Money.toDollars(s.ownership()))));
        out.addAll(List.of(s.left() < 0 ? "Short by" : "Left over", bookDollars(s.left())));
        return out;
    }

    static String bookDollars(double thousands) {
        return thousands != 0 && Math.abs(Money.toDollars(thousands)) < .5 ? Money.unitPrice(thousands) : dollars(thousands);
    }

    /** The old ledger and the charges in the flow, with the pensioners' actual fees. */
    static List<String> outsideLines(String key) throws Exception {
        List<String> lines = new ArrayList<>(b.statementWords(key));
        Household c = g.getHouseholdBalance().cells().stream().filter(x -> key.equals("OUT:" + x.key())).findFirst().orElseThrow();
        if (c instanceof RetiredHousehold) {
            for (Object[] line : feeLines(g.getHouseholds().statementFor(g.getFamilies(), c).feeParts())) {
                double part = Money.toDollars((double) line[1]);
                if (part > 0 || (boolean) line[2]) lines.addAll(List.of((String) line[0], b.costWords(part)));
            }
        } else {
            lines.addAll(List.of("Full basket", b.costWords(Money.toDollars(c.subsistence())),
                    "Fixed bills", b.costWords(Money.toDollars(c.bills()))));
        }
        return lines;
    }

    /** Measure the actual second tab after switching, including its lower ledger. */
    static void checkStatementFit(String size, String key) throws Exception {
        double[] fit = b.dockFit();
        List<String> faults = b.dockFaults(), spills = b.dockSpills();
        check("dock at " + size + ": Every number of " + key + " fits in one frame without scrolling or cuts",
                fit != null && fit[3] == 0 && fit[0] <= fit[1] + .5 && fit[5] <= fit[6] + .5
                        && fit[5] >= fit[6] - DOCK_SHORT && faults.isEmpty() && spills.isEmpty(),
                java.util.Arrays.toString(fit) + " " + first(faults, 4) + " " + first(spills, 4));
    }

    /** The cell's row and column in the matrix grid for a family cell (its stage, shape and tier), from the rows as drawn: {line, column}, or null. */
    static int[] cellAt(List<PanelBench.MatrixRow> rows, List<Integer> tiers, AdultStage stage, FamilyStructure shape, int tier, boolean wide) {
        boolean in = false;
        for (PanelBench.MatrixRow r : rows) {
            if (r.band()) { in = r.name().equalsIgnoreCase(stage.getLabel()); continue; }
            if (in && r.name().equals(PanelBench.matrixShapeName(shape, wide))) return new int[] {r.line(), tiers.indexOf(tier) + 1};
        }
        return null;
    }

    /** The retired rows' cells as matrixCells() last read them, by form and view ("panel:left", "wide:cover"...), for retiredViewsAgree(). */
    static final java.util.Map<String, List<List<String>>> retiredShown = new java.util.HashMap<>();

    /**
     * REV-UX20 (P1): a retired cell's two views read one statement. Each view is checked against the getter it reads (matrixCells()),
     * which cannot see two getters that disagree; this reads the page's two views of the same month side by side: "never short" in
     * Months of cover exactly where Left over is nothing or more (no minus), and a cell blank in one view blank in the other.
     */
    static void retiredViewsAgree(String form, boolean wide) {
        String at = wide ? "wide" : "panel";
        List<List<String>> left = retiredShown.get(at + ":left"), cover = retiredShown.get(at + ":cover");
        StringBuilder wrong = new StringBuilder();
        int cells = 0, never = 0;
        boolean ok = left != null && cover != null && !left.isEmpty() && left.size() == cover.size();
        for (int i = 0; ok && i < left.size(); i++) {
            if (left.get(i).size() != cover.get(i).size()) { ok = false; break; }
            for (int c = 0; c < left.get(i).size(); c++) {
                String l = left.get(i).get(c), m = cover.get(i).get(c);
                if (l.isEmpty() || m.isEmpty()) {
                    if (l.isEmpty() != m.isEmpty()) wrong.append(i).append("/").append(c).append(" \"").append(l).append("\" against \"").append(m).append("\"; ");
                    continue;
                }
                cells++;
                boolean neverShort = m.equals("never short"), nothingOrMore = !l.contains("−") && !l.contains("-");
                if (neverShort) never++;
                if (neverShort != nothingOrMore) wrong.append(i).append("/").append(c).append(" left \"").append(l).append("\" but \"").append(m).append("\"; ");
            }
        }
        check(form + ": a retired cell's two views read one statement (HouseholdAccounts.cellStatement): \"never short\" in Months of cover exactly where Left over is nothing or more, the same month ("
                + cells + " cells, " + never + " never short)", ok && cells > 0 && wrong.length() == 0, wrong + " left " + left + " cover " + cover);
    }

    /**
     * REV-UX20 (P2): the books' flow's two doors land where they say, with `key`'s books open as a flow. The tax's
     * (HouseholdFlow.TAX_DOOR) on Government's Overview; the rent's (HOMES_DOOR) on People with its homes group near
     * the top of the scroller (PeopleScreen.scrollTo() puts a target 12 px down), in the panel and in Wide with the
     * homes' "details" shut, where the card behind the fold is not on the page. The page is Household money again after.
     */
    static void flowDoors(String form, boolean wide, String key) throws Exception {
        boolean homesFold = b.peopleFoldOpen("today-homes");
        if (wide) b.foldPeople("today-homes", false);

        b.open("people-household");
        if (wide) b.wide();
        b.openCell(key);
        boolean taxShown = b.pressFlowNode(HouseholdFlow.TAX);
        check(form + ": the flow's tax door (" + HouseholdFlow.TAX_DOOR + ") opens Government on its Overview",
                taxShown && "showGovernmentMenu".equals(b.frame.screen()) && FrameBench.governmentPages().get(0).equals(b.governmentPage()),
                "pressed " + taxShown + " on " + b.frame.screen() + " " + b.governmentPage());

        b.open("people-household");
        if (wide) b.wide();
        b.openCell(key);
        boolean rentShown = b.pressFlowNode(HouseholdFlow.RENT);
        double[] at = b.homesInView();
        String title = b.homesTitle();
        boolean lands = at != null && (Math.abs(at[0] - 12) <= 2 || at[2] >= .999 && at[0] >= 0 && at[0] < at[1]);
        check(form + ": the flow's rent door (" + HouseholdFlow.HOMES_DOOR + ") opens People with its homes group, the one headed \"Homes and households\", at the top of the page"
                        + (wide ? ", the homes' details shut" : ""),
                rentShown && "showPopulationInfoMenu".equals(b.frame.screen()) && lands && "Homes and households".equalsIgnoreCase(title),
                "pressed " + rentShown + " on " + b.frame.screen() + " at " + java.util.Arrays.toString(at) + " headed " + title);

        if (wide && homesFold) b.foldPeople("today-homes", true);
        b.open("people-household");
        if (wide) b.wide();
        b.openCell("");
    }

    /** The families' cells and the retired's of the matrix against the model, in the view the page is in (left over, or months of cover). */
    static void matrixCells(String form, boolean wide, boolean cover) throws Exception {
        matrixCells(form, wide, cover, false);
    }

    static void matrixCells(String form, boolean wide, boolean cover, boolean worth) throws Exception {
        HouseholdAccounts hh = g.getHouseholds();
        HouseholdBalance bal = g.getHouseholdBalance();
        FamilyModel families = g.getFamilies();
        List<Integer> tiers = matrixTiers();
        List<PanelBench.MatrixRow> rows = b.matrixRows();
        String view = worth ? "net worth (HouseholdBooks.worthOf)" : cover ? "months of cover (HouseholdBalance.monthsOfCover(...stage))" : "the month left over (HouseholdAccounts.statementFor(...stage).left())";
        // The rows by band, in the page's order.
        java.util.Map<String, List<PanelBench.MatrixRow>> bands = new java.util.LinkedHashMap<>();
        PanelBench.MatrixRow foot = null;
        String band = "";
        for (PanelBench.MatrixRow r : rows) {
            if (r.band()) { band = r.name().toUpperCase(); bands.put(band, new ArrayList<>()); continue; }
            if (r.name().equals("Every household")) { foot = r; band = ""; continue; }
            bands.computeIfAbsent(band, k -> new ArrayList<>()).add(r);
        }
        for (AdultStage stage : AdultStage.values()) {
            List<FamilyStructure> expected = new ArrayList<>();
            for (FamilyStructure shape : FamilyStructure.values()) {
                if (shape.isRetired() || !stage.forms(shape)) continue;
                for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
                    if (hh.statementFor(families, shape, PayTier.values()[t], stage).households() >= .5) { expected.add(shape); break; }
                }
            }
            List<PanelBench.MatrixRow> got = bands.getOrDefault(stage.getLabel().toUpperCase(), List.of());
            StringBuilder wrong = new StringBuilder();
            boolean ok = got.size() == expected.size();
            for (int i = 0; ok && i < expected.size(); i++) {
                FamilyStructure shape = expected.get(i);
                PanelBench.MatrixRow r = got.get(i);
                if (!r.name().equals(PanelBench.matrixShapeName(shape, wide)) || !r.icons().contains(Icons.ofShape(shape))) { ok = false; wrong.append(shape).append(" row ").append(r.name()).append("; "); }
                for (int c = 0; c < tiers.size() && c < r.cells().size(); c++) {
                    PayTier tier = PayTier.values()[tiers.get(c)];
                    HouseholdAccounts.Statement s = hh.statementFor(families, shape, tier, stage);
                    String want = "";
                    boolean red = false, green = false;
                    if (s.households() >= .5) {
                        if (cover) {
                            double months = bal.monthsOfCover(families, hh, shape, tier, stage);
                            want = Double.isNaN(months) ? "" : Double.isInfinite(months) ? "never short" : PanelBench.coverWords(months);
                        } else {
                            double value = Money.toDollars(worth ? HouseholdBooks.worthOf(bal, bal.cell(shape, tier, stage)) : s.left());
                            want = value != 0 && Math.abs(value) < .5 ? Money.unitPrice(value / 1000) : Money.tightMoney(value);
                            red = worth ? value < 0 : value <= -.005;
                            green = worth ? value > 0 : value >= .005;
                        }
                    }
                    String style = r.styles().get(c);
                    boolean washed = !red && !green || style.contains(PanelBench.washOf(red));
                    if (!want.equals(r.cells().get(c)) || !washed) { ok = false; wrong.append(shape).append("/").append(tier).append(" \"").append(r.cells().get(c)).append("\" not \"").append(want).append("\"; "); }
                }
            }
            check(form + ": the " + stage.getLabel() + " band is each family shape of that stage with its icon, and every cell is " + view + ", blank where no household lives, red or green by the month"
                    + (cover ? "" : "'s sign"), ok, wrong + " " + got.size() + " rows for " + expected.size());
        }

        // The "every household" row foots each column as the model's tier row says (getRowLeftOver over the tier’s settled households, the tier's flow's left over), blank under a tier nobody earns in and in the cover view.
        StringBuilder footWrong = new StringBuilder();
        int noEarners = 0;
        for (int c = 0; foot != null && c < tiers.size(); c++) {
            int t = tiers.get(c);
            double homes = hh.getRowHouseholds(t);
            boolean earns = hh.wagePerEarner(families, PayTier.values()[t]) > 0;
            if (!earns) noEarners++;
            String want = cover || homes < .5 || !earns ? "" : bookDollars(hh.getRowLeftOver(t) / hh.tierStatement(t).households());
            if (worth) {
                double sum = 0, count = 0;
                for (Household own : bal.cells()) if (own instanceof WorkingHousehold w && w.tier().ordinal() == t) {
                    count += w.households();
                    sum += w.households() * HouseholdBooks.worthOf(bal, w);
                }
                want = count > 0 ? bookDollars(sum / count) : "";
            }
            if (!want.equals(foot.cells().get(c))) footWrong.append(hh.getRowLabel(t)).append(" \"").append(foot.cells().get(c)).append("\" not \"").append(want).append("\"; ");
        }
        check(form + ": the \"every household\" row, with its icon, " + (worth ? "shows mean net worth by household" : cover ? "says nothing in the cover view" : "foots each column as the model's tier row says (HouseholdAccounts.getRowLeftOver over the tier’s settled households, which the page reads as getRowLeftOverPerHousehold)")
                + ", blank for empty tiers (tiers without earners: " + noEarners + " here)", foot != null && foot.icons().contains(Icons.POPULATION) && footWrong.length() == 0, footWrong.toString());

        // The retired, by the tier they retired from: cell(retiredShape, tier), the pension's month, with their count in the cell's tooltip.
        List<FamilyStructure> retired = new ArrayList<>();
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (!shape.isRetired()) continue;
            for (int t : tiers) {
                Household c = bal.cell(shape, PayTier.values()[t]);
                if (c != null && c.households() >= .5) { retired.add(shape); break; }
            }
        }
        List<PanelBench.MatrixRow> got = bands.getOrDefault("THE RETIRED", List.of());
        retiredShown.put((wide ? "wide" : "panel") + (worth ? ":worth" : cover ? ":cover" : ":left"), got.stream().map(r -> List.copyOf(r.cells())).toList());
        StringBuilder rWrong = new StringBuilder();
        boolean rOk = got.size() == retired.size() && !retired.isEmpty();
        for (int i = 0; rOk && i < retired.size(); i++) {
            FamilyStructure shape = retired.get(i);
            PanelBench.MatrixRow r = got.get(i);
            if (!r.name().equals(PanelBench.matrixShapeName(shape, wide)) || !r.icons().contains(Icons.ofShape(shape))) { rOk = false; rWrong.append(shape).append(" row ").append(r.name()).append("; "); }
            for (int c = 0; c < tiers.size() && c < r.cells().size(); c++) {
                PayTier tier = PayTier.values()[tiers.get(c)];
                Household own = bal.cell(shape, tier);
                String want = "", tip = "";
                if (own != null && own.households() >= .5) {
                    double months = bal.monthsOfCover(families, hh, shape, tier);
                    String words = Double.isInfinite(months) ? "never short" : PanelBench.coverWords(months);
                    want = worth ? bookDollars(HouseholdBooks.worthOf(bal, own))
                            : cover ? (words == null ? "" : words) : bookDollars(hh.cellStatement(families, shape, tier).left());
                    tip = PanelBench.people(own.households()) + " of them"
                            + (worth ? "\nNet worth per household" : cover ? "\nMonths of savings" : "\nLeft over per household");
                }
                if (!want.equals(r.cells().get(c)) || !r.tips().get(c).contains(tip)) { rOk = false; rWrong.append(shape).append("/").append(tier).append(" \"").append(r.cells().get(c)).append("\" not \"").append(want).append("\"; "); }
            }
        }
        check(form + ": the retired are one row to a shape, each cell cell(retiredShape, tier) with " + (worth ? "its worth" : cover ? "its months of cover" : "the pension slot and its own food help")
                + " and its count in the tooltip, blank where none retired from that tier", rOk, rWrong + " " + got.size() + " rows for " + retired.size());
    }

    static void household() throws Exception {
        out.println("--- 12. Household money ---");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        HouseholdAccounts hh = g.getHouseholds();
        HouseholdBalance bal = g.getHouseholdBalance();
        FamilyModel families = g.getFamilies();
        int body = Palette.SIZE_BODY, label = Palette.SIZE_LABEL;
        List<String> retiredKeys = new ArrayList<>(), outsideKeys = new ArrayList<>();
        for (String[] o : b.others()) (o[4].equals("retired") ? retiredKeys : outsideKeys).add(o[3]);
        List<String> famCells = b.familyCells();
        check("fixture: the town has working households, retired rows and rows outside the families", famCells.size() >= 3 && !retiredKeys.isEmpty() && !outsideKeys.isEmpty(),
                famCells.size() + " " + retiredKeys + " " + outsideKeys);
        PanelBench.Said said = b.said();
        check("fixture: some kind outside the families goes hungry or lives on savings, and a pay tier has no earners", !said.hungry().isEmpty() && !said.savings().isEmpty()
                && b.noEarners() != null, said.hungry() + " " + said.savings() + " " + b.noEarners());

        // The Icons guard, without the page: every shape and every tier has an icon.
        StringBuilder noShape = new StringBuilder(), noTier = new StringBuilder();
        for (FamilyStructure shape : FamilyStructure.values()) if (Icons.ofShape(shape) == null || Icons.ofShape(shape).isEmpty()) noShape.append(shape).append(' ');
        for (PayTier tier : PayTier.values()) if (Icons.ofTier(tier) == null || Icons.ofTier(tier).isEmpty()) noTier.append(tier).append(' ');
        check("icons: every FamilyStructure value has a non-null, non-empty icon from Icons.ofShape", noShape.length() == 0, noShape.toString());
        check("icons: every PayTier value has a non-null, non-empty icon from Icons.ofTier", noTier.length() == 0, noTier.toString());

        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? "household money wide" : "household money";
            b.open("people-household");
            if (wide) b.wide();
            b.openCell("");
            List<String> words = b.words();

            // The head: People, then Household money; no arrows. In the panel the open tab is marked.
            List<Double> people = b.chipsAcross("People"), money = b.chipsAcross("Household money");
            check(form + ": the head has People then Household money, with no arrows", !people.isEmpty() && !money.isEmpty()
                    && people.get(people.size() - 1) < money.get(money.size() - 1) && !b.says("‹") && !b.says("Household money ›"), people + " " + money);
            if (!wide) {
                check(form + ": the open tab, Household money, is marked and People is not", b.stylesOf("Household money").stream().anyMatch(s -> s.contains("-fx-border-color: " + Palette.PEOPLE))
                        && b.stylesOf("People").stream().noneMatch(s -> s.contains("-fx-border-color: " + Palette.PEOPLE)), b.stylesOf("Household money") + " " + b.stylesOf("People"));
            }

            // The five cells the model holds (moneyCells), and the head the page draws from them (going short, without enough, the retired, they keep, rent takes).
            List<PanelBench.Vital> vitals = b.moneyVitals();
            int[] kinds = workingKinds();
            String[][] model = {{"THEY KEEP", String.format("%.1f%%", hh.getSavingRate() * 100)}, {"RENT TAKES", String.format("%.0f%%", hh.getRentBurden() * 100)},
                {"GOING SHORT", String.format("%.1f%%", bal.getHungerRate() * 100)}, {"INCOME PER RESIDENT", Money.tightMoney(Money.toDollars(hh.getIncomePerResident()))},
                {"WITHOUT ENOUGH", kinds[1] + " of " + kinds[0]}};
            boolean five = vitals.size() == 5;
            for (int i = 0; five && i < 5; i++) five &= vitals.get(i).label().equals(model[i][0]) && vitals.get(i).value().equals(model[i][1]);
            check(form + ": the five figures are the model's, in order (they keep, rent takes, going short, income per resident, without enough)", five, vitals.toString());
            String[][] head = {
                {"GOING SHORT", model[2][1], "HouseholdBalance.getHungerRate()"},
                {"WITHOUT ENOUGH", model[4][1], "the working kinds that end the month short, kind by kind (statementFor().left())"},
                {"THE RETIRED", Money.tightMoney(Money.toDollars(hh.getPensionPerSenior())), "HouseholdAccounts.getPensionPerSenior()"},
                {"THEY KEEP", model[0][1], "HouseholdAccounts.getSavingRate()"},
                {"RENT TAKES", model[1][1], "HouseholdAccounts.getRentBurden()"}};
            // The matrix also says THE RETIRED. In the panel it now stands above the head.
            List<String> headWords = words.subList(Math.max(0, words.indexOf("GOING SHORT")), words.size());
            for (String[] h : head) {
                check(form + ": the head's " + h[0] + " is the model's " + h[2] + " (" + h[1] + ")", h[1].equals(after(headWords, h[0])), String.valueOf(after(headWords, h[0])));
            }
            check(form + ": ...income per resident is not on the page (mockup 11's head has no such figure)", !b.says("INCOME PER RESIDENT"), words.toString());
            PanelBench.Vital hungry = vitals.get(2), without = vitals.get(4);
            check(form + ": going short's note is People's short note, under the hero, and its tooltip has the split in full", hungry.note().equals(b.goingShortNote()) && hungry.note().length() <= 36
                    && words.contains(hungry.note()) && b.tipNear("GOING SHORT") != null && b.tipNear("GOING SHORT").contains(b.goingShortWords())
                    && b.stylesOf(hungry.value()).stream().anyMatch(s -> s.contains(hungry.tone())) && hungry.tone().equals(PanelBench.goingShortTone(bal.getHungerRate())),
                    hungry.note() + " | " + b.tipNear("GOING SHORT"));
            check(form + ": without enough is " + (kinds[1] > 0 ? "bad: a kind ends the month short" : "good: no kind ends the month short"),
                    without.tone().equals(kinds[1] > 0 ? Palette.BAD : Palette.GOOD) && !without.tip().isEmpty(), without.toString());

            // The verdict: one sentence, the hunger figure last, no list of kinds.
            said = b.said();
            String shortHelp = b.tipNear("WITHOUT ENOUGH");
            check(form + " header help counts bills and estimated shopping against receipts including food help",
                    without.tip().equals(shortHelp) && shortHelp.contains("bills and estimated shopping")
                    && shortHelp.contains("including food help"), String.valueOf(shortHelp));
            String average = Money.tightMoney(Money.toDollars(hh.shoppingPerHead()));
            check(form + " header help uses each household's rent, average shopping for families and retirees, and a full basket outside",
                    said.whole().contains("For families and retirees, the books use the rent and other bills each household was charged.")
                    && said.whole().contains("Shopping is estimated at the city average of " + average + " per person at the previous sale.")
                    && said.whole().contains("For people outside the families, the books use the cost of a full basket."), said.whole());
            boolean list = false;
            for (String[] k : said.hungry()) list |= said.words().contains(k[0]);
            for (String[] k : said.savings()) list |= said.words().contains(k[0]);
            check(form + ": the verdict is one sentence under 170 characters with no list of kinds in it and the hunger figure last (" + said.words().length() + ")",
                    said.words().length() < 170 && !list && said.words().endsWith(b.hungerFigure()) && !said.words().contains("Going hungry:") && !said.words().contains(". ")
                    && b.says(said.words()) && b.says(said.word()), said.words());
            check(form + ": ...its sentence is body size or more (its chip is gone: the head is mockup 11's)", b.leastType(said.words().substring(0, 24)) >= body, String.valueOf(b.leastType(said.words().substring(0, 24))));
            if (g.basketYear() != null) check(form + ": the year's basket sentence stays", b.says("Annual basket"));

            // THE MATRIX: a column to each tier with earners (or a retired household), its head the tier's icon, name and wage; the cells, the foot row and the retired against the model.
            List<Integer> tiers = matrixTiers();
            List<PanelBench.MatrixHead> heads = b.matrixHeads();
            boolean columns = heads.size() == tiers.size();
            StringBuilder lostHeads = new StringBuilder();
            for (int c = 0; columns && c < tiers.size(); c++) {
                PayTier tier = PayTier.values()[tiers.get(c)];
                double paid = hh.wagePerEarner(families, tier);
                String wage = paid > 0 ? Money.tightMoney(Money.toDollars(paid)) + (wide ? " a wage" : "") : "no earners";
                PanelBench.MatrixHead h = heads.get(c);
                boolean has = h.name().equals(hh.getRowLabel(tiers.get(c))) && h.wage().equals(wage) && h.icons().contains(Icons.ofTier(tier));
                columns &= has;
                if (!has) lostHeads.append(hh.getRowLabel(tiers.get(c))).append(" ").append(h).append("; ");
            }
            check(form + ": every tier with earners is a column whose head has its icon (Icons.ofTier), its name and the wage one earner was paid (HouseholdAccounts.wagePerEarner), in the tier's order", columns && !tiers.isEmpty(), lostHeads.toString());
            List<String> unshown = new ArrayList<>();
            for (int t = 0; t < HouseholdAccounts.RETIRED; t++) if (!tiers.contains(t)) unshown.add(hh.getRowLabel(t).toLowerCase());
            String note = unshown.isEmpty() ? null : "No " + (unshown.size() == 1 ? unshown.get(0) : String.join(", ", unshown.subList(0, unshown.size() - 1)) + " or " + unshown.get(unshown.size() - 1)) + " earns here";
            check(form + ": a tier with no column is named once, in \"" + note + "\"", note == null ? !b.says(" earns here") : java.util.Collections.frequency(words, note) == 1, words.toString());
            matrixCells(form, wide, false);

            b.chip(PanelBench.worthViewName());
            check(form + ": the switch is on Net worth", PanelBench.worthViewName().equals(b.matrixView()));
            matrixCells(form + ", Net worth", wide, false, true);
            for (String[] o : b.others()) if (o[4].equals("outside")) {
                String tip = b.tipNear(o[0]);
                check(form + ": the outside tile " + o[0] + " explains net worth",
                        tip != null && tip.contains("Net worth per household") && tip.contains("less card and student debt")
                                && !tip.contains("basket"), tip);
            }

            // The switch to Months of cover: each cell is monthsOfCover(...stage), and it stays across a month.
            b.chip(PanelBench.coverViewName());
            check(form + ": the switch is on Months of cover", b.coverView());
            matrixCells(form + ", Months of cover", wide, true);
            month();
            check(form + ": ...it stays Months of cover across a month, the cells the new month's", b.coverView());
            matrixCells(form + ", Months of cover after a month", wide, true);
            b.chip(PanelBench.leftViewName());
            check(form + ": ...and the switch back to Left over", PanelBench.leftViewName().equals(b.matrixView()));
            matrixCells(form + ", Left over again", wide, false);
            retiredViewsAgree(form, wide);
            // The month played changed who is outside the families and who is hungry: the lists the checks below read are the page's now.
            retiredKeys.clear();
            outsideKeys.clear();
            for (String[] o : b.others()) (o[4].equals("retired") ? retiredKeys : outsideKeys).add(o[3]);
            famCells = b.familyCells();
            said = b.said();

            // The outside tiles: each a name with its icon, how many of them and the month one is left (the model's), clickable to its books.
            StringBuilder tilesLost = new StringBuilder();
            int outsideTiles = 0;
            words = b.words();
            for (String[] o : b.others()) {
                if (!o[4].equals("outside")) continue;
                outsideTiles++;
                boolean has = words.contains(o[0]) && words.contains(o[1]) && words.contains(o[2]) && !b.iconsBeside(o[0], false).isEmpty();
                if (!has) tilesLost.append(o[0]).append("; ");
            }
            check(form + ": each tile outside the families (" + outsideTiles + ") has its name with an icon, \"N of them\" and its month, the model's", outsideTiles > 0 && tilesLost.length() == 0, tilesLost.toString());

            // Who goes hungry or lives on savings: an outside kind is a tile with its count, a retired kind a cell of the matrix; a click opens its books.
            boolean named = true;
            StringBuilder missing = new StringBuilder();
            List<PanelBench.MatrixRow> mrows = b.matrixRows();
            for (String[] k : concat(said.hungry(), said.savings())) {
                boolean ok;
                if (outsideKeys.contains(k[3]) || outsideKeys.contains("OUT:" + k[3])) {
                    String[] tile = b.others().stream().filter(o -> o[3].equals(k[3]) || o[3].equals("OUT:" + k[3])).findFirst().orElse(null);
                    ok = tile != null && words.contains(tile[0]) && words.contains(k[2]);
                } else {
                    ok = mrows.stream().anyMatch(r -> r.tips().stream().anyMatch(t -> t.startsWith(k[0] + "\n")));
                }
                named &= ok;
                if (!ok) missing.append(k[0]).append(" ").append(k[2]).append("; ");
            }
            check(form + ": every kind going hungry or on savings is a tile outside the families with its count, or a cell of the retired band", named, missing.toString());
            if (!wide) check(form + ": no fold of names in the panel", !b.says("who they are"));
            int pressLine = -1, pressCol = -1;
            String retiredPressed = null;
            for (PanelBench.MatrixRow r : mrows) {
                for (int c = 0; pressLine < 0 && c < r.tips().size(); c++) {
                    if (!r.band() && r.tips().get(c).contains(" of them\nLeft over per household")) { pressLine = r.line(); pressCol = c + 1; }
                }
            }
            check("fixture: the matrix has a retired cell to click", pressLine >= 0, mrows.toString());
            b.pressMatrix(pressLine, pressCol);
            check(form + ": a click on the first retired cell opens its books (" + b.openKey() + ")", b.openKey().startsWith("OUT:") && retiredKeys.contains(b.openKey()), b.openKey());
            b.pressMatrix(pressLine, pressCol);
            check(form + ": ...and a second click closes them", b.openKey().isEmpty(), b.openKey());
            String[] firstOut = b.others().stream().filter(o -> o[4].equals("outside")).findFirst().orElseThrow();
            b.pressRow(firstOut[0]);
            check(form + ": a click on the outside tile " + firstOut[0] + " opens its books (" + firstOut[3] + ")", b.openKey().equals(firstOut[3]), b.openKey());
            b.pressRow(firstOut[0]);
            check(form + ": ...and a second click closes them", b.openKey().isEmpty(), b.openKey());

            // With no cell open: the panel says where the books will be; Wide shows the common household's, said so, as its flow, and writes nothing.
            if (wide) {
                String common = b.commonCell();
                List<String> labels = flowLabels(common);
                check(form + ": with no cell open the books are the most common household's (" + common + "), said so, drawn as its flow with every node's label, and openCell stays empty",
                        !common.isEmpty() && b.openKey().isEmpty() && b.says(PanelBench.commonHousehold()) && b.hasFlow() && b.words().containsAll(labels), labels + " " + b.words());
            } else {
                check(form + ": with no cell open nothing is docked beside the panel (HHS1), and the matrix is present without a second instruction", b.dockPage() == null && !b.says("× close") && b.says("EVERYONE'S MONTH") && !b.says("Click a household to open"), b.dockPage() + " " + b.words());
            }

            // A family cell clicked opens its month as a flow (HouseholdFlow.of), and "Every number" is every line of statementFor() with the seven fee parts.
            List<String> opens = new ArrayList<>(List.of(famCells.get(0), b.commonCell(), famCells.get(famCells.size() - 1)));
            List<String> carried = new ArrayList<>();
            for (String key : famCells) {
                String[] p = key.split(":");
                HouseholdAccounts.FeeParts f = hh.statementFor(g.getFamilies(), FamilyStructure.valueOf(p[1]),
                        PayTier.values()[Integer.parseInt(p[0])], p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED).feeParts();
                for (Object[] line : feeLines(f)) if (Money.toDollars((double) line[1]) > .005 && !carried.contains((String) line[0])) { carried.add((String) line[0]); opens.add(key); }
            }
            check("fixture: the town charges the care and school fees, and these parts as well: " + carried + " (the statement prints each fee part that costs anything; the young town charges the care and school fees alone)", carried.contains("Healthcare and school fees"), carried.toString());
            List<PanelBench.MatrixRow> frows = b.matrixRows();
            // In the panel the books are the dock's: 12b opens them there, every kind, and reads the flow and the statement of the common household's,
            // its basket and its four figures; Wide reads every cell here (HHS1).
            for (String key : wide ? new java.util.LinkedHashSet<>(opens) : java.util.Set.<String>of()) {
                String[] p = key.split(":");
                AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
                int[] at = cellAt(frows, tiers, stage, FamilyStructure.valueOf(p[1]), Integer.parseInt(p[0]), wide);
                if (at == null) { check(form + ": the cell " + key + " is on the matrix", false, frows.toString()); continue; }
                b.openCell("");

                b.pressMatrix(at[0], at[1]);
                List<String> labels = flowLabels(key);
                check(form + ": a click on " + key + " opens its month as a flow: the books show its nodes' labels (HouseholdFlow.of) " + labels, b.openKey().equals(key) && b.hasFlow() && b.words().containsAll(labels), b.openKey() + " " + b.words());
                held(form + " with " + key + " open as a flow");
                double flowType = wide ? label : b.dockType();
                check(form + ": ...the books' type is " + label + " px or more outside the flow's drawing (the drawer's own labels are UX24's size, which SankeyCheck guards) (" + key + ")", flowType >= label, String.valueOf(flowType));
                b.chip(PanelBench.statementHalf());
                List<String> lines = statementExpect(key);
                List<String> now = b.words();
                StringBuilder gone = new StringBuilder();
                for (String l : lines) if (now.stream().noneMatch(w -> w.contains(l))) gone.append(l).append("; ");
                check(form + ": \"Every number\" of " + key + " says every line of statementFor() and the fee parts of Statement.feeParts() with their figures " + lines, gone.length() == 0 && b.openKey().equals(key), gone.toString());
                held(form + " with " + key + " open as a statement");
                double stType = wide ? label : b.dockType();
                check(form + ": ...the statement's type is " + label + " px or more (" + key + ")", stType >= label, String.valueOf(stType));
                if (!wide) check(form + ": ...the flow bar's key and every line of the books are inside the panel", b.ellipses().isEmpty(), b.ellipses().toString());
                b.chip(PanelBench.flowHalf());
                b.pressMatrix(at[0], at[1]);
                check(form + ": a second click on " + key + " closes its books", b.openKey().isEmpty(), b.openKey());
                frows = b.matrixRows();
            }

            // A tier's head opens that tier's flow, every household of it (HouseholdFlow.ofTier).
            int headAt = -1, tierAt = -1;
            List<PanelBench.MatrixHead> hs = b.matrixHeads();
            for (int c = 0; c < tiers.size() && headAt < 0; c++) if (hh.getRowHouseholds(tiers.get(c)) >= .5) { headAt = hs.get(c).column(); tierAt = tiers.get(c); }
            if (wide) {   // in the panel 12b opens the tier's books in the dock and reads its flow
                b.pressMatrix(0, headAt);
                List<String> tierLabels = flowLabels("tier:" + tierAt);
                check(form + ": a click on the head of " + hh.getRowLabel(tierAt) + " opens that tier's flow, every household of it: the books show its nodes' labels (HouseholdFlow.ofTier) " + tierLabels,
                        b.openKey().equals("tier:" + tierAt) && b.hasFlow() && b.words().containsAll(tierLabels), b.openKey() + " " + b.words());
                held(form + " with a tier's books open");
                b.pressMatrix(0, headAt);
                check(form + ": ...and a second click closes them", b.openKey().isEmpty(), b.openKey());
            }
            flowDoors(form, wide, "tier:" + tierAt);

            // A cell opened of each kind outside the families draws its books: the statement's lines from the model, nothing out of the panel
            // (in the panel 12b reads these in the dock, at the window it fits them in).
            for (String key : wide ? List.of(retiredKeys.get(0), outsideKeys.get(0), outsideKeys.get(outsideKeys.size() - 1)) : List.<String>of()) {
                b.openCell(key);
                b.chip(PanelBench.statementHalf());
                List<String> lines = outsideLines(key);
                check(form + ": the books of " + key + " say the statement's lines the model has " + lines, b.words().containsAll(lines) && b.openKey().equals(key), b.words().toString());
                held(form + " with " + key + " open");
                b.chip(PanelBench.flowHalf());
            }
            b.openCell("");
            // A cell open whose households have gone (and a key that is no cell) is no cell open, in the draw that finds it and the next one.
            for (String key : b.emptyCells()) {
                b.openCell(key);
                List<String> at = b.words();
                boolean open = b.openKey().isEmpty(), shut = wide ? b.says(PanelBench.commonHousehold()) && !b.says(PanelBench.quietBooks()) : b.says("EVERYONE'S MONTH") && !b.says("Click a household to open") && !b.says("× close") && b.dockPage() == null;
                b.redraw();
                check(form + ": the cell " + key + ", with no household in it, is no cell open, and the page is the one with none, the same drawn again", open && shut && b.words().equals(at),
                        "open \"" + b.openKey() + "\" shut " + shut + " same " + b.words().equals(at) + " " + at);
            }
            b.openCell("");

            // The matrix's type: a label's size or more, in the grid's heads and cells, and the outside tiles.
            double cells = wide ? b.gridType() : b.leastTypeBetween("EVERYONE'S MONTH", "FOOD SHORTFALLS");
            check(form + ": the matrix's heads, cells and tiles are " + label + " px or more", cells >= label, String.valueOf(cells));
            held(form);
            if (wide) b.frame.key(KeyCode.ESCAPE);
            if (!wide) householdDock(famCells, retiredKeys, outsideKeys);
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
                    && red.words().startsWith("Deficit · " + kinds[1] + " of " + kinds[0] + " working household types") && red.words().length() < 170
                    && b.says(red.words()) && after(b.words(), "WITHOUT ENOUGH").equals(without.value()), without + " " + red);
            held(form + " with kinds in the red");
            if (wide) b.frame.key(KeyCode.ESCAPE);
        }
    }

    /** The windows the docked books are measured in (HHS1): Jerus's own, the picture's (2026-12-13), and the laptop's. */
    static final double[][] DOCK_WINDOWS = {{1536, 958}, {1536, 864}};

    /** How far short of the Needs column the docked books may end and still stand "from the panel to the Needs column" (px): the alert row's gap and the dock's room for its bar. */
    static final double DOCK_SHORT = 24;

    /** A family cell's {line, column} on the panel's matrix, by its key ("tier:SHAPE" or "tier:SHAPE:STAGE"); null where it is not drawn. */
    static int[] keyAt(List<PanelBench.MatrixRow> rows, List<Integer> tiers, String key) {
        String[] p = key.split(":");
        AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
        return cellAt(rows, tiers, stage, FamilyStructure.valueOf(p[1]), Integer.parseInt(p[0]), false);
    }

    /**
     * Whether the list stayed where it was scrolled: the words that were in its window, `eye`, stand where they stood on screen, `at`, to a pixel
     * (KAN1's law, Kept: a row grown above the window, the open cell's outline among them, moves the scroller's pixel and not the words in view).
     */
    static boolean stays(String eye, double at) throws Exception {
        return eye != null && Math.abs(b.wordY(eye) - at) <= 1;
    }

    /** The style of the matrix's cell at {line, column}, or "" for none. */
    static String styleAt(List<PanelBench.MatrixRow> rows, int[] at) {
        for (PanelBench.MatrixRow r : rows) if (r.line() == at[0] && at[1] - 1 < r.styles().size()) return r.styles().get(at[1] - 1);
        return "";
    }

    /**
     * Section 12b (HHS1, docs/queue/HHS1.md; Jerus 2026-12-13: "a big sidebar such that all the info is in one frame without having to
     * scroll"). In the panel a cell's books stand docked beside it (PageDock), from the panel to the Needs column; the list stays where it was
     * scrolled with the open cell outlined; another cell swaps the books, the same cell again or the × closes them; every kind of cell that opens
     * opens there (a family, the retired, outside the families, a tier's head); at 1536 x 958 each is in one frame with no scrolling, at 1536 x 864
     * the tallest kind and a short one each fit or the dock scrolls and stops above the console; no words over words, the flow's labels among them; and the basket's figures
     * stand under their own names (Household.subsistence() the basket, want() what they wanted, planned() what they could pay for of it, the
     * statement's shopping a head's share of the city's), the four figures on top the model's.
     */
    static void householdDock(List<String> famCells, List<String> retiredKeys, List<String> outsideKeys) throws Exception {
        out.println("--- 12b. A household's books docked beside the panel (HHS1) ---");
        HouseholdAccounts hh = g.getHouseholds();
        b.frame.size(DOCK_WINDOWS[0][0], DOCK_WINDOWS[0][1]);
        b.open("people-household");
        b.openCell("");
        String common = b.commonCell();
        String other = famCells.stream().filter(k -> !k.equals(common)).findFirst().orElse("");
        List<Integer> tiers = matrixTiers();
        List<PanelBench.MatrixRow> rows = b.matrixRows();
        int[] at = common.isEmpty() ? null : keyAt(rows, tiers, common), at2 = other.isEmpty() ? null : keyAt(rows, tiers, other);
        check("fixture: the most common household (" + common + ") and another family (" + other + ") are cells of the panel's matrix", at != null && at2 != null, rows.toString());
        if (at == null || at2 == null) return;

        // The list scrolled a third of its way down, then a cell clicked: the books dock beside it and the list stays (the words in its window where they stood).
        double[] run = b.panelScroll();
        b.scrollPanel(run == null ? 0 : Math.floor(run[1] / 3));
        double[] was = b.panelScroll();
        String eye = b.wordInView();
        double eyeAt = b.wordY(eye);
        b.pressMatrix(at[0], at[1]);
        String said = "\"" + eye + "\" at " + eyeAt + " px, then " + b.wordY(eye) + "; scrolled " + java.util.Arrays.toString(was) + " then " + java.util.Arrays.toString(b.panelScroll());
        check("dock: a click on " + common + " opens its books docked beside the panel (PageDock, \"" + PanelBench.booksDock() + "\"), not in the panel's column",
                b.openKey().equals(common) && PanelBench.booksDock().equals(b.dockPage()), b.openKey() + " " + b.dockPage());
        check("dock: ...the list stays where it was scrolled, a third of its way down: the words in its window stand where they stood on screen", was != null && was[0] > 0 && stays(eye, eyeAt), said);
        String outlined = styleAt(b.matrixRows(), at);
        check("dock: ...and the open cell is outlined", outlined.contains("-fx-border-color: " + Palette.ACCENT), outlined);
        b.pressMatrix(at2[0], at2[1]);
        check("dock: another cell, " + other + ", swaps the books in the dock, the list where it was",
                b.openKey().equals(other) && PanelBench.booksDock().equals(b.dockPage()) && stays(eye, eyeAt), b.openKey() + " " + b.dockPage() + " \"" + eye + "\" at " + b.wordY(eye));
        b.pressMatrix(at2[0], at2[1]);
        check("dock: the same cell clicked again closes them: nothing docked, the list where it was",
                b.openKey().isEmpty() && b.dockPage() == null && stays(eye, eyeAt), b.openKey() + " " + b.dockPage() + " \"" + eye + "\" at " + b.wordY(eye));

        // Measure all kinds at both heights. A student's extra debt line can make that card taller than
        // the common family. At the taller window both tabs must fit without scrolling.
        int tierRow = -1;
        for (int t : tiers) if (tierRow < 0 && hh.getRowHouseholds(t) >= .5) tierRow = t;
        String tierKey = PanelBench.tierKey() + tierRow;
        List<String> kinds = List.of(common, retiredKeys.get(0), outsideKeys.get(0), outsideKeys.get(outsideKeys.size() - 1), tierKey);
        java.util.Set<String> measured = new java.util.LinkedHashSet<>();
        for (double[] w : DOCK_WINDOWS) {
            b.frame.size(w[0], w[1]);
            String size = (int) w[0] + " x " + (int) w[1];
            boolean jerus = w[1] >= DOCK_WINDOWS[0][1];
            measured.clear();
            for (String key : kinds) {
                b.openCell(key);
                double[] fit = b.dockFit();
                if (fit == null) { check("dock at " + size + ": the books of " + key + " stand docked beside the panel", false, String.valueOf(b.dockPage())); continue; }
                String console = fit[8] > 0 ? "the console unfolded" : "the console folded or away";
                String laid = String.format(java.util.Locale.ROOT, "cards %.0f px tall, %.0f wide, in a room of %.0f; the scroller %.0f tall, from %.0f to %.0f; the Needs column from %.0f; %s",
                        fit[0], fit[7], fit[1], fit[2], fit[4], fit[5], fit[6], console);
                measured.add(key);
                if (jerus) check("dock at " + size + ": the books of " + key + " are all in one frame, no scrolling, with " + console, fit[3] == 0 && fit[0] <= fit[1] + .5, laid);
                else check("dock at " + size + ": the books of " + key + " fit, or the dock scrolls and stops above the console", fit[3] == 0 ? fit[0] <= fit[1] + .5 : fit[2] <= fit[1] + .5, laid);
                check("dock at " + size + ": ...they run from the panel to the Needs column (ending within " + DOCK_SHORT + " px of it, never past it) (" + key + ")",
                        fit[5] <= fit[6] + .5 && fit[5] >= fit[6] - DOCK_SHORT, laid);
                if (!jerus) continue;
                List<String> faults = b.dockFaults();
                check("dock at " + size + ": ...no words over words (the flow's labels among them), none cut, none past the dock's sides, none under the type floor (" + key + ")",
                        faults.isEmpty(), faults.size() + " faults: " + first(faults, 4));
                if (key.equals(common)) {
                    checkMonth(common);
                    dockHalves(common);
                } else if (key.equals(tierKey)) {
                    List<String> labels = flowLabels(key);
                    check("dock: the books of " + key + " are that tier's flow, every household of it: its nodes' labels (HouseholdFlow.ofTier) " + labels, b.hasFlow() && b.dockWords().containsAll(labels), b.dockWords().toString());
                    held("household money with a tier's books open in the dock");
                    flowNamed(key, "the books of " + key);
                    b.chip(PanelBench.statementHalf());
                    checkStatementFit(size, key);
                    b.chip(PanelBench.flowHalf());
                } else {
                    check(key + " opens the same three cards as a working family",
                            b.dockWords().containsAll(List.of("Food", "Assets", "Cards", "Net worth")), b.dockWords().toString());
                    b.chip(PanelBench.statementHalf());
                    checkStatementFit(size, key);
                    List<String> lines = outsideLines(key);
                    check("dock: the books of " + key + " say the statement's lines the model has " + lines, b.dockWords().containsAll(lines) && b.openKey().equals(key), b.dockWords().toString());
                    // A ledger with no statement keeps what they planned to spend, not a shopping bill: its share is named planned (REV-HHS1 delta 2's 2).
                    List<String> dw = b.dockWords();
                    boolean shares = dw.contains(PanelBench.ofTakeHome());
                    check("dock: the books of " + key + " name the plan's share \"" + PanelBench.planShare() + "\", planned(), never \"" + PanelBench.shoppingShare()
                            + "\" (REV-HHS1 delta 2's 2)" + (shares ? "" : ": no shares drawn, no money to spend"),
                            !shares || dw.contains(PanelBench.planShare()) && !dw.contains(PanelBench.shoppingShare()), dw.toString());
                    held("household money with " + key + " open in the dock");
                    b.chip(PanelBench.flowHalf());
                }
            }
            check("dock at " + size + ": the sample includes every kind, including the tallest",
                    measured.containsAll(kinds), measured.toString());
        }
        dockFullest(common);
        dockOrdinary(common);
        b.openCell(common);
        boolean pressed = b.pressInDock(PanelBench.closeBooks());
        check("dock: the books' × (\"" + PanelBench.closeBooks() + "\") closes them", pressed && b.openKey().isEmpty() && b.dockPage() == null, pressed + " " + b.openKey() + " " + b.dockPage());
        if (!b.openKey().isEmpty()) b.openCell("");
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    /**
     * The docked books of the family `key`, open as a flow: its nodes' labels (HouseholdFlow.of); then "Every number", every line of statementFor()
     * and the fee parts with their figures, in two columns; each whole and readable (section 2) and at the books' type or more (section 12b).
     */
    static void dockHalves(String key) throws Exception {
        int label = Palette.SIZE_LABEL;
        List<String> labels = flowLabels(key);
        check("dock: the books of " + key + " open as its month's flow: its nodes' labels (HouseholdFlow.of) " + labels, b.hasFlow() && b.dockWords().containsAll(labels), b.dockWords().toString());
        held("household money with " + key + " open as a flow in the dock");
        flowNamed(key, "the books of " + key);
        check("dock: ...the books' type is " + label + " px or more outside the flow's drawing (the drawer's own labels are UX24's size, which SankeyCheck guards)", b.dockType() >= label, String.valueOf(b.dockType()));
        b.chip(PanelBench.statementHalf());
        dockBasket(key);
        List<String> lines = statementExpect(key);
        List<String> now = b.dockWords();
        StringBuilder gone = new StringBuilder();
        for (String l : lines) if (now.stream().noneMatch(w -> w.contains(l))) gone.append(l).append("; ");
        check("dock: \"Every number\" of " + key + " says every line of statementFor() and the fee parts of Statement.feeParts() with their figures " + lines, gone.length() == 0 && b.openKey().equals(key), gone.toString());
        held("household money with " + key + " open as a statement in the dock");
        double[] fit = b.dockFit();
        check("dock: ...and on \"Every number\" too the books are in one frame, no scrolling (REV-HHS1 6: the half switched to, not the flow alone)",
                fit != null && fit[3] == 0 && fit[0] <= fit[1] + .5,
                fit == null ? "nothing docked" : String.format(java.util.Locale.ROOT, "cards %.0f px tall in a room of %.0f", fit[0], fit[1]));
        List<String> faults = b.dockFaults();
        check("dock: ...the statement's two columns: no words over words, none cut, none past the dock's sides, none under " + label + " px", faults.isEmpty() && b.dockType() >= label,
                faults.size() + " faults: " + first(faults, 4) + "; type " + b.dockType());
        b.chip(PanelBench.flowHalf());
    }

    /** The four tiles, the three cards and the single fees band on The month. */
    static void checkMonth(String key) throws Exception {
        String[] p = key.split(":");
        FamilyStructure shape = FamilyStructure.valueOf(p[1]);
        PayTier tier = PayTier.values()[Integer.parseInt(p[0])];
        AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
        HouseholdBalance bal = g.getHouseholdBalance();
        Household own = bal.cell(shape, tier, stage);
        HouseholdAccounts.Statement s = g.getHouseholds().statementFor(g.getFamilies(), shape, tier, stage);
        List<String> words = b.dockWords();
        String left = (s.left() >= HouseholdBooks.HALF_DOLLAR / g.getDenomination().getUnit() ? "+" : "") + bookDollars(s.left());
        check("WRD1-C 21 The dock dates the citywide estimate and the voucher separately",
                words.contains("Citywide average spending per person at the previous sale · Latest food voucher"), words.toString());
        check("dock: the four tiles include the paid help once and value all holdings less both debts",
                bookDollars(s.comesIn()).equals(after(words, "Comes in")) && bookDollars(s.goesOut()).equals(after(words, "Goes out"))
                        && left.equals(after(words, "Left over")) && bookDollars(HouseholdBooks.worthOf(bal, own)).equals(after(words, "Net worth")),
                words.toString());
        check("dock: Food, Assets and Cards show the sale, holdings and credit, leaving the ledger on Every number",
                words.containsAll(List.of("Food", "Assets", "Cards"))
                        && bookDollars(own.assistance()).equals(after(words, "Food help paid"))
                        && (own.assistance() <= 0 || words.contains("Food help"))
                        && bookDollars(bal.sharesValue(own)).equals(after(words, "Shares"))
                        && bookDollars(HouseholdBooks.paperAndAbroad(bal, own)).equals(after(words, "Bonds and money abroad"))
                        && bookDollars(own.creditRoom(own.disposable())).equals(after(words, "Available credit"))
                        && !words.contains(PanelBench.wantedToSpend()) && !words.contains(PanelBench.worth()), words.toString());
        check("dock: one band for all fees and no more than two steps",
                flowOf(key).nodes().stream().allMatch(n -> n.column() <= 2 && !HouseholdFlow.FEE_PARTS.contains(n.key()))
                        && !words.contains("THE FEES"), words.toString());
    }

    /** The basket's words in the docked books of the family `key`, open, true to their sources, and the four figures on top the model's (section 12b). */
    static void dockBasket(String key) throws Exception {
        HouseholdAccounts hh = g.getHouseholds();
        String[] p = key.split(":");
        FamilyStructure shape = FamilyStructure.valueOf(p[1]);
        PayTier tier = PayTier.values()[Integer.parseInt(p[0])];
        AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
        Household own = g.getHouseholdBalance().cell(shape, tier, stage);
        HouseholdAccounts.Statement s = hh.statementFor(g.getFamilies(), shape, tier, stage);
        List<String> words = b.dockWords();
        check("dock: the basket is the basket: \"" + PanelBench.fullBasket() + "\" says Household.subsistence() (" + bookDollars(own.subsistence()) + "), and nothing says want() is a full basket",
                bookDollars(own.subsistence()).equals(after(words, PanelBench.fullBasket())) && words.stream().noneMatch(x -> x.contains("A full basket would be")), words.toString());
        check("dock: \"" + PanelBench.wantedToSpend() + "\" is want(), the basket and a share of income and wealth (" + bookDollars(own.want()) + "); \"" + PanelBench.plannedToSpend()
                + "\" is planned(), what of it they could pay for (" + bookDollars(own.planned()) + ")",
                bookDollars(own.want()).equals(after(words, PanelBench.wantedToSpend()))
                        && bookDollars(own.planned()).equals(after(words, hh.activity(own).planCapped(own, g.getDenomination().getUnit()) ? PanelBench.cappedPlan() : PanelBench.plannedToSpend())), words.toString());
        check("dock: the shopping beside them is the statement's, a head's share of the city's (statementFor().shopping(), " + bookDollars(s.shopping()) + "), and a note in its column says it is the city's spending shared by head",
                bookDollars(s.shopping()).equals(after(words, PanelBench.atTheShops())) && words.contains(PanelBench.planAndShops()), words.toString());
        check("dock: the four figures on top are the model's: take-home (disposable(), " + bookDollars(own.disposable()) + "), left over (the statement's, " + bookDollars(s.left())
                        + "), savings (" + bookDollars(own.savings()) + ") and owed on cards (debt(), " + bookDollars(own.debt()) + ")",
                bookDollars(own.disposable()).equals(after(words, PanelBench.tile(0))) && bookDollars(s.left()).equals(after(words, PanelBench.tile(1)))
                        && bookDollars(own.savings()).equals(after(words, PanelBench.tile(2))) && bookDollars(own.debt()).equals(after(words, PanelBench.tile(3))), words.toString());
        // REV-HHS1 2, 4 and 5: no figure the model does not keep, the sale's own record, and the shares' basis named.
        check("dock: no line nets what was put in and drawn out: no \"Added this month\" or \"Drawn this month\" (REV-HHS1 2)",
                words.stream().noneMatch(x -> x.equals("Added this month") || x.equals("Drawn this month")), words.toString());
        // REV-HHS1-c 1a, restating REV-HHS1 2's "no Worth": the model keeps the sum, financialAssets(), and a player had the line.
        double worth = HouseholdBooks.worthOf(g.getHouseholdBalance(), own);
        check("dock: what one of them is worth is a line, \"" + PanelBench.worth() + "\", the books' (financialAssets() less the cards and the student loan, "
                        + bookDollars(worth) + ") (REV-HHS1-c 1a)", bookDollars(worth).equals(after(words, PanelBench.worth())), words.toString());
        if (own.groceriesNeed() > 0) {
            String got = String.format(java.util.Locale.ROOT, "%.2f of %.2f", own.groceriesGot(), own.groceriesNeed());
            check("dock: \"" + PanelBench.basketsGot() + "\" is the sale's record, groceriesGot() of groceriesNeed() (" + got + ") (REV-HHS1 4)",
                    got.equals(after(words, PanelBench.basketsGot())), words.toString());
        }
        check("dock: no note says nothing funds a plan below the want, or that the basket was not bought (REV-HHS1 4)",
                words.stream().noneMatch(x -> x.contains("Nothing funds") || x.contains("not bought")), words.toString());
        check("dock: the shares name their basis once, with its figure: \"" + PanelBench.ofTakeHome() + "\" " + bookDollars(s.takeHome())
                + ", the statement's take-home, Statement.takeHome() (REV-HHS1 5; delta 2's 1)", bookDollars(s.takeHome()).equals(after(words, PanelBench.ofTakeHome())), words.toString());
        // The getters the screen prints through (REV-HHS1 delta 2's 1), held to what they stand for.
        double rowTax = hh.getRowTax(tier.ordinal()), rowCont = hh.getRowContributions(tier.ordinal());
        double wageTax = hh.wageTaxOf(s, tier), contributions = hh.contributionsOf(s, tier);
        double share = own.allocation.payShare();
        int row = tier.ordinal();
        check("accounts: the four payroll deductions are this family's settled share of the tier's charges, and the bills are its own",
                Math.abs(wageTax + contributions + s.deductions().ei() + s.deductions().health() - s.tax()) < 1e-9
                        && Math.abs(s.takeHome() - (s.income() - s.tax())) < 1e-9
                        && Math.abs(wageTax - share * rowTax) < 1e-9 && Math.abs(contributions - share * rowCont) < 1e-9
                        && Math.abs(s.deductions().ei() - share * hh.getRowEiPremiums(row)) < 1e-9
                        && Math.abs(s.deductions().health() - share * hh.getRowHealthPremiums(row)) < 1e-9
                        && Math.abs(s.takeHome() + g.getHouseholdBalance().settledBoard().in(own) - own.disposable()) < 1e-9
                        && Math.abs(s.fixed() - own.bills()) < 1e-9
                        && Math.abs(hh.rowWageTaxRate(tier.ordinal()) - (hh.getRowWages(tier.ordinal()) > 0 ? rowTax / hh.getRowWages(tier.ordinal()) : 0)) < 1e-12,
                String.format(java.util.Locale.ROOT, "wage tax %.6f, contributions %.6f, tax %.6f, rows %.4f/%.4f", wageTax, contributions, s.tax(), rowTax, rowCont));
    }

    /** Fields of a fixture set by name and put back in the reverse order (section 12c): a field, an element of an array field, any other undo. */
    static final class Forced {
        private final java.util.ArrayDeque<Runnable> undo = new java.util.ArrayDeque<>();

        void field(Object on, String name, Object value) throws Exception {
            java.lang.reflect.Field f = find(on.getClass(), name);
            Object was = f.get(on);
            f.set(on, value);
            undo.push(() -> { try { f.set(on, was); } catch (IllegalAccessException e) { throw new IllegalStateException(e); } });
        }

        void element(Object on, String name, int i, double value) throws Exception {
            double[] a = (double[]) find(on.getClass(), name).get(on);
            double was = a[i];
            a[i] = value;
            undo.push(() -> a[i] = was);
        }

        static double get(Object on, String name) throws Exception { return (double) find(on.getClass(), name).get(on); }

        static double at(Object on, String name, int i) throws Exception { return ((double[]) find(on.getClass(), name).get(on))[i]; }

        void then(Runnable back) { undo.push(back); }

        void restore() { while (!undo.isEmpty()) undo.pop().run(); }

        static java.lang.reflect.Field find(Class<?> c, String name) throws NoSuchFieldException {
            for (Class<?> k = c; k != null; k = k.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = k.getDeclaredField(name);
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException next) {
                    // the field is a superclass's
                }
            }
            throw new NoSuchFieldException(name);
        }
    }

    /** Strike a family bill with every fee over $10, except parking where requested. Give the shared
     * charges equal weights. The other charges, including the lease, are the cell's own. */
    static List<String> forceFees(Forced f, HouseholdAccounts hh, Household own, boolean parking) throws Exception {
        int t = own.row();
        double people = hh.getRowPeople(t);
        for (String row : new String[]{"rowFuel", "rowFares", "rowHomeFuel", "rowHealthcare"}) f.element(hh, row, t, people * .02);
        f.element(hh, "rowTuition", t, 0);
        double rent = Math.max(.02, own.disposable() + own.investmentIncome + own.depositIncome + own.assistance() + .02);
        Household.Allocation a = new Household.Allocation(own.allocation.payShare(), own.allocation.ei(), rent,
                .08, .02, parking ? .02 : 0, .02, 0, own.studentRepaid() + own.studentInterest() + own.minimumPaid());
        f.field(own, "allocation", a);
        f.field(own, "afterFixed", own.disposable() - rent - a.sharedFees() - a.account() - a.parking() - a.power()
                - own.interest() - own.studentRepaid() - own.studentInterest() - own.minimumPaid());
        List<String> feeNames = new ArrayList<>();
        for (Object[] l : feeLines(hh.statementFor(g.getFamilies(), own).feeParts())) if ((double) l[1] > .01) feeNames.add((String) l[0]);
        return feeNames;
    }

    /**
     * Section 12c (REV-HHS1 1, 6 and 7): the fullest ledger the game makes, docked. The common family's cell is given every line the books can
     * draw at once - savings and cards behind, a student loan being repaid, shares in every listed company, money abroad at a rate that rounds US$2
     * to under a dollar, the city's paper and the businesses' bonds at a fifth of their face, the evictions, the lock-out and the capped plan's
     * notes - and its tier every fee part, so the flow and the statement each carry their eight. At Jerus's 1536 x 958 and at KeptCheck's
     * 1280 x 720 (560 tall until WIN1), on the flow half and the statement half: no words over words or past a column (labels wrap or stack, never spill), and the books
     * fit or the dock scrolls; at 958 every fee part is a line of the statement, and a holding whose local value rounds to nothing keeps its line
     * and its face. Everything forced is put back, and the page drawn again, before the section ends.
     */
    static void dockFullest(String common) throws Exception {
        out.println("--- 12c. The fullest ledger, docked (REV-HHS1 1, 6, 7) ---");
        long began = System.nanoTime();
        String[] p = common.split(":");
        FamilyStructure shape = FamilyStructure.valueOf(p[1]);
        PayTier tier = PayTier.values()[Integer.parseInt(p[0])];
        AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
        HouseholdBalance bal = g.getHouseholdBalance();
        HouseholdAccounts hh = g.getHouseholds();
        Household own = bal.cell(shape, tier, stage);
        int t = tier.ordinal();
        Forced f = new Forced();
        try {
            Object[][] fields = {{"savings", 2.5}, {"debt", 1.2}, {"revolving", .4}, {"lateShare", .05}, {"minimumDue", .03}, {"minimumPaid", .02},
                {"emergencyBill", .1}, {"interest", .02}, {"borrowed", .05}, {"repaid", .04}, {"cardWrittenOff", .01},
                {"studentDebt", 8.0}, {"studentBorrowed", .1}, {"studentRepaid", .08}, {"studentInterest", .02},
                {"dividends", .01}, {"sold", .02}, {"abroad", .002}, {"sentAbroad", .01}, {"broughtHome", .01}, {"foreignInterest", .001},
                {"paper", .002}, {"paperIncome", .01}, {"paperSold", .01}, {"bonds", .002}, {"bondIncome", .01}, {"bondsSold", .01},
                {"evicted", 1.5}, {"shutOut", .02}, {"unfunded", 0.0}, {"drawn", .05}, {"banked", .04}, {"assistance", .01},
                {"want", .9}, {"planned", .6}, {"subsistence", .5}, {"groceriesGot", .8}, {"groceriesNeed", 1.0}};
            for (Object[] x : fields) f.field(own, (String) x[0], x[1]);
            Equity register = g.getEquity();
            for (int c = 0; c < Equity.COMPANIES.length; c++) if (register.getShares(c) > 0) f.element(own, "shares", c, 1);
            double rate = bal.getExchangeRate(), paperRatio = bal.getPaperRatio(), bondRatio = bal.getBondRatio();
            bal.setExchangeRate(.2);
            f.then(() -> bal.setExchangeRate(rate));
            bal.setPaperRatio(.2);
            f.then(() -> bal.setPaperRatio(paperRatio));
            bal.setBondRatio(.2);
            f.then(() -> bal.setBondRatio(bondRatio));
            // The tier's fee parts, every one raised past $10 a household (forceFees()).
            List<String> feeNames = forceFees(f, hh, own, true);
            check("fixture: the fullest ledger's tier has all eight fee parts over $10 a household (" + feeNames.size() + "), and its family a student loan, holdings abroad, paper and bonds",
                    feeNames.size() == 8 && own.studentDebt() > 0 && own.abroad() > 0 && own.paper() > 0 && own.bonds() > 0, feeNames.toString());
            // The holdings the books print, the model's (REV-HHS1 delta 2's 1): the paper and the bonds at a fifth of their face, the shares the sum
            // of each company's at the quote, a share's stake its part of those in issue, and with the savings within financialAssets().
            double sharesAt = 0, stakeGap = 0;
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                sharesAt += bal.shareValue(own, c);
                if (register.getShares(c) > 0) stakeGap = Math.max(stakeGap, Math.abs(bal.stakeIn(own, c) - own.shares(c) / register.getShares(c)));
            }
            double holdings = bal.paperValue(own) + bal.bondsValue(own) + bal.sharesValue(own);
            check("holdings: paperValue() and bondsValue() are a fifth of the face at a ratio of a fifth, sharesValue() each company's shareValue() summed, stakeIn() the shares of those in issue, and with the savings they are within financialAssets()",
                    Math.abs(bal.paperValue(own) - own.paper() * .2) < 1e-12 && Math.abs(bal.bondsValue(own) - own.bonds() * .2) < 1e-12
                            && Math.abs(bal.sharesValue(own) - sharesAt) < 1e-12 && sharesAt > 0 && stakeGap < 1e-15
                            && bal.financialAssets(own) >= own.savings() + holdings - 1e-9,
                    String.format(java.util.Locale.ROOT, "paper %.6f of %.6f, bonds %.6f of %.6f, shares %.6f (%.6f), stake gap %.2e, assets %.6f against %.6f",
                            bal.paperValue(own), own.paper(), bal.bondsValue(own), own.bonds(), bal.sharesValue(own), sharesAt, stakeGap, bal.financialAssets(own), own.savings() + holdings));
            // The lease in forceFees leaves this family at least $20 short (REV-HHS1 3).
            check("fixture: ...and its month cost more than came in: the flow draws the short band (HouseholdFlow.SHORT)", flowOf(common).drawn(HouseholdFlow.SHORT),
                    String.valueOf(hh.statementFor(g.getFamilies(), shape, tier, stage).left()));

            double[][] sizes = {DOCK_WINDOWS[0], {1280, 720}};
            for (double[] w : sizes) {
                b.frame.size(w[0], w[1]);
                String size = (int) w[0] + " x " + (int) w[1];
                b.openCell(common);
                for (boolean statement : new boolean[] {false, true}) {
                    if (statement) b.chip(PanelBench.statementHalf());
                    String half = statement ? "the statement" : "the flow";
                    double[] fit = b.dockFit();
                    if (fit == null) { check("fullest at " + size + ", " + half + ": the books stand docked", false, String.valueOf(b.dockPage())); continue; }
                    String laid = String.format(java.util.Locale.ROOT, "cards %.0f px tall, %.0f wide, in a room of %.0f; the scroller %.0f tall, from %.0f to %.0f; the Needs column from %.0f", fit[0], fit[7], fit[1], fit[2], fit[4], fit[5], fit[6]);
                    check("fullest at " + size + ", " + half + ": the books fit, or the dock scrolls and stops above the console (" + (fit[3] == 0 ? "fits" : "scrolls") + ")",
                            fit[3] == 0 ? fit[0] <= fit[1] + .5 : fit[2] <= fit[1] + .5, laid);
                    List<String> faults = b.dockFaults(), spills = b.dockSpills();
                    check("fullest at " + size + ", " + half + ": no words over words, none cut, none past the dock's sides (the flow's eight fee labels among them)",
                            faults.isEmpty(), faults.size() + " faults: " + first(faults, 4) + "; " + laid);
                    check("fullest at " + size + ", " + half + ": no name or figure runs past its column, tile or half: each wraps or stacks in its own (REV-HHS1 7)",
                            spills.isEmpty(), spills.size() + " spills: " + first(spills, 4) + "; " + laid);
                    out.println("  [fullest at " + size + ", " + half + ": " + laid + "; " + b.dockBlocks() + "; the boxes of fixed width, the fullest first: " + first(b.dockWidest(), 3) + "]");
                    // WIN1: -Dcbs.dockPicture=DIR writes each window and half as it stands here, for a before and after (pictures are never committed).
                    String pictures = System.getProperty("cbs.dockPicture");
                    if (pictures != null) {
                        new java.io.File(pictures).mkdirs();
                        ham.citybuildersim.ui.EdgeBench.picture(b.frame, new java.io.File(pictures, "fullest-" + (int) w[0] + "x" + (int) w[1] + (statement ? "-statement" : "-flow") + ".png"));
                    }
                    if (w == DOCK_WINDOWS[0]) {
                        // ...and drawn at the dock's least width (REV-HHS1 7: a column there is 113 px), the stacking's guard: no name or figure past
                        // its box. Its spills alone: the frame's floor keeps the books 679 px across or more at any window this harness can make
                        // (1280 x 720 above), where every law of the books holds; at 392 the flow's labels and the statement's lines are not drawn.
                        List<List<String>> least = b.dockAtLeast();
                        check("fullest drawn at the dock's least width (" + (int) PanelBench.dockLeastWidth() + " px), " + half + ": no name or figure runs past its column, tile or half: each stacks or wraps in its own (REV-HHS1 7)",
                                least != null && least.get(0).isEmpty(), least == null ? "no books docked" : least.get(0).size() + " spills: " + first(least.get(0), 4));
                        if (least != null) out.println("  [the least width, " + half + ": the boxes of fixed width, the fullest first: " + least.get(2) + "]");
                        List<String> words = b.dockWords();
                        if (statement) {
                            StringBuilder gone = new StringBuilder();
                            for (String n : feeNames) if (words.stream().noneMatch(x -> x.contains(n))) gone.append(n).append("; ");
                            check("fullest at " + size + ": the statement draws all eight fee parts by name " + feeNames, gone.length() == 0, gone + " " + words);
                            check("fullest at " + size + ": a holding abroad worth under a dollar here keeps its line and its US$2 (\"(US$2)\"), not named among the lines of nothing (REV-HHS1 1)",
                                    words.stream().anyMatch(x -> x.contains("(US$2)")), words.toString());
                            check("fullest at " + size + ": the city's paper and the businesses' bonds at a fifth of a $2 face keep their lines and their face (\"($2 of face)\", twice) (REV-HHS1 1)",
                                    words.stream().filter(x -> x.contains("($2 of face)")).count() >= 2, words.toString());
                            check("fullest at " + size + ": the student loan is a line (\"Student loan\") with its note", words.stream().anyMatch(x -> x.startsWith("Student loan")), words.toString());
                            check("fullest at " + size + ": the capped plan is a label, the planned line's name (\"" + PanelBench.cappedPlan() + "\"), not a sentence across the card (REV-HHS1 delta 3's 2), and nothing says the baskets are what was eaten (delta 2's 2)",
                                    words.contains(PanelBench.cappedPlan()) && words.stream().noneMatch(x -> x.contains("What they ate is") || x.startsWith("They planned less than they wanted")), words.toString());
                        } else {
                            checkMonth(common);
                            flowNamed(common, "the fullest ledger at " + size + ", its month short");
                        }
                    }
                }
                b.chip(PanelBench.flowHalf());
            }
        } finally {
            f.restore();
            b.openCell("");
            b.frame.size(DOCK_WINDOWS[1][0], DOCK_WINDOWS[1][1]);
            out.printf(java.util.Locale.ROOT, "  [the fullest ledger, both windows and halves, took %.1f s]%n", (System.nanoTime() - began) / 1e9);
        }
    }

    /** The narrower window 12d narrows Jerus's to with the books open and no month drawn (REV-HHS1-c 4). */
    static final double NARROWED = 1400;

    /** One docked card on both halves at the window it stands in: one frame, no words over words, none past a column; ends on the flow. */
    static void oneFrame(String who) throws Exception {
        oneFrame(who, false);
    }

    /**
     * ...or, `mayScroll`, at a window where the brief lets the dock scroll (docs/queue/HHS1.md: "At 1536 x 864 too if it fits; otherwise the
     * dock scrolls there"): one frame, or the dock scrolls and stops above the console, as 12b and 12c have it.
     */
    static void oneFrame(String who, boolean mayScroll) throws Exception {
        for (boolean statement : new boolean[] {false, true}) {
            b.chip(statement ? PanelBench.statementHalf() : PanelBench.flowHalf());
            String half = statement ? "the statement" : "the flow";
            double[] fit = b.dockFit();
            if (fit == null) { check(who + ", " + half + ": the books stand docked", false, String.valueOf(b.dockPage())); continue; }
            String laid = String.format(java.util.Locale.ROOT, "cards %.0f px tall, %.0f wide, in a room of %.0f; the scroller %.0f tall", fit[0], fit[7], fit[1], fit[2]);
            if (mayScroll) check(who + ", " + half + ": the books fit, or the dock scrolls and stops above the console (" + (fit[3] == 0 ? "fits" : "scrolls") + ")",
                    fit[3] == 0 ? fit[0] <= fit[1] + .5 : fit[2] <= fit[1] + .5, laid);
            else check(who + ", " + half + ": the books are all in one frame, no scrolling", fit[3] == 0 && fit[0] <= fit[1] + .5, laid + "; " + b.dockBlocks());
            List<String> faults = b.dockFaults(), spills = b.dockSpills();
            check(who + ", " + half + ": no words over words, none cut, none past the dock's sides", faults.isEmpty(), faults.size() + " faults: " + first(faults, 4));
            check(who + ", " + half + ": no name or figure runs past its column, tile or half", spills.isEmpty(), spills.size() + " spills: " + first(spills, 4));
            out.println("  [" + who + ", " + half + ": " + laid + "; " + b.dockBlocks() + "]");
        }
        b.chip(PanelBench.flowHalf());
    }

    /**
     * Section 12d (REV-HHS1 delta 2's 3): an ordinary family, docked. The common family's cell is given what a family in work commonly carries
     * at once - savings, a card balance with some of it behind, a minimum due and paid, a surprise bill, interest, borrowing and paying off, a
     * student loan being repaid with interest and its note, shares in every listed company and their dividends, money drawn from savings - and
     * nothing abroad, no paper, no bonds, no eviction, no lock-out, nothing written off; its tier seven fee parts over $10 a household (all but
     * the parking). At Jerus's 1536 x 958, on the flow half and the statement half: in one frame, no scrolling, no words over words, none past
     * a column. Only the fullest ledger (12c) may scroll. Then (REV-HHS1-c): at 1536 x 864 one frame or a scroller that stops above
     * the console, the brief's rule there; a window narrowed with no month drawn, the card at the width a draw gives it; the same family
     * well off (money abroad, paper and bonds, each paying, and a small card balance) in one frame at 958, the holdings in a block of their
     * own and the worth the books'; and the retired and the students short, each saying by how much with the months of savings behind it.
     * Everything forced is put back before the section ends.
     */
    static void dockOrdinary(String common) throws Exception {
        out.println("--- 12d. An ordinary family, docked: one frame (REV-HHS1 delta 2's 3) ---");
        long began = System.nanoTime();
        String[] p = common.split(":");
        FamilyStructure shape = FamilyStructure.valueOf(p[1]);
        PayTier tier = PayTier.values()[Integer.parseInt(p[0])];
        AdultStage stage = p.length == 3 ? AdultStage.valueOf(p[2]) : AdultStage.ESTABLISHED;
        HouseholdBalance bal = g.getHouseholdBalance();
        HouseholdAccounts hh = g.getHouseholds();
        Household own = bal.cell(shape, tier, stage);
        Forced f = new Forced();
        try {
            Object[][] fields = {{"savings", 2.5}, {"debt", 1.2}, {"revolving", .4}, {"lateShare", .05}, {"minimumDue", .03}, {"minimumPaid", .02},
                {"emergencyBill", .1}, {"interest", .02}, {"borrowed", .05}, {"repaid", .04}, {"cardWrittenOff", 0.0},
                {"studentDebt", 8.0}, {"studentBorrowed", 0.0}, {"studentRepaid", .08}, {"studentInterest", .02},
                {"dividends", .01}, {"sold", 0.0}, {"abroad", 0.0}, {"sentAbroad", 0.0}, {"broughtHome", 0.0}, {"foreignInterest", 0.0},
                {"paper", 0.0}, {"paperIncome", 0.0}, {"paperSold", 0.0}, {"bonds", 0.0}, {"bondIncome", 0.0}, {"bondsSold", 0.0},
                {"evicted", 0.0}, {"shutOut", 0.0}, {"unfunded", 0.0}, {"drawn", .05}, {"banked", 0.0}, {"assistance", 0.0},
                {"want", .9}, {"planned", .6}, {"subsistence", .5}, {"groceriesGot", 1.0}, {"groceriesNeed", 1.0}};
            for (Object[] x : fields) f.field(own, (String) x[0], x[1]);
            Equity register = g.getEquity();
            for (int c = 0; c < Equity.COMPANIES.length; c++) if (register.getShares(c) > 0) f.element(own, "shares", c, 1);
            List<String> feeNames = forceFees(f, hh, own, false);
            check("fixture: the ordinary family's tier has seven fee parts over $10 a household, all but the parking (" + feeNames.size() + "), and its family a student loan being repaid, shares, a plan capped below the want with no bill unpaid (REV-HHS1 delta 3's 2), and nothing abroad, no paper, no bonds",
                    feeNames.size() == 7 && !feeNames.contains(feeLines(hh.statementFor(g.getFamilies(), own).feeParts()).get(6)[0]) && own.studentDebt() > 0 && own.studentRepaid() > 0
                            && bal.sharesValue(own) > 0 && hh.activity(own).planCapped(own, g.getDenomination().getUnit()) && own.abroad() == 0 && own.paper() == 0 && own.bonds() == 0, feeNames.toString());
            check("holdings: with nothing abroad, no paper and no bonds, financialAssets() is the savings and sharesValue(), the books' shares, to the cent (REV-HHS1 delta 2's 1)",
                    Math.abs(bal.financialAssets(own) - Math.max(0, own.savings() + bal.sharesValue(own))) < 1e-9,
                    String.format(java.util.Locale.ROOT, "financialAssets %.9f, savings %.9f, shares %.9f", bal.financialAssets(own), own.savings(), bal.sharesValue(own)));

            b.frame.size(DOCK_WINDOWS[0][0], DOCK_WINDOWS[0][1]);
            String size = (int) DOCK_WINDOWS[0][0] + " x " + (int) DOCK_WINDOWS[0][1];
            b.openCell(common);
            for (boolean statement : new boolean[] {false, true}) {
                if (statement) b.chip(PanelBench.statementHalf());
                String half = statement ? "the statement" : "the flow";
                double[] fit = b.dockFit();
                if (fit == null) { check("ordinary at " + size + ", " + half + ": the books stand docked", false, String.valueOf(b.dockPage())); continue; }
                String laid = String.format(java.util.Locale.ROOT, "cards %.0f px tall, %.0f wide, in a room of %.0f; the scroller %.0f tall", fit[0], fit[7], fit[1], fit[2]);
                check("ordinary at " + size + ", " + half + ": the books are all in one frame, no scrolling", fit[3] == 0 && fit[0] <= fit[1] + .5, laid + "; " + b.dockBlocks());
                List<String> faults = b.dockFaults(), spills = b.dockSpills();
                check("ordinary at " + size + ", " + half + ": no words over words, none cut, none past the dock's sides", faults.isEmpty(), faults.size() + " faults: " + first(faults, 4));
                check("ordinary at " + size + ", " + half + ": no name or figure runs past its column, tile or half", spills.isEmpty(), spills.size() + " spills: " + first(spills, 4));
                if (statement) {
                    List<String> words = b.dockWords();
                    check("ordinary at " + size + ": the student loan is a line (\"Student loan\") under its own head (\"" + PanelBench.studentHead() + "\"), with its note",
                            words.contains(PanelBench.studentHead()) && words.stream().anyMatch(x -> x.startsWith("Student loan")) && words.stream().anyMatch(x -> x.contains("left to run")), words.toString());
                    check("ordinary at " + size + ": the capped plan is the planned line's name (\"" + PanelBench.cappedPlan() + "\", its figure planned()), no sentence (REV-HHS1 delta 3's 2)",
                            dollars(own.planned()).equals(after(words, PanelBench.cappedPlan())) && words.stream().noneMatch(x -> x.startsWith("They planned less than they wanted")), words.toString());
                    long owedNamed = words.stream().filter(PanelBench.owedOnCards()::equals).count();
                    check("ordinary at " + size + ": debt() has one name, \"" + PanelBench.owedOnCards() + "\", on the tile and in the column, and the card share's line is \""
                                    + PanelBench.holdACard() + "\" (REV-HHS1-c 3)",
                            owedNamed == 2 && words.contains(PanelBench.holdACard()) && words.stream().noneMatch(x -> x.equals("Owed to lenders") || x.equals("Cards and loans") || x.equals("Card balance")),
                            owedNamed + " named; " + words);
                    // Every share and the months owed are HouseholdBooks' getters, formatted by the screen's own pct() and monthsRun() (REV-HHS1 delta 3's 1).
                    HouseholdBooks books = HouseholdBooks.of(bal, hh.statementFor(g.getFamilies(), shape, tier, stage), own,
                            bal.monthsOfCover(g.getFamilies(), hh, shape, tier, stage), g.getDenomination().getUnit());
                    String[][] shares = {{"Pay deductions", PanelBench.booksShare(books.taxShare())}, {"Rent", PanelBench.booksShare(books.billsShare())},
                        {"Fees and payments", PanelBench.booksShare(books.feesShare())}, {PanelBench.shoppingShare(), PanelBench.booksShare(books.shoppingShare())},
                        {"They keep", PanelBench.booksShare(books.keepShare())}, {"Owed, in months", PanelBench.monthsRun(books.monthsOwed())}};
                    StringBuilder off = new StringBuilder();
                    for (String[] x : shares) if (!pair(words, x[0], x[1])) off.append(x[0]).append(' ').append(x[1]).append("; ");
                    check("ordinary at " + size + ": each share and the months owed are HouseholdBooks' (taxShare, billsShare, feesShare, shoppingShare, keepShare, monthsOwed), formatted",
                            off.length() == 0, off + " " + words);
                }
                out.println("  [ordinary at " + size + ", " + half + ": " + laid + "; " + b.dockBlocks() + "]");
            }
            // The same family at the laptop's 1536 x 864 (REV-HHS1-c 4): the switch in the head, the flow's drawing as short as the room asks
            // where its labels let it be. The brief lets the dock scroll there; the ship file gives the measure, and why this family scrolls.
            double[] wide958 = b.dockFit();
            b.frame.size(DOCK_WINDOWS[1][0], DOCK_WINDOWS[1][1]);
            oneFrame("ordinary at " + (int) DOCK_WINDOWS[1][0] + " x " + (int) DOCK_WINDOWS[1][1], true);
            // A window narrowed while the clock stands (REV-HHS1-c 4): the card takes the stage's new width at once, the width a draw gives it.
            b.frame.size(NARROWED, DOCK_WINDOWS[0][1]);
            double[] narrowed = b.dockFit();
            b.openCell("");
            b.openCell(common);
            double[] drawn = b.dockFit();
            check("a window narrowed from " + size + " to " + (int) NARROWED + " wide with no month drawn: the docked card follows it at once, to the width a draw gives it (REV-HHS1-c 4)",
                    wide958 != null && narrowed != null && drawn != null && Math.abs(narrowed[7] - drawn[7]) < .5 && narrowed[7] < wide958[7] - .5,
                    wide958 == null || narrowed == null || drawn == null ? "nothing docked"
                            : String.format(java.util.Locale.ROOT, "at %s %.0f wide; narrowed %.0f; drawn again %.0f", size, wide958[7], narrowed[7], drawn[7]));

            // A well-off family (REV-HHS1-c 2): a cell is an average, so one with money abroad, the city's paper and the businesses' bonds, each
            // paying this month, still keeps a small card balance. The same family given them: one frame at 958 on both halves.
            b.frame.size(DOCK_WINDOWS[0][0], DOCK_WINDOWS[0][1]);
            Object[][] rich = {{"savings", 6.0}, {"debt", .3}, {"revolving", .15}, {"lateShare", .01}, {"abroad", 3.0}, {"foreignInterest", .01},
                {"paper", 2.0}, {"paperIncome", .01}, {"bonds", 2.0}, {"bondIncome", .01}};
            for (Object[] x : rich) f.field(own, (String) x[0], x[1]);
            check("fixture: the well-off family holds money abroad, the city's paper and the businesses' bonds, each paying this month, a small card balance, the student loan and the seven fees",
                    own.abroad() > 0 && own.paper() > 0 && own.bonds() > 0 && own.foreignInterest() > 0 && own.paperIncome() > 0 && own.bondIncome() > 0
                            && own.debt() > 0 && own.studentDebt() > 0, "");
            b.openCell("");
            b.openCell(common);
            oneFrame("well-off at " + size);
            b.chip(PanelBench.statementHalf());
            List<String> rw = b.dockWords();
            check("well-off at " + size + ": the holdings stand in a block of their own (\"" + PanelBench.paperHead() + "\"): Kept abroad, City paper and Business bonds, with what each paid",
                    rw.contains(PanelBench.paperHead()) && rw.contains("Kept abroad") && rw.contains("City paper") && rw.contains("Business bonds")
                            && rw.contains("Interest abroad") && rw.contains("Paper paid") && rw.contains("Bonds paid"), rw.toString());
            double worth = HouseholdBooks.worthOf(bal, own);
            check("well-off at " + size + ": what one of them is worth is the books' (financialAssets() less the cards and the student loan, " + dollars(worth)
                    + ") under \"" + PanelBench.worth() + "\" (REV-HHS1-c 1a)", dollars(worth).equals(after(rw, PanelBench.worth())), rw.toString());
            // In a month the rate moves (REV-HHS1-c round 2's 2): the assets are marked at the closing rate, so the money abroad is too, and the
            // holding lines add up to what the worth is made of, financialAssets(). Here the closing rate is a quarter over the opening.
            double opening = bal.getExchangeRate();
            f.field(bal, "assetExchangeRate", (java.util.function.DoubleSupplier) () -> opening * 1.25);
            b.redraw();
            List<String> hw = b.dockWords();
            double held = 0, slack = 0;
            boolean every = true;
            StringBuilder lines = new StringBuilder();
            String[] holding = {"Savings", "Shares", "Kept abroad", "City paper", "Business bonds"};
            double[] model = {own.savings(), bal.sharesValue(own), bal.abroadValue(own), bal.paperValue(own), bal.bondsValue(own)};
            for (int i = 0; i < holding.length; i++) {
                double[] v = leadingMoney(after(hw, holding[i]));
                lines.append(holding[i]).append(' ').append(after(hw, holding[i])).append("; ");
                // A holding of none has no line (Shares shows only with a stake).
                if (v == null) every &= Math.abs(Money.toDollars(model[i])) < .5;
                else { held += v[0]; slack += v[1]; }
            }
            double assets = Money.toDollars(bal.financialAssets(own));
            check("well-off at " + size + ", the closing rate a quarter over the opening: in the model the five holdings are financialAssets()'s own terms (savings, sharesValue(), abroadValue(), paperValue() and bondsValue() sum to it)",
                    Math.abs(model[0] + model[1] + model[2] + model[3] + model[4] - bal.financialAssets(own)) < 1e-9,
                    java.util.Arrays.toString(model) + " against " + bal.financialAssets(own));
            check("well-off at " + size + ", the closing rate a quarter over the opening: the holding lines (Savings, Shares, Kept abroad, City paper, Business bonds) add up to the worth's assets, financialAssets() ("
                    + dollars(bal.financialAssets(own)) + ")", every && Math.abs(held - assets) <= slack + .01,
                    lines + "summed " + held + " against " + assets + " (rounding " + slack + ")");
            String abroadLine = after(hw, "Kept abroad");
            check("...the money abroad is HouseholdBalance.abroadValue(), at the closing rate (" + dollars(bal.abroadValue(own)) + "), not the opening's ("
                    + dollars(own.abroadValue(opening)) + ")", abroadLine != null && abroadLine.startsWith(dollars(bal.abroadValue(own)) + " ")
                    && !dollars(bal.abroadValue(own)).equals(dollars(own.abroadValue(opening))), String.valueOf(abroadLine));

            // A block keeps its column across the clock's redraws (REV-HHS1-c round 2's 1). The books open on a month with none of THIS MONTH's
            // rows that come and go (a food voucher, a shortfall, savings drawn or put in, borrowing) and no baskets counted, so THIS MONTH is
            // the shortest and the holdings go under it. The next month brings all five rows, and blocks placed again would swap columns. Each
            // keeps its column and its nodes, that month and the one after, when the rows go again.
            String[] comeAndGo = {"assistance", "unfunded", "drawn", "borrowed", "banked"};
            for (String m : comeAndGo) f.field(own, m, 0.0);
            f.field(own, "groceriesNeed", 0.0);
            b.openCell("");
            b.openCell(common);
            Object[] loanAt = b.dockBlockAt(PanelBench.studentHead()), paperAt = b.dockBlockAt(PanelBench.paperHead());
            String opened = b.dockBlocks();
            check("fixture: the books open with \"" + PanelBench.paperHead() + "\" under THIS MONTH, the shortest column then, and \"" + PanelBench.studentHead()
                    + "\" in another", paperAt != null && loanAt != null && (int) paperAt[0] == 0 && (int) loanAt[0] != 0, opened);
            for (String month : new String[] {"with the five rows", "without them again"}) {
                for (String m : comeAndGo) f.field(own, m, month.startsWith("with ") ? .02 : 0.0);
                b.redraw();
                List<String> mw = b.dockWords();
                boolean came = mw.contains("Food voucher") && mw.contains("Could not fund") && mw.contains("Drawn from savings") && mw.contains("Borrowed")
                        && mw.contains("Put into savings");
                Object[] loanNow = b.dockBlockAt(PanelBench.studentHead()), paperNow = b.dockBlockAt(PanelBench.paperHead());
                if (month.startsWith("with ")) check("fixture: the next month's THIS MONTH has all five rows (Food voucher, Could not fund, Drawn from savings, Borrowed, Put into savings)", came, mw.toString());
                check("well-off at " + size + ", a month " + month + " drawn by the clock: each block keeps its column and its nodes (\"" + PanelBench.studentHead() + "\" and \""
                                + PanelBench.paperHead() + "\")",
                        loanNow != null && paperNow != null && loanNow[0].equals(loanAt[0]) && loanNow[1] == loanAt[1] && paperNow[0].equals(paperAt[0]) && paperNow[1] == paperAt[1],
                        "opened " + opened + " / now " + b.dockBlocks() + "; loan column " + (loanNow == null ? "none" : loanNow[0] + (loanNow[1] == loanAt[1] ? " same node" : " new node"))
                                + ", holdings column " + (paperNow == null ? "none" : paperNow[0] + (paperNow[1] == paperAt[1] ? " same node" : " new node")));
                // A block that stays may leave the month's tallest column a little taller than placing it again would: this month, with every
                // row that comes and goes at once, the card fits or its scroller stops above the console, and its measures are printed.
                if (month.startsWith("with ")) {
                    oneFrame("well-off at " + size + ", a month with the five rows", true);
                    b.chip(PanelBench.statementHalf());
                }
            }

            // REV-HHS2: dollars at the row, thousands on the ledger. Neither a small credit nor
            // a final payment can be swept under Nothing this month.
            f.field(own, "afterFixed", own.afterFixed() + own.studentRepaid() - .00025446);
            f.field(own, "studentRepaid", .00025446);
            Household.Allocation was = own.allocation;
            f.field(own, "allocation", new Household.Allocation(was.payShare(), was.ei(), was.rent(), was.sharedFees(), was.account(),
                    was.parking(), was.power(), was.ownership(), own.studentRepaid() + own.studentInterest() + own.minimumPaid()));
            f.field(own, "dividends", .00013831);
            f.field(own, "foreignInterest", .000002);
            b.redraw();
            List<String> small = b.dockWords();
            check("Every number shows the small repayment, dividend and interest at their price precision",
                    Money.unitPrice(.00025446).equals(after(small, "Loan repaid"))
                            && Money.unitPrice(.00013831).equals(after(small, "Dividends"))
                            && Money.unitPrice(.000002).equals(after(small, "Interest abroad"))
                            && small.stream().noneMatch(x -> x.contains("Nothing is coming off") || x.contains("No principal was repaid")),
                    small.toString());
            f.field(own, "studentDebt", 0.0);
            b.redraw();
            check("the repayment remains visible when it clears the loan",
                    Money.unitPrice(.00025446).equals(after(b.dockWords(), "Loan repaid")), b.dockWords().toString());

            b.chip(PanelBench.flowHalf());

            // The retired (REV-HHS1-c 1b): with no pension their month is short; the note says by how much and the months of savings behind it,
            // the matrix's own months of cover for their cell.
            Household old = null;
            for (FamilyStructure sh : FamilyStructure.values()) {
                if (!sh.isRetired()) continue;
                for (Household c : bal.cells(sh)) if (old == null && c.households() >= .5) old = c;
            }
            if (old == null) check("fixture: a retired cell with households", false, "none");
            else {
                f.field(hh, "pensionPerSenior", 0.0);
                f.field(old, "afterFixed", -old.bills());
                f.field(old, "disposable", 0.0);
                f.field(old, "savings", 3.0);
                HouseholdBooks books = HouseholdBooks.outside(bal, hh, g.getFamilies(), old, g.getDenomination().getUnit());
                double matrix = bal.monthsOfCover(g.getFamilies(), hh, old.shape(), ((RetiredHousehold) old).formerTier());
                b.openCell("OUT:" + old.key());
                b.chip(PanelBench.statementHalf());
                List<String> ow = b.dockWords();
                String note = PanelBench.shortNote(books);
                check("the retired (OUT:" + old.key() + "), no pension: short, and the note says by how much with the months of savings behind it, their matrix cell's monthsOfCover() (" + note + ") (REV-HHS1-c 1b)",
                        note != null && books.cover() == matrix && ow.contains(note), "cover " + books.cover() + ", matrix " + matrix + "; " + ow);
                b.chip(PanelBench.flowHalf());
            }
            // A ledger outside the families with money to spend, so its shares are drawn (12b's kinds have none to spend in this town): the
            // plan's share is "Planned", never "Shopping" (REV-HHS1 delta 2's 2).
            Household students = bal.students();
            f.field(students, "disposable", 1.0);
            f.field(students, "afterFixed", .7);
            f.field(students, "planned", .5);
            f.field(students, "subsistence", 1.0);
            f.field(students, "savings", 1.5);
            b.openCell("OUT:" + students.key());
            b.chip(PanelBench.statementHalf());
            List<String> dw = b.dockWords();
            HouseholdBooks sb = HouseholdBooks.outside(bal, hh, g.getFamilies(), students, g.getDenomination().getUnit());
            String sNote = PanelBench.shortNote(sb);
            check("ordinary at " + size + ": the students, short against a full basket ($300) with $1,500 put by: the note says so, 5 months of savings behind it (REV-HHS1-c 1b)",
                    sNote != null && Math.abs(sb.cover() - 5) < 1e-9 && dw.contains(sNote), sNote + "; " + dw);
            check("ordinary at " + size + ": the books of OUT:" + students.key() + ", money to spend forced, draw their shares and name the plan's \""
                            + PanelBench.planShare() + "\", planned(), never \"" + PanelBench.shoppingShare() + "\" (REV-HHS1 delta 2's 2)",
                    dw.contains(PanelBench.ofTakeHome()) && dw.contains(PanelBench.planShare()) && !dw.contains(PanelBench.shoppingShare()), dw.toString());
            f.field(students, "assistance", .05);
            b.chip(PanelBench.flowHalf());
            dw = b.dockWords();
            check("outside: a $50 voucher is a band beside the student grant and leaves $250 short",
                    dw.containsAll(List.of("Food help", "Student grant", dollars(-.25))), dw.toString());
            b.chip(PanelBench.statementHalf());
            sb = HouseholdBooks.outside(bal, hh, g.getFamilies(), students, g.getDenomination().getUnit());
            dw = b.dockWords();
            check("outside: Every number shows the voucher and the six months that savings now cover",
                    Math.abs(sb.cover() - 6) < 1e-9 && dw.containsAll(List.of("Food help", dollars(.05), PanelBench.shortNote(sb))), dw.toString());
            b.chip(PanelBench.flowHalf());
        } finally {
            f.restore();
            b.openCell("");
            b.frame.size(DOCK_WINDOWS[1][0], DOCK_WINDOWS[1][1]);
            out.printf(java.util.Locale.ROOT, "  [the ordinary family, both halves, took %.1f s]%n", (System.nanoTime() - began) / 1e9);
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

        // FOOD SHORTFALLS: the hunger card, then every kind with its baskets and its voucher.
        List<PanelBench.ShortFact> rows = b.shortRows();
        boolean shown = !rows.isEmpty();
        StringBuilder lost = new StringBuilder();
        for (PanelBench.ShortFact r : rows) {
            boolean ok = words.contains(r.name()) && words.contains(r.gotWords()) && words.contains(r.chip());
            shown &= ok;
            if (!ok) lost.append(r.name()).append(": ").append(r.gotWords()).append(" ").append(r.chip()).append("; ");
        }
        check(form + ": every kind in FOOD SHORTFALLS (" + rows.size() + ") is a row with its name, the baskets it got and its voucher, the model's", shown, lost + " " + words);
        boolean same = true;
        for (PanelBench.ShortFact r : rows) same &= r.gotWords().equals(rows.get(0).gotWords());
        if (!wide) {
            check(form + ": " + (same && rows.size() > 1 ? "every kind got the same share (" + rows.get(0).gotWords() + "), which is said once and each row is a line" : "the kinds got different shares, and no line says they got the same"),
                    b.says(PanelBench.sameShare()) == (same && rows.size() > 1), String.valueOf(rows));
        }
        check(form + ": the hunger card, its key and the rows are " + label + " px or more", b.leastTypeBetween("FOOD SHORTFALLS", "HOUSEHOLD CASH FLOW") >= label,
                String.valueOf(b.leastTypeBetween("FOOD SHORTFALLS", "HOUSEHOLD CASH FLOW")));

        // HOUSEHOLD CASH FLOW: the model's figures, the net first, the lines of nothing named once.
        List<PanelBench.MonthFact> facts = b.monthLines();
        double[] want = {hh.getWages(), -hh.getWageTax(), -hh.getContributions(), hh.getPensions(), -hh.getEiPremiums(), -hh.getHealthPremiums(), hh.getEiBenefits(),
            hh.getStudentGrants(), hh.getDisposableIncome(), -hh.getRent(), -hh.getHealthcare(), -hh.getTuition(), -hh.getFares(), -hh.getFuel(), -hh.getHomeFuel(),
            -hh.getPower(), -hh.getInterest(), -hh.getAccountFees(), -hh.getShopping(), hh.getFoodAssistance(), hh.getNetSaving()};
        boolean model = facts.size() == want.length;
        for (int i = 0; model && i < want.length; i++) {
            double dollars = Money.toDollars(want[i]);
            model &= Math.abs(facts.get(i).dollars() - dollars) <= 1e-6 * Math.max(1, Math.abs(dollars)) && facts.get(i).total() == (i == 8 || i == want.length - 1);
        }
        check(form + ": the city's month has the model's " + want.length + " lines, wages to saved, with take-home and saved the totals", model, facts.toString());
        List<String> month = b.wordsBetween("HOUSEHOLD CASH FLOW", "SAVINGS AND DEBT");
        int estates = month.indexOf("Estates and investment taxes");
        check(form + ": the city's month and the estates and investment taxes are on the page", estates > 0, month.toString());
        List<String> statementWords = month.subList(0, Math.max(0, estates)), estateWords = month.subList(Math.max(0, estates), month.size());
        List<String> zeroNames = new ArrayList<>();
        for (PanelBench.MonthFact f : facts) if (f.nothing()) zeroNames.add(f.shortName());
        List<Object[]> life = b.lifeMoney();
        List<String> zeroLife = new ArrayList<>();
        double local = g.getDenomination().money(HouseholdBooks.HALF_DOLLAR);
        double cutoff = Money.toDollars(local);
        String folded = "Under " + Money.unitPrice(local) + " · ";
        for (Object[] l : life) if (Math.abs((double) l[2]) < cutoff) zeroLife.add((String) l[1]);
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
            for (String[] s : steps) if (s[2].isEmpty() && Math.abs(Double.parseDouble(s[1])) < cutoff) zeroSteps++;
            List<String> nothing = b.nothingSteps();
            check(form + ": the chart of the month has no step of $0: " + steps.size() + " of the model's " + whole + ", the " + nothing.size() + " left out are the statement's lines of nothing",
                    !steps.isEmpty() && zeroSteps == 0 && steps.size() + nothing.size() == whole && nothing.size() == zeroNames.size(), steps.size() + " " + whole + " " + nothing + " " + zeroNames);
            String under = null;
            for (String w : statementWords) if (w.startsWith(folded)) { under = w; break; }
            check("WRD1-C 8 " + form + " names the omitted steps under the chart " + nothing,
                    nothing.isEmpty() ? under == null : (folded + String.join(", ", nothing)).equals(under),
                    String.valueOf(under));
            boolean lifeShown = true;
            for (Object[] l : life) {
                if (Math.abs((double) l[2]) < cutoff) continue;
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
        for (String w : estateWords) if (w.startsWith(folded)) { lifeLine = w; break; }
        check("WRD1-C 8 " + form + " names estate and tax items under the cutoff in one line " + zeroLife,
                zeroLife.isEmpty() ? lifeLine == null : (folded + String.join(", ", zeroLife)).equals(lifeLine), String.valueOf(lifeLine));
        if (!wide) {
            String line = null;
            for (String w : statementWords) if (w.startsWith(folded)) { line = w; break; }
            check("WRD1-C 8 " + form + " names monthly amounts under the cutoff in one line " + zeroNames,
                    zeroNames.isEmpty() ? line == null : (folded + String.join(", ", zeroNames)).equals(line), String.valueOf(line));
        }
        double monthType = b.leastTypeBetween("HOUSEHOLD CASH FLOW", "SAVINGS AND DEBT");
        check(form + ": the month, its chart's words and its notes are " + label + " px or more", monthType >= label, String.valueOf(monthType));

        // SAVINGS AND DEBT: four figures with their notes, and the chips.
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
        double putType = b.leastTypeBetween("SAVINGS AND DEBT", "HOUSEHOLD DEBT");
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

    /** Section 11, slice C1b, on the page of UX20 (slice H-A1): People's homes, outside, pool and work in one form, on the page on show. */
    static void peopleBelow(boolean wide) throws Exception {
        String form = wide ? "people wide" : "people";
        int body = Palette.SIZE_BODY, label = Palette.SIZE_LABEL;

        // No word ends in an ellipsis; every shape's short name fits the narrowest tile in two lines.
        check(form + ": no shown word ends in an ellipsis", b.ellipses().isEmpty(), b.ellipses().toString());
        StringBuilder tall = new StringBuilder();
        for (String name : PanelBench.everyShapeName()) if (PanelBench.tileLines(name) > 2) tall.append(name).append(": ").append(PanelBench.tileLines(name)).append("; ");
        check(form + ": every shape's name fits two lines at the narrowest tile", tall.length() == 0, tall.toString());
        List<Double> doors = b.downPageAll("Household money"), card = b.downPageAll("HOUSEHOLDS");
        /*
         * ...BELOW IT, ONLY AN ALARM'S, ON ITS ROW (HF1, 2026-12-05). The alarms under the head cards carry their own doors (the
         * group's check below says so), and this one read every door under the card's top as inside the card: true while no
         * alarm the page drew opened Household money. On HF1's path 4.7% of the town go short of food (17.8% of the ten
         * provinces' households were food-insecure in 2022: PROOF, from Statistics Canada's Canadian Income Survey), and that
         * alarm's door to Household money stands on its row.
         */
        List<PanelBench.AlarmFacts> drawn = b.alarms();
        List<Double> alarmRows = new ArrayList<>();
        for (PanelBench.AlarmFacts a : drawn.subList(0, Math.min(3, drawn.size()))) if ("Household money".equals(doorWords(a.door()))) alarmRows.add(b.downPage(a.line()));
        boolean onAlarms = doors.stream().allMatch(y -> !card.isEmpty() && (y < card.get(0) || alarmRows.stream().anyMatch(r -> r >= 0 && Math.abs(r - y) <= ALARM_ROW)));
        check(form + ": no door to Household money inside the households card (the page's head has its own; below it, only a drawn alarm's, on its row)",
                !card.isEmpty() && onAlarms, doors + " " + card + " alarms' rows " + alarmRows);
        double homesAt = b.downPage("HOMES AND HOUSEHOLDS"), workAt = b.downPageAll("WORK").get(0);
        check(form + ": ...nor inside the group HOMES AND HOUSEHOLDS (the head and the alarms hold the page's doors to it)", homesAt >= 0 && b.downPageAll("Household money").stream().noneMatch(y -> y > homesAt && y < workAt),
                b.downPageAll("Household money") + " " + homesAt + " " + workAt);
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

        // The pool's month is one line at body size, with the EI dial's door; the minimum wage's words are body size in the panel and a label's in Wide.
        check(form + ": the pool's month is one line of " + body + " px or more (\"EI paid\"), its door \"the EI dial\" a label's", b.leastType("EI paid ") >= body && b.leastType("the EI dial") >= label,
                b.leastType("EI paid ") + " " + b.leastType("the EI dial"));
        double wage = b.leastType("Monthly pay · Minimum wage ");
        check(form + ": the minimum wage's words are " + (wide ? label : body) + " px or more", wage >= (wide ? label : body), String.valueOf(wage));

        // The skill ladder: staffable posts, eligible workers, chance and pay.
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
        check("WRD1-C 13 " + form + " gives posts, eligible workers, chance and pay for each rung",
                rungs && !figures.isEmpty() && words.contains("Eligible workers") && !b.says("applicants"), lost.toString());

        // Work's five tiles, each its name over the model's figure.
        PopulationManager pm = g.getPopulationManager();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;
        String[][] five = {{"Workers", PanelBench.people(pm.getWorkforce())}, {"Posts", PanelBench.people(pm.getTotalJobs())},
            {"In a job", PanelBench.people(pm.getJobsFilled())}, {"Unfilled", PanelBench.people(unfilled)}, {"Looking", PanelBench.people(pm.getUnemployed())}};
        boolean fives = true;
        for (String[] f : five) fives &= f[1].equals(after(words, f[0]));
        check(form + ": work's five tiles are the model's (PopulationManager getWorkforce, getTotalJobs, getJobsFilled, the posts' vacancies, getUnemployed)", fives, words.toString());

        // Homes and households: the six largest shapes as chips with their counts, "+n more", the sentence over them and the door to every shape.
        FamilyModel families = g.getFamilies();
        List<PanelBench.HouseholdShape> shapes = new ArrayList<>(b.homesShapes());
        check("fixture: the town has households of several shapes", shapes.size() >= 3, shapes.toString());
        shapes.sort((x, y) -> Double.compare(Double.parseDouble(y.count().replace(",", "")), Double.parseDouble(x.count().replace(",", ""))));
        // ...the sixth place by the page's figure, either of a tie (HF1, 2026-12-05: "+ baby, child 8" and "elder alone 8"; the page
        // ranks by the model's count, this list only by the rounded figure it shows): every shape over the sixth's figure is a
        // chip, and the chips at it make six.
        StringBuilder missing = new StringBuilder();
        double sixth = shapes.size() > 6 ? Double.parseDouble(shapes.get(5).count().replace(",", "")) : -1;
        int chips = 0;
        for (PanelBench.HouseholdShape s : shapes) {
            double n = Double.parseDouble(s.count().replace(",", ""));
            boolean said = b.says(s.name() + " " + s.count());
            if (n > sixth && !said) missing.append(s).append("; ");
            if (n >= sixth && said) chips++;
        }
        if (chips < Math.min(6, shapes.size())) missing.append("only ").append(chips).append(" chips at or over the sixth's ").append(sixth).append("; ");
        check(form + ": the six largest household shapes are chips with their whole short name and count" + (shapes.size() > 6 ? ", and \"+" + (shapes.size() - 6) + " more\"" : ""),
                missing.length() == 0 && (shapes.size() <= 6 || b.says("+" + (shapes.size() - 6) + " more")), missing + " " + words);
        String sentence = PanelBench.people(families.totalHouseholds()) + " households: " + PanelBench.people(families.retiredHouseholds()) + " retired, "
                + PanelBench.people(families.totalHouseholds() - families.retiredHouseholds()) + " families";
        check(form + ": the households are one sentence, the model's (FamilyModel.totalHouseholds(), retiredHouseholds()): " + sentence, b.says(sentence), words.toString());
        check(form + ": the households' old Open wide (\"" + PanelBench.householdsWide() + "\") is gone", !b.says(PanelBench.householdsWide()), words.toString());
        check(form + ": the work has no Open wide (the three tables are Wide's fold)" + (wide ? "" : " and no \"details ▸\" link"), !b.says(PanelBench.workWide()) && (wide || !b.says("details ▸")), words.toString());
        if (wide) return;
        long everyShape = b.words().stream().filter(w -> w.startsWith("every shape, wide")).count();
        check(form + ": the homes have exactly one door to every shape, \"every shape, wide\"", everyShape == 1, b.words().toString());
        b.pressStarting("every shape, wide");
        check(form + ": ...it lays the page wide with Wide's households card open (the fold today-homes: \"Households by pay tier\")", "wide".equals(b.frame.mode()) && b.says("Households by pay tier"), b.frame.mode());
        b.foldPeople("today-homes", false);
        b.open("people");

        // A rung is two lines: its figures and its chips on the one, and the ladder's key under the rungs.
        boolean beside = true;
        for (String[] r : b.rungs()) {
            List<Double> ys = b.downPageAll(r[1]), cs = b.downPageAll(r[2]);
            beside &= ys.stream().anyMatch(y -> cs.stream().anyMatch(c -> Math.abs(c - y) <= 6));
        }
        check(form + ": each rung's figures and its chips are on one line", beside);
        List<String[]> ladder = b.rungs();
        double lastRung = b.downPageAll(ladder.get(ladder.size() - 1)[1]).get(0);
        check("WRD1-C 13 " + form + " gives both bar labels below the rungs",
                b.downPageAll("Posts").stream().anyMatch(y -> y > lastRung) && b.downPage("Eligible workers") > lastRung);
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
        String bad = Palette.BAD;
        b.open("land");
        check("fixture: the town has offers on the market to read", !offers().isEmpty(), String.valueOf(offers().size()));

        // REV-LND1-B r2 #3 (#10): entering Land via the rail from Wide Build opens Land in panel mode (not Wide),
        // while an explicit Wide press inside Land stays wide across Land tab switches.
        b.frame.rail("build");
        b.wide();
        check("fixture: Build opened in Wide mode before switching to Land", "wide".equals(b.frame.mode()), b.frame.mode());
        b.frame.rail("land");
        check("Finding 10: switching from Wide Build to Land via the rail opens Land in panel mode with tools and quick picks ready",
                "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                        && b.frame.landTools() && !b.quickPickCardTexts().isEmpty(),
                "mode=" + b.frame.mode() + " tools=" + b.frame.landTools() + " qps=" + b.quickPickCardTexts());
        b.wide();
        check("Finding 10: explicit Wide inside Land lays it wide with tools off",
                "showLandMenu".equals(b.frame.screen()) && "wide".equals(b.frame.mode()) && !b.frame.landTools(),
                "mode=" + b.frame.mode() + " tools=" + b.frame.landTools());
        b.chip("Zoning");
        b.chip("Buy land");
        check("Finding 10: explicit Wide choice inside Land persists across Land tab switches",
                "showLandMenu".equals(b.frame.screen()) && "wide".equals(b.frame.mode()) && !b.frame.landTools(),
                "mode=" + b.frame.mode() + " tools=" + b.frame.landTools());
        b.pressRow("Show map");
        check("Finding 10: Show map returns Land from explicit Wide back to panel mode with tools active",
                "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode()) && b.frame.landTools(),
                "mode=" + b.frame.mode() + " tools=" + b.frame.landTools());

        // LND1-B: opening the Land office turns buying tools on immediately over the main map beside the panel (no hero canvas, no "Pick on the map" door).
        check("land: opening the office puts buying tools on over the main map beside the panel, with no hero canvas",
                "panel".equals(b.frame.mode()) && b.frame.grounded() && b.frame.canvasOnGround() != null
                        && !b.frame.canvasInHero() && b.frame.landTools(),
                b.frame.mode() + " tools=" + b.frame.landTools());

        // Top room-left summary: buildable dry land free in area units + % of buildable land built (Finding 5), zero mentions of houses.
        String free = LandManager.areaWords(land.getAvailableSqFt());
        String buildable = LandManager.areaWords(land.getLinkedBuildableDrySqFt());
        List<String> said = b.words();
        check("land: top summary shows BUILDABLE LAND FREE, the free area (" + free + ") and % of " + buildable + " buildable land built",
                said.contains("BUILDABLE LAND FREE") && said.contains(free)
                        && said.stream().anyMatch(w -> w.contains("% of " + buildable + " buildable land built")),
                said.toString());
        check("land: zero figures measured in houses anywhere on Buy land",
                said.stream().noneMatch(w -> w.toLowerCase(java.util.Locale.ROOT).contains("house")),
                said.stream().filter(w -> w.toLowerCase(java.util.Locale.ROOT).contains("house")).toList().toString());
        check("land: old stepper, best offers, four sides and Pick on the map button are gone",
                !said.contains("THE BEST OFFERS") && !said.contains("BY SIDE") && !said.contains("BEST VALUE") && !said.contains("Pick on the map"),
                said.toString());
        boolean nobodyWaits = b.waiting().isEmpty();
        if (nobodyWaits) {
            check("land: nobody waits, so no alarm line or prose filler under the header (Few words)",
                    !said.contains("No ground is free") && !said.contains("Waiting for room"), said.toString());
        }
        check("land: panel holds Pick it for me, Your pick (empty), Cash/Vault switch and Prices and every number folded, with no small explanatory lines under headings",
                said.contains("Pick it for me") && said.contains("Your pick")
                        && !said.contains("Or pick it yourself")
                        && !said.contains("Cheapest dry land joined to the city, as a compact patch.")
                        && said.contains("Pay with") && said.contains("Cash") && said.contains("Vault")
                        && said.contains("Prices and every number ▸") && !said.contains("THE WORLD ASKS"),
                said.toString());
        held("land");

        // Pick it for me: up to 3 dry-land quick picks; clicking one lays it on the map and fills Your pick.
        List<String[]> qps = b.quickPickLabels();
        check("land: Pick it for me lists three compact dry patches, each with +area and price",
                qps.size() == 3 && qps.stream().allMatch(q -> said.contains(q[0]) && said.contains(q[1])),
                qps.size() + " in " + said);
        if (!qps.isEmpty()) {
            b.pressRow(qps.get(0)[0]);
            List<Integer> pickedIds = b.pickIds();
            String exactCashAfter = b.pickAfterWords(pickedIds);
            String exactPrice = b.pickPriceWords(pickedIds);
            List<String> pickedWords = b.words();
            check("land: clicking a quick pick lays it on the map and populates Your pick with exact Cash after (" + exactCashAfter + ") and Buy for " + exactPrice,
                    b.hasPick() && !pickedIds.isEmpty() && pickedWords.contains("Clear") && pickedWords.contains("Size")
                            && pickedWords.contains("Free land after") && pickedWords.contains("Cash after")
                            && pickedWords.contains(exactCashAfter) && pickedWords.contains("Buy for " + exactPrice),
                    pickedWords.toString());
            check("land: Your pick has zero mentions of houses",
                    pickedWords.stream().noneMatch(w -> w.toLowerCase(java.util.Locale.ROOT).contains("house")),
                    pickedWords.toString());
            held("land (quick pick laid)");
            b.pressRow("Clear");
            check("land: Clear clears the pick on the map and empties Your pick",
                    !b.hasPick() && b.pickIds().isEmpty() && !b.says("Clear") && !b.says("Size"),
                    b.words().toString());
        }

        // Or pick it yourself: clicking a pickable block beside the panel adds it; clicking the city does nothing; clicking it again drops it.
        long[] freePlot = b.pickablePlot();
        check("fixture: a free pickable plot borders the city", freePlot != null);
        if (freePlot != null) {
            boolean added = b.clickMapPlot(freePlot[0], freePlot[1]);
            check("land: clicking a pickable square on the map selects it while keeping the panel and buying tools active",
                    added && b.hasPick() && "panel".equals(b.frame.mode()) && b.frame.grounded() && b.frame.landTools() && !b.frame.canvasInHero(),
                    "added=" + added + " hasPick=" + b.hasPick() + " mode=" + b.frame.mode());
            check("land: clicking the city's own ground picks nothing", !b.clickCity() && b.hasPick());
            boolean dropped = b.clickMapPlot(freePlot[0], freePlot[1]);
            check("land: clicking the picked square again drops it", dropped && !b.hasPick(), "dropped=" + dropped + " hasPick=" + b.hasPick());
        }

        // Finding 17 & 20: Pay with Vault — exact USD figures; when Vault is short AND Cash covers the rest, Buy must NOT say "on credit" / "Choose a loan".
        double savedCash = g.getCash();
        double savedReserves = g.getForeignAccounts().getReservesUsd();
        if (!qps.isEmpty()) {
            b.pressRow(qps.get(0)[0]);
            List<Integer> vIds = b.pickIds();
            double vPriceUsd = g.landPriceUsd(vIds);
            // Set vault to half price while cash is plenty so landTopUpCovers(vIds) == true.
            FollowBench.fx(() -> {
                double res = g.getForeignAccounts().getReservesUsd();
                if (res > vPriceUsd * 0.5) g.getForeignAccounts().spendReservesOnLand(res - vPriceUsd * 0.5);
                return null;
            });
            b.pressRow("Vault");
            List<String> topUpWords = b.words();
            String topUpGap = b.gapWords(vIds);
            String topUpTip = b.landBuyTooltip();
            check("Finding 17: short Vault when Cash covers the difference shows exact USD shortfall (" + topUpGap + ") without saying on credit or Choose a loan",
                    g.isLandPaidFromVault() && g.landTopUpCovers(vIds) && topUpGap.equals(b.landRowValue("Short by"))
                            && topUpWords.stream().noneMatch(w -> w.contains("on credit"))
                            && (topUpTip == null || !topUpTip.contains("Choose a loan")),
                    "row=" + b.landRowValue("Short by") + " tip=" + topUpTip + " words=" + topUpWords);
            // Restore vault above price and check exact Vault after.
            FollowBench.fx(() -> {
                double need = vPriceUsd + 500;
                double have = g.getForeignAccounts().getReservesUsd();
                if (have < need) g.getForeignAccounts().buyReserves((need - have) * g.getForeignAccounts().getRate());
                return null;
            });
            b.frame.redraw();
            String exactVaultAfter = b.pickAfterWords(vIds);
            List<String> vaultOkWords = b.words();
            check("Finding 20: switching Pay with to Vault with enough reserves shows exact Vault after (" + exactVaultAfter + ")",
                    g.isLandPaidFromVault() && vaultOkWords.contains("Vault after") && vaultOkWords.contains(exactVaultAfter),
                    vaultOkWords.toString());
            b.pressRow("Cash");
            check("land: switching back to Cash restores local currency and exact Cash after",
                    !g.isLandPaidFromVault() && b.says("Cash after") && b.words().contains(b.pickAfterWords(vIds)));
            b.pressRow("Clear");
        }

        // Finding 2: Buy must verify displayed price/squares after a month turns (never silently buy at a changed month/price without asking again).
        if (!qps.isEmpty()) {
            b.pressRow(qps.get(0)[0]);
            List<Integer> staleIds = b.pickIds();
            int blocksBefore = land.getBlocksPurchased();
            // Advance a month WITHOUT redrawing so the Buy button's shown quote is from the prior month (and rate/cash moved).
            FollowBench.fx(() -> {
                java.io.PrintStream real = System.out;
                System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
                try { g.toggleNextMonth(); } finally { System.setOut(real); }
                return null;
            });
            boolean clickedStale = b.clickBuyButtonRaw();
            check("Finding 2: pressing Buy after a month turned without reviewing refuses to buy silently and keeps the pick intact",
                    clickedStale && land.getBlocksPurchased() == blocksBefore && b.hasPick(),
                    "clicked=" + clickedStale + " bought=" + (land.getBlocksPurchased() - blocksBefore) + " hasPick=" + b.hasPick());
            if (b.hasPick()) b.pressRow("Clear");
            b.frame.redraw();
            qps = b.quickPickLabels();
        }

        // Finding 20 & 3 & 18: Short of cash / vault — exact shortfall figures, long-gap fit, zero Few-words subtitles, and stale funding cleanup on Esc / close.
        FollowBench.fx(() -> { g.subtractCash(g.getCash() + 1); return null; });
        b.frame.redraw();
        if (!qps.isEmpty()) {
            b.pressRow(qps.get(qps.size() - 1)[0]);
            List<Integer> shortIds = b.pickIds();
            String exactCashGap = b.gapWords(shortIds);
            String exactShortPrice = b.pickPriceWords(shortIds);
            List<String> shortPick = b.words();
            check("Finding 20: when short of cash, Your pick shows exact Short by (" + exactCashGap + ") and Buy for " + exactShortPrice + " on credit",
                    exactCashGap.equals(b.landRowValue("Short by"))
                            && shortPick.contains("Buy for " + exactShortPrice + " on credit"),
                    "row=" + b.landRowValue("Short by") + " words=" + shortPick);

            // Click Buy ... on credit to unfold inline funding, check Few words (Finding 18), then press Esc (Finding 3).
            b.clickBuyButtonRaw();
            List<String> cashSubs = b.landButtonSubs();
            check("Finding 18: inline Cash funding buttons carry zero small explanatory subtitles (Few words)",
                    b.landSays()[1] && cashSubs.isEmpty(), "fundingOpen=" + b.landSays()[1] + " subs=" + cashSubs);
            b.frame.key(KeyCode.ESCAPE);
            check("Finding 3: pressing Esc clears both the pick and unfolded pick funding",
                    !b.hasPick() && !b.landSays()[1], "hasPick=" + b.hasPick() + " funding=" + b.landSays()[1]);

            // Re-pick, unfold funding, close and reopen Land office — stale funding must be gone (Finding 3).
            b.pressRow(qps.get(qps.size() - 1)[0]);
            b.clickBuyButtonRaw();
            check("fixture: funding unfolded for short pick before closing", b.landSays()[1]);
            b.frame.open("ground", null, null);
            b.open("land");
            check("Finding 3: closing and reopening the Land office clears stale pick funding",
                    !b.hasPick() && !b.landSays()[1], "hasPick=" + b.hasPick() + " funding=" + b.landSays()[1]);

            // Empty vault + forced long-gap check (Finding 20, REV-LND1-B r2 #4):
            // 1. Verify the ACTUAL Short by row in Your pick (never whole-page words.contains(), which can match the quick-pick card).
            // 2. Force a long exact-cent shortfall (>= GAP_CHARACTERS) distinct from the quick-pick price and verify fit with held().
            FollowBench.fx(() -> { g.getForeignAccounts().spendReservesOnLand(g.getForeignAccounts().getReservesUsd()); return null; });
            b.pressRow(qps.get(qps.size() - 1)[0]);
            b.pressRow("Vault");
            List<Integer> vShortIds = b.pickIds();
            String exactVaultGap = b.gapWords(vShortIds);
            String shortByRowEmpty = b.landRowValue("Short by");
            check("Finding 20: when vault is empty, Your pick Short by row equals exact USD gap (" + exactVaultGap + ")",
                    g.isLandPaidFromVault() && exactVaultGap.equals(shortByRowEmpty),
                    "expected=" + exactVaultGap + " actualRow=" + shortByRowEmpty);

            // Now set partial reserves leaving a real long exact-cent gap (US$9,876.54 -> "short US$9,876.54", 17 chars >= GAP_CHARACTERS)
            // that cannot match any quick-pick card price.
            double vTotalUsd = g.landPriceUsd(vShortIds);
            double targetLongGapUsd = vTotalUsd > 10.5 ? 9.87654 : Math.max(0.98765, vTotalUsd * 0.65);
            double partialResUsd = Math.max(0.0, vTotalUsd - targetLongGapUsd);
            FollowBench.fx(() -> {
                double have = g.getForeignAccounts().getReservesUsd();
                if (have > 0) g.getForeignAccounts().spendReservesOnLand(have);
                if (partialResUsd > 0) g.getForeignAccounts().buyReserves(partialResUsd * g.getForeignAccounts().getRate());
                return null;
            });
            b.frame.redraw();
            String exactLongGap = b.gapWords(vShortIds);
            String shortByRowLong = b.landRowValue("Short by");
            String longShortTag = "short " + exactLongGap;
            check("Finding 20 fixture: forced partial-vault shortfall is long (" + longShortTag + ", " + longShortTag.length()
                            + " >= " + GAP_CHARACTERS + ") and distinct from quick-pick card (" + qps.get(qps.size() - 1)[1] + ")",
                    longShortTag.length() >= GAP_CHARACTERS && exactLongGap.contains("US$")
                            && !exactLongGap.equals(qps.get(qps.size() - 1)[1]),
                    "gap=" + exactLongGap + " card=" + qps.get(qps.size() - 1)[1]);
            check("Finding 20: partial-vault Short by row equals exact long USD gap (" + exactLongGap + ")",
                    exactLongGap.equals(shortByRowLong), "expected=" + exactLongGap + " actualRow=" + shortByRowLong);
            b.clickBuyButtonRaw();
            List<String> vaultSubs = b.landButtonSubs();
            check("Finding 18: inline Vault funding buttons carry zero small explanatory subtitles (Few words)",
                    b.landSays()[1] && vaultSubs.isEmpty(), "fundingOpen=" + b.landSays()[1] + " subs=" + vaultSubs);
            String shortByBanner = "short by " + exactLongGap;
            check("Finding 20: unfolded funding shows exact long vault shortfall (" + shortByBanner + ")",
                    b.words().contains(shortByBanner), b.words().toString());
            held("land, long vault shortfall");
            b.pressRow("Cash");
            b.pressRow("Clear");
        }

        // Inline funding path (kept in place for BRW1): unfolds under Your pick with gap, offers and Cancel, no Funding page in path.
        List<Integer> five = b.funding(5);
        check("fixture: the best five need funding", g.landNeedsFunding(five), String.valueOf(g.getCash()));
        if (g.landNeedsFunding(five)) {
            List<String> facts = b.fundingFacts(five), fw = b.words();
            check("land funding: unfolds inline in the panel with the map grounded and buying tools active",
                    "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                            && b.frame.grounded() && !b.frame.canvasInHero() && b.frame.landTools(),
                    b.frame.screen() + " " + b.frame.mode());
            check("land funding: says the gap (" + facts.get(0) + ") and every offer's name (" + (facts.size() - 1) + ")",
                    fw.contains("short by " + facts.get(0)) && facts.size() > 1
                            && facts.subList(1, facts.size()).stream().allMatch(fw::contains),
                    facts + " in " + fw);
            check("land funding: no Funding page of its own, Cancel is under Your pick and above Prices and every number",
                    !b.frame.pathWords().contains("Funding") && fw.contains("Cancel")
                            && b.downPage("Cancel") > b.downPage("Your pick")
                            && b.downPage("Cancel") < b.downPage("Prices and every number ▸"),
                    b.frame.pathWords() + " " + b.downPage("Cancel"));
            held("land funding");
            b.chip("Cancel");
            check("land funding: Cancel folds funding and keeps the office in the panel beside the map",
                    "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                            && b.frame.grounded() && !b.frame.canvasInHero() && !b.says("Cancel") && !b.landSays()[1],
                    b.frame.screen() + " " + b.frame.mode());
        }

        // A buy that fell short: red card inline under Your pick, persists through redraw, clears on landSettled().
        b.landShort("20-year bond", 2, 5);
        List<String> shortWords = b.words();
        check("land short: red card says 2 of 5 plots bought inline, no separate page",
                "showLandMenu".equals(b.frame.screen())
                        && shortWords.contains("THE MONEY IS IN, THE LAND IS NOT")
                        && shortWords.stream().anyMatch(w -> w.contains("2 of 5 plots bought") && w.contains("The 20-year bond was issued"))
                        && !shortWords.contains("Back to the land office") && b.landSays()[0],
                shortWords.toString());
        b.frame.redraw();
        check("land short: a redraw keeps it", b.says("THE MONEY IS IN, THE LAND IS NOT"));
        b.landSettled();
        check("land short: let go, it is gone", !b.says("THE MONEY IS IN, THE LAND IS NOT") && !b.landSays()[0]);

        // Prices and every number: unfolds everything the old panel showed (Findings 19 & 20: CITY, THE CHEAPEST + offer count, TREASURY vs VAULT).
        b.pressRow("Prices and every number ▸");
        List<String> numWords = b.words();
        List<String> numFigs = b.figureWords();
        String size = PanelBench.km2(g.getCityLand().totalKm2(CityLand.TOTAL));
        String listed = String.valueOf(offers().size());
        String treasury = Money.money(g.getCash());
        String cheapestRate = b.cheapestRateWords();
        List<String> strip = b.stripWords(), worth = b.worthWords();
        boolean noOre = b.oreEmpty();
        check("Finding 19/20: Prices and every number holds CITY (" + size + "), THE CHEAPEST (" + cheapestRate + ", of " + listed + " plots) and exact TREASURY (" + treasury + ")",
                b.landNumbersOpen() && numWords.contains("Prices and every number ▾")
                        && numFigs.contains("CITY") && numFigs.contains(size)
                        && numFigs.contains("THE CHEAPEST") && numFigs.contains(cheapestRate)
                        && numFigs.stream().anyMatch(w -> w.contains("of " + listed + " plot"))
                        && numFigs.contains("TREASURY") && numFigs.contains(treasury) && !numFigs.contains("VAULT")
                        && numWords.containsAll(strip) && numWords.containsAll(worth)
                        && numWords.contains("WHAT THE GROUND IS WORTH") && numWords.contains("Margin") && numWords.contains("On top of the build")
                        && numWords.contains("THE WORLD'S PRICE OF GROUND"),
                "open=" + b.landNumbersOpen() + " figs=" + numFigs);
        // Finding 20: switching to Vault replaces TREASURY with VAULT (exact USD figure) inside Prices and every number.
        b.pressRow("Vault");
        List<String> vaultFigs = b.figureWords();
        String exactVaultUsd = b.vaultUsdWords();
        check("Finding 20: on Vault, Prices and every number shows VAULT (" + exactVaultUsd + ") instead of TREASURY",
                g.isLandPaidFromVault() && vaultFigs.contains("VAULT") && vaultFigs.contains(exactVaultUsd) && !vaultFigs.contains("TREASURY"),
                vaultFigs.toString());
        b.pressRow("Cash");
        check("land numbers: " + (noOre ? "no ore owned: one line" : "ore owned: Ore and oil card"),
                noOre ? numWords.contains("Ore and oil: none owned") : numWords.contains("Ore and oil") && !numWords.contains("Ore and oil: none owned"),
                numWords.toString());
        check("land numbers: " + (nobodyWaits ? "nobody waits: one line" : "sectors wait: Waiting on ground card"),
                nobodyWaits ? numWords.contains("Waiting on ground: none")
                        : numWords.contains("Waiting on ground") && !numWords.contains("Waiting on ground: none"),
                numWords.toString());
        held("land (Prices and every number open)");
        b.pressRow("Prices and every number ▾");
        check("land numbers: folding Prices and every number hides the details again", !b.landNumbersOpen() && !b.says("THE WORLD ASKS"));

        // Finding 10: Wide form disables quick picks & Buy over covered map; Esc returns to panel with tools back on; Menu page shuts down tools and clears pick.
        b.wide();
        check("land wide: map stays on the ground with no hero canvas, buying tools off, and quick picks disabled over covered map",
                "wide".equals(b.frame.mode()) && b.frame.grounded() && !b.frame.canvasInHero() && !b.frame.landTools() && !b.quickPicksEnabled(),
                b.frame.mode() + " tools=" + b.frame.landTools() + " qpEnabled=" + b.quickPicksEnabled());
        held("land wide");
        b.frame.key(KeyCode.ESCAPE);
        check("land: Esc folds back to panel with map grounded and buying tools back on",
                "panel".equals(b.frame.mode()) && b.frame.grounded() && b.frame.canvasOnGround() != null
                        && !b.frame.canvasInHero() && b.frame.landTools(),
                b.frame.mode() + " tools=" + b.frame.landTools());
        // Finding 10: opening a game Menu page (Save/Load) shuts down buying tools and clears any pick.
        if (!qps.isEmpty()) {
            b.pressRow(qps.get(0)[0]);
            check("fixture: pick active before opening menu page", b.hasPick() && b.frame.landTools());
            b.openGameMenuPage();
            check("Finding 10: opening a menu page shuts down Land office buying tools and clears the pick",
                    !b.frame.landTools() && !b.hasPick(), "tools=" + b.frame.landTools() + " hasPick=" + b.hasPick());
            b.open("land");
        }

        // Switching to another screen puts buying tools away while keeping map grounded.
        b.frame.rail("population");
        check("land: leaving the Land office puts buying tools away and keeps the map on the ground",
                b.frame.grounded() && b.frame.canvasOnGround() != null && !b.frame.canvasInHero() && !b.frame.landTools(),
                b.frame.mode() + " tools=" + b.frame.landTools());

        // The office's two tabs: Buy land and Zoning; Zoning turns buying tools off, Buy land turns them back on.
        b.landZoning(null);
        check("land zoning: opens in the panel with Buy land and Zoning tabs and buying tools off",
                "showLandMenu".equals(b.frame.screen()) && "panel".equals(b.frame.mode())
                        && b.says("Buy land") && b.says("Zoning") && !b.says("Pick it for me") && !b.frame.landTools(),
                b.frame.screen() + " tools=" + b.frame.landTools() + " " + b.words());
        b.landZoning("zone:Agriculture");
        check("land zoning: a zone's page keeps ‹ Zoning and Buy land tab", b.says("‹ Zoning") && b.says("Buy land"), b.words().toString());
        b.chip("Buy land");
        check("land zoning: Buy land brings back Pick it for me and turns buying tools back on",
                "showLandMenu".equals(b.frame.screen()) && b.says("Pick it for me") && b.says("Your pick") && b.says("Zoning") && b.frame.landTools(),
                "tools=" + b.frame.landTools() + " " + b.words());

        // No ground free: free-land figure is red and alarm is red, matching CityNeeds.ground verdict 2 and Land alert.
        land.allocate(land.getAvailableSqFt());
        check("fixture: no ground is free", land.getAvailableSqFt() <= 0, String.valueOf(land.getAvailableSqFt()));
        b.open("land");
        String freeStyle = String.valueOf(b.styleOf(LandManager.areaWords(land.getAvailableSqFt())));
        check("land: with no ground free the free-land figure is red and the alarm says No ground is free",
                freeStyle.contains(bad) && b.says("No ground is free"), freeStyle + " / " + b.words());
        check("...and it stands above Pick it for me", b.downPage("No ground is free") >= 0 && b.downPage("No ground is free") < b.downPage("Pick it for me"));
        check("land: the alarm is the ground's own verdict, red, as its circle and the Land alert are", landAlarm().contains(bad) && reading(Alerts.Kind.LAND).bad()
                && CityNeeds.ground(g, CityNeeds.PLAIN).verdictLevel() == 2, landAlarm());
        List<String> waiting = b.waiting();
        for (String who : waiting) check("land: " + who + " waits for ground and the alarm names it", b.says(who));
        if (waiting.isEmpty()) check("land: nobody waits, and the alarm names nobody", !b.says("Waiting for room"));

        // UX17: a sector waiting while ground is free and its circle green: alarm is amber; inside Prices and every number, WAITING ON GROUND figure and row are amber.
        land.release(10 * CityNeeds.GROUND_YELLOW);
        String waiter = waits(true);
        CityNeeds.Need clear = CityNeeds.ground(g, CityNeeds.PLAIN);
        Alerts.Reading mark = reading(Alerts.Kind.LAND);
        check("fixture: ground is free, the Land circle is green and " + waiter + " waits: the Land alert is open and amber", clear.verdictLevel() == 0 && b.waiting().contains(waiter)
                && mark.holds() && !mark.bad(), clear.reading() + " " + mark);
        b.open("land");
        check("land: the alarm that it waits is amber, as its mark is", landAlarm().contains(Palette.WARN), landAlarm());
        b.pressRow("Prices and every number ▸");
        check("land: ...and under Prices and every number, the waiting figure and sector row are amber", valueOf("WAITING ON GROUND").contains(Palette.WARN)
                && String.valueOf(b.styleOf(waiter + "  ›")).contains(Palette.WARN), valueOf("WAITING ON GROUND") + " " + b.styleOf(waiter + "  ›"));
        b.pressRow("Prices and every number ▾");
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
