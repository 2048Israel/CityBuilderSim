package ham.citybuildersim;

import ham.citybuildersim.ui.EdgeBench;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.PanelBench;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * No word at or past a drawn edge (UXE1): every word a chart draws on its plot - a flag's, a mark's, a band's name - lies whole
 * inside the plot, and a toast never covers the bottom console.
 *
 * WHY (UXE1, 2026-12-04). Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and
 * sometimes outside, which is unprofessional". UX22's pictures found two more, outside its own pages: ui.TimeChart's flag words
 * cut at the chart's right edge (the fund's WHAT IT IS WORTH "Bough...", Bank History's ITS RATES "Bought $3.22B..." and a "$"
 * past the plot, the basket mark's word as "ba"), on every chart, for the last flag's room ran on into the right axis's gutter
 * and past the canvas where no axis stands; and the toast "The bank failed, and the city took it over" over the console's
 * figures, for the toasts stood lifted over the borrow ticket alone, never over the console under it.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE PLACEMENT (TimeChart.placeFlagWords, pure, at the chart's own dials): a flag's words to its right where they fit,
 *      to the pixel; turned to its left at the plot's edge, and taking their room from the flag before; bare where neither side
 *      holds them whole; and over many lanes, no drawn word past the plot, over another or over a flag's stem. And a big chart
 *      drawn by hand at three widths (ui.EdgeBench.byHand()), a band starting, the basket's mark and a flag standing at its right
 *      edge: the band's name left off, the mark's word turned to its line's left, the flag's words turned whole or the flag bare;
 *      and the pointer at its turned pennant's tip finds the flag.
 *   2. THE CHARTS IN THE WINDOW: the young town and a city of millions, at 1920 x 1080 and 1536 x 864, a decision of the fund's
 *      and one of the bank's in the latest months, so a flag stands at the right edge of the fund's WHAT IT IS WORTH and Bank
 *      History's ITS RATES with words that would pass it: those words drawn whole and turned to its left where the room there
 *      holds them, the flag bare where it does not, and the turned case caused on both charts; and every word every chart on
 *      show drew inside its plot and its canvas, and whole.
 *   3. THE TOAST: the same cities and windows, the bank-failed toast up, on the plain map and beside the panel, the console
 *      unfolded, folded, and with its card open by the zoom: no toast meets the console's shell or card, each stands in the
 *      window, and the toasts are lifted only where the console reaches their corner.
 *   4. THE SHARED FRAME, in the same cities, windows and places: no word of the strip, the rail, the needs bar, the alerts' row,
 *      the console or the toasts drawn cut (a control's own ellipsis) or past the window.
 *   5. THE CONSOLE'S WINGS (Jerus's 1928 city, 2026-12-04: the advice empty and three of YOUR LAST, at 16:10, put quick build's
 *      More and its chooser over the money wing's "MONEY AND DEBT" and its 130.6%): the same cities at those windows and at
 *      1920 x 1200 and 1536 x 960, on the map and beside the panel, quick build in either wing, the advice empty, three and the city's
 *      own, YOUR LAST none, his three and more than a wing holds: every word, icon and control inside its own wing, no word cut,
 *      and no icon or control over words not its own.
 */
public final class DrawnEdgeCheck {
    private DrawnEdgeCheck() { }

    static final PrintStream out = System.out;
    static int fails;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-120s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** Two drawn edges are the same to this (px): a text box's rounding against the canvas's. */
    static final double PX = .5;

    /** The bank-failed toast's words (Inbox's "resolved" notice), the one UX22's pictures found over the console. */
    static final String BANK_FAILED = "The bank failed, and the city took it over";

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("DrawnEdgeCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            placement();
            byHand();
            singleScreens();
            islandScreens();
            for (String city : List.of("the young town", "a city of millions")) window(city);
            out.println("--- 2. the case caused: an edge flag's words turned whole on the fund's chart and the bank's ---");
            check("the fund's chart showed its edge flag's words turned whole at least once (" + turnedFund + ")", turnedFund > 0);
            check("the bank's chart showed its edge flag's words turned whole at least once (" + turnedBank + ")", turnedBank > 0);
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        } finally {
            if (b != null) b.frame.shut();
        }
        out.println(fails == 0 ? "DrawnEdgeCheck: all OK" : "DrawnEdgeCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ===== 1. the placement, pure ===== */

    /** UXE2: the three single-screen painters, their endpoint words caused at resized widths. */
    static void singleScreens() throws Exception {
        out.println("--- 6. words at a single screen's edge ---");
        for (double width : new double[] {760, 420, 300}) {
            java.util.List<ham.citybuildersim.ui.SingleEdgesBench.Word> words = new java.util.ArrayList<>();
            var research = ham.citybuildersim.ui.SingleEdgesBench.research(width);
            int lastRank = WorldMeasures.load().places().size() + 1 + GameFiles.SLOT_COUNT;
            var ranks = ham.citybuildersim.ui.SingleEdgesBench.ranks(width, lastRank - 1);
            var dates = ham.citybuildersim.ui.SingleEdgesBench.dates(width, 121);
            words.addAll(research);
            words.addAll(ranks);
            words.addAll(dates);
            words.addAll(ham.citybuildersim.ui.SingleEdgesBench.dates(width, 13));
            check(width + ": fixture: two research lead times, two endpoint ranks and date ticks drawn", research.size() == 2 && ranks.size() == 2 && dates.size() >= 2);
            check(width + ": fixture: the research dot stands at the plot's right edge", Math.abs(research.get(0).dot() - research.get(0).right()) < PX);
            check(width + ": the edge lead time turns to its dot's left", research.get(0).x() + research.get(0).width() < research.get(0).dot());
            check(width + ": a lead time with room stays to its dot's right", research.get(1).x() > research.get(1).dot());
            check(width + ": fixture: both endpoint years drawn", dates.stream().anyMatch(w -> w.text().equals("2000")) && dates.stream().anyMatch(w -> w.text().equals("2010")));
            for (var w : words) {
                String at = width + " " + w.what() + " '" + w.text() + "' [" + w.x() + ", " + (w.x() + w.width()) + "] inside [" + w.left() + ", " + w.right() + "]";
                check(at, !w.text().isEmpty() && w.x() >= w.left() - PX && w.x() + w.width() <= w.right() + PX && w.y() >= -PX && w.y() + w.height() <= w.floor() + PX);
            }
        }
        for (String line : ham.citybuildersim.ui.SingleEdgesBench.cuts()) check("cut rules: " + line, !line.startsWith("FAIL"));
    }

    /** UXE2's uncertain sweep: an actual owned, unlinked island panned against both canvas edges. */
    static void islandScreens() throws Exception {
        out.println("--- 7. the unlinked island's words at the map's top and bottom ---");
        byte[] bytes = EarthCheck.resource(EarthCheck.FIXTURE);
        String earth = EarthTerrain.use(EarthData.of(bytes));
        World.Key key = World.Key.earth(LandmassCheck.SEED, LandmassCheck.RLAT, LandmassCheck.RLON, earth);
        LandmassCheck.Fixtures[] made = {null};
        quiet(() -> made[0] = LandmassCheck.fixtures(key));
        check("fixture: Rotterdam owns an unlinked island", made[0].ok);
        if (!made[0].ok) return;
        for (double[] size : WINDOWS) {
            var reads = ham.citybuildersim.ui.SingleEdgesBench.islandInk(made[0].a.g, size[0], size[1]);
            check("fixture: centre, top and bottom pans at " + size[0], reads.size() == 3 && reads.get(0).completeInk() > 0
                    && Math.abs(reads.get(1).anchorY() - 2) < PX && Math.abs(reads.get(2).anchorY() - (size[1] - 2)) < PX);
            for (var read : reads) check("island at " + size[0] + " x " + size[1] + ", y=" + read.anchorY() + ": all glyph ink retained ("
                    + read.visibleInk() + "/" + read.completeInk() + ")", read.whole());
        }
    }

    static void placement() {
        out.println("--- 1. the placement: words whole inside the plot, turned at its edge, bare where neither side holds them ---");
        double[] d = EdgeBench.flagDials();
        double pad = d[0], gap = d[1], pennant = d[2], off = d[3];
        double left = 64, right = 700, r = 1, w = 100;
        double[][] p = EdgeBench.placeFlagWords(new double[] {300}, new double[] {w}, left, right, r);
        check("a flag mid-plot: its words to its right, WORDS_OFF from its stem", p[0][0] == 1 && p[0][1] == 0 && p[0][2] == 300 + off * r, row(p[0]));
        // The threshold from both sides: the words end EDGE_PAD inside the plot's right edge, or they turn.
        double last = right - pad - w - off * r;
        p = EdgeBench.placeFlagWords(new double[] {last}, new double[] {w}, left, right, r);
        check("words that end EDGE_PAD inside the right edge stay to its right", p[0][0] == 1 && p[0][1] == 0, row(p[0]));
        p = EdgeBench.placeFlagWords(new double[] {last + 1}, new double[] {w}, left, right, r);
        check("...a pixel further right, they turn to its left, ending WORDS_OFF before its stem", p[0][0] == 1 && p[0][1] == 1 && p[0][2] + w == last + 1 - off * r, row(p[0]));
        p = EdgeBench.placeFlagWords(new double[] {right}, new double[] {w}, left, right, r);
        check("a flag at the plot's right edge: its words turned to its left, whole", p[0][0] == 1 && p[0][1] == 1 && p[0][2] + w == right - off * r, row(p[0]));
        p = EdgeBench.placeFlagWords(new double[] {400, right}, new double[] {200, 150}, left, right, r);
        check("the latest turned left takes its room from the flag before, whose words turn too, clear of them",
                p[1][1] == 1 && p[1][2] == right - off * r - 150 && p[0][0] == 1 && p[0][1] == 1 && p[0][2] + 200 == 400 - off * r,
                row(p[0]) + " " + row(p[1]));
        p = EdgeBench.placeFlagWords(new double[] {600, right}, new double[] {150, 150}, left, right, r);
        check("crowded at the edge: the latest bare, its pennant turned in, for neither side holds it whole",
                p[1][0] == 0 && p[1][1] == 1 && right - off * r - 150 < 600 + pennant * r + gap, row(p[1]));
        check("...and the flag before keeps its words whole, turned to its left", p[0][0] == 1 && p[0][1] == 1 && p[0][2] + 150 == 600 - off * r, row(p[0]));
        p = EdgeBench.placeFlagWords(new double[] {left + 20}, new double[] {w}, left, left + 120, r);
        check("a plot too narrow either side: the flag bare, never cut", p[0][0] == 0, row(p[0]));
        // Many lanes: nothing drawn past the plot, over other words, or over a stem.
        Random rnd = new Random(20261204L);
        int lanes = 400, past = 0, overlaps = 0, stems = 0, drawn = 0, turned = 0, bare = 0;
        for (int t = 0; t < lanes; t++) {
            // Flags at least FLAG_GAP (16 px) apart, as ChartModel.clusters() leaves them, the last often at the right edge.
            List<Double> at = new ArrayList<>();
            double sr = rnd.nextBoolean() ? 1 : .75;
            for (double x = left + rnd.nextDouble() * 40; x <= right && at.size() < 8; x += 16 + rnd.nextDouble() * 160) at.add(x);
            if (rnd.nextBoolean() && at.get(at.size() - 1) < right - 16) at.add(right);
            int n = at.size();
            double[] xs = new double[n], ws = new double[n];
            for (int k = 0; k < n; k++) {
                xs[k] = at.get(k);
                ws[k] = 8 + rnd.nextDouble() * 220;
            }
            double[][] q = EdgeBench.placeFlagWords(xs, ws, left, right, sr);
            for (int k = 0; k < n; k++) {
                if (q[k][0] == 0) { bare++; continue; }
                drawn++;
                if (q[k][1] == 1) turned++;
                double a = q[k][2], z = a + ws[k];
                if (a < left + pad - 1e-9 || z > right - pad + 1e-9) past++;
                for (int j = 0; j < n; j++) {
                    if (xs[j] > a && xs[j] < z) stems++;
                    if (j != k && q[j][0] == 1 && a < q[j][2] + ws[j] && q[j][2] < z) overlaps++;
                }
            }
        }
        out.printf(Locale.ROOT, "%d lanes: %d words drawn, %d of them turned left, %d flags bare%n", lanes, drawn, turned, bare);
        check("over " + lanes + " lanes some words are turned and some flags bare (the cases are caused)", turned > 0 && bare > 0, turned + " turned, " + bare + " bare");
        check("...no drawn word passes the plot's edges by EDGE_PAD", past == 0, past + " past");
        check("...none lies over another", overlaps == 0, overlaps + " overlaps");
        check("...none lies over a flag's stem", stems == 0, stems + " over a stem");
    }

    static String row(double[] p) { return String.format(Locale.ROOT, "{drawn %s, turned %s, x %.1f}", p[0] == 1, p[1] == 1, p[2]); }

    /* ----- 1. a chart drawn by hand ----- */

    /** The words of the fixture's flag: the bank's purchase UX22's pictures found cut ("Bought $3.22B..."). */
    static final String HAND_FLAG = "Bought $3.22B of the bank's preferred shares";

    /**
     * A big chart drawn by hand at three widths (ui.EdgeBench.byHand()): the mark and the flag at the last month, and a band starting
     * BAND_LATE months before it, each word too wide to stand to its right there - the condition caused, for the city's pages need
     * not put a mark or a band at the edge.
     */
    static void byHand() throws Exception {
        out.println("--- 1. a chart drawn by hand: a band's name, the basket's mark and a flag at the plot's right edge ---");
        double[] d = EdgeBench.flagDials();
        double pad = d[0], off = d[3];
        for (double width : new double[] {760, 420, 260}) {
            EdgeBench.Chart c = EdgeBench.byHand(width, HAND_FLAG);
            String at = (int) width + " px wide: ";
            EdgeBench.Word band = null, mark = null, flag = null;
            int bands = 0;
            List<String> outside = new ArrayList<>();
            for (EdgeBench.Word wd : c.words()) {
                if (wd.what().equals("band")) { bands++; band = wd; }
                if (wd.what().equals("mark")) mark = wd;
                if (wd.what().equals("flag")) flag = wd;
                if (wd.text().isEmpty()) continue;
                boolean in = wd.x() >= c.left() + pad - PX && wd.x() + wd.w() <= c.right() - pad + PX
                        && wd.x() + wd.w() <= c.width() + PX && wd.y() >= -PX && wd.y() + wd.h() <= c.height() + PX;
                if (!in) outside.add(String.format(Locale.ROOT, "%s \"%s\" [%.1f, %.1f] in plot [%.1f, %.1f] of %.0f", wd.what(), wd.text(), wd.x(), wd.x() + wd.w(), c.left(), c.right(), c.width()));
            }
            for (EdgeBench.Word wd : c.words()) out.printf(Locale.ROOT, "  %s%s \"%s\" at %.1f drawn [%.1f, %.1f] of plot [%.1f, %.1f]%n",
                    at, wd.what(), wd.text(), wd.at(), wd.x(), wd.text().isEmpty() ? wd.x() : wd.x() + wd.w(), c.left(), c.right());
            boolean fixture = band != null && mark != null && flag != null
                    && mark.at() + 4 + mark.w() > c.right() - pad && flag.at() + off * c.r() + flag.w() > c.right() - pad;
            check(at + "fixture: the mid-plot band names itself, and the basket's mark and a flag stand at the right edge, their words too wide to its right",
                    fixture, "band " + band + ", mark " + mark + ", flag " + flag);
            if (!fixture) continue;
            // The months' width read off the mid band's start and the mark's line; the late band starts BAND_LATE + .5 months before the line.
            double perMonth = (mark.at() - band.at()) / (EdgeBench.BY_HAND_MONTHS - EdgeBench.BY_HAND_MONTHS / 2 + .5);
            double late = mark.at() - (EdgeBench.BAND_LATE + .5) * perMonth;
            check(at + "fixture: ...and the late band starts where its name would pass the edge", late + 4 + band.w() > c.right() - pad,
                    String.format(Locale.ROOT, "starts %.1f, its name %.1f wide", late, band.w()));
            check(at + "the late band's name is left off; the mid-plot one's drawn whole", bands == 1 && band.text().equals(band.whole()), bands + " band names");
            check(at + "the mark's word drawn whole, turned to its line's left", mark.text().equals("basket") && mark.x() + mark.w() <= mark.at() - 4 + PX,
                    String.format(Locale.ROOT, "[%.1f, %.1f], line %.1f", mark.x(), mark.x() + mark.w(), mark.at()));
            boolean room = flag.at() - off * c.r() - flag.w() >= c.left() + pad;
            check(at + (room ? "the flag's words drawn whole, turned to end WORDS_OFF before its stem" : "the flag bare, for neither side holds its words"),
                    room ? flag.text().equals(HAND_FLAG) && Math.abs(flag.x() + flag.w() - (flag.at() - off * c.r())) <= PX : flag.text().isEmpty(),
                    String.format(Locale.ROOT, "\"%s\" [%.1f, %.1f], stem %.1f", flag.text(), flag.x(), flag.x() + flag.w(), flag.at()));
            check(at + "every word drawn lies inside the plot, EDGE_PAD in, and its canvas", outside.isEmpty(), outside.toString());
            // The pointer at a turned pennant's tip (the review's N1): the card is the flag's words where it stands bare.
            int[] tip = EdgeBench.byHandTip(width, HAND_FLAG);
            check(at + "fixture: the flag's pennant turned to its left, to its words or, bare, in from the edge", tip[1] == 1, "not turned");
            check(at + "...and the pointer at the pennant's tip finds the flag, as at its stem", tip[2] == tip[0],
                    "found " + (tip[2] < 0 ? "nothing" : "month " + tip[2]) + ", the flag at month " + tip[0]);
        }
    }

    /* ===== 2 and 3: in the window ===== */

    static Game g;
    static PanelBench b;

    /** The two windows: the study's and the laptop's (PanelPagesCheck's). */
    static final double[][] WINDOWS = PanelPagesCheck.WINDOWS;

    static void window(String city) throws Exception {
        fresh();
        if (city.startsWith("a city of millions")) millions();
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            String at = city + " at " + String.format(Locale.ROOT, "%.0f x %.0f", w[0], w[1]);
            charts(at);
            toast(at);
            for (String page : List.of("policy-research-research", "rankings", "finances-line")) {
                boolean price = page.equals("finances-line");
                LongTermBond line = price ? pricePath() : null;
                try {
                    List<String> dates = line == null ? List.of() : List.of(CityCalendar.formatShort(line.getPathFirstMonth()),
                            CityCalendar.formatShort(line.getPathFirstMonth() + line.getPricePath().length - 1));
                    if (price) ham.citybuildersim.ui.SingleEdgesBench.openPricePath(b.frame, line);
                    else b.open(page);
                    var words = ham.citybuildersim.ui.SingleEdgesBench.onPage(b.frame);
                    if (price) {
                        var endpoints = words.stream().filter(word -> word.what().equals("Finances") && dates.contains(word.text())).toList();
                        check(at + " " + page + ": fixture: both endpoint dates read (" + endpoints.size() + "/2, " + dates + ")",
                                endpoints.size() == 2 && dates.stream().allMatch(date -> endpoints.stream().filter(word -> word.text().equals(date)).count() == 1), endpoints.toString());
                    }
                    for (var word : words) {
                        check(at + " " + page + ": '" + word.text() + "' whole inside its edge", word.x() >= word.left() - PX && word.x() + word.width() <= word.right() + PX
                                && word.y() >= -PX && word.y() + word.height() <= word.floor() + PX, word.toString());
                    }
                } finally {
                    if (line != null) ham.citybuildersim.ui.SingleEdgesBench.closePricePath(b.frame, line);
                }
            }
        }
        threeLast = 0;
        for (double[] w : WING_WINDOWS) {
            b.frame.size(w[0], w[1]);
            wings(city + " at " + String.format(Locale.ROOT, "%.0f x %.0f", w[0], w[1]));
        }
        out.println("--- 5. the case caused: YOUR LAST's three whole beside the advice: " + city + " ---");
        check(city + ": fixture: YOUR LAST's three stood whole in some window (" + threeLast + " of " + 8 * WING_WINDOWS.length + "; a narrow wing holds fewer)", threeLast > 0);
        debtWings(city);
    }

    /** UXE3: live term paper makes the debt wing's next-due date wider than its empty-book reading. */
    static void debtWings(String city) throws Exception {
        List<Debt> added = FollowBench.fx(() -> List.of(
                g.getDebtManager().addLongTermBond(1000, 120, g.getMonth() - 12, .05),
                g.getDebtManager().addLongTermBond(1000, 120, g.getMonth() - 12, .05)));
        try {
            out.println("--- 6. the debt-bearing console: " + city + ", month " + g.getMonth() + ", two extra 1000-face term lines ---");
            check(city + ": fixture: both added term lines bear 1000 face", added.stream().allMatch(d -> d.getFaceValue() == 1000));
            for (double[] w : WING_WINDOWS) {
                b.frame.size(w[0], w[1]);
                b.frame.open("ground", null, null);
                if (EdgeBench.consoleFolded(b.frame)) EdgeBench.consoleFold(b.frame);
                for (boolean left : List.of(false, true)) {
                    EdgeBench.quickOn(b.frame, left);
                    wingCase(city + " debt-bearing at " + String.format(Locale.ROOT, "%.0fx%.0f", w[0], w[1]) + ", quick build " + (left ? "left" : "right"));
                }
            }
            if (city.equals("the young town")) {
                EdgeBench.quickOn(b.frame, false);
                for (EdgeBench.DebtFit fit : EdgeBench.debtFitThresholds(b.frame)) {
                    String at = "debt fit at " + fit.scale() + "x";
                    out.println(at + ": " + fit);
                    check(at + ": fixture: five live figure minima on the requested device grid",
                            fit.full() == 5 && fit.pixel() == 1 / fit.scale());
                    check(at + ": fixture: exact allocated room equals all five minima", fit.roomPixels() == fit.minimumPixels());
                    if (fit.scale() == 1.5) check(at + ": fixture: available 353.4 and exactly 485 device pixels",
                            fit.available() == 353.4 && fit.minimumPixels() == 485 && fit.roomPixels() == 485);
                    check(at + ": exact fit keeps all five, including YOUR RATE", fit.fit() == 5 && fit.rateFits());
                    check(at + ": fixture: smaller allocation is one device pixel less", fit.roomPixels() - fit.smallerPixels() == 1);
                    check(at + ": one pixel less drops only YOUR RATE", fit.smaller() == 4 && !fit.rateSmaller());
                }
            }
        } finally {
            FollowBench.fx(() -> {
                for (Debt line : added) if (!g.getDebtManager().retire(line)) throw new IllegalStateException("fixture: debt wing line missing");
                return null;
            });
        }
    }

    /** A live line's thirteen historical January-to-January prices, with no month between the seed and reading. */
    static LongTermBond pricePath() throws Exception {
        return FollowBench.fx(() -> {
            int last = g.getMonth() - CityCalendar.monthOfYear(g.getMonth()) + 1;
            int first = last - 12;
            LongTermBond made = (LongTermBond) g.getDebtManager().addLongTermBond(1000, 120, first, .05);
            for (int i = 0; i < 13; i++) made.recordPath(first + i, 96 + i * .5, 100);
            if (first < 1 || made.getPathFirstMonth() != first || made.getPricePath().length != 13
                    || made.getPathFirstMonth() + made.getPricePath().length - 1 != last)
                throw new IllegalStateException("fixture: the ticket needs thirteen January-to-January prices ending by now");
            return made;
        });
    }

    /** How many of section 5's cases in the city's windows showed YOUR LAST's three whole: where the room holds them, the case caused. */
    static int threeLast;

    /**
     * The console's wings' windows: the two of every section, and two at 16:10 - 1920 x 1200, and 1536 x 960, Jerus's own
     * (his 1928 city's picture is 1916 x 1197 at Windows' 125%: the rail 93 px for 77, the shell 1093 for 874).
     */
    static final double[][] WING_WINDOWS = {WINDOWS[0], WINDOWS[1], {1920, 1200}, {1536, 960}};

    /** The playtest's young town in a window of its own. */
    static void fresh() throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = GameFiles.scratch("drawnedgecheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        quiet(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            b = new PanelBench(g);
        });
        // The fund paid into by the game's own hand (Game.fundPayIn), so it has a worth to chart where the city has cash to pay.
        double paid = FollowBench.fx(() -> g.getCash() > 0 ? g.fundPayIn(g.getCash() * .05) : 0);
        out.println("fixture: the city paid " + Money.money(paid) + " into its fund by hand");
        month();
        month();
    }

    /** The young town's buildings and people PanelPagesCheck.TIMES over, and EACH of the city's own buildings besides: the long figures of a city of millions (PanelPagesCheck's). */
    static void millions() throws Exception {
        FollowBench.fx(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (PanelPagesCheck.TIMES - 1), true);
            for (BuildingsTemplate t : bm.getTemplates()) {
                if (t.getCare() != CareType.NONE || t.getTeaches() != EducationType.NONE || t.getSafety() != SafetyType.NONE
                        || t.getCategory() == BuildingType.INFRASTRUCTURE || t.getCategory() == BuildingType.PORTS) bm.addStack(t, PanelPagesCheck.EACH, true);
            }
            PopulationCohorts people = g.getCohorts();
            double[] saved = people.toSaveArray();
            for (int i = 0; i < saved.length; i++) saved[i] *= PanelPagesCheck.TIMES;
            people.restore(PopulationCohorts.saveBands(), saved);
            return null;
        });
        month();
        month();
        check("fixture: the city has millions of people (" + (long) g.getCohorts().total() + ")", g.getCohorts().total() >= PanelPagesCheck.MILLIONS);
    }

    interface Step { void run() throws Exception; }

    /** A step whose report to the console is kept out of the check's. */
    static void quiet(Step s) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            s.run();
        } finally {
            System.setOut(real);
        }
    }

    static void month() throws Exception { quiet(() -> b.frame.month()); }

    /* ----- 2. the charts ----- */

    /** Months played before each of the fixture's decisions, so the latest flag stands clear of the one before where the plot is wide enough. */
    static final int SPACE = 4;

    /** How many charts, the fund's and the bank's, showed their edge flag's words whole and turned to its left: the case the fixture must cause. */
    static int turnedFund, turnedBank;

    static void charts(String at) throws Exception {
        out.println("--- 2. the charts' words whole inside their plots: " + at + " ---");
        DecisionLog d = g.getDecisions();
        // Months enough since the last decision; then the fund paid into and the bank's preferred shares bought, in the game's own
        // words (Game.fundPayIn's, Game.acceptPreferredOffer's) at the city's own scale, each the latest decision on its chart.
        double size = Math.max(1000, Math.abs(g.getCash()) * .05);
        for (int i = 0; i < SPACE; i++) month();
        FollowBench.fx(() -> { d.record(DecisionLog.FUND, "Paid " + d.amount(size) + " into the fund"); return null; });
        month();
        b.open("finances-the-city-s-fund-portfolio");
        page(at + ", the fund's portfolio", "fund");
        b.wide();
        page(at + ", the fund's portfolio wide", "fund");
        b.frame.key(javafx.scene.input.KeyCode.ESCAPE);
        for (int i = 0; i < SPACE; i++) month();
        FollowBench.fx(() -> { d.record(DecisionLog.BANK, "Bought " + d.amount(size) + " of the bank's preferred shares"); return null; });
        month();
        b.open("bank-commercial-history");
        page(at + ", Bank History", "bank");
        b.wide();
        page(at + ", Bank History wide", "bank");
        b.frame.key(javafx.scene.input.KeyCode.ESCAPE);
    }

    /**
     * The page on show: a chart keyed `key` has a decision's flag at its right edge whose words would pass it drawn to its right;
     * they are drawn whole and turned to its left where the room there holds them, else the flag stands bare; and every word of
     * every chart on show lies inside its plot, whole.
     */
    static void page(String where, String key) throws Exception {
        List<EdgeBench.Chart> cs = EdgeBench.charts(b.frame);
        double[] dl = EdgeBench.flagDials();
        double pad = dl[0], gap = dl[1], pennant = dl[2], off = dl[3];
        int words = 0, flags = 0, bare = 0;
        List<String> outside = new ArrayList<>(), cut = new ArrayList<>();
        EdgeBench.Word edge = null, before = null;
        EdgeBench.Chart edgeChart = null;
        for (EdgeBench.Chart c : cs) {
            EdgeBench.Word prev = null;
            for (EdgeBench.Word wd : c.words()) {
                if ("flag".equals(wd.what())) {
                    flags++;
                    if (c.key().contains(key)) out.printf(Locale.ROOT, "  %s flag at %.1f of [%.1f, %.1f]: \"%s\" drawn [%.1f, %.1f]%n",
                            c.key(), wd.at(), c.left(), c.right(), wd.whole(), wd.x(), wd.text().isEmpty() ? wd.x() : wd.x() + wd.w());
                    // At the edge: drawn to its right, these words would pass the plot's (the condition, caused); bare or drawn.
                    if (c.key().contains(key) && wd.whole().length() > 3 && wd.at() + off * c.r() + wd.w() > c.right() - pad
                            && (edge == null || wd.at() > edge.at())) { edge = wd; before = prev; edgeChart = c; }
                    prev = wd;
                    if (wd.text().isEmpty()) { bare++; continue; }
                    if (!wd.text().equals(wd.whole())) cut.add(c.key() + ": \"" + wd.text() + "\" of \"" + wd.whole() + "\"");
                }
                words++;
                boolean in = wd.x() >= c.left() + pad - PX && wd.x() + wd.w() <= c.right() - pad + PX
                        && wd.x() + wd.w() <= c.width() + PX && wd.y() >= -PX && wd.y() + wd.h() <= c.height() + PX;
                if (!in) outside.add(String.format(Locale.ROOT, "%s %s \"%s\" [%.1f, %.1f] in plot [%.1f, %.1f] of %.0f", c.key(), wd.what(), wd.text(), wd.x(), wd.x() + wd.w(), c.left(), c.right(), c.width()));
            }
        }
        out.printf(Locale.ROOT, "%s: %d charts, %d words drawn, %d flags (%d bare)%n", where, cs.size(), words, flags, bare);
        check(where + ": fixture: a chart of the " + key + "'s has a decision's flag at its right edge, its words wider than the room to its right",
                edge != null, cs.stream().map(EdgeBench.Chart::key).toList().toString());
        if (edge != null) {
            EdgeBench.Word e = edge;
            double r = edgeChart.r(), end = e.at() - off * r;
            // The room on its left: back to the pennant of the flag before and FLAG_WORDS_GAP, or EDGE_PAD inside the plot for the first.
            double floor = before != null ? before.at() + pennant * r + gap : edgeChart.left() + pad;
            boolean room = end - e.w() >= floor;
            String says = String.format(Locale.ROOT, "\"%s\" %.1f wide at [%.1f, %.1f], stem %.1f, room on its left from %.1f", e.text(), e.w(), e.x(), e.x() + e.w(), e.at(), floor);
            if (room) {
                if (key.equals("fund")) turnedFund++; else turnedBank++;
                check(where + ": ...the room on its left holds its words: drawn whole (\"" + e.whole() + "\"), turned to end WORDS_OFF before its stem",
                        e.text().equals(e.whole()) && Math.abs(e.x() + e.w() - end) <= PX, says);
            } else {
                check(where + ": ...neither side holds its words (\"" + e.whole() + "\"): the flag stands bare, its words never cut", e.text().isEmpty(), says);
            }
        }
        check(where + ": every word every chart on show drew lies inside its plot, EDGE_PAD in, and its canvas", outside.isEmpty(), outside.toString());
        check(where + ": every flag's words drawn are its whole words, none cut", cut.isEmpty(), cut.toString());
    }

    /* ----- 3. the toast ----- */

    static void toast(String at) throws Exception {
        out.println("--- 3. the toast clear of the console: " + at + " ---");
        b.frame.open("ground", null, null);
        if (EdgeBench.consoleFolded(b.frame)) EdgeBench.consoleFold(b.frame);
        EdgeBench.raise(b.frame, bankFailed());
        clear(at + ", on the map", false);
        frameWords(at + ", on the map");
        EdgeBench.consoleOpen(b.frame, "quick");
        EdgeBench.raise(b.frame, bankFailed());
        clear(at + ", the console's quick card open by the zoom", false);
        EdgeBench.consoleOpen(b.frame, null);
        b.open("finances-the-city-s-fund-portfolio");
        EdgeBench.raise(b.frame, bankFailed());
        clear(at + ", beside the panel", true);
        frameWords(at + ", beside the panel");
        b.frame.open("ground", null, null);
        EdgeBench.consoleFold(b.frame);
        EdgeBench.raise(b.frame, bankFailed());
        double[] shell = EdgeBench.console(b.frame), column = EdgeBench.toastColumn(b.frame);
        check(at + ", folded: the console stands clear of the toasts' corner, and the toasts keep the foot (lifted 0)",
                shell != null && shell[0] + shell[2] <= column[0] && EdgeBench.toastsLifted(b.frame) == 0,
                "shell " + box(shell) + ", corner from " + column[0] + ", lifted " + EdgeBench.toastsLifted(b.frame));
        EdgeBench.consoleFold(b.frame);
    }

    /** 4. The frame every screen shares, the toast up: none of its words cut, none past the window (ui.EdgeBench.frameCuts()). */
    static void frameWords(String where) throws Exception {
        List<String> cuts = EdgeBench.frameCuts(b.frame);
        check(where + ": the shared frame (the strip, the rail, the needs bar, the alerts, the console, the toasts): no word cut or past the window", cuts.isEmpty(), cuts.toString());
    }

    /** The bank-failed notice as Inbox raises it this month ("resolved"). */
    static Notice bankFailed() { return new Notice("resolved", BANK_FAILED, List.of("The city took the failed bank over."), g.getMonth()); }

    /** The toasts up against the console as it stands: none meets its shell or its card, each in the window; `reaches` asserts the console reaches their corner. */
    static void clear(String where, boolean reaches) throws Exception {
        List<double[]> ts = EdgeBench.toasts(b.frame);
        double[] shell = EdgeBench.console(b.frame), card = EdgeBench.consoleCard(b.frame), stage = EdgeBench.stage(b.frame);
        double[] column = EdgeBench.toastColumn(b.frame);
        boolean meets = shell != null && shell[0] + shell[2] > column[0];
        out.printf(Locale.ROOT, "%s: %d toasts, shell %s, card %s, corner from %.0f, lifted %.0f%n", where, ts.size(), box(shell), box(card), column[0], EdgeBench.toastsLifted(b.frame));
        check(where + ": fixture: the toast is up and the console on show", !ts.isEmpty() && shell != null, ts.size() + " toasts, shell " + box(shell));
        if (reaches) check(where + ": fixture: the console's shell reaches the toasts' corner (under them, unlifted)", meets, box(shell) + " against " + column[0]);
        if (meets && card == null) check(where + ": ...and the toasts stand lifted the console's CROWN over the foot", EdgeBench.toastsLifted(b.frame) == EdgeBench.CROWN, "lifted " + EdgeBench.toastsLifted(b.frame));
        boolean clearOf = true, inside = true;
        String detail = "";
        for (double[] t : ts) {
            if (shell != null && overlap(t, shell)) { clearOf = false; detail += " toast " + box(t) + " over the shell " + box(shell); }
            if (card != null && overlap(t, card)) { clearOf = false; detail += " toast " + box(t) + " over the card " + box(card); }
            if (t[0] < stage[0] - PX || t[1] < stage[1] - PX || t[0] + t[2] > stage[0] + stage[2] + PX || t[1] + t[3] > stage[1] + stage[3] + PX) { inside = false; detail += " toast " + box(t) + " past the stage " + box(stage); }
        }
        check(where + ": no toast meets the console's shell" + (card != null ? " or its card" : ""), clearOf, detail);
        check(where + ": every toast stands inside the stage (the window right of the rail)", inside, detail);
    }

    /* ----- 5. the console's wings ----- */

    /** YOUR LAST as Jerus's 1928 city had it, beside an empty advice, when its More and chooser slid over the money wing. */
    static final List<String> JERUS_LAST = List.of("Gravel Road", "Paved Road", "Diesel Station");

    /** How many of the city's standing kinds are given as YOUR LAST for its most: more than a wing holds at any window here. */
    static final int MANY = 9;

    /**
     * Section 5: the console unfolded on the map and beside the panel, quick build in the left wing and in the right, as the city
     * has it and with the advice empty and three of its kinds, YOUR LAST 0, Jerus's three and nine: every word, icon and control
     * inside its own wing, none cut, none over words not its own (ui.EdgeBench.wingFaults()); under -Ddrawnedge.pictures=DIR, Jerus's case
     * at 16:10 written there.
     */
    static void wings(String at) throws Exception {
        out.println("--- 5. the console's wings: every word, icon and control inside its own wing, none cut, none over words not its own: " + at + " ---");
        // The kinds Build has a tile for here: Jerus's three where the town can build them, made three with its own; three more
        // for the advice; and YOUR LAST's most, more than any wing holds. None shared, so no pick of one is dropped for the other.
        List<String> kinds = EdgeBench.tiledKinds(b.frame);
        List<String> three = new ArrayList<>();
        for (String k : JERUS_LAST) if (kinds.contains(k)) three.add(k);
        for (String k : kinds) if (three.size() < 3 && !three.contains(k)) three.add(k);
        List<String> rest = new ArrayList<>(kinds);
        rest.removeAll(three);
        List<String> advice = rest.subList(0, Math.min(3, rest.size()));
        List<String> many = new ArrayList<>(three);
        for (String k : rest) if (many.size() < MANY && !advice.contains(k)) many.add(k);
        check(at + ": fixture: Build has tiles for " + (MANY + 3) + " of the city's kinds (" + kinds.size() + "), YOUR LAST's three " + three,
                kinds.size() >= MANY + 3 && three.size() == 3 && advice.size() == 3 && many.size() == MANY);
        int bareAdvice = 0, fullAdvice = 0, trimmed = 0;
        for (boolean panel : List.of(false, true)) {
            if (panel) b.open("finances-the-city-s-fund-portfolio");
            else b.frame.open("ground", null, null);
            if (EdgeBench.consoleFolded(b.frame)) EdgeBench.consoleFold(b.frame);
            for (boolean left : List.of(true, false)) {
                EdgeBench.quickOn(b.frame, left);
                String place = at + (panel ? ", beside the panel" : ", on the map") + ", quick build " + (left ? "left" : "right");
                EdgeBench.quickAs(b.frame, null, null);
                wingCase(place + ", as the city has it");
                for (List<String> given : List.of(List.<String>of(), advice)) for (List<String> last : List.of(List.<String>of(), three, many)) {
                    EdgeBench.quickAs(b.frame, given, last);
                    int[] shown = wingCase(place + ", the advice " + (given.isEmpty() ? "empty" : "three") + ", YOUR LAST given " + last.size());
                    if (given.isEmpty() && shown[0] == 0) bareAdvice++;
                    if (!given.isEmpty() && shown[0] == 3) fullAdvice++;
                    if (last == three && shown[1] == 3) threeLast++;
                    if (last == many && shown[1] < many.size()) trimmed++;
                }
            }
        }
        check(at + ": fixture: the advice empty showed none of its tiles in every case (" + bareAdvice + " of 12)", bareAdvice == 12);
        check(at + ": fixture: the advice's three stood whole somewhere (" + fullAdvice + " of 12)", fullAdvice > 0);
        check(at + ": fixture: YOUR LAST given " + MANY + " was cut to the wing's room in every case (" + trimmed + " of 8)", trimmed == 8);
        String pictures = System.getProperty("drawnedge.pictures");
        if (pictures != null && at.startsWith("the young town") && b.frame.window()[1] * 16 == b.frame.window()[0] * 10) {
            b.frame.open("ground", null, null);
            EdgeBench.quickOn(b.frame, true);
            EdgeBench.quickAs(b.frame, List.of(), three);
            double[] w = b.frame.window();
            java.io.File file = new java.io.File(pictures, String.format(Locale.ROOT, "console-advice-empty-last-three-%.0fx%.0f.png", w[0], w[1]));
            EdgeBench.picture(b.frame, file);
            out.println("picture: " + file + " (" + java.util.Arrays.toString(EdgeBench.quickShown(b.frame)) + " advised, last)");
        }
        EdgeBench.quickAs(b.frame, null, null);
        EdgeBench.quickOn(b.frame, true);
    }

    /** One case of section 5: what quick build shows, and the wings' faults, none. */
    static int[] wingCase(String where) throws Exception {
        int[] shown = EdgeBench.quickShown(b.frame);
        List<String> faults = EdgeBench.wingFaults(b.frame);
        check(where + " (" + shown[0] + " advised, " + shown[1] + " last shown): all inside its own wing, none cut, none over words",
                faults.isEmpty(), faults.subList(0, Math.min(4, faults.size())) + (faults.size() > 4 ? " and " + (faults.size() - 4) + " more" : ""));
        String pictures = System.getProperty("drawnedge.pictures");
        if (pictures != null && !faults.isEmpty() && faultPictures < 6) {
            java.io.File file = new java.io.File(pictures, "console-fault-" + (++faultPictures) + ".png");
            EdgeBench.picture(b.frame, file);
            out.println("picture: " + file + " for " + where + ": " + faults);
        }
        return shown;
    }

    /** Under -Ddrawnedge.pictures, how many of section 5's faulty cases are pictured (the first six). */
    static int faultPictures;

    static boolean overlap(double[] a, double[] z) {
        return a[0] < z[0] + z[2] && z[0] < a[0] + a[2] && a[1] < z[1] + z[3] && z[1] < a[1] + a[3];
    }

    static String box(double[] r) { return r == null ? "none" : String.format(Locale.ROOT, "[%.0f, %.0f, %.0f x %.0f]", r[0], r[1], r[2], r[3]); }
}
