package ham.citybuildersim;

import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.NeedsBench;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The needs sidebar says what the city's needs are: every need's ring, colour, word and figure agree with how much of it
 * is met, and the sidebar, Build's rings and the Services rings say the same (UX4).
 *
 * WHY (UX4, 2026-11-30). UX1's audit found the needs drawn three ways that disagreed: "served" under a 0% ring, a red ring
 * that read 104%, a full green ring over 71 officers short, power "362% served" over hours nobody was served. One verdict
 * since (CityNeeds' Need.met()), drawn by the sidebar (ui.NeedsBar) and read by every other ring of a need; nothing held
 * the rings to it.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. EVERY KIND'S VERDICT, on rows built from nothing met to three times over: short, tight and met each reached; a
 *      ring whole exactly when the need is met and a gap in it that shows when it is short; red only short; "served"
 *      said only of a whole ring, "short" only of an open one, "tight" of neither green nor red; the colour the verdict's.
 *
 *   2. A CIRCLE SAYS ITS STATE: its figure carries the word while it is not enough, never reads 100% or more under an
 *      open ring nor under 100% inside a whole one, and its hover opens with the circle's word. Both with a building on
 *      site, which eases the list to amber and changes neither the colour nor the figure; crime above Canada's and a caught
 *      person not held are amber before the list names them; power that left load unserved reads the share delivered (UX17).
 *
 *   3. ONE NEED SPEAKS FOR A CIRCLE: the worst verdict, of equals the least met, of those the first in order.
 *
 *   4. THE TOWN'S ELEVEN, in order and in their areas, each the least of its own rows; the land's ground caused short,
 *      tight and met, and the circle goes with it.
 *
 *   In the real window (ui.FrameBench at 1920x1080, the playtest's young town):
 *
 *   5. THE BAR STANDS AT THE WINDOW'S RIGHT EDGE over the map, WIDTH wide under the strip and clear of the zoom, at
 *      1920x1080 and at 1536x864; its rows are the eleven, drawn as CityNeeds says them; beside the construction panel
 *      while that is out; under the wide sheet its circles stand in the gutter at the same heights; none of it on the
 *      game menu or in cinematic mode.
 *
 *   6. A CLICK OPENS THE NEED'S PAGE, the one its Go names, Utilities on its own ring, and that circle is lit; on the map
 *      none is.
 *
 *   7. ONE READING: Build's ring of every measure a row watches, its tile and what its page opens on, Services' rings and
 *      its systems' dots, are the row's verdict - colour, arc and figure - and none says "served" over an open ring.
 *
 *   8. A REDRAW AND A MONTH MOVE NO CIRCLE: the same nodes, in the same places.
 *
 *   9. WHO THE CITY DOES NOT REACH (the review's): care with beds to spare and a fee half its people cannot pay is served as
 *      the month applies it, on every ring; the dead nobody dealt with read nothing; a cemetery that fills with the dead
 *      waiting is one need on the sidebar, the tile, the page it opens and Services' card, the advice's order as it was.
 *
 *  10. THE FIRST GOAL UNDER THE BAR (FG1, ui.GoalCard; FirstGoalCheck holds the goal itself): a card of the bar's width
 *      GoalCard.GAP under its foot, clear of the zoom and the console, never under the map's key (aside while the key covers
 *      its place, back when it folds), at 1920x1080 and 1536x864, naming
 *      FirstGoal's goal on the header's people in FirstGoal's words; every city region's words, and past the top, whole in
 *      it; a click opens the Rankings on people with the region open; away under the wide sheet, on the menu and in
 *      cinematic mode, beside the construction panel with the bar; a redraw keeps its node; the tour's last stop says the
 *      same goal.
 */
public class NeedsBarCheck {

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-110s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** Two layout positions are the same to this (px): a layout's rounding. */
    static final double PX = 1.5;

    /** How far a circle may move on a redraw or a month that changes no need (px): UiSteadyCheck's half a pixel. */
    static final double STILL_PX = 0.5;

    /** The laptop's window: 1920 x 1080 at Windows' 125%. */
    static final double LAPTOP_W = 1536, LAPTOP_H = 864;

    public static void main(String[] args) throws Exception {
        try {
            theVerdicts();
            theCircles();
            theUnlisted();
            theLeast();
            String cannot = FrameBench.startJavaFx();
            if (cannot != null) out.println("NeedsBarCheck: the window's sections skipped, JavaFX cannot start here (" + cannot + ")");
            else theWindow();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "NeedsBarCheck: all OK" : "NeedsBarCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----------------------------- the fixtures ----------------------------- */

    /** A row as measure() lists it: the level its own lines give its value. */
    static CityNeeds.Need row(CityNeeds.Kind kind, CityNeeds.Go go, CareType care, EducationType school,
                              double value, double yellow, double red, boolean higherWorse, double a, double b) {
        return new CityNeeds.Need(kind.name(), "reading", CityNeeds.level(value, yellow, red, higherWorse), 0, kind, go, care, school,
                value, yellow, red, higherWorse, 0, Double.NaN, a, b);
    }

    /** A row of this kind with this much of what is asked of it met: a city with 1,000 asked of it and x thousand supplied, or the figure the kind is judged on at that. */
    static CityNeeds.Need at(CityNeeds.Kind kind, CareType care, double x) {
        double load = x > 0 ? 1 / x : 1e9;
        switch (kind) {
            case POWER:  return row(kind, CityNeeds.Go.UTILITIES, care, EducationType.NONE, load, CityNeeds.POWER_YELLOW, CityNeeds.NETWORK_RED, true, 1000 * x, 1000);
            case WATER:  return row(kind, CityNeeds.Go.UTILITIES, care, EducationType.NONE, load, CityNeeds.NETWORK_YELLOW, CityNeeds.NETWORK_RED, true, 1000 * x, 1000);
            case ROADS:  return row(kind, CityNeeds.Go.ROADS, care, EducationType.NONE, load, InfrastructureManager.STRAINED, InfrastructureManager.FREE_FLOW, true, 1000 * x, 1000);
            // the through trips left on the streets, over one highway's: none past the whole of them carried
            case HIGHWAYS: return row(kind, CityNeeds.Go.ROADS, care, EducationType.NONE, 2 * Math.max(0, 1 - x), CityNeeds.HIGHWAY_MIN_FILL, CityNeeds.HIGHWAY_RED_FILL, true, 1000 * x, 1000);
            case CARE:   return row(kind, CityNeeds.Go.HEALTHCARE, care, EducationType.NONE, Math.min(1, x),
                    care == CareType.GENERAL ? CityNeeds.GENERAL_YELLOW : CityNeeds.OTHER_CARE_YELLOW,
                    care == CareType.GENERAL ? CityNeeds.GENERAL_RED : CityNeeds.OTHER_CARE_RED, false, 1000 * x, 1000);
            case BASIC_SCHOOLS: return row(kind, CityNeeds.Go.EDUCATION, care, EducationType.ELEMENTARY, Math.min(1, x), CityNeeds.SCHOOLS_YELLOW, CityNeeds.SCHOOLS_RED, false, 0, 0);
            case HIGHER_SCHOOL: return row(kind, CityNeeds.Go.EDUCATION, care, EducationType.UNIVERSITY, load, CityNeeds.SEATS_YELLOW, CityNeeds.SEATS_RED, true, 1000 * x, 1000);
            // the unburied, of a hundred to deal with: nothing dealt with is all of them waiting
            case DEAD: {
                double left = Math.max(0, 1 - x) * 100;
                return row(kind, CityNeeds.Go.HEALTHCARE, CareType.BURIAL, EducationType.NONE, left, .5, 25, true, 100 - left, 100);
            }
            case PLOTS:  return row(kind, CityNeeds.Go.HEALTHCARE, CareType.BURIAL, EducationType.NONE, CityNeeds.PLOTS_YELLOW * x, CityNeeds.PLOTS_YELLOW, CityNeeds.PLOTS_RED, false, 0, 0);
            case CRIME:  return row(kind, CityNeeds.Go.SAFETY, care, EducationType.NONE, CityNeeds.CRIME_YELLOW * Math.min(load, 100), CityNeeds.CRIME_YELLOW, CityNeeds.CRIME_RED, true, 0, 0);
            case CELLS: {
                double left = Math.max(0, 1 - x) * 100;
                return row(kind, CityNeeds.Go.SAFETY, care, EducationType.NONE, left, CityNeeds.CELLS_YELLOW, CityNeeds.CELLS_RED, true, 100 - left, 100);
            }
            case HOMES: {
                double left = Math.max(0, 1 - x) * 1000;
                return row(kind, CityNeeds.Go.HOMES, care, EducationType.NONE, left, .5, 25, true, 1000 - left, 1000);
            }
            case FOOD:   return row(kind, CityNeeds.Go.SHOPS, care, EducationType.NONE, Math.max(0, 1 - x), CityNeeds.HUNGER_YELLOW, CityNeeds.HUNGER_RED, true, 0, 0);
            case GROUND: return row(kind, CityNeeds.Go.LAND, care, EducationType.NONE, 1000 * x, 1000, 1, false, 0, 0);
            case FREIGHT: {
                double v = Math.min(1, x);
                return new CityNeeds.Need("FREIGHT", "reading", v >= 1 ? 0 : v <= CityNeeds.FREIGHT_RED ? 2 : 1, 0, kind, CityNeeds.Go.FREIGHT, care,
                        EducationType.NONE, v, 1, CityNeeds.FREIGHT_RED, false, 0, Double.NaN, 1000 * v, 1000);
            }
            default: throw new IllegalArgumentException(kind.name());
        }
    }

    /** A kind and a care: a fixture's subject. */
    record Subject(CityNeeds.Kind kind, CareType care) {
        @Override public String toString() { return kind + (care == CareType.NONE ? "" : " " + care); }
    }

    /** Every kind a circle reads but the jobs (which have a short end and a high one: theVerdicts() reads them by joblessLevel()). */
    static List<Subject> subjects() {
        List<Subject> s = new ArrayList<>();
        for (CityNeeds.Kind k : new CityNeeds.Kind[] {CityNeeds.Kind.POWER, CityNeeds.Kind.WATER, CityNeeds.Kind.ROADS, CityNeeds.Kind.HIGHWAYS,
                CityNeeds.Kind.BASIC_SCHOOLS, CityNeeds.Kind.HIGHER_SCHOOL, CityNeeds.Kind.DEAD, CityNeeds.Kind.PLOTS, CityNeeds.Kind.CRIME,
                CityNeeds.Kind.CELLS, CityNeeds.Kind.HOMES, CityNeeds.Kind.FOOD, CityNeeds.Kind.GROUND, CityNeeds.Kind.FREIGHT}) s.add(new Subject(k, CareType.NONE));
        for (CareType c : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) s.add(new Subject(CityNeeds.Kind.CARE, c));
        return s;
    }

    /** The jobs' row at a share out of work. */
    static CityNeeds.Need jobs(double jobless) {
        return new CityNeeds.Need("JOBS", "reading", CityNeeds.joblessLevel(jobless), 0, CityNeeds.Kind.JOBS, CityNeeds.Go.JOBS, CareType.NONE,
                EducationType.NONE, jobless, CityNeeds.JOBLESS_HIGH, CityNeeds.JOBLESS_FAR, true, 0, Double.NaN, 1000 * jobless, 10);
    }

    static List<CityNeeds.Need> sweep(Subject s) {
        List<CityNeeds.Need> all = new ArrayList<>();
        for (int k = 0; k <= 600; k++) all.add(at(s.kind(), s.care(), k / 200.0));
        return all;
    }

    /** The same row with a building on site that eases the list one step, red to amber, as CityNeeds.onTheWay() does. */
    static CityNeeds.Need onSite(CityNeeds.Need n) { return n.withOnSite(" · 1 on the way", 1, 3, Math.min(n.level(), 1)); }

    /* ----------------------------- 1. every kind's verdict ----------------------------- */

    /** What is wrong with a verdict, or null. */
    static String wrong(CityNeeds.Need n) {
        CityNeeds.Served m = n.met();
        if (m == null) return "no verdict";
        if (!(m.arc() >= 0 && m.arc() <= 1)) return "arc " + m.arc();
        if (m.enough() != (m.arc() == 1 && m.level() == 0)) return "enough over an arc of " + m.arc();
        if (m.level() > 0 && m.share() < 1 && m.arc() > CityNeeds.SHORT_ARC) return "short with no gap: " + m.arc();
        if (m.level() > 0 && m.share() >= 1 && m.arc() != 1) return "met with a gap: " + m.arc();
        if (m.level() == 2 && m.share() >= 1) return "red at " + m.share();
        if (!m.word().equals(m.level() == 0 ? CityNeeds.ENOUGH : m.share() < 1 ? CityNeeds.SHORT : CityNeeds.TIGHT)) return "the word " + m.word();
        if (m.words().contains(CityNeeds.SERVED) && m.arc() < 1) return "\"" + m.words() + "\" over an arc of " + m.arc();
        if (m.words().contains(CityNeeds.SHORT) != (m.level() > 0 && m.share() < 1)) return "\"" + m.words() + "\" at " + m.share();
        if (n.verdictLevel() != m.level()) return "the row's colour " + n.verdictLevel() + " over the ring's " + m.level();
        // Listed by NEEDS YOU is never green, and off its list never red - but for a month that left load unserved, which the list's load does not read (UX17).
        if (n.level() > 0 && m.level() == 0) return "green and listed";
        if (n.level() == 0 && m.level() == 2 && !(n.delivered() < 1)) return "red and not listed";
        return null;
    }

    static void theVerdicts() {
        out.println("--- 1. every kind's verdict, from nothing met to three times over ---");
        for (Subject s : subjects()) {
            String bad = null;
            Set<String> words = new HashSet<>();
            for (CityNeeds.Need n : sweep(s)) {
                String w = wrong(n);
                if (w != null && bad == null) bad = w + " (value " + n.value() + ")";
                words.add(n.met().word());
            }
            check(s + ": its ring, colour and word agree at every share (" + words + ")", bad == null, bad == null ? "" : bad);
            // Tight is a thin margin over the whole of it, which the networks and the road ask for, and crime between Canada's rate and the list's line (UX17); the rest are short or met.
            boolean tight = switch (s.kind()) { case POWER, WATER, ROADS, CRIME -> true; default -> false; };
            check("..." + s + ": the sweep reaches short and met" + (tight ? ", and tight between them" : ""),
                    words.contains(CityNeeds.SHORT) && words.contains(CityNeeds.ENOUGH) && (!tight || words.contains(CityNeeds.TIGHT)));
            // A building on site eases the list, red to amber (CityNeeds.onTheWay()), and changes nothing the ring says (UX17).
            String eased = null;
            int reds = 0;
            for (CityNeeds.Need n : sweep(s)) {
                CityNeeds.Need site = onSite(n);
                String w = wrong(site);
                if (w == null && !site.met().equals(n.met())) w = n.met() + " and with one on site " + site.met();
                CityNeeds.Circle c = circleOf(n);
                if (w == null && c != null && !CityNeeds.ring(c, site, CityNeeds.PLAIN).figure().equals(CityNeeds.ring(c, n, CityNeeds.PLAIN).figure())) w = "another figure with one on site";
                if (w != null && eased == null) eased = w + " (value " + n.value() + ")";
                if (n.verdictLevel() == 2 && site.level() == 1) reds++;
            }
            check("..." + s + ": with a building on site its ring, colour, word and figure are the same at every share (" + reds + " reds the list eased)", eased == null, eased == null ? "" : eased);
        }
        String unserved = null;
        int least = 0, peak = 0;
        for (int k = 0; k <= 600; k++) for (double sent : new double[] {1, .995, .96, .8, .4, 0}) {
            CityNeeds.Need n = at(CityNeeds.Kind.POWER, CareType.NONE, k / 200.0), month = n.withDelivered(sent);
            CityNeeds.Served m = month.met();
            String w = wrong(month);
            double share = Math.min(n.met().share(), sent < 1 ? sent : Double.MAX_VALUE);
            if (w == null && Math.abs(m.share() - share) > 1e-9) w = "a share of " + m.share() + " for " + share;
            if (w == null && sent < 1 && m.level() < n.met().level()) w = "a better colour than the peak hour's";
            if (w == null && sent < 1 && m.enough()) w = "enough";
            if (w == null && sent == 1 && !month.equals(n)) w = "another row with nothing unserved";
            boolean said = month.reading().contains(CityNeeds.OF_THE_MONTH);
            if (w == null && sent < 1 && said != (n.a() > 0 && sent <= n.met().share())) w = "its reading \"" + month.reading() + "\"";
            if (w != null && unserved == null) unserved = w + " (peak " + k / 200.0 + ", delivered " + sent + ")";
            if (sent < 1 && m.share() == sent && sent < n.met().share()) least++;
            if (sent < 1 && n.met().share() < sent) peak++;
        }
        check("POWER: its ring is the smaller of the peak hour's share and the share of the month's load delivered, and its reading says which (" + least + " the month's, " + peak + " the peak's)",
                unserved == null && least > 0 && peak > 0, unserved == null ? "" : unserved);
        String bad = null;
        boolean shortEnd = false, high = false, far = false, healthy = false;
        for (int k = 0; k <= 400; k++) {
            CityNeeds.Need n = jobs(k / 1000.0);
            String w = wrong(n);
            if (w != null && bad == null) bad = w + " (" + n.value() + " out of work)";
            CityNeeds.Served m = n.met();
            if (n.value() < CityNeeds.JOBLESS_SHORT) shortEnd |= m.level() == 1 && CityNeeds.TIGHT.equals(m.word());
            if (n.value() > CityNeeds.JOBLESS_HIGH) high |= m.level() == 1 && CityNeeds.SHORT.equals(m.word());
            far |= m.level() == 2;
            healthy |= m.enough();
        }
        check("JOBS: its ring, colour and word agree from nobody to four in ten out of work", bad == null, bad == null ? "" : bad);
        check("...JOBS: " + CityNeeds.NO_WORKERS_FREE + " is tight and whole, high is short and amber, far too many red, between them met", shortEnd && high && far && healthy);
        CityNeeds.Need gap = row(CityNeeds.Kind.TREASURY, CityNeeds.Go.FINANCES, CareType.NONE, EducationType.NONE, 1, 2, 3, true, 0, 0);
        check("a row that is no need of the people or the ground (TREASURY) has no share, and its colour is its level",
                gap.met() == null && gap.verdictLevel() == gap.level());
    }

    /* ----------------------------- 2. a circle says its state ----------------------------- */

    static CityNeeds.Circle circleOf(CityNeeds.Need n) {
        for (CityNeeds.Circle c : CityNeeds.Circle.values()) if (c.reads(n)) return c;
        return null;
    }

    /** The whole per cent a figure opens with, or NaN. */
    static double percent(String figure) {
        int at = figure.indexOf('%');
        if (at < 0) return Double.NaN;
        try {
            return Double.parseDouble(figure.substring(0, at)) / 100;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    static void theCircles() {
        out.println("--- 2. a circle says its state ---");
        Set<CityNeeds.Circle> seen = EnumSet.noneOf(CityNeeds.Circle.class);
        for (Subject s : subjects()) {
            String bad = null;
            for (CityNeeds.Need n : sweep(s)) {
                CityNeeds.Circle c = circleOf(n);
                if (c == null) { bad = "no circle reads it"; break; }
                seen.add(c);
                CityNeeds.Ring r = CityNeeds.ring(c, n, CityNeeds.PLAIN);
                String f = r.figure();
                boolean served = switch (s.kind()) { case POWER, WATER, ROADS, HIGHWAYS, CARE, BASIC_SCHOOLS, HIGHER_SCHOOL, FREIGHT -> true; default -> false; };
                String w = null;
                if (f.isEmpty() || f.length() > CityNeeds.FIGURE) w = "the figure \"" + f + "\"";
                else if (!r.line().startsWith(c.word() + ": ")) w = "the hover \"" + r.line() + "\"";
                else if (r.met() == null || r.met().level() != n.met().level()) w = "not the row's verdict";
                else if (served) {
                    double p = percent(f);
                    if (r.met().level() > 0 && !f.equals("none") && !f.endsWith(" " + r.met().word())) w = "\"" + f + "\" is not enough and does not say so";
                    else if (r.met().level() == 0 && (f.contains(CityNeeds.SHORT) || f.contains(CityNeeds.TIGHT))) w = "\"" + f + "\" in a green ring";
                    else if (p >= 1 && r.met().arc() < 1) w = "\"" + f + "\" in an open ring";
                    else if (p < 1 && r.met().arc() == 1) w = "\"" + f + "\" in a whole ring";
                } else if (r.met().enough() && (f.contains("short") || f.contains("bodies") || f.contains("unheld"))) w = "\"" + f + "\" in a green ring";
                if (w != null && bad == null) bad = w + " at " + n.value();
            }
            check(s + ": its circle's figure and hover agree with its ring at every share", bad == null, bad == null ? "" : bad);
        }
        CityNeeds.Ring idle = CityNeeds.ring(CityNeeds.Circle.JOBS, jobs(.5), CityNeeds.PLAIN);
        check("the jobs' circle says the share idle, red and open at a half (\"" + idle.figure() + "\")",
                idle.figure().equals("50.0% idle") && idle.met().level() == 2 && idle.met().arc() < 1);
        seen.add(CityNeeds.Circle.JOBS);
        check("every circle was read by a fixture", seen.size() == CityNeeds.Circle.values().length, seen.toString());
        CityNeeds.Ring none = CityNeeds.ring(CityNeeds.Circle.FREIGHT, null, CityNeeds.PLAIN);
        check("a circle with nothing asked of it is met, with a dash and no per cent", none.met().enough() && none.met().arc() == 1 && none.figure().equals("—"));
        CityNeeds.Ring half = CityNeeds.ring(CityNeeds.Circle.STREETS, at(CityNeeds.Kind.ROADS, CareType.NONE, .48), CityNeeds.PLAIN);
        CityNeeds.Ring over = CityNeeds.ring(CityNeeds.Circle.STREETS, at(CityNeeds.Kind.ROADS, CareType.NONE, 1.04), CityNeeds.PLAIN);
        check("the brief's streets: 48% is \"48% · short\", red and half drawn; 104% is \"104% · tight\", amber and whole (it was red)",
                half.figure().equals("48% · short") && half.met().level() == 2 && Math.abs(half.met().arc() - .48) < 1e-9
                        && over.figure().equals("104% · tight") && over.met().level() == 1 && over.met().arc() == 1);
        check("a circle's ring at 99.6% is open, reads 99% and short",
                CityNeeds.ring(CityNeeds.Circle.WATER, at(CityNeeds.Kind.WATER, CareType.NONE, .996), CityNeeds.PLAIN).figure().equals("99% · short")
                        && at(CityNeeds.Kind.WATER, CareType.NONE, .996).met().arc() <= CityNeeds.SHORT_ARC);
    }

    /* ----------------------------- 2b. amber before the list names it (UX17) ----------------------------- */

    static void theUnlisted() {
        out.println("--- 2b. amber before the list names it ---");
        for (double vs : new double[] {.5, 1, 1.01, 1.1, 1.19, CityNeeds.CRIME_YELLOW, 1.49, CityNeeds.CRIME_RED, 3}) {
            CityNeeds.Need n = row(CityNeeds.Kind.CRIME, CityNeeds.Go.SAFETY, CareType.NONE, EducationType.NONE, vs, CityNeeds.CRIME_YELLOW, CityNeeds.CRIME_RED, true, 0, 0);
            CityNeeds.Ring r = CityNeeds.ring(CityNeeds.Circle.SAFETY, n, CityNeeds.PLAIN);
            check("crime at " + vs + " times Canada's: the circle's colour is the page's level " + CityNeeds.crimeLevel(vs) + " (listed at " + n.level() + "), and it is \"in hand\" only at 0",
                    r.met().level() == CityNeeds.crimeLevel(vs) && r.figure().equals("in hand") == (CityNeeds.crimeLevel(vs) == 0), r.figure() + " " + r.met());
        }
        for (double left : new double[] {0, .4, .5, .6, .9, 1, 1.4, 12, 24, 25, 60}) {
            CityNeeds.Need n = row(CityNeeds.Kind.CELLS, CityNeeds.Go.SAFETY, CareType.NONE, EducationType.NONE, left, CityNeeds.CELLS_YELLOW, CityNeeds.CELLS_RED, true, 100 - left, 100);
            CityNeeds.Ring r = CityNeeds.ring(CityNeeds.Circle.SAFETY, n, CityNeeds.PLAIN);
            check(left + " caught and not held: the row's colour is the page's level " + CityNeeds.notHeldLevel(left) + " (listed at " + n.level() + "), and it is \"in hand\" only at 0",
                    r.met().level() == CityNeeds.notHeldLevel(left) && r.figure().equals("in hand") == (CityNeeds.notHeldLevel(left) == 0)
                            && !r.figure().startsWith("0 "), r.figure() + " " + r.met());
        }
    }

    /* ----------------------------- 3. one need speaks for a circle ----------------------------- */

    static void theLeast() {
        out.println("--- 3. one need speaks for a circle ---");
        CityNeeds.Need fine = at(CityNeeds.Kind.CARE, CareType.GENERAL, 1.5), amber = at(CityNeeds.Kind.CARE, CareType.CHILDCARE, .9),
                amberLess = at(CityNeeds.Kind.CARE, CareType.SENIOR, .8), red = at(CityNeeds.Kind.CARE, CareType.GENERAL, .45);
        check("fixture: one enough, two amber and one red", fine.verdictLevel() == 0 && amber.verdictLevel() == 1
                && amberLess.verdictLevel() == 1 && red.verdictLevel() == 2);
        check("the worst verdict speaks, wherever it stands", CityNeeds.least(List.of(fine, amber, red, amberLess), n -> true) == red
                && CityNeeds.least(List.of(red, amber, fine), n -> true) == red);
        check("...of equals, the least met", CityNeeds.least(List.of(amber, fine, amberLess), n -> true) == amberLess
                && CityNeeds.least(List.of(amberLess, amber), n -> true) == amberLess);
        CityNeeds.Need twin = at(CityNeeds.Kind.CARE, CareType.SENIOR, .9);
        check("...of those, the first in order", CityNeeds.least(List.of(amber, twin), n -> true) == amber && CityNeeds.least(List.of(twin, amber), n -> true) == twin);
        check("...and of all enough, the least of them", CityNeeds.least(List.of(at(CityNeeds.Kind.WATER, CareType.NONE, 2.5), at(CityNeeds.Kind.POWER, CareType.NONE, 1.6)),
                n -> true).kind() == CityNeeds.Kind.POWER);
        check("with none of its rows there is none", CityNeeds.least(List.of(red), n -> n.kind() == CityNeeds.Kind.WATER) == null);
    }

    /* ----------------------------- the window ----------------------------- */

    static void quietly(FrameBench b) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            b.month();
        } finally {
            System.setOut(real);
        }
    }

    static boolean near(double a, double b, double by) { return Math.abs(a - b) <= by; }

    static boolean within(double[] a, double[] b, double by) {
        if (a == null || b == null) return false;
        for (int i = 0; i < 4; i++) if (Math.abs(a[i] - b[i]) > by) return false;
        return true;
    }

    static String box(double[] b) { return b == null ? "none" : String.format("%.0f,%.0f %.0fx%.0f", b[0], b[1], b[2], b[3]); }

    static boolean inside(double[] in, double[] of) {
        return in != null && of != null && in[0] >= of[0] - PX && in[1] >= of[1] - PX
                && in[0] + in[2] <= of[0] + of[2] + PX && in[1] + in[3] <= of[1] + of[3] + PX;
    }

    static boolean clear(double[] a, double[] b) {
        return a != null && b != null && (a[0] + a[2] <= b[0] || b[0] + b[2] <= a[0] || a[1] + a[3] <= b[1] || b[1] + b[3] <= a[1]);
    }

    static void theWindow() throws Exception {
        GameFiles files = GameFiles.scratch("needsbarcheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        Game g;
        FrameBench f;
        try {
            g = ham.citybuildersim.ui.FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            f = new FrameBench(g);
        } finally {
            System.setOut(real);
        }
        NeedsBench b = new NeedsBench(f);
        try {
            theTown(g, f);
            theBar(f, b);
            theGoal(g, f, b);
            thePages(g, f, b);
            theOneReading(g, f, b);
            theStill(f, b);
            theUnreached(g, f, b);
        } finally {
            f.shut();
        }
    }

    /* ----------------------------- 4. the town's eleven ----------------------------- */

    /** Runs on the FX thread, where the window's own draws of this city run. */
    static void theTown(Game g, FrameBench f) throws Exception {
        out.println("--- 4. the town's eleven circles ---");
        ham.citybuildersim.ui.FollowBench.fx(() -> {
            List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
            List<CityNeeds.Ring> rings = CityNeeds.rings(g, all, CityNeeds.PLAIN);
            StringBuilder say = new StringBuilder();
            for (CityNeeds.Ring r : rings) say.append(r.circle().word()).append(" ").append(r.figure()).append(" (").append(r.met().word()).append("), ");
            out.println("   month " + g.getMonth() + ": " + say);
            boolean order = rings.size() == 11;
            int area = 0;
            List<CityNeeds.Need> rows = new ArrayList<>(all);
            rows.add(CityNeeds.jobs(g));
            if (CityNeeds.freight(g) != null) rows.add(CityNeeds.freight(g));
            boolean least = true;
            for (int i = 0; order && i < rings.size(); i++) {
                CityNeeds.Ring r = rings.get(i);
                order &= r.circle() == CityNeeds.Circle.values()[i] && r.circle().area().ordinal() >= area;
                area = r.circle().area().ordinal();
                least &= sameRow(r.need(), CityNeeds.least(rows, r.circle()::reads)) && (r.need() == null || r.met().equals(r.need().met()));
            }
            check("eleven circles in their order, the people's, the services' and the ground's together", order);
            check("each the least met of its own rows, with that row's verdict", least);
            boolean out11 = true;
            for (CityNeeds.Need n : all) out11 &= n.kind().listed();
            check("NEEDS YOU's own list is what it was: the jobs and the freight are the sidebar's alone", out11);
            CityNeeds.Need listed = null;
            for (CityNeeds.Need n : all) if (n.kind() == CityNeeds.Kind.HOMES) listed = n;
            check("the homes' row on its own is NEEDS YOU's", sameRow(listed, CityNeeds.homes(g, CityNeeds.PLAIN)));
            // TOUR1: the Jobs reading's plain words, found through their id and not their letters.
            CityNeeds.Need work = CityNeeds.jobs(g);
            check("the Jobs reading says CityNeeds.NO_WORKERS_FREE where the share out of work is under JOBLESS_SHORT, and only there",
                    work.reading().contains(CityNeeds.NO_WORKERS_FREE) == (g.getPopulationManager().getUnemploymentRate() < CityNeeds.JOBLESS_SHORT), work.reading());

            // The ground: caused short (none free), tight or short of its line (some), and met.
            LandManager land = g.getLandManager();
            double owned = land.getOwnedSqFt();
            Set<String> states = new HashSet<>();
            boolean goes = true;
            for (double free : new double[] {0, .5, 1, 1.5, 4, 40, 400}) {
                land.setOwnedSqFt(land.getAllocatedSqFt() + free * LandManager.SQ_FT_PER_KM2 / 100);
                CityNeeds.Need n = CityNeeds.ground(g, CityNeeds.PLAIN);
                CityNeeds.Ring r = CityNeeds.ring(CityNeeds.Circle.LAND, n, CityNeeds.PLAIN);
                goes &= wrong(n) == null && r.met().level() == n.verdictLevel() && (free > 0 || r.figure().equals("none free") && r.met().level() == 2 && r.met().arc() == 0);
                states.add(r.met().word());
            }
            land.setOwnedSqFt(owned);
            check("the land caused none free, some and plenty: its circle red and empty, then open, then whole (" + states + ")",
                    goes && states.contains(CityNeeds.SHORT) && states.contains(CityNeeds.ENOUGH));
            return null;
        });
    }

    static boolean sameRow(CityNeeds.Need a, CityNeeds.Need b) {
        return a == b || a != null && b != null && a.kind() == b.kind() && a.care() == b.care() && a.school() == b.school()
                && a.level() == b.level() && Double.doubleToLongBits(a.value()) == Double.doubleToLongBits(b.value());
    }

    /* ----------------------------- 5. the bar ----------------------------- */

    static void theBar(FrameBench f, NeedsBench b) throws Exception {
        out.println("--- 5. the bar at the window's right edge ---");
        double[] laid = null;
        for (double[] size : new double[][] {f.window(), {LAPTOP_W, LAPTOP_H}}) {
            if (size[0] == LAPTOP_W) f.size(size[0], size[1]);
            double[] win = f.window(), bar = b.bar(), zoom = f.zoomBox(), strip = f.stripBox();
            String at = String.format(" (%.0fx%.0f)", win[0], win[1]);
            check("over the map: " + (int) NeedsBench.barWidth() + " wide at the right edge, under the strip, clear of the zoom" + at,
                    bar != null && near(bar[2], NeedsBench.barWidth(), PX) && near(bar[0] + bar[2], win[0] - NeedsBench.off(), PX)
                            && near(bar[1], strip[1] + strip[3] + NeedsBench.off(), PX) && clear(bar, zoom) && bar[1] + bar[3] < win[1],
                    box(bar) + " zoom " + box(zoom));
            List<NeedsBench.Drawn> rows = b.drawn();
            List<CityNeeds.Ring> rings = b.rings();
            boolean as = rows.size() == 11 && rings.size() == 11, in = true, below = true, whole = true;
            String bad = "";
            double foot = 0;
            for (int i = 0; as && i < 11; i++) {
                NeedsBench.Drawn d = rows.get(i);
                CityNeeds.Ring r = rings.get(i);
                boolean ok = d.circle() == r.circle() && r.circle().word().equals(d.word()) && r.figure().equals(d.figure())
                        && Math.abs(d.arc() - r.met().arc()) < 1e-9 && (d.arc() == 0 || d.colour().equals(NeedsBench.colour(r.met().level())))
                        && d.tip() != null && d.tip().startsWith(r.line());
                if (!ok) bad += r.circle() + " " + d + "; ";
                as &= ok;
                whole &= !d.cut();
                in &= inside(d.row(), bar) && inside(d.ring(), d.row()) && near(d.ring()[2], NeedsBench.ringSide(), PX);
                below &= d.row()[1] >= foot - PX;
                foot = d.row()[1] + d.row()[3];
            }
            check("...its eleven rows as CityNeeds says them: the ring's arc and colour, the word, the figure and the hover" + at, as, bad);
            check("...inside the bar, one under the other" + at, in && below);
            double[] longest = b.longest();
            check("...no word or figure cut, and room for a figure of " + CityNeeds.FIGURE + " characters at 9.5 px" + at,
                    whole && near(longest[2], 9.5, .01) && longest[0] <= longest[1], java.util.Arrays.toString(longest));
            // The map's key and its cards are the map's, under the bar: they stand clear of it.
            f.zoomButton(2);
            double[] key = b.over(0);
            check("...the map's key, out, is clear of it" + at, key != null && clear(key, b.bar()), box(key) + " bar " + box(b.bar()));
            f.zoomButton(2);
            boolean met = false, off = true;
            String where = "";
            for (double part = .06; part < .99; part += .06) {
                for (double fromRight : new double[] {NeedsBench.barWidth() + NeedsBench.off() + 8, NeedsBench.off() / 2}) {
                    b.point(fromRight, part);
                    double[] card = b.over(3);
                    if (card == null) continue;
                    met = true;
                    if (!clear(card, b.bar())) { off = false; where += box(card) + "; "; }
                }
            }
            check("...the hover's card stands clear of it, pointing beside it and in the strip at its right, all down the picture" + at, met && off, met + " " + where);
            if (laid == null) laid = new double[11];
            for (int i = 0; i < rows.size() && i < 11; i++) laid[i] = rows.get(i).ring()[1];

            f.rail("finances");
            f.pathButton("Wide");   // UX11: Finances opens in the panel
            List<NeedsBench.Drawn> folded = b.drawn();
            double[] sheet = f.sheetBox();
            boolean heights = folded.size() == 11 && "wide".equals(f.mode()), gutter = true, words = true;
            for (int i = 0; i < folded.size(); i++) {
                heights &= near(folded.get(i).ring()[1], laid[i], PX);
                gutter &= folded.get(i).ring()[0] >= sheet[0] + sheet[2] - PX && folded.get(i).ring()[0] + folded.get(i).ring()[2] <= win[0] + PX;
                words &= folded.get(i).word() == null;
            }
            check("under the wide sheet the circles alone stand in the gutter, at the same heights, over no page" + at, heights && gutter && words,
                    heights + " " + gutter + " " + words);
            f.close();
        }
        f.size(1920, 1080);
        f.building();
        double[] beside = b.bar();
        check("with the construction panel out the bar stands beside it", f.constructionOpen() && beside != null
                && beside[0] + beside[2] <= f.window()[0] - NeedsBench.barWidth(), box(beside));
        f.building();
        f.cinematic(true);
        check("cinematic mode takes it away", b.bar() == null);
        f.cinematic(false);
        check("...and gives it back", b.bar() != null);
        f.menu();
        check("the game menu has none of it", "menu".equals(f.mode()) && b.bar() == null, f.mode() + " " + box(b.bar()));
        f.open("ground", null, null);
        check("...and the map has it again", "ground".equals(f.mode()) && b.bar() != null);
    }

    /* ----------------------------- 10. the first goal ----------------------------- */

    /** Runs after theBar(): the window at 1920x1080 on the ground. */
    static void theGoal(Game g, FrameBench f, NeedsBench b) throws Exception {
        out.println("--- 10. the first goal under the bar (FG1) ---");
        WorldMeasures wm = WorldMeasures.load();
        int asides = 0;
        for (double[] size : new double[][] {{1920, 1080}, {LAPTOP_W, LAPTOP_H}}) {
            f.size(size[0], size[1]);
            double[] win = f.window(), bar = b.bar(), zoom = f.zoomBox(), console = b.console();
            String at = String.format(" (%.0fx%.0f)", win[0], win[1]);
            NeedsBench.Goal card = b.goal();
            double[] c = card.box();
            check("a card of the bar's width, " + (int) NeedsBench.goalGap() + " px under its foot, clear of the zoom and the console, in the window" + at,
                    c != null && bar != null && near(c[0], bar[0], PX) && near(c[2], bar[2], PX) && near(c[1], bar[1] + bar[3] + NeedsBench.goalGap(), PX)
                            && clear(c, zoom) && (console == null || clear(c, console)) && c[1] + c[3] < win[1] && c[0] >= 0 && c[0] + c[2] <= win[0],
                    box(c) + " bar " + box(bar) + " zoom " + box(zoom) + " console " + box(console));
            long people = OnFx.people(g);
            FirstGoal.Goal goal = FirstGoal.of(wm, people);
            List<String> words = List.of(goal.pastTheTop() ? FirstGoal.HEAD_TOP : FirstGoal.HEAD, FirstGoal.name(goal), FirstGoal.figure(goal), FirstGoal.yours(goal));
            check("...it names FirstGoal's goal on the header's " + FirstGoal.count(people) + " people, in FirstGoal's words: " + words + at,
                    card.goal() != null && card.goal().people() == people && words.equals(card.words()) && FirstGoal.tip(wm, goal).equals(card.tip())
                            && near(card.filled(), Math.round(NeedsBench.goalRoom() * goal.share()) / NeedsBench.goalRoom(), .01),
                    card.words() + " " + card.filled());
            check("...none of its words cut" + at, !card.cut(), card.words().toString());
            f.zoomButton(2);
            double[] key = b.over(0);
            double[] keyed = b.goal().box();
            boolean aside = b.goalAside();
            if (aside) asides++;
            check("...never under the map's key: out, it is clear of the card, or the card stands aside while it covers its place" + at,
                    key != null && c != null && (aside ? keyed == null && !clear(key, c) : keyed != null && clear(key, keyed)),
                    box(key) + " card " + box(keyed) + (aside ? " (aside)" : ""));
            f.zoomButton(2);
            double[] back = b.goal().box();
            check("...and with the key folded it is back where it stood" + at, !b.goalAside() && within(back, c, PX), box(back) + " was " + box(c));
        }
        check("fixture: at one size at least the map's key, out, covers the card's place, so standing aside is caused", asides > 0, String.valueOf(asides));
        // At the laptop's size, where the room under it is least: every region's words in it, then past the top.
        List<FirstGoal.Rung> ladder = FirstGoal.ladder(wm);
        boolean whole = true, clearOf = true, drawn = true;
        String bad = "";
        double[] zoom = f.zoomBox();
        List<FirstGoal.Goal> goals = new java.util.ArrayList<>();
        for (int i = 0; i <= ladder.size(); i++) goals.add(FirstGoal.of(wm, i == 0 ? 0 : (long) Math.floor(ladder.get(i - 1).people()) + 1));
        List<NeedsBench.Goal> cards = b.goalsAs(goals);
        for (int i = 0; i < goals.size(); i++) {
            FirstGoal.Goal goal = goals.get(i);
            NeedsBench.Goal card = cards.get(i);
            boolean ok = card.box() != null && card.goal() == goal && FirstGoal.name(goal).equals(card.words().get(1));
            drawn &= ok;
            whole &= ok && !card.cut();
            clearOf &= ok && clear(card.box(), zoom);
            if (!ok || card.cut() || !clear(card.box(), zoom)) bad += FirstGoal.name(goal) + " " + box(card.box()) + "; ";
        }
        check("every city region's name and people, and past the top, drawn whole in it at 1536x864 (" + (ladder.size() + 1) + ")", drawn && whole, bad);
        check("...and clear of the zoom, whatever its lines", clearOf, bad);
        b.goalAs(null);

        f.size(1920, 1080);
        NeedsBench.Goal before = b.goal();
        f.redraw();
        check("a redraw keeps the card's node", before.node() != 0 && before.node() == b.goal().node());
        FirstGoal.Goal mine = before.goal();
        FirstGoal.Rung opens = mine.pastTheTop() ? mine.top() : mine.next();
        b.goalClick();
        String[] r = b.rankings();
        check("a click opens the Rankings on people, Real world 2025, with " + opens.name() + " open", "showRankingsMenu".equals(r[0])
                && FirstGoal.MEASURE.equals(r[1]) && opens.place().id().equals(r[2]) && "REAL_2025".equals(r[3]), java.util.Arrays.toString(r));
        f.close();
        f.open("ground", null, null);

        f.rail("finances");
        f.pathButton("Wide");
        check("under the wide sheet it is away", "wide".equals(f.mode()) && b.goal().box() == null, f.mode() + " " + box(b.goal().box()));
        f.close();
        f.open("ground", null, null);
        f.building();
        double[] beside = b.bar(), card = b.goal().box();
        check("with the construction panel out it stands under the bar, beside the panel", f.constructionOpen() && beside != null && card != null
                && near(card[0], beside[0], PX) && card[1] > beside[1] + beside[3], box(card) + " bar " + box(beside));
        f.building();
        f.cinematic(true);
        check("cinematic mode takes it away", b.goal().box() == null);
        f.cinematic(false);
        f.menu();
        check("the game menu has none of it", b.goal().box() == null);
        f.open("ground", null, null);
        check("...and the map has it again", b.goal().box() != null);

        // TOUR2: the last card names the same goal, then says where its card stands (FirstHour.GOAL_WHERE); past the top, only where.
        String tour = OnFx.lastStop(g);
        check("the tour's last card names the same goal: \"" + FirstGoal.tourLine(FirstGoal.of(wm, OnFx.people(g))) + "\", and where the card stands",
                FirstGoal.of(wm, OnFx.people(g)).pastTheTop() ? tour.equals(FirstHour.GOAL_WHERE)
                        : tour.equals(FirstGoal.tourLine(FirstGoal.of(wm, OnFx.people(g))) + " " + FirstHour.GOAL_WHERE), tour);
    }

    /** The city's figures the section reads, on the FX thread where the window's draws read them. */
    static final class OnFx {
        static long people(Game g) throws Exception {
            long[] p = new long[1];
            ham.citybuildersim.ui.FollowBench.fx(() -> { p[0] = g.getPopulationManager().getPopulation(); return null; });
            return p[0];
        }

        static String lastStop(Game g) throws Exception {
            String[] s = new String[1];
            ham.citybuildersim.ui.FollowBench.fx(() -> {
                List<FirstHour.Card> cards = FirstHour.cards(g);
                s[0] = cards.get(cards.size() - 1).words();
                return null;
            });
            return s[0];
        }
    }

    /* ----------------------------- 6. the pages ----------------------------- */

    static void thePages(Game g, FrameBench f, NeedsBench b) throws Exception {
        out.println("--- 6. a click opens the need's page ---");
        check("on the map no circle is lit", b.lit() == null);
        for (CityNeeds.Circle c : CityNeeds.Circle.values()) {
            String door = b.door(c);
            CityNeeds.Need need = null;
            for (CityNeeds.Ring r : b.rings()) if (r.circle() == c) need = r.need();
            b.click(c);
            BuildAdvice.Measure m = need == null ? null : BuildAdvice.measureOf(need);
            BuildAdvice.Measure on = b.measure();
            boolean measured = m == null || m.kind() == BuildAdvice.Kind.PLOTS ? true : m.equals(on);
            String page = b.page();
            check(c.word() + " opens " + door + ", and is lit", page.equals(door) && b.lit() == c && b.drawnLit().equals(List.of(c)) && (door.startsWith("Build") ? "panel" : f.opensAs()).equals(f.mode()) && measured,
                    page + " lit " + b.lit() + " on " + on + " " + f.mode());
            f.close();
            check("...closed onto the map, where none is", b.lit() == null && b.drawnLit().isEmpty() && "ground".equals(f.mode()));
        }
        for (String[] s : new String[][] {{"Health", "HEALTH"}, {"Education", "SCHOOLS"}, {"Safety", "SAFETY"}}) {
            f.open("services", s[0], FrameBench.servicesHome());
            check("Services › " + s[0] + " lights " + s[1], CityNeeds.Circle.valueOf(s[1]) == b.lit(), String.valueOf(b.lit()));
        }
        f.open("government", null, FrameBench.governmentPages().get(0));
        check("Government lights none", b.lit() == null);
        f.open("land-map", null, null);
        boolean tools = f.landTools();
        double[] bar = b.bar(), ground = f.groundBox(), room = b.headRoom();
        check("with the land office open on the main map, there is no separate map head (room 0) and the needs bar stands at the ground's top right",
                tools && room[0] == 0 && room[1] == 0 && bar != null
                && near(bar[1], ground[1] + NeedsBench.off(), PX) && near(bar[0] + bar[2], ground[0] + ground[2] - NeedsBench.off(), PX),
                box(bar) + " ground " + box(ground) + " room " + java.util.Arrays.toString(room));
        b.pickEvery();
        f.mapIdle(3_000);
        double[] bar2 = b.bar(), tag = b.pickTagBox(), sheet = b.sheetBox();
        boolean tagNoBarOverlap = tag != null && bar2 != null
                && (tag[0] + tag[2] <= bar2[0] + 0.5 || bar2[0] + bar2[2] <= tag[0] + 0.5
                || tag[1] + tag[3] <= bar2[1] + 0.5 || bar2[1] + bar2[3] <= tag[1] + 0.5);
        boolean tagClearOfPanel = tag != null && (sheet == null || tag[0] >= sheet[0] + sheet[2] - 0.5);
        check("Finding 22: a quick pick laid onto the map draws its price tag clear of both the needs bar and the left panel",
                f.landTools() && bar2 != null && tagNoBarOverlap && tagClearOfPanel,
                "tag=" + box(tag) + " bar=" + box(bar2) + " panel=" + box(sheet));
        f.key(javafx.scene.input.KeyCode.ESCAPE);
        if (!f.landTools()) f.open("land-map", null, null);
        b.click(CityNeeds.Circle.POWER);
        check("from the land office a circle opens its page, and the buying tools go away", tools && !f.landTools()
                && b.page().equals(b.door(CityNeeds.Circle.POWER)), b.page());
        f.open("ground", null, null);
    }

    /* ----------------------------- 7. one reading ----------------------------- */

    static void theOneReading(Game g, FrameBench f, NeedsBench b) throws Exception {
        out.println("--- 7. one reading: the sidebar, Build's rings and Services' ---");
        for (int month = 0; month < 3; month++) {
            if (month > 0) quietly(f);
            List<CityNeeds.Need> all = ham.citybuildersim.ui.FollowBench.fx(() -> CityNeeds.measure(g, CityNeeds.PLAIN));
            String bad = "";
            int rings = 0;
            for (String category : new String[] {BuildAdvice.UTILITIES, BuildAdvice.ROADS, BuildAdvice.HEALTHCARE, BuildAdvice.EDUCATION, BuildAdvice.SAFETY}) {
                for (BuildAdvice.Measure m : BuildAdvice.measuresOf(category)) {
                    NeedsBench.Seen r = b.build(m);
                    CityNeeds.Need n = BuildAdvice.rowOf(all, m);
                    CityNeeds.Served met = n == null ? null : n.met();
                    if (met != null) {
                        rings++;
                        if (!r.colour().equals(NeedsBench.colour(met.level())) || Math.abs(r.arc() - met.arc()) > 1e-9) {
                            bad += m.label() + " ring " + r + " row " + met + "; ";
                        }
                    }
                    if (r.words() != null && r.words().contains(CityNeeds.SERVED) && r.arc() < 1) bad += m.label() + " says " + r.words() + " at " + r.arc() + "; ";
                    if (r.words() != null && (r.words().contains(CityNeeds.SHORT) && r.arc() == 1
                            || r.words().indexOf(CityNeeds.SHORT) != r.words().lastIndexOf(CityNeeds.SHORT))) bad += m.label() + " says " + r.words() + " at " + r.arc() + "; ";
                    if (r.colour().equals(NeedsBench.colour(2)) && percent(r.figure()) >= 1) bad += m.label() + " is red and reads " + r.figure() + "; ";
                }
                CityNeeds.Need tile = b.tile(category);
                CityNeeds.Go door = category.equals(BuildAdvice.UTILITIES) ? CityNeeds.Go.UTILITIES : category.equals(BuildAdvice.ROADS) ? CityNeeds.Go.ROADS
                        : category.equals(BuildAdvice.HEALTHCARE) ? CityNeeds.Go.HEALTHCARE : category.equals(BuildAdvice.EDUCATION) ? CityNeeds.Go.EDUCATION : CityNeeds.Go.SAFETY;
                CityNeeds.Need least = CityNeeds.least(all, n -> n.go() == door);
                if (least != null && (least.level() > 0 || least.verdictLevel() > 0) ? !sameRow(tile, least) : tile != null) bad += category + "'s tile shows " + tile + "; ";
            }
            check("month " + g.getMonth() + ": Build's " + rings + " rings a row watches, and its tiles, are the rows' verdicts", bad.isEmpty() && rings >= 8, bad);

            bad = "";
            for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
                bad += same("Services' " + care, b.care(care), b.build(BuildAdvice.Measure.care(care)));
            }
            bad += same("Services' death care", b.care(CareType.NONE), b.build(BuildAdvice.Measure.of(BuildAdvice.Kind.DEATH)));
            for (EducationType t : EducationType.values()) {
                if (t == EducationType.NONE) continue;
                boolean ring = false;
                for (BuildAdvice.Measure m : BuildAdvice.measuresOf(BuildAdvice.EDUCATION)) ring |= m.school() == t;
                if (ring) bad += same("Services' " + t, b.school(t), b.build(BuildAdvice.Measure.school(t)));
            }
            for (String[] s : new String[][] {{"power", "POWER"}, {"water", "WATER"}}) {
                NeedsBench.Seen u = b.utility(s[0]);
                CityNeeds.Served met = null;
                for (CityNeeds.Need n : all) if (n.kind() == CityNeeds.Kind.valueOf(s[1])) met = n.met();
                if (u == null || met != null && (!u.colour().equals(NeedsBench.colour(met.level())) || !u.figure().equals(met.figure())
                        || !u.words().startsWith(met.words()))) bad += s[0] + " " + u + " row " + met + "; ";
            }
            check("...Services' rings are Build's, and its power and water the rows' figure, colour and word", bad.isEmpty(), bad);

            bad = "";
            List<CityNeeds.Ring> side = b.rings();
            for (String[] s : new String[][] {{"Health", "HEALTH"}, {"Education", "SCHOOLS"}, {"Safety", "SAFETY"}}) {
                CityNeeds.Ring r = null;
                for (CityNeeds.Ring x : side) if (x.circle().name().equals(s[1])) r = x;
                if (!sameRow(r.need(), b.system(s[0]))) bad += s[0] + " " + b.system(s[0]) + " against " + r.need() + "; ";
                String category = s[0].equals("Health") ? BuildAdvice.HEALTHCARE : s[0].equals("Education") ? BuildAdvice.EDUCATION : BuildAdvice.SAFETY;
                CityNeeds.Need tile = b.tile(category);
                if (tile != null && !sameRow(tile, r.need())) bad += s[0] + " tile " + tile + " against " + r.need() + "; ";
            }
            check("...the sidebar's circle, Services' system and Build's tile name the same need", bad.isEmpty(), bad);
        }
    }

    /* ----------------------------- 9. who the city does not reach ----------------------------- */

    static void theUnreached(Game g, FrameBench f, NeedsBench b) throws Exception {
        out.println("--- 9. who the city does not reach ---");
        BuildingManager bm = g.getBuildingManager();
        Healthcare hc = g.getHealthcare();
        double[] fill = g.getPopulationManager().getJobFillRate();
        int spare = 0;
        for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
            double beds = bm.getStaffedCareCapacity(care, fill), people = care.populationServed(g.getCohorts());
            double[] offered = new double[CareType.values().length], pay = new double[CareType.values().length];
            java.util.Arrays.fill(pay, 1);
            offered[care.ordinal()] = Math.min(beds, people);
            pay[care.ordinal()] = .5;
            ham.citybuildersim.ui.FollowBench.fx(() -> {
                hc.advanceMonth(0, 0, offered, pay, 0, 0, bm.getCareCapacity(CareType.BURIAL), bm.getStaffedCareCapacity(CareType.CREMATION, fill));
                return null;
            });
            f.redraw();
            double month = Health.coverageOf(beds, people) * .5, places = Math.max(0, beds - hc.getPricedOut(care));
            boolean room = places > people * .5 + 1;
            if (room) spare++;
            String at = String.format(" (%s: %.0f staffed places for %.0f, %.0f priced out)", care.getLabel(), beds, people, hc.getPricedOut(care));
            List<CityNeeds.Need> all = ham.citybuildersim.ui.FollowBench.fx(() -> CityNeeds.measure(g, CityNeeds.PLAIN));
            BuildAdvice.Measure m = BuildAdvice.Measure.care(care);
            CityNeeds.Need row = BuildAdvice.rowOf(all, m);
            check("care half its people cannot pay for is served as the month applies it" + at, near(row.met().share(), month, 1e-9)
                    && row.met().share() < 1 && near(BuildAdvice.served(g, m, java.util.Map.of()), month, 1e-9), row.met() + " month " + month);
            NeedsBench.Seen ring = b.build(m), service = b.care(care);
            check("...its rings, Build's and Services', open, in the verdict's colour, and the line says who is priced out" + at,
                    ring.arc() < 1 && same("", service, ring).isEmpty() && ring.colour().equals(NeedsBench.colour(row.met().level())) && row.met().level() > 0
                            && ring.words().contains(ham.citybuildersim.ui.Money.people(hc.getPricedOut(care)) + " cannot afford care") && !ring.words().contains(CityNeeds.SERVED), ring + " " + service);
            CityNeeds.Ring health = null;
            for (CityNeeds.Ring r : b.rings()) if (r.circle() == CityNeeds.Circle.HEALTH) health = r;
            check("...and the sidebar's Health is no better" + at, health.met().level() >= row.met().level() && health.met().share() < 1, String.valueOf(health));
            check("...while the list is read on the places, as it was: the fee is the lever" + at,
                    near(row.value(), Health.coverageOf(places, people), 1e-9) && (!room || row.level() == 0 || places < people), row.toString());
        }
        check("fixture: a kind of care had places to spare past those who could pay", spare > 0, String.valueOf(spare));

        // Ten die and there is nowhere for one of them.
        ham.citybuildersim.ui.FollowBench.fx(() -> {
            hc.advanceMonth(0, 0, new double[CareType.values().length], null, 10, 0, 0, 0);
            return null;
        });
        f.redraw();
        CityNeeds.Need dead = null;
        for (CityNeeds.Need n : ham.citybuildersim.ui.FollowBench.fx(() -> CityNeeds.measure(g, CityNeeds.PLAIN))) if (n.kind() == CityNeeds.Kind.DEAD) dead = n;
        NeedsBench.Seen ring = b.build(BuildAdvice.Measure.of(BuildAdvice.Kind.DEATH)), service = b.care(CareType.NONE);
        check("the dead nobody dealt with: the row, Build's ring and Services' are nothing, as the card's own per cent", hc.getUnburied() >= 10 - 1e-9
                && hc.getDeathCareRatio() == 0 && dead.met().share() == 0 && ring.arc() == 0 && percent(ring.figure()) == 0 && same("", service, ring).isEmpty(), dead + " " + ring + " " + service);

        // The last plots are filled and as many again wait.
        double left = Healthcare.plotsRemaining(bm.getCareCapacity(CareType.BURIAL), hc.getPlotsUsed());
        ham.citybuildersim.ui.FollowBench.fx(() -> {
            hc.advanceMonth(0, 0, new double[CareType.values().length], null, 2 * left, 1, bm.getCareCapacity(CareType.BURIAL), 0);
            return null;
        });
        f.redraw();
        List<CityNeeds.Need> all = ham.citybuildersim.ui.FollowBench.fx(() -> CityNeeds.measure(g, CityNeeds.PLAIN));
        BuildAdvice.Measure m = BuildAdvice.Measure.of(BuildAdvice.Kind.DEATH);
        CityNeeds.Need plots = null;
        for (CityNeeds.Need n : all) {
            if (n.kind() == CityNeeds.Kind.PLOTS) plots = n;
            if (n.kind() == CityNeeds.Kind.DEAD) dead = n;
        }
        check("fixture: the cemetery is full and the dead wait, both red", left > 0 && plots != null && plots.level() == 2 && plots.met().share() == 0
                && dead.level() == 2 && dead.met().share() > 0, plots + " " + dead);
        ring = b.build(m);
        service = b.care(CareType.NONE);
        check("...Build's ring and Services' card are the plots', as the one that speaks for them", sameRow(BuildAdvice.rowOf(all, m), plots)
                && ring.figure().endsWith(" mo") && ring.arc() == 0 && ring.colour().equals(NeedsBench.colour(2)) && same("", service, ring).isEmpty(), ring + " " + service);
        check("...the advice's order is the dead's first, as it was", sameRow(BuildAdvice.needFor(all, m), dead));
        CityNeeds.Ring health = null;
        for (CityNeeds.Ring r : b.rings()) if (r.circle() == CityNeeds.Circle.HEALTH) health = r;
        CityNeeds.Need tile = b.tile(BuildAdvice.HEALTHCARE);
        BuildAdvice.Measure opens = BuildAdvice.measureOf(health.need());
        b.click(CityNeeds.Circle.HEALTH);
        check("...and the sidebar's Health, Build's tile and the ring a click opens are one need", sameRow(tile, health.need())
                && sameRow(BuildAdvice.rowOf(all, b.measure()), health.need()), health.need() + " tile " + tile + " opens " + opens + " on " + b.measure());
        f.close();
    }

    static String same(String what, NeedsBench.Seen a, NeedsBench.Seen b) {
        return a.figure().equals(b.figure()) && Math.abs(a.arc() - b.arc()) < 1e-9 && a.colour().equals(b.colour()) ? "" : what + " " + a + " against Build's " + b + "; ";
    }

    /* ----------------------------- 8. still ----------------------------- */

    static void theStill(FrameBench f, NeedsBench b) throws Exception {
        out.println("--- 8. a redraw and a month move no circle ---");
        for (String page : new String[] {"ground", "finances"}) {
            if (!"ground".equals(page)) {
                f.rail(page);
                f.pathButton("Wide");   // UX11: Finances opens in the panel
            }
            List<NeedsBench.Drawn> before = b.drawn();
            f.redraw();
            List<NeedsBench.Drawn> after = b.drawn();
            check("an unchanged redraw on " + page + ": every circle the same node, in the same place, drawn the same", still(before, after) && alike(before, after));
            quietly(f);
            check("a month on " + page + ": every circle the same node, in the same place", still(before, b.drawn()));
        }
        f.close();
    }

    /** Drawn the same: the arcs, the colours and the words. */
    static boolean alike(List<NeedsBench.Drawn> a, List<NeedsBench.Drawn> b) {
        boolean ok = a.size() == b.size();
        for (int i = 0; ok && i < a.size(); i++) {
            NeedsBench.Drawn x = a.get(i), y = b.get(i);
            ok = x.arc() == y.arc() && x.colour().equals(y.colour()) && java.util.Objects.equals(x.word(), y.word())
                    && java.util.Objects.equals(x.figure(), y.figure()) && java.util.Objects.equals(x.tip(), y.tip());
        }
        return ok;
    }

    static boolean still(List<NeedsBench.Drawn> a, List<NeedsBench.Drawn> b) {
        boolean ok = a.size() == 11 && b.size() == 11;
        for (int i = 0; ok && i < 11; i++) ok = a.get(i).node() == b.get(i).node() && within(a.get(i).row(), b.get(i).row(), STILL_PX) && within(a.get(i).ring(), b.get(i).ring(), STILL_PX);
        return ok;
    }
}
