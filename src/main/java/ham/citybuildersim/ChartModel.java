package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.DoubleUnaryOperator;

/**
 * What a time chart shows, as numbers: the window of months it looks at and
 * how a drag, a wheel, a range button and the overview move it; the ticks on
 * its two axes; and the bands, the episodes and the decisions it lays over
 * the lines (0.7.23). Since 0.7.50 also what a chart draws from: the copy
 * of the months and every series it keeps from the moment it is handed
 * them, and the stack's runs and reach (WHAT A CHART DRAWS FROM).
 *
 * WHY THIS EXISTS
 *
 * Jerus, on the play-through: "in teh graphs you should be able to pan the
 * chart just like yahoo finance does ... and like also the crisis labels and
 * all, dont you think that it should be more clear". The chart he was looking
 * at was a JavaFX LineChart on a window picked from three chips, with no year
 * on its axis and grey bands nothing named. Pan and zoom are arithmetic on a
 * window of months; year ticks are arithmetic on a calendar; which band is
 * which and where a flag goes are lists. None of it needs a toolkit, and all
 * of it can be wrong in a way a player only notices years into a city - a
 * window that drifts past the newest month, an axis that loses its years at
 * one zoom, a band named after the wrong recession. So it lives here, where
 * ChartCheck can hold it to its arithmetic without a screen, and the
 * interface (ui.TimeChart) draws what it says.
 *
 * NOTHING HERE DECIDES WHAT HAPPENED. The bands are YearBook.recessions(),
 * the spans YearBook.episodes() and the flags the DecisionLog's entries, as
 * they are; this class only says where on the chart each one goes.
 */
public final class ChartModel {

    /** The fewest months the main chart can be zoomed down to: half a year, seven points. */
    public static final int MIN_SPAN = 6;

    /** The range buttons, in months: one, five, ten and fifty years; "All" is the whole history. */
    public static final int[] RANGES = {12, 60, 120, 600};

    /** What the range buttons say, in RANGES' order, then the whole history's. */
    public static final String[] RANGE_NAMES = {"1Y", "5Y", "10Y", "50Y", "All"};

    /** The range that means the whole history. */
    public static final int ALL = Integer.MAX_VALUE;

    /** The range a chart opens on: ten years, what City History drew before it had buttons. */
    public static final int DEFAULT_RANGE = 120;

    /** What one notch of the wheel leaves in view, zooming in; zooming out is its inverse. */
    public static final double ZOOM_STEP = 0.85;

    /** The least room, in pixels, between two year labels: a "2141" and a gap. */
    public static final double YEAR_LABEL_PX = 46;

    /** The least room between two month labels: a "Mar" and a gap. Below it a zoomed-in axis shows years only. */
    public static final double MONTH_LABEL_PX = 36;

    /** The year steps the axis may label, smallest first: every year, every second, every fifth... */
    static final int[] YEAR_STEPS = {1, 2, 5, 10, 20, 25, 50, 100, 200, 250, 500, 1000};

    /** The month steps a zoomed-in axis may label between its years: monthly, two-monthly, quarterly - no coarser, or ten years across a wide screen would be half-years. */
    static final int[] MONTH_STEPS = {1, 2, 3};

    /** Headroom a value axis leaves above and below what is drawn, as a share of the range: a line at its extreme is not drawn along the frame. */
    public static final double AXIS_PAD = .06;

    /** The own-pane rule's third (UX23-C): two lines of one unit share an axis only while the one that moves less in the window moves at least this share as far as the other; under it, it gets a pane of its own, so it is not drawn flat beside the big mover. */
    public static final double OWN_PANE_SHARE = 1.0 / 3;

    /** The share a line already in a pane of its own must move again, as far as the line it left, before it rejoins that axis (UX23-C's review, P3): above OWN_PANE_SHARE, so a line near the third does not flip panes as months land. */
    public static final double OWN_PANE_REJOIN = 0.4;

    /* =====================================================================
       THE WINDOW

       Months on the history's own axis, as doubles: a drag moves the window
       by a fraction of a month as smoothly as the pointer moves. It never
       leaves the data - a pan stops at either end, a zoom stops at
       MIN_SPAN and at the whole history - and it FOLLOWS the newest month
       while its right edge is on it, so a running clock does not leave the
       player looking at last year.
       ===================================================================== */

    private double first, last;
    private double lo, hi;
    private int range = DEFAULT_RANGE;
    private boolean placed;

    /**
     * Whether the player has moved the window by hand - a drag, a wheel, the
     * overview - since the last range button or double-click. Until then the
     * window IS its range (after the docs pass): every month that lands it is
     * the last `range` months again, or everything while the history is
     * younger than that. A city first opened at month 30 used to keep "all"
     * for ever, because all was what its range showed that day.
     */
    private boolean touched;

    /**
     * The months the data covers, first to last - every rebuild hands it the
     * history's axis. A window still on its range is that range again: the
     * last `range` months, or the whole history while it is younger. One the
     * player moved by hand follows the newest month if its right edge was on
     * it, stays where it was put if not, and keeps showing everything if he
     * zoomed or dragged it out to everything.
     */
    public void setData(int firstMonth, int lastMonth) {
        double was = last;
        boolean all = placed && lo <= first + 1e-9 && hi >= last - 1e-9;
        boolean following = placed && hi >= last - 1e-9;
        first = firstMonth;
        last = Math.max(firstMonth, lastMonth);
        // Not yet placed, or placed by a range and not moved since: the range, as the history stands now.
        if (!placed || !touched) {
            placed = true;
            showRange(range);
            return;
        }
        // Moved by hand: everything stays everything only because the player
        // zoomed or dragged it there; on the newest month it follows; else it stays.
        if (all) {
            lo = first;
            hi = last;
        } else if (following) {
            double by = last - was;
            lo += by;
            hi += by;
        }
        clamp();
    }

    /** A range button: the last `months` months, ending at the newest; ALL is everything. Remembered for reset(). */
    public void showRange(int months) {
        range = months;
        touched = false;
        if (months == ALL || months >= last - first + 1) {
            lo = first;
            hi = last;
        } else {
            hi = last;
            lo = last - (months - 1);
        }
        clamp();
    }

    /** The double-click: back to the last range picked, ending at the newest month. */
    public void reset() { showRange(range); }

    /** A drag: the window moved by this many months, stopped at either end of the data. */
    public void pan(double months) {
        if (!Double.isFinite(months)) return;
        touched = true;
        lo += months;
        hi += months;
        clamp();
    }

    /**
     * A wheel notch: the window `factor` times as wide, about the month under
     * the pointer, which stays under it. Below one zooms in.
     */
    public void zoom(double factor, double anchorMonth) {
        if (!(factor > 0) || !Double.isFinite(factor)) return;
        double span = hi - lo;
        double total = last - first;
        if (!(span > 0)) return;
        touched = true;
        double want = Math.max(Math.min(MIN_SPAN, total), Math.min(total, span * factor));
        double a = Math.max(lo, Math.min(hi, Double.isFinite(anchorMonth) ? anchorMonth : (lo + hi) / 2));
        double newLo = a - (a - lo) * (want / span);
        lo = newLo;
        hi = newLo + want;
        clamp();
    }

    /** The overview's handles and its window: an explicit window, held to the data. */
    public void setWindow(double from, double to) {
        if (!Double.isFinite(from) || !Double.isFinite(to)) return;
        touched = true;
        lo = Math.min(from, to);
        hi = Math.max(from, to);
        clamp();
    }

    /**
     * An exact window, to the month (UX23-C): from and to, typed in the toolbar's two boxes or dragged
     * as a span on the overview. Both ends are whole months inside the data - a month typed before the
     * first starts at the first, one past the newest ends at the newest - put in order; a span shorter
     * than MIN_SPAN (or the whole of a shorter history) is widened past its end, then before its start,
     * in whole months still. A window that ends on the newest month follows it as months land, as a
     * window dragged there does; one that ends earlier stays where it was put.
     */
    public void setExact(int from, int to) {
        int start = (int) Math.round(first), end = (int) Math.round(last);
        int a = Math.max(start, Math.min(Math.min(from, to), end));
        int z = Math.max(start, Math.min(Math.max(from, to), end));
        int least = Math.min(MIN_SPAN, end - start);
        if (z - a < least) {
            z = Math.min(end, a + least);
            a = Math.max(start, z - least);
        }
        touched = true;
        lo = a;
        hi = z;
    }

    /** Holds the window inside the data and at least MIN_SPAN wide (or the whole of a shorter history). */
    private void clamp() {
        double total = last - first;
        if (!(total > 0)) { lo = first; hi = last; return; }
        double minSpan = Math.min(MIN_SPAN, total);
        double span = hi - lo;
        if (!(span >= minSpan)) {
            double mid = (lo + hi) / 2;
            lo = mid - minSpan / 2;
            hi = mid + minSpan / 2;
            span = minSpan;
        }
        if (span >= total) { lo = first; hi = last; return; }
        if (lo < first) { hi += first - lo; lo = first; }
        if (hi > last)  { lo -= hi - last;  hi = last; }
    }

    public double lo()     { return lo; }
    public double hi()     { return hi; }
    public double span()   { return hi - lo; }
    public double first()  { return first; }
    public double last()   { return last; }
    public int range()     { return range; }

    /** Whether the window is its range - set by a range button or a double-click and not moved by hand since: the button the chart lights. */
    public boolean onRange() { return placed && !touched; }

    /** Whether the window shows the whole history. */
    public boolean showsAll() { return lo <= first + 1e-9 && hi >= last - 1e-9; }

    /** The first and last whole months inside the window. */
    public int firstMonthShown() { return (int) Math.ceil(lo - 1e-9); }
    public int lastMonthShown()  { return (int) Math.floor(hi + 1e-9); }

    /** How many months the window shows, its two ends included. */
    public int monthsShown() { return Math.max(0, lastMonthShown() - firstMonthShown() + 1); }

    /* =====================================================================
       FROM MONTHS TO PIXELS, AND BACK
       ===================================================================== */

    /** Where a month falls across a plot `width` wide starting at `left`, for a window lo..hi. */
    public static double x(double month, double lo, double hi, double left, double width) {
        return hi > lo ? left + (month - lo) / (hi - lo) * width : left + width / 2;
    }

    /** ...and the month under a pixel. */
    public static double month(double x, double lo, double hi, double left, double width) {
        return width > 0 ? lo + (x - left) / width * (hi - lo) : lo;
    }

    /** The index of the month on the axis nearest this one, or -1 for an empty axis. The axis must be ascending. */
    public static int nearest(List<Integer> months, double month) {
        if (months == null || months.isEmpty()) return -1;
        int a = 0, b = months.size() - 1;
        if (month <= months.get(a)) return a;
        if (month >= months.get(b)) return b;
        while (b - a > 1) {
            int m = (a + b) >>> 1;
            if (months.get(m) <= month) a = m; else b = m;
        }
        return month - months.get(a) <= months.get(b) - month ? a : b;
    }

    /** The lowest and highest of a series inside the window, {low, high}; low above high when nothing is recorded there. */
    public static double[] reach(double[] values, List<Integer> months, double lo, double hi) {
        double low = Double.MAX_VALUE, high = -Double.MAX_VALUE;
        for (int i = 0; i < values.length && i < months.size(); i++) {
            int m = months.get(i);
            if (m < lo - 1e-9 || m > hi + 1e-9 || Double.isNaN(values[i])) continue;
            low = Math.min(low, values[i]);
            high = Math.max(high, values[i]);
        }
        return new double[] {low, high};
    }

    /** How many months one drawn point stands for, so a line has at most one point a pixel. */
    public static int bucket(double months, double pixels) {
        if (!(pixels >= 1)) return 1;
        return Math.max(1, (int) Math.ceil(months / pixels));
    }

    /* =====================================================================
       WHAT A CHART DRAWS FROM: ONE SNAPSHOT, FIXED WHEN IT IS HANDED OVER
       (0.7.50)

       Jerus's game froze on Government with the pointer resting on the
       layers chart while the clock ran. The chart kept the history's month
       list itself - the list the history adds a month to - and the stack's
       layers as the arrays they were on the day: a month landed, the list
       grew under a chart still on screen, and the next redraw read one month
       past the end of the layers ("Index 384 out of bounds for length
       384"). That redraw was the pointer leaving the chart as the page was
       torn down, inside JavaFX's own removal of it.

       So a chart copies what it is handed: the months, and every series - a
       line's values, a stack's layers - cut, or padded with NaN (not
       recorded), to exactly as many months. Every index a drawing walks is
       then inside every array by construction, however the history grows
       afterwards. The stack's arithmetic, where the walk threw, is here as
       well, every index bounded by the months and by the layer, so
       ChartCheck can walk it the way the chart does.
       ===================================================================== */

    /** The months a chart draws on, copied: the caller's list can grow afterwards without moving them. */
    public static List<Integer> fixedMonths(List<Integer> months) {
        return months == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(months));
    }

    /** A series as a chart keeps it: a copy exactly n long, cut where it is longer and NaN (not recorded) where it is shorter. */
    public static double[] aligned(double[] values, int n) {
        double[] out = new double[Math.max(0, n)];
        int have = values == null ? 0 : Math.min(values.length, out.length);
        if (have > 0) System.arraycopy(values, 0, out, 0, have);
        java.util.Arrays.fill(out, have, out.length, Double.NaN);
        return out;
    }

    /** ...each of several (a stack's layers), every one its own copy; null stays null. */
    public static double[][] aligned(double[][] series, int n) {
        if (series == null) return null;
        double[][] out = new double[series.length][];
        for (int k = 0; k < series.length; k++) out[k] = aligned(series[k], n);
        return out;
    }

    /** A series' value at index i, or NaN off either end: what a readout says of a month the series does not reach. */
    public static double at(double[] values, int i) {
        return values != null && i >= 0 && i < values.length ? values[i] : Double.NaN;
    }

    /**
     * Layer p of a stack as the chart fills it: one run for each unbroken
     * stretch of months within a month of lo..hi (so the fill reaches the
     * plot's edges), each point {month, top, bottom} in plotted units - the
     * layers under it summed from zero through toPlot. A month where this
     * layer or one under it is not recorded breaks the run, and so does a
     * month a layer does not reach.
     */
    public static List<List<double[]>> stackRuns(List<Integer> months, double[][] layers, int p,
                                                 double lo, double hi, DoubleUnaryOperator toPlot) {
        List<List<double[]>> runs = new ArrayList<>();
        if (months == null || layers == null || p < 0 || p >= layers.length) return runs;
        List<double[]> run = new ArrayList<>();
        for (int i = 0; i <= months.size(); i++) {
            boolean in = i < months.size() && months.get(i) >= lo - 1 && months.get(i) <= hi + 1;
            double under = 0, upper = Double.NaN;
            if (in) {
                boolean whole = true;
                double sum = 0;
                for (int q = 0; q <= p; q++) {
                    double v = at(layers[q], i);
                    if (Double.isNaN(v)) { whole = false; break; }
                    if (q == p) under = sum;
                    sum += toPlot.applyAsDouble(v);
                }
                if (whole) upper = sum;
            }
            if (!Double.isNaN(upper)) {
                run.add(new double[] {months.get(i), upper, under});
            } else if (!run.isEmpty()) {
                runs.add(run);
                run = new ArrayList<>();
            }
        }
        return runs;
    }

    /**
     * The lowest and highest the first `count` layers of a stack reach,
     * summed from zero, inside lo..hi: {low, high} in plotted units, zero
     * always between them - what the stack's axis has to hold. A month a
     * layer does not record (or reach) skips that layer.
     */
    public static double[] stackReach(List<Integer> months, double[][] layers, int count,
                                      double lo, double hi, DoubleUnaryOperator toPlot) {
        double low = 0, high = 0;
        if (months == null || layers == null) return new double[] {low, high};
        int n = Math.min(count, layers.length);
        for (int i = 0; i < months.size(); i++) {
            int m = months.get(i);
            if (m < lo - 1e-9 || m > hi + 1e-9) continue;
            double sum = 0;
            for (int p = 0; p < n; p++) {
                double v = at(layers[p], i);
                if (Double.isNaN(v)) continue;
                sum += toPlot.applyAsDouble(v);
                low = Math.min(low, sum);
                high = Math.max(high, sum);
            }
        }
        return new double[] {low, high};
    }

    /* =====================================================================
       THE TIME AXIS

       Years, always: the step is the smallest of YEAR_STEPS whose labels
       clear YEAR_LABEL_PX. Zoomed in far enough that a month clears
       MONTH_LABEL_PX, the months between them are labelled too ("Mar").
       And no window is left without a year: one too short to hold a
       January has its first tick labelled with month and year ("Mar 2141").
       ===================================================================== */

    /** One tick on the time axis: the month it marks, its label, and whether it is a year's. */
    public record Tick(double month, String label, boolean year) { }

    /** The ticks for a window lo..hi drawn `pixels` wide, in order. Never without a year in a label. */
    public static List<Tick> timeTicks(double lo, double hi, double pixels) {
        List<Tick> out = new ArrayList<>();
        if (!(hi > lo) || !(pixels > 0)) {
            int m = (int) Math.round(lo);
            out.add(new Tick(m, CityCalendar.formatShort(m), true));
            return out;
        }
        double perPixel = (hi - lo) / pixels;
        int yearStep = YEAR_STEPS[YEAR_STEPS.length - 1];
        for (int s : YEAR_STEPS) {
            if (s * 12 / perPixel >= YEAR_LABEL_PX) { yearStep = s; break; }
        }
        int monthStep = 0;
        if (yearStep == 1) {
            for (int s : MONTH_STEPS) {
                if (s / perPixel >= MONTH_LABEL_PX) { monthStep = s; break; }
            }
        }
        int from = (int) Math.ceil(lo - 1e-9), to = (int) Math.floor(hi + 1e-9);
        if (monthStep > 0) {
            for (int m = from; m <= to; m++) {
                int moy = CityCalendar.monthOfYear(m);
                if (moy == 1) out.add(new Tick(m, String.valueOf(CityCalendar.yearOf(m)), true));
                else if ((moy - 1) % monthStep == 0) out.add(new Tick(m, CityCalendar.shortMonthName(m), false));
            }
        } else {
            int y0 = CityCalendar.yearOf(Math.max(1, from)), y1 = CityCalendar.yearOf(Math.max(1, to)) + 1;
            for (int y = y0 - (Math.floorMod(y0, yearStep)); y <= y1; y += yearStep) {
                int m = 1 + 12 * (y - CityCalendar.EPOCH_YEAR);
                if (m < from || m > to || m < 1) continue;
                out.add(new Tick(m, String.valueOf(y), true));
            }
        }
        // No year in view: the first tick says its year, or a tick is put where one fits.
        boolean anyYear = false;
        for (Tick t : out) if (t.year()) { anyYear = true; break; }
        if (!anyYear) {
            if (out.isEmpty()) {
                int m = Math.max(1, Math.min(to, Math.max(from, (int) Math.round((lo + hi) / 2))));
                out.add(new Tick(m, CityCalendar.formatShort(m), true));
            } else {
                Tick t = out.get(0);
                out.set(0, new Tick(t.month(), CityCalendar.formatShort((int) t.month()), true));
            }
        }
        return out;
    }

    /* =====================================================================
       A VALUE AXIS

       One, two or five times a power of ten - the only steps a reader can
       add up - with the bounds snapped outward to the step and AXIS_PAD of
       air. FROM ZERO for an axis whose zero means something - a rate, a
       share - when nothing on it is negative: a 3% rate is drawn near the
       top of a 0-3.5% axis, not across the middle of a 2-4% one. That is
       also the two-axis fix: in a new city the rate and the price level were
       both flat, both axes centred their line, and the two lay on each
       other; each axis now takes its own scale, and a rate's starts at zero.
       ===================================================================== */

    /** A value axis: its bottom, its top and the step between its gridlines, in the axis's units. */
    public record Scale(double low, double high, double step) {
        /** The gridlines, bottom to top. */
        public List<Double> ticks() {
            List<Double> out = new ArrayList<>();
            if (!(step > 0) || !(high > low)) return out;
            int n = (int) Math.round((high - low) / step);
            for (int k = 0; k <= n && k <= 1000; k++) out.add(low + k * step);
            return out;
        }
        /** Where a value falls on a plot `height` tall whose bottom is at `bottom` (pixels grow down). */
        public double y(double v, double bottom, double height) {
            return high > low ? bottom - (v - low) / (high - low) * height : bottom - height / 2;
        }
    }

    /** One, two or five times a power of ten, at least `raw`. */
    public static double niceStep(double raw) {
        if (!(raw > 0) || !Double.isFinite(raw)) return 1;
        double power = Math.pow(10, Math.floor(Math.log10(raw)));
        double n = raw / power;
        return (n <= 1 + 1e-9 ? 1 : n <= 2 + 1e-9 ? 2 : n <= 5 + 1e-9 ? 5 : 10) * power;
    }

    /**
     * A nice scale over low..high, about `ticks` gridlines, from zero when
     * asked and nothing is negative. A series that never goes under zero
     * never gets a floor under it, asked or not (PT1: a city's population
     * from its founding read -100 at the bottom of the axis). Low above high
     * - nothing drawn - is 0..1, unlabelled by the caller.
     */
    public static Scale niceScale(double low, double high, int ticks, boolean fromZero) {
        if (!(high >= low) || !Double.isFinite(low) || !Double.isFinite(high)) return new Scale(0, 1, .25);
        boolean zeroFloor = fromZero && low >= 0;
        if (zeroFloor) low = 0;
        double pad = high > low ? (high - low) * AXIS_PAD : (low != 0 ? Math.abs(low) * .1 : 1);
        double a = zeroFloor ? 0 : low >= 0 ? Math.max(0, low - pad) : low - pad, b = high + pad;
        double step = niceStep((b - a) / Math.max(1, ticks));
        a = Math.floor(a / step + 1e-9) * step;
        b = Math.ceil(b / step - 1e-9) * step;
        if (!(b > a)) b = a + step;
        return new Scale(a, b, step);
    }

    /** A log axis over these LOGARITHMS: whole powers of ten, a gridline each. */
    public static Scale logScale(double lowLog, double highLog) {
        if (!(highLog >= lowLog)) return new Scale(0, 1, 1);
        double a = Math.floor(lowLog), b = Math.ceil(highLog);
        if (b <= a) b = a + 1;
        return new Scale(a, b, 1);
    }

    /* =====================================================================
       WHAT IS LAID OVER THE LINES
       ===================================================================== */

    /** The recession bands, exactly YearBook.recessions(), each with its depth and the episode whose name it carries. */
    public static List<YearBook.Band> bands(HistorySave h) { return YearBook.recessionBands(h); }

    /** The spans on the episode lane, exactly YearBook.episodes(), oldest first. */
    public static List<YearBook.Episode> episodes(HistorySave h) { return YearBook.episodes(h); }

    /**
     * Which row of the episode lane each episode sits on: the first row
     * whose last span ended before this one began, so two that overlap - a
     * treasury crisis inside a recession - never share a row.
     */
    public static int[] lanes(List<YearBook.Episode> episodes) {
        int[] row = new int[episodes.size()];
        List<Integer> ends = new ArrayList<>();
        for (int i = 0; i < episodes.size(); i++) {
            YearBook.Episode e = episodes.get(i);
            int r = 0;
            while (r < ends.size() && ends.get(r) >= e.fromMonth()) r++;
            if (r == ends.size()) ends.add(e.toMonth()); else ends.set(r, e.toMonth());
            row[i] = r;
        }
        return row;
    }

    /** How many rows lanes() used. */
    public static int laneCount(int[] rows) {
        int n = 0;
        for (int r : rows) n = Math.max(n, r + 1);
        return n;
    }

    /** One flag on the decision lane: a month and everything decided in it, in the order it was decided. */
    public record Flag(int month, List<DecisionLog.Entry> entries) {
        public int count() { return entries.size(); }
    }

    /** The log's entries as flags: one a month, many decisions in one month one flag with a count; oldest first. */
    public static List<Flag> flags(DecisionLog log) {
        List<Flag> out = new ArrayList<>();
        if (log == null) return out;
        Map<Integer, List<DecisionLog.Entry>> byMonth = new TreeMap<>();
        for (DecisionLog.Entry e : log.entries()) byMonth.computeIfAbsent(e.month(), m -> new ArrayList<>()).add(e);
        for (Map.Entry<Integer, List<DecisionLog.Entry>> m : byMonth.entrySet()) {
            out.add(new Flag(m.getKey(), Collections.unmodifiableList(m.getValue())));
        }
        return out;
    }

    /**
     * The log's entries and `more` as flags, one a month (R5): City History's lane carries the discoveries (ResearchView.flagEntries()) beside the
     * decisions, which the log does not hold, so a month with both is ONE flag with both in it, the month's decisions first in the log's order and then
     * `more` in its order. Oldest month first. A null log or a null `more` reads as none.
     */
    public static List<Flag> flags(DecisionLog log, List<DecisionLog.Entry> more) {
        List<Flag> out = new ArrayList<>();
        Map<Integer, List<DecisionLog.Entry>> byMonth = new TreeMap<>();
        if (log != null) for (DecisionLog.Entry e : log.entries()) byMonth.computeIfAbsent(e.month(), m -> new ArrayList<>()).add(e);
        if (more != null) {
            for (DecisionLog.Entry e : more) if (e != null) byMonth.computeIfAbsent(e.month(), m -> new ArrayList<>()).add(e);
        }
        for (Map.Entry<Integer, List<DecisionLog.Entry>> m : byMonth.entrySet()) {
            out.add(new Flag(m.getKey(), Collections.unmodifiableList(m.getValue())));
        }
        return out;
    }

    /**
     * ...of one kind only (0.7.32): the Finances tab's chart of what the city
     * owes and its rate carries the BORROWING decisions alone - an issue, a
     * buyback, the rollover's setting, a default abroad. A kind nobody records
     * gives none.
     */
    public static List<Flag> flags(DecisionLog log, String kind) {
        List<Flag> out = new ArrayList<>();
        if (log == null || kind == null) return out;
        Map<Integer, List<DecisionLog.Entry>> byMonth = new TreeMap<>();
        for (DecisionLog.Entry e : log.entries()) {
            if (kind.equals(e.kind())) byMonth.computeIfAbsent(e.month(), m -> new ArrayList<>()).add(e);
        }
        for (Map.Entry<Integer, List<DecisionLog.Entry>> m : byMonth.entrySet()) {
            out.add(new Flag(m.getKey(), Collections.unmodifiableList(m.getValue())));
        }
        return out;
    }

    /**
     * ...of several kinds, one flag a month (0.7.33): the Bank tab's rates
     * carry the CENTRAL_BANK decisions that move the policy rate under them
     * and the BANK ones - a rescue, the preferred offer - in one lane, so a
     * month with both is one flag with both in it, not two drawn on top of
     * each other.
     */
    public static List<Flag> flagsOf(DecisionLog log, String... kinds) {
        List<Flag> out = new ArrayList<>();
        if (log == null || kinds == null || kinds.length == 0) return out;
        java.util.Set<String> wanted = new java.util.HashSet<>(java.util.Arrays.asList(kinds));
        Map<Integer, List<DecisionLog.Entry>> byMonth = new TreeMap<>();
        for (DecisionLog.Entry e : log.entries()) {
            if (wanted.contains(e.kind())) byMonth.computeIfAbsent(e.month(), m -> new ArrayList<>()).add(e);
        }
        for (Map.Entry<Integer, List<DecisionLog.Entry>> m : byMonth.entrySet()) {
            out.add(new Flag(m.getKey(), Collections.unmodifiableList(m.getValue())));
        }
        return out;
    }

    /**
     * The flags as the lane can draw them (0.7.37): a flag from before the
     * axis's first month - the founding month's, which the history does not
     * record, so no window reaches it - is moved onto that first month and
     * merged with any flag already there, every entry keeping its own month
     * (the card says it). Until then the dials a player set before pressing
     * play were in the log and on no lane (City History's spec, B4).
     */
    public static List<Flag> onAxis(List<Flag> flags, int firstMonth) {
        List<Flag> out = new ArrayList<>();
        if (flags == null) return out;
        List<DecisionLog.Entry> first = new ArrayList<>();
        for (Flag f : flags) if (f.month() < firstMonth) first.addAll(f.entries());
        for (Flag f : flags) if (f.month() == firstMonth) first.addAll(f.entries());
        if (!first.isEmpty()) out.add(new Flag(firstMonth, Collections.unmodifiableList(first)));
        for (Flag f : flags) if (f.month() > firstMonth) out.add(f);
        return out;
    }

    /** Flags drawn as one: at the first one's month, so many months packed under one pixel read as one count. */
    public record Cluster(int month, List<Flag> flags) {
        public int count() {
            int n = 0;
            for (Flag f : flags) n += f.count();
            return n;
        }
    }

    /**
     * The flags inside the window, each month's one flag, and a flag that
     * would sit within `gapPx` of the FIRST flag of the group before it drawn
     * in that group, as one: the decision lane of a long city zoomed out is a
     * row of counts, not a smear.
     */
    public static List<Cluster> clusters(List<Flag> flags, double lo, double hi, double pixels, double gapPx) {
        List<Cluster> out = new ArrayList<>();
        List<Flag> run = null;
        double runX = 0;
        for (Flag f : flags) {
            if (f.month() < lo - 1e-9 || f.month() > hi + 1e-9) continue;
            double x = x(f.month(), lo, hi, 0, pixels);
            if (run != null && x - runX < gapPx) { run.add(f); continue; }
            if (run != null) out.add(new Cluster(run.get(0).month(), run));
            run = new ArrayList<>();
            run.add(f);
            runX = x;
        }
        if (run != null) out.add(new Cluster(run.get(0).month(), run));
        return out;
    }

    /* ----------------------- the basket's links (0.7.45) -----------------------
       A mark is not a decision: it is something the model did on its own
       that a line on the chart answers to - here the month the basket was
       struck again (PriceIndex, THE BASKET IS CHAINED), when every
       component's weight moved at once and the index ran on unbroken. The
       big chart draws them as hairlines over the plot, not on the decision
       lane (the UI spec's D12). */

    /** One mark over the plot: its month and what it says. */
    public record Mark(int month, String words) { }

    /**
     * The months the basket was linked, oldest first, each with what it says:
     * every link the history's basketLinkedAt names (recorded since 0.7.45),
     * at its own month while that month is on the axis, and the link in force
     * (PriceIndex.getLinkedMonth()) - which on a city older than the series is
     * the only one it can name. The weights are those the history recorded
     * with it, or the basket's own for the link in force; the level is the
     * index in the month of the link.
     */
    public static List<Mark> basketLinks(HistorySave h, PriceIndex px) {
        List<Mark> out = new ArrayList<>();
        if (h == null) return out;
        List<Integer> months = h.getMonth();
        double[] linkedAt = h.aligned("basketLinkedAt");
        double[] index = h.aligned("priceIndex");
        double[][] weights = new double[PriceIndex.COMPONENTS][];
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) weights[k] = h.aligned(HistorySave.weightKey(k));
        java.util.Set<Integer> named = new java.util.TreeSet<>();
        // Every link the line names, the first recorded one too (a save's link in the month recording
        // began has no month before it to differ from), at its own month while that is on the axis.
        int last = -1;
        for (int i = 0; i < linkedAt.length; i++) {
            if (!(linkedAt[i] > 0)) continue;
            int month = (int) Math.round(linkedAt[i]);
            if (month == last) continue;
            last = month;
            if (months.isEmpty() || month < months.get(0) || !named.add(month)) continue;
            int at = months.indexOf(month);
            double level = at >= 0 ? index[at] : Double.NaN;
            double[] w = new double[PriceIndex.COMPONENTS];
            for (int k = 0; k < PriceIndex.COMPONENTS; k++) w[k] = weights[k][i];
            out.add(new Mark(month, linkWords(w, level, Double.isFinite(level) && Math.abs(level - 1) < 1e-9)));
        }
        if (px != null && px.isBased() && !px.isLinkPending() && !named.contains(px.getLinkedMonth())
                && !months.isEmpty() && px.getLinkedMonth() >= months.get(0)) {
            double[] w = new double[PriceIndex.COMPONENTS];
            for (int k = 0; k < PriceIndex.COMPONENTS; k++) w[k] = px.getWeight(k);
            out.add(new Mark(px.getLinkedMonth(), linkWords(w, px.getLink(), px.getLink() == 1)));
        }
        out.sort((a, b) -> Integer.compare(a.month(), b.month()));
        return out;
    }

    /** What a link's mark says: the weights it struck and the level it opened at. */
    static String linkWords(double[] weights, double level, boolean first) {
        StringBuilder s = new StringBuilder(first ? "the basket fixed on what the city spent: "
                : "the basket struck again on what the city spent: ");
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) {
            if (k > 0) s.append(" · ");
            double w = Double.isNaN(weights[k]) ? 0 : weights[k];
            s.append(PriceIndex.COMPONENT_NAMES[k]).append(' ').append(Math.round(w * 100)).append('%');
        }
        if (!first && Double.isFinite(level)) s.append(String.format(" · the level runs on unbroken at %.4f", level));
        return s.toString();
    }

    /* =====================================================================
       THE CHART FOR EVERY CHART (UX23-C)

       Jerus, 12-02: "Graph is customizable right? Aka exact timefrane and
       all? Ability to put multiple stuff and for example even if two are
       percentages one doesn't get flattened", and "Also one can still select
       specific stuff not just the defaults right?". Every time chart in the
       game is a ui.TimeChart over one of these windows, so what he asked for
       is built once, here and there: the exact window (setExact(), and the
       typed month parseMonth() reads), the panes a line gets when sharing an
       axis would draw it flat (lay(), against OWN_PANE_SHARE), the index
       switch (indexed()), and what the player made of each chart kept for
       the session by its key (Setup) - never in the save.

       The squashed chart this replaces drew three units or more each from 0
       to 100 of its own range: shapes, with no figure on its axis that meant
       anything. A pane keeps every line in its own unit on a real axis, under
       the one time axis the rest share.
       ===================================================================== */

    /**
     * A month as the player types it into a window's box, or -1 when it is not one: "Mar 2093" or
     * "March 2093" (any case), "3/2093", "2093-03", or a year alone - its January for a window's start,
     * its December for its end (`end`).
     */
    public static int parseMonth(String text, boolean end) {
        if (text == null) return -1;
        String t = text.trim().toLowerCase(java.util.Locale.ROOT).replace(',', ' ');
        if (t.isEmpty()) return -1;
        try {
            if (t.matches("\\d{3,4}")) return monthOf(Integer.parseInt(t), end ? 12 : 1);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2})\\s*/\\s*(\\d{3,4})").matcher(t);
            if (m.matches()) return monthOf(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)));
            m = java.util.regex.Pattern.compile("(\\d{3,4})\\s*-\\s*(\\d{1,2})").matcher(t);
            if (m.matches()) return monthOf(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
            m = java.util.regex.Pattern.compile("([a-z]+)\\.?\\s+(\\d{3,4})").matcher(t);
            if (m.matches()) {
                for (int k = 1; k <= 12; k++) {
                    if (m.group(1).equals(CityCalendar.shortMonthName(k).toLowerCase(java.util.Locale.ROOT))
                            || m.group(1).equals(CityCalendar.monthName(k).toLowerCase(java.util.Locale.ROOT))) {
                        return monthOf(Integer.parseInt(m.group(2)), k);
                    }
                }
            }
        } catch (NumberFormatException e) {
            return -1;
        }
        return -1;
    }

    /** The game's month for a year and a month of it (1-12), or -1 for a month that is not one or a year before the calendar's. */
    static int monthOf(int year, int monthOfYear) {
        if (monthOfYear < 1 || monthOfYear > 12 || year < CityCalendar.EPOCH_YEAR) return -1;
        return (year - CityCalendar.EPOCH_YEAR) * 12 + monthOfYear;
    }

    /* ----- the index ----- */

    /**
     * The index of a line's first recorded value inside lo..hi - its index's base month - or -1 when it
     * records nothing there.
     */
    public static int indexBase(double[] values, List<Integer> months, double lo, double hi) {
        if (values == null || months == null) return -1;
        for (int i = 0; i < months.size() && i < values.length; i++) {
            int m = months.get(i);
            if (m < lo - 1e-9) continue;
            if (m > hi + 1e-9) break;
            if (!Double.isNaN(values[i])) return i;
        }
        return -1;
    }

    /**
     * A line rebased to 100 at the window's start (the index switch): each value over the line's first
     * recorded value inside lo..hi, times 100, so lines of any unit compare their shapes from one month.
     * Null where that base is not above zero - a rate at 0%, a deficit, a line with nothing in the window -
     * which no index can start from: such a line keeps its own unit, and its chip says why.
     */
    public static double[] indexed(double[] values, List<Integer> months, double lo, double hi) {
        int b = indexBase(values, months, lo, hi);
        if (b < 0 || !(values[b] > 0)) return null;
        double base = values[b];
        double[] out = new double[values.length];
        for (int i = 0; i < values.length; i++) out[i] = Double.isNaN(values[i]) ? Double.NaN : values[i] / base * 100;
        return out;
    }

    /* ----- the panes: the own-pane rule ----- */

    /**
     * Where the player has put a line, from its chip: AUTO is the own-pane rule's choice; LEFT and RIGHT
     * the first pane's two axes; OWN a pane of its own.
     */
    public enum Place { AUTO, LEFT, RIGHT, OWN }

    /**
     * One line as laid: its pane (0 the first, the one with two axes; each other pane one axis, on its
     * left), the side it reads against there (0 left, 1 right), and - for a line in a pane of its own
     * because it moved under OWN_PANE_SHARE as far as another of its unit - that other line's index;
     * -1 otherwise (it shares, the player put it there, or its unit found both axes taken).
     */
    public record Lay(int pane, int side, int under) { }

    /** A group of lines on one axis, as lay() builds them. */
    private static final class Group {
        final String unit;
        final int first;
        double anchor = Double.NaN;
        int anchorLine = -1;
        int pane = -1, side = 0;
        final List<Integer> members = new ArrayList<>();
        Group(String unit, int first) { this.unit = unit; this.first = first; }
        void add(int line, double move) {
            members.add(line);
            if (!Double.isNaN(move) && (Double.isNaN(anchor) || move > anchor)) { anchor = move; anchorLine = line; }
        }
    }

    /**
     * Whether a line that moved `move` in the window shares an axis with a group whose largest mover moved
     * `anchor`: the lesser of the two at least OWN_PANE_SHARE of the greater. A line or group with nothing
     * in the window, or two that do not move, always share - a pane is never made for nothing.
     */
    static boolean shares(double move, double anchor) { return shares(move, anchor, false); }

    /**
     * ...and for a line that was in a pane of its own when last laid (`apart`), against OWN_PANE_REJOIN in
     * place of the third: it stays apart until it is well back, so a window or a month moving it across
     * the third and back does not flip its pane each time.
     */
    public static boolean shares(double move, double anchor, boolean apart) {
        if (Double.isNaN(move) || Double.isNaN(anchor)) return true;
        double big = Math.max(move, anchor), small = Math.min(move, anchor);
        return !(big > 0) || small >= (apart ? OWN_PANE_REJOIN : OWN_PANE_SHARE) * big;
    }

    /**
     * The own-pane rule: where each line is drawn, given each line's unit, how far it moves inside the
     * window (high less low, in its axis's units; NaN for none recorded there) and where the player put it.
     *
     * Lines the player put LEFT or RIGHT are on that axis of the first pane, and one put OWN in a pane of
     * its own. The rest are grouped by unit, largest mover first: a line joins the first group of its unit
     * (the axis put there by hand included) it shares with - shares() - and else starts a group. The groups
     * then take - unit by unit in the order each unit first comes, and within a unit the largest mover's
     * first, so the line that keeps the axis is never the one that would be drawn flat - the first pane's
     * left axis while it is free, its right while it is free for a unit the left does not read, and else
     * a pane each. If nothing is left on the first pane, the panes move up one.
     */
    public static Lay[] lay(String[] units, double[] moves, Place[] places) { return lay(units, moves, places, null); }

    /**
     * ...where `apart` says, line by line, which were in a pane of their own by the rule when last laid
     * (null: none, a chart laid the first time): such a line rejoins an axis only at OWN_PANE_REJOIN.
     */
    public static Lay[] lay(String[] units, double[] moves, Place[] places, boolean[] apart) {
        int n = units.length;
        Lay[] out = new Lay[n];
        Group left = null, right = null;
        List<Group> groups = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Place p = places == null || places[i] == null ? Place.AUTO : places[i];
            if (p == Place.LEFT) { if (left == null) left = new Group(units[i], i); left.add(i, moves[i]); }
            if (p == Place.RIGHT) { if (right == null) right = new Group(units[i], i); right.add(i, moves[i]); }
            if (p == Place.OWN) { Group own = new Group(units[i], i); own.add(i, moves[i]); own.pane = Integer.MAX_VALUE; groups.add(own); }
        }
        // The rest by unit, the largest mover first (a line with nothing in the window last), in order among equals.
        List<Integer> auto = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Place p = places == null || places[i] == null ? Place.AUTO : places[i];
            if (p == Place.AUTO) auto.add(i);
        }
        auto.sort((a, b) -> {
            double ma = moves[a], mb = moves[b];
            if (Double.isNaN(ma) != Double.isNaN(mb)) return Double.isNaN(ma) ? 1 : -1;
            int c = Double.isNaN(ma) ? 0 : Double.compare(mb, ma);
            return c != 0 ? c : Integer.compare(a, b);
        });
        for (int i : auto) {
            Group joined = null;
            List<Group> mine = new ArrayList<>();
            if (left != null && java.util.Objects.equals(left.unit, units[i])) mine.add(left);
            if (right != null && java.util.Objects.equals(right.unit, units[i])) mine.add(right);
            for (Group g : groups) if (g.pane != Integer.MAX_VALUE && java.util.Objects.equals(g.unit, units[i])) mine.add(g);
            boolean was = apart != null && i < apart.length && apart[i];
            for (Group g : mine) if (shares(moves[i], g.anchor, was)) { joined = g; break; }
            if (joined == null) {
                joined = new Group(units[i], i);
                groups.add(joined);
            }
            joined.add(i, moves[i]);
        }
        // The groups take the first pane's axes, then panes of their own, in the order of their first line.
        // A group of a unit already on an axis is in a pane of its own because the two do not share:
        // `under` names the largest mover of the first group of its unit placed before it.
        // Unit by unit, in the order each unit first comes; within a unit the largest mover's group first, so
        // the one that keeps the axis is the one that would not be drawn flat, whichever was handed first.
        java.util.Map<String, Integer> unitFirst = new java.util.HashMap<>();
        for (Group g : groups) unitFirst.merge(String.valueOf(g.unit), firstOf(g), Math::min);
        List<Group> ordered = new ArrayList<>(groups);
        ordered.sort((a, b) -> {
            int c = Integer.compare(unitFirst.get(String.valueOf(a.unit)), unitFirst.get(String.valueOf(b.unit)));
            if (c != 0) return c;
            boolean na = Double.isNaN(a.anchor), nb = Double.isNaN(b.anchor);
            if (na != nb) return na ? 1 : -1;
            if (!na && (c = Double.compare(b.anchor, a.anchor)) != 0) return c;
            return Integer.compare(firstOf(a), firstOf(b));
        });
        List<Group> placed = new ArrayList<>();
        if (left != null) placed.add(left);
        if (right != null) placed.add(right);
        String leftUnit = left == null ? null : left.unit;
        boolean rightTaken = right != null;
        int nextPane = 1;
        int[] under = new int[n];
        java.util.Arrays.fill(under, -1);
        for (Group g : ordered) {
            if (g.pane == Integer.MAX_VALUE) { g.pane = nextPane++; continue; }
            Group before = null;
            for (Group p : placed) if (java.util.Objects.equals(p.unit, g.unit)) { before = p; break; }
            placed.add(g);
            if (left == null) { left = g; leftUnit = g.unit; g.pane = 0; g.side = 0; continue; }
            if (!rightTaken && before == null && !java.util.Objects.equals(g.unit, leftUnit)) {
                rightTaken = true;
                g.pane = 0;
                g.side = 1;
                continue;
            }
            g.pane = nextPane++;
            if (before != null) for (int i : g.members) under[i] = before.anchorLine;
        }
        if (left != null && left.pane < 0) { left.pane = 0; left.side = 0; }
        if (right != null) { right.pane = 0; right.side = 1; }
        boolean firstUsed = false;
        for (Group g : groups) if (g.pane == 0) firstUsed = true;
        if (left != null || right != null) firstUsed = true;
        List<Group> all = new ArrayList<>(groups);
        if (left != null && !all.contains(left)) all.add(left);
        if (right != null && !all.contains(right)) all.add(right);
        for (Group g : all) {
            int pane = firstUsed ? g.pane : g.pane - 1;
            for (int i : g.members) out[i] = new Lay(pane, pane == 0 ? g.side : 0, pane == 0 ? -1 : under[i]);
        }
        return out;
    }

    /** A group's first line, in the order the lines were handed. */
    private static int firstOf(Group g) {
        int f = Integer.MAX_VALUE;
        for (int i : g.members) f = Math.min(f, i);
        return f;
    }

    /** How many panes a lay draws: one more than the highest pane any line is in (0 with no lines). */
    public static int paneCount(Lay[] lays) {
        int most = -1;
        for (Lay l : lays) if (l != null) most = Math.max(most, l.pane());
        return most + 1;
    }

    /* ----- kept for the session, never in the save ----- */

    /**
     * What the player has made of one chart, kept for the session by the chart's key and never written to
     * the save (no format bump; DataSave reads nothing here): its window; the lines added from the picker,
     * in the order added; where each line was put from its chip; the index switch; the lines the legend
     * hides; and the picker - open or not, what its box holds, the groups opened in it. A chart made new
     * - the page drawn afresh, the screen left and come back to, a small chart opened full size - finds
     * its setup by its key and is the chart the player left, until the game closes.
     */
    public static final class Setup {
        private final ChartModel window;
        private final java.util.Set<String> hidden;
        private final java.util.LinkedHashSet<String> added = new java.util.LinkedHashSet<>();
        private final Map<String, Place> places = new java.util.HashMap<>();
        private final Map<String, Boolean> groupsOpen = new java.util.HashMap<>();
        private boolean index, pickerOpen;
        private String filter = "";

        /** A setup over this window and this set of hidden lines - a screen's own, which it keeps itself. */
        public Setup(ChartModel window, java.util.Set<String> hidden) {
            this.window = window == null ? new ChartModel() : window;
            this.hidden = hidden == null ? new java.util.HashSet<>() : hidden;
        }

        public ChartModel window()                  { return window; }
        /** The legend's hidden lines, by key: still drawn on the legend, not in the plot. */
        public java.util.Set<String> hidden()       { return hidden; }
        /** The lines added from the picker, by key, in the order added (a screen's own lines are not here). */
        public java.util.LinkedHashSet<String> added() { return added; }
        /** Where the player has put a line; AUTO for one never moved. */
        public Place place(String key)              { return places.getOrDefault(key, Place.AUTO); }
        /** Puts a line, or (AUTO) hands it back to the rule. */
        public void place(String key, Place p) {
            if (p == null || p == Place.AUTO) places.remove(key); else places.put(key, p);
        }
        /** Every line the player has put by hand, by key. */
        public Map<String, Place> places()          { return Collections.unmodifiableMap(places); }
        public boolean index()                      { return index; }
        public void index(boolean on)               { index = on; }
        public boolean pickerOpen()                 { return pickerOpen; }
        public void pickerOpen(boolean open)        { pickerOpen = open; }
        /** What the picker's box holds. */
        public String filter()                      { return filter; }
        public void filter(String text)             { filter = text == null ? "" : text; }
        /** Whether a group of the picker is open; `otherwise` for one the player has not touched. */
        public boolean groupOpen(String group, boolean otherwise) { return groupsOpen.getOrDefault(group, otherwise); }
        public void openGroup(String group, boolean open) { groupsOpen.put(group, open); }

        /*
         * KFS1: the own-pane rule's memory, here and not on the chart's node. A line it put in a pane of its own
         * rejoins an axis only at OWN_PANE_REJOIN; held on the node, a chart made new for the key (the page built new,
         * the screen come back to) started with none and joined a line between the third and OWN_PANE_REJOIN that the
         * chart the player left held apart: HCT1's city drew the debt card's and the forces card's chips "own" kept and
         * "left" built new. Held here, the chart made new lays its panes as the chart the player left; a small chart
         * and its full-size twin each keep their own (a big chart lays without the lines the legend hides).
         */
        private final java.util.Set<String> apart = new java.util.HashSet<>(), apartMain = new java.util.HashSet<>();

        /** The lines the own-pane rule last put in a pane of their own on this key's small chart, or (`main`) its big one (City History's, a full-size twin), by key. */
        public java.util.Set<String> apart(boolean main) { return main ? apartMain : apart; }
    }

    /** Every chart's setup this session, by its key. */
    private static final Map<String, Setup> SESSION = new java.util.concurrent.ConcurrentHashMap<>();

    /** The setup of the chart with this key: made once, with a window and a hidden set of its own, then the same for the session. */
    public static Setup setup(String key) {
        return SESSION.computeIfAbsent(key, k -> new Setup(new ChartModel(), java.util.concurrent.ConcurrentHashMap.newKeySet()));
    }

    /** Whether a chart with this key has a setup yet this session (ChartCheck: nothing made by merely looking). */
    public static boolean hasSetup(String key) { return SESSION.containsKey(key); }

    /**
     * Another city opened (HistoryScreen.leaveCity()): every chart's window back on its range, as City
     * History's own is - a window typed for one city's years means nothing in another's. The lines, the
     * panes, the index and the picker stay: they are the player's, for the session. The own-pane rule's memory
     * goes (KFS1): it was laid on the other city's months, so the new city's charts lay as at the session's start.
     */
    public static void windowsBackOnRange() {
        for (Setup s : SESSION.values()) {
            s.window().reset();
            s.apart(false).clear();
            s.apart(true).clear();
        }
    }

    /** A fresh window: no data yet; the first setData() opens it on DEFAULT_RANGE. */
    public ChartModel() { }
}
