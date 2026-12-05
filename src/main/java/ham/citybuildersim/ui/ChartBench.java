package ham.citybuildersim.ui;

import ham.citybuildersim.ChartModel;
import ham.citybuildersim.CityCalendar;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * The time chart as ChartCheck and HistoryCheck drive it (UX23-C): a TimeChart made and handed its
 * lines on the FX thread, then done to as the player does - a window typed or dragged as a span on
 * the strip, a line added from the picker, a topic pressed, the index switched, a line put in a pane
 * of its own, a month landing, the chart made again by its key - and read back: its panes and their
 * titles, each line's lay, the cursor's card, the picker's rows.
 *
 * WHY. Every chart in the game is one class, TimeChart, and the ui package's own; the harnesses are
 * the model's package. What a chart does with what it is handed is checked on the chart itself, here,
 * and not on a copy of its arithmetic - the arithmetic alone (ChartModel.lay(), setExact(),
 * indexed()) ChartCheck holds without a toolkit.
 */
public final class ChartBench {

    private ChartBench() { }

    /** Why JavaFX cannot start here, or null when it is up (FollowBench's one start). */
    public static String start() { return FollowBench.startJavaFx(); }

    static <T> T fx(Callable<T> c) throws Exception {
        if (Platform.isFxApplicationThread()) return c.call();
        FutureTask<T> t = new FutureTask<>(c);
        Platform.runLater(t);
        return t.get(5, TimeUnit.MINUTES);
    }

    /** The months every fixture chart is handed: 1 to n, January of the calendar's first year onwards. */
    static List<Integer> months(int n) {
        List<Integer> out = new ArrayList<>(n);
        for (int m = 1; m <= n; m++) out.add(m);
        return out;
    }

    /** A line of City History's in its own unit (Line.ruled()), as the picker puts one on a chart. */
    static TimeChart.Line ruled(String key, String unit, String colour, double[] values) {
        return new TimeChart.Line(key, key, colour, 0, values, v -> HistoryScreen.plotScale(unit, v),
                v -> HistoryScreen.fmtUnit(unit, v), unit).ruled(unit, HistoryScreen.axisFor(unit));
    }

    /** A straight rise from `from`, by `move` across the n months. */
    static double[] ramp(int n, double from, double move) {
        double[] v = new double[n];
        for (int i = 0; i < n; i++) v[i] = from + move * i / Math.max(1, n - 1);
        return v;
    }

    /** A main chart with no key, handed these lines over months 1..n, drawn at its default size. */
    static TimeChart drawn(List<TimeChart.Line> lines, int n) {
        TimeChart c = new TimeChart(new ChartModel(), new java.util.HashSet<>(), true);
        c.setData(months(n), lines, null, null, false, false, null, List.of(), List.of(), List.of(), "");
        return c;
    }

    /* ----- a source over made-up series ----- */

    /** City History's series by key. */
    static HistoryScreen.Trace trace(String key) {
        for (HistoryScreen.Trace t : HistoryScreen.TRACES) if (t.key().equals(key)) return t;
        return null;
    }

    /**
     * A source as City History is one, without a city: its catalogue and topics are City History's own,
     * and each series a made-up rise in its unit - a different one for each key, the same every time.
     */
    static final class Stub implements TimeChart.Source {
        final Map<String, double[]> made = new HashMap<>();

        @Override public List<TimeChart.Pick> catalogue() { return HistoryScreen.CATALOGUE; }
        @Override public List<TimeChart.Topic> topics() { return HistoryScreen.TOPICS; }

        @Override
        public TimeChart.Line line(String key, String colour, List<Integer> months) {
            HistoryScreen.Trace t = trace(key);
            if (t == null) return null;
            int seed = Math.abs(key.hashCode() % 97);
            double[] all = ramp(months.size(), 10 + seed, 5 + seed / 3.0);
            made.put(key, all);
            return new TimeChart.Line(key, t.label(), colour, 0, all, v -> HistoryScreen.plotScale(t.unit(), v),
                    v -> HistoryScreen.fmtUnit(t.unit(), v), t.unit()).ruled(t.unit(), HistoryScreen.axisFor(t.unit()));
        }

        @Override
        public String area(String key) {
            HistoryScreen.Trace t = trace(key);
            return t == null ? null : HistoryScreen.areaOf(t);
        }

        @Override public void openFull(Region pane, Label clock, java.util.function.Consumer<Boolean> leave) { }
        @Override public void closeFull(boolean redraw) { }
    }

    /* ----- what a chart drew ----- */

    /** What a chart drew: how many panes, each pane under the first's title, and each line's lay as "pane/side/under" ("-" for a hidden one). */
    public record Drawn(int panes, List<String> titles, List<String> lays) { }

    static Drawn drawnOf(TimeChart c) {
        c.draw();
        List<String> titles = new ArrayList<>();
        for (int p = 1; p < c.paneCount(); p++) titles.add(c.paneTitle(p));
        List<String> lays = new ArrayList<>();
        ChartModel.Lay[] laid = c.lays();
        if (laid != null) for (ChartModel.Lay y : laid) lays.add(y == null ? "-" : y.pane() + "/" + y.side() + "/" + y.under());
        return new Drawn(c.paneCount(), titles, lays);
    }

    /**
     * Two lines of one unit (per cent) on a chart: the first rises `first` across the window, the second
     * `second` - the own-pane rule's fixture, from either side of its third and in either order.
     */
    public static Drawn twoOfOneUnit(double first, double second) throws Exception {
        return fx(() -> {
            int n = 120;
            TimeChart c = drawn(List.of(ruled("a", "percent", Palette.MONEY, ramp(n, 2, first)),
                    ruled("b", "percent", Palette.PEOPLE, ramp(n, 2, second))), n);
            c.window().setExact(1, n);
            return drawnOf(c);
        });
    }

    /** ...and three lines of three units, each moving alike: the third unit's pane. */
    public static Drawn threeUnits() throws Exception {
        return fx(() -> {
            int n = 120;
            TimeChart c = drawn(List.of(ruled("a", "percent", Palette.MONEY, ramp(n, 2, 3)),
                    ruled("b", "money", Palette.PEOPLE, ramp(n, 1e6, 2e6)),
                    ruled("c", "people", Palette.BUILDING, ramp(n, 1000, 3000))), n);
            c.window().setExact(1, n);
            return drawnOf(c);
        });
    }

    /* ----- a screen's own lines (UX23-C's review, P1) ----- */

    /** A screen's money axis, as the central bank hands one: every gridline in dollars. */
    static final TimeChart.Axis SCREEN_MONEY = new TimeChart.Axis((v, step, top) -> "$" + Math.round(v), true);

    /** A screen's own line, on the side it hands it: no unit of City History's, so the rule reads the screen's side. */
    static TimeChart.Line screens(String key, int side, double[] values) {
        return new TimeChart.Line(key, key, Palette.MONEY, side, values, v -> v, v -> String.format("%.0f", v), "");
    }

    /** A main chart handed a screen's own lines over months 1..n with the screen's money axis on its left, the window all of it. */
    static TimeChart screenChart(List<TimeChart.Line> lines, int n) {
        TimeChart c = new TimeChart(new ChartModel(), new java.util.HashSet<>(), true);
        c.setData(months(n), lines, SCREEN_MONEY, null, false, false, null, List.of(), List.of(), List.of(), "");
        c.window().setExact(1, n);
        return c;
    }

    /** What a screen's own lines drew, and whether the chart's second pane reads in the screen's own words for the side. */
    public record ScreenDrawn(Drawn drawn, boolean secondInScreenWords) { }

    /**
     * The central bank's case: M2 rising from 1,000 billion to 10,000 billion and M0 from 30 billion to 32.5, both
     * on the screen's left money axis, as CentralBankScreen hands them.
     */
    public static ScreenDrawn screenMoneyShapes() throws Exception {
        return fx(() -> {
            int n = 120;
            TimeChart c = screenChart(List.of(screens("m2", 0, ramp(n, 1e12, 9e12)), screens("m0", 0, ramp(n, 3e10, 2.5e9))), n);
            Drawn d = drawnOf(c);
            return new ScreenDrawn(d, d.panes() > 1 && c.axisOf(1, 0) == SCREEN_MONEY);
        });
    }

    /**
     * A screen's value and what it is read against: the value rising from 50 to 80; two steps held at 60 and 70,
     * dashed, as Alerts draws its thresholds; and a floor held at 40, drawn solid.
     */
    public static Drawn screenValueAndSteps() throws Exception {
        return fx(() -> {
            int n = 120;
            double[] sixty = new double[n], seventy = new double[n], forty = new double[n];
            java.util.Arrays.fill(sixty, 60);
            java.util.Arrays.fill(seventy, 70);
            java.util.Arrays.fill(forty, 40);
            return drawnOf(screenChart(List.of(screens("value", 0, ramp(n, 50, 30)), screens("step0", 0, sixty).asDashed(),
                    screens("step1", 0, seventy).asDashed(), screens("floor", 0, forty)), n));
        });
    }

    /** A screen's two sides: money rising on its left, a rate barely moving on its right - its two axes, as it handed them. */
    public static Drawn screenTwoSides() throws Exception {
        return fx(() -> {
            int n = 120;
            return drawnOf(screenChart(List.of(screens("debt", 0, ramp(n, 1e6, 9e6)), screens("rate", 1, ramp(n, .02, .001))), n));
        });
    }

    /**
     * One chart handed two of a screen's lines on one side again and again, as months land: the second moving each
     * of these shares as far as the first. Returns the panes drawn each time.
     */
    public static int[] screenShareAsMonthsLand(double... shares) throws Exception {
        return fx(() -> {
            int n = 120;
            TimeChart c = new TimeChart(new ChartModel(), new java.util.HashSet<>(), true);
            int[] out = new int[shares.length];
            for (int i = 0; i < shares.length; i++) {
                c.setData(months(n), List.of(screens("a", 0, ramp(n, 100, 90)), screens("b", 0, ramp(n, 100, 90 * shares[i]))),
                        SCREEN_MONEY, null, false, false, null, List.of(), List.of(), List.of(), "");
                c.window().setExact(1, n);
                out[i] = drawnOf(c).panes();
            }
            return out;
        });
    }

    /**
     * KFS1: a keyed chart handed two of a screen's lines, the second moving `first` as far as the first; then a chart
     * made new for the same key (the page built new, the screen come back to) handed them with the second moving `then`
     * as far; then a chart of a key never laid, handed the same. Returns the panes each drew.
     */
    public static int[] screenShareMadeNew(double first, double then) throws Exception {
        return fx(() -> {
            int n = 120;
            String key = "chartbench:made-new:" + System.nanoTime();
            String[] keys = {key, key, key + ":never laid"};
            double[] shares = {first, then, then};
            int[] out = new int[keys.length];
            for (int i = 0; i < keys.length; i++) {
                TimeChart c = new TimeChart(keys[i], null, true);
                c.setData(months(n), List.of(screens("a", 0, ramp(n, 100, 90)), screens("b", 0, ramp(n, 100, 90 * shares[i]))),
                        SCREEN_MONEY, null, false, false, null, List.of(), List.of(), List.of(), "");
                c.window().setExact(1, n);
                out[i] = drawnOf(c).panes();
            }
            return out;
        });
    }

    /**
     * A small chart 110 pixels tall handed eight per cents, each moving a quarter as far as the one before: eight
     * panes. Returns {how many panes, whether the last ends inside the plot}.
     */
    public static Object[] smallWithManyPanes() throws Exception {
        return fx(() -> {
            int n = 120;
            List<TimeChart.Line> lines = new ArrayList<>();
            for (int i = 0; i < 8; i++) lines.add(ruled("p" + i, "percent", Palette.MONEY, ramp(n, 2, Math.pow(4, 7 - i) / 1000)));
            TimeChart c = new TimeChart(new ChartModel(), new java.util.HashSet<>(), false);
            c.setData(months(n), lines, null, null, false, false, null, List.of(), List.of(), List.of(), "");
            c.setSize(300, 110);
            c.window().setExact(1, n);
            c.draw();
            return new Object[] {c.paneCount(), c.panesInsidePlot()};
        });
    }

    /**
     * What the chips of two lines say after their names, with the index off and then on: one rising from 5, and one
     * starting at 0, which no index can start from. Returns {first off, second off, first on, second on}.
     */
    public static String[] chipsIndexed() throws Exception {
        return fx(() -> {
            int n = 120;
            TimeChart c = drawn(List.of(ruled("a", "percent", Palette.MONEY, ramp(n, 5, 3)),
                    ruled("b", "money", Palette.PEOPLE, ramp(n, 0, 2e6))), n);
            c.window().setExact(1, n);
            c.draw();
            String a0 = chipName(c, 0), b0 = chipName(c, 1);
            c.index(true);
            return new String[] {a0, b0, chipName(c, 0), chipName(c, 1)};
        });
    }

    /**
     * The index switch's tooltip across frames, as a hover, a drag or the wheel paints them, and across the switch
     * pressed. Returns {the same tooltip through five frames, the same once pressed, its text then the "on" one}.
     */
    public static boolean[] indexTipAcrossFrames() throws Exception {
        return fx(() -> {
            int n = 120;
            TimeChart c = drawn(List.of(ruled("a", "percent", Palette.MONEY, ramp(n, 5, 3))), n);
            c.draw();
            javafx.scene.control.Tooltip first = Kept.tipOf(c.indexChip);
            boolean same = first != null;
            for (int i = 0; i < 5; i++) {
                c.draw();
                same &= Kept.tipOf(c.indexChip) == first;
            }
            String off = first == null ? null : first.getText();
            c.index(true);
            javafx.scene.control.Tooltip on = Kept.tipOf(c.indexChip);
            return new boolean[] {same, on == first, on != null && !on.getText().equals(off)};
        });
    }

    /** The name a legend chip shows, as drawn: its line's name and what it says of its unit. */
    static String chipName(TimeChart c, int k) {
        if (k >= c.legend.getChildren().size() || !(c.legend.getChildren().get(k) instanceof HBox chip)) return null;
        for (Node n : chip.getChildren()) if (n instanceof Label l) return l.getText();
        return null;
    }

    /** Two lines that share an axis, the second put in a pane of its own by its chip - and then handed back to the rule. */
    public static Drawn[] placedByHand() throws Exception {
        return fx(() -> {
            int n = 120;
            TimeChart c = new TimeChart("chartbench:placed", null, new ChartModel(), new java.util.HashSet<>(), true);
            c.setData(months(n), List.of(ruled("a", "percent", Palette.MONEY, ramp(n, 2, 3)),
                    ruled("b", "percent", Palette.PEOPLE, ramp(n, 2, 2.5))), null, null, false, false, null, List.of(), List.of(), List.of(), "");
            c.window().setExact(1, n);
            Drawn before = drawnOf(c);
            c.place("b", ChartModel.Place.OWN);
            Drawn own = drawnOf(c);
            c.place("b", ChartModel.Place.AUTO);
            return new Drawn[] {before, own, drawnOf(c)};
        });
    }

    /* ----- the window ----- */

    /**
     * The window typed into its two boxes on a chart of n months, as Enter commits it: {first shown, last
     * shown}; then a month lands: {first shown, last shown} again.
     */
    public static int[] typedWindow(int n, String from, String to) throws Exception {
        return fx(() -> {
            TimeChart c = drawn(List.of(ruled("a", "percent", Palette.MONEY, ramp(n, 2, 3))), n);
            c.typed(c.fromBox, from);
            c.typed(c.toBox, to);
            c.fromBox.getOnAction().handle(new javafx.event.ActionEvent());
            int a = c.window().firstMonthShown(), z = c.window().lastMonthShown();
            c.setData(months(n + 1), List.of(ruled("a", "percent", Palette.MONEY, ramp(n + 1, 2, 3))), null, null, false, false,
                    null, List.of(), List.of(), List.of(), "");
            return new int[] {a, z, c.window().firstMonthShown(), c.window().lastMonthShown(),
                    "".equals(c.fromBox.getText()) ? -1 : ChartModel.parseMonth(c.fromBox.getText(), false)};
        });
    }

    /**
     * A span dragged on the overview strip of a chart of n months, from the month at x = `fromAt` of the
     * strip's width to the one at `toAt` (fractions), outside the window: {first shown, last shown, the
     * month pressed, the month let go}.
     */
    public static int[] spanOnTheStrip(int n, double fromAt, double toAt) throws Exception {
        return fx(() -> {
            TimeChart c = drawn(List.of(ruled("a", "percent", Palette.MONEY, ramp(n, 2, 3))), n);
            double w = c.strip.getWidth(), x0 = fromAt * w, x1 = toAt * w;
            fire(c.strip, MouseEvent.MOUSE_PRESSED, x0, 10);
            fire(c.strip, MouseEvent.MOUSE_DRAGGED, (x0 + x1) / 2, 10);
            fire(c.strip, MouseEvent.MOUSE_DRAGGED, x1, 10);
            fire(c.strip, MouseEvent.MOUSE_RELEASED, x1, 10);
            int a = (int) Math.round(ChartModel.month(x0, c.window().first(), c.window().last(), 0, w));
            int z = (int) Math.round(ChartModel.month(x1, c.window().first(), c.window().last(), 0, w));
            return new int[] {c.window().firstMonthShown(), c.window().lastMonthShown(), a, z};
        });
    }

    static void fire(Node target, javafx.event.EventType<MouseEvent> type, double x, double y) {
        javafx.event.Event.fireEvent(target, new MouseEvent(type, x, y, x, y, MouseButton.PRIMARY, 1,
                false, false, false, false, type != MouseEvent.MOUSE_RELEASED && type != MouseEvent.MOUSE_MOVED, false, false,
                false, false, true, null));
    }

    /* ----- the index and the cursor ----- */

    /**
     * What the cursor reads on a chart of three lines in three units (money, per cent, people - one of
     * them in a pane of its own), at month `at` of n, the index on or off over the window from..to:
     * each line's reading, its stored value there, and that value as its own unit writes it; and the
     * panes drawn. The card under the pointer is read too: its rows must be the readings.
     */
    public record Read(int panes, List<String> readings, double[] values, List<String> ownWords, List<String> card) { }

    public static Read readAt(int n, int from, int to, int at, boolean index) throws Exception {
        return fx(() -> {
            double[] money = ramp(n, 1e6, 3e6), rate = ramp(n, 2, 4), people = ramp(n, 1000, 3000);
            TimeChart c = new TimeChart("chartbench:read", null, new ChartModel(), new java.util.HashSet<>(), true);
            c.setup().index(index);
            List<TimeChart.Line> lines = List.of(ruled("money", "money", Palette.MONEY, money),
                    ruled("rate", "percent", Palette.PEOPLE, rate), ruled("people", "people", Palette.BUILDING, people));
            c.setData(months(n), lines, null, null, false, false, null, List.of(), List.of(), List.of(), "");
            c.window().setExact(from, to);
            c.draw();
            int i = at - 1;
            List<String> readings = new ArrayList<>(), own = new ArrayList<>();
            for (String[] r : c.readings(i)) readings.add(r[2]);
            double[] values = {money[i], rate[i], people[i]};
            String[] units = {"money", "percent", "people"};
            for (int k = 0; k < 3; k++) own.add(HistoryScreen.fmtUnit(units[k], values[k]));
            // The pointer over that month: the card's rows.
            double x = ChartModel.x(at, c.window().lo(), c.window().hi(), TimeChart.AXIS_W,
                    c.plot.getWidth() - TimeChart.AXIS_W - TimeChart.AXIS_W);
            fire(c.plot, MouseEvent.MOUSE_MOVED, x, TimeChart.BAND_ROW + 40);
            List<String> card = new ArrayList<>();
            for (Node row : c.card.getChildren()) {
                if (row instanceof HBox h && h.getChildren().size() == 4 && h.getChildren().get(3) instanceof Label v) card.add(v.getText());
            }
            return new Read(c.paneCount(), readings, values, own, card);
        });
    }

    /* ----- kept for the session ----- */

    /** What a chart shows of its setup, as words to compare: its window, its lines, the picker's lines, the places, the index, the picker. */
    static Map<String, String> state(TimeChart c) {
        Map<String, String> s = new LinkedHashMap<>();
        s.put("the window", CityCalendar.formatShort(c.window().firstMonthShown()) + " - " + CityCalendar.formatShort(c.window().lastMonthShown()));
        List<String> keys = new ArrayList<>();
        for (TimeChart.Line l : c.lines()) keys.add(l.key());
        s.put("the lines drawn", String.join(",", keys));
        s.put("the lines the picker added", String.join(",", c.setup().added()));
        s.put("the lines put by hand", new java.util.TreeMap<>(c.setup().places()).toString());
        s.put("the index", String.valueOf(c.setup().index()));
        s.put("the picker open", String.valueOf(c.setup().pickerOpen()));
        s.put("what its box holds", c.setup().filter());
        s.put("the panes", String.valueOf(c.paneCount()));
        return s;
    }

    /**
     * A chart keyed `key` with a source, done to as a player would - a series added from the picker, a
     * second, one put in its own pane, the index on, the picker left open with a word in its box, the
     * window typed - read; then a month landing, read; then the chart made again by its key and handed
     * the same, read: {what, before, after the month, after the reopen} each.
     */
    public static List<String[]> keptAcross(String key) throws Exception {
        return fx(() -> {
            int n = 180;
            Stub stub = new Stub();
            List<TimeChart.Line> own = List.of(new TimeChart.Line("own", "the screen's own", Palette.MONEY, 0, ramp(n, 5, 3),
                    v -> v, v -> String.format("%.1f", v), ""));
            TimeChart c = new TimeChart(key, stub, true);
            c.setData(months(n), own, null, null, false, false, null, List.of(), List.of(), List.of(), "");
            String a = HistoryScreen.TRACES[0].key(), b = HistoryScreen.TRACES[HistoryScreen.TRACES.length - 1].key();
            c.openPicker(true);
            c.filterBox.setText(HistoryScreen.TRACES[0].label().substring(0, 3));
            c.toggleLine(a);
            c.toggleLine(b);
            c.place(b, ChartModel.Place.OWN);
            c.index(true);
            c.typed(c.fromBox, CityCalendar.formatShort(25));
            c.typed(c.toBox, CityCalendar.formatShort(96));
            c.fromBox.getOnAction().handle(new javafx.event.ActionEvent());
            c.draw();
            Map<String, String> before = state(c);
            List<TimeChart.Line> more = List.of(new TimeChart.Line("own", "the screen's own", Palette.MONEY, 0, ramp(n + 1, 5, 3),
                    v -> v, v -> String.format("%.1f", v), ""));
            c.setData(months(n + 1), more, null, null, false, false, null, List.of(), List.of(), List.of(), "");
            Map<String, String> month = state(c);
            TimeChart again = new TimeChart(key, stub, true);
            again.setData(months(n + 1), more, null, null, false, false, null, List.of(), List.of(), List.of(), "");
            again.draw();
            Map<String, String> reopen = state(again);
            List<String[]> out = new ArrayList<>();
            for (String what : before.keySet()) out.add(new String[] {what, before.get(what), month.get(what), reopen.get(what)});
            // The picker drawn open again on the chart made new, its box holding what was typed.
            out.add(new String[] {"the picker drawn open, its box as typed",
                    c.filterBox.getText() + " | " + true, again.filterBox.getText() + " | " + again.pickerShown(), again.filterBox.getText() + " | " + again.pickerShown()});
            return out;
        });
    }

    /**
     * A small chart keyed `key` opened full size, a series added and the index switched there: the small
     * chart's lines and index before and after, and whether the twin is gone once closed.
     */
    public static String[] smallFromItsTwin(String key) throws Exception {
        return fx(() -> {
            int n = 60;
            Stub stub = new Stub();
            List<TimeChart.Line> own = List.of(new TimeChart.Line("own", "the screen's own", Palette.MONEY, 0, ramp(n, 5, 3),
                    v -> v, v -> String.format("%.1f", v), ""));
            TimeChart small = new TimeChart(key, stub, false);
            small.setData(months(n), own, null, null, false, false, null, List.of(), List.of(), List.of(), "");
            String before = keysOf(small) + " | " + small.setup().index();
            small.openFull();
            TimeChart twin = small.twin();
            String opened = twin == null ? "no twin" : keysOf(twin);
            if (twin != null) {
                twin.toggleLine(HistoryScreen.TRACES[0].key());
                twin.index(true);
            }
            String after = keysOf(small) + " | " + small.setup().index();
            small.closeFull(false);
            // The index switched on in the twin: the small chart, which has no switch, says so on its plot.
            small.draw();
            return new String[] {before, opened, after, String.valueOf(small.isOpenFull()), HistoryScreen.TRACES[0].key(),
                    small.indexWritten, small.indexSays()};
        });
    }

    static String keysOf(TimeChart c) {
        List<String> keys = new ArrayList<>();
        for (TimeChart.Line l : c.lines()) keys.add(l.key());
        return String.join(",", keys);
    }

    /* ----- the picker (HistoryCheck) ----- */

    /** Every TRACES series' key, in order. */
    public static List<String> traceKeys() {
        List<String> out = new ArrayList<>();
        for (HistoryScreen.Trace t : HistoryScreen.TRACES) out.add(t.key());
        return out;
    }

    /** Every TRACES series' label, in order. */
    public static List<String> traceLabels() {
        List<String> out = new ArrayList<>();
        for (HistoryScreen.Trace t : HistoryScreen.TRACES) out.add(t.label());
        return out;
    }

    /** The picker's catalogue, by key. */
    public static List<String> catalogueKeys() {
        List<String> out = new ArrayList<>();
        for (TimeChart.Pick p : HistoryScreen.CATALOGUE) out.add(p.key());
        return out;
    }

    /** City History's presets, each {name, keys...}. */
    public static List<List<String>> presets() {
        List<List<String>> out = new ArrayList<>();
        for (HistoryScreen.Preset p : HistoryScreen.PRESETS) {
            List<String> one = new ArrayList<>();
            one.add(p.name());
            one.addAll(List.of(p.keys()));
            out.add(one);
        }
        return out;
    }

    /** The series each group holds, by group, in TRACES' order. */
    public static Map<String, List<String>> groups() {
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (HistoryScreen.Trace t : HistoryScreen.TRACES) out.computeIfAbsent(t.group(), g -> new ArrayList<>()).add(t.key());
        return out;
    }

    /**
     * The open picker on a chart with City History's catalogue, each label in turn typed into its box:
     * the keys whose label, typed, shows no row for them - none, when the search finds every series.
     * The first element is how many labels were typed.
     */
    public static List<String> unreachedByTheirLabels() throws Exception {
        return fx(() -> {
            TimeChart c = new TimeChart("chartbench:search", new Stub(), true);
            c.setData(months(24), List.of(), null, null, false, false, null, List.of(), List.of(), List.of(), "");
            c.openPicker(true);
            List<String> out = new ArrayList<>();
            int typed = 0;
            for (HistoryScreen.Trace t : HistoryScreen.TRACES) {
                c.filterBox.setText(t.label());
                typed++;
                if (!c.pickerRows().contains(t.key())) out.add(t.key());
            }
            c.filterBox.setText("");
            out.add(0, String.valueOf(typed));
            return out;
        });
    }

    /** What the picker's box finds for a text, by key (TimeChart.find(), the search the box runs). */
    public static List<String> found(String typed) {
        List<String> out = new ArrayList<>();
        for (TimeChart.Pick p : TimeChart.find(HistoryScreen.CATALOGUE, typed)) out.add(p.key());
        return out;
    }

    /**
     * Preset i pressed in the open picker of a chart of `own` lines: {the lines drawn, the lines the
     * picker holds, whether its chip is lit after}.
     */
    public static String[] presetPressed(String key, int i) throws Exception {
        return fx(() -> {
            TimeChart c = new TimeChart(key, new Stub(), true);
            c.setData(months(36), List.of(), null, null, false, false, null, List.of(), List.of(), List.of(), "");
            c.openPicker(true);
            HistoryScreen.Preset p = HistoryScreen.PRESETS[i];
            Node chip = null;
            for (Node t : c.topics.getChildren()) if (t instanceof Label l && p.name().equals(l.getText())) chip = t;
            if (chip == null) return new String[] {"no chip", "", "false"};
            fire(chip, MouseEvent.MOUSE_CLICKED, 5, 5);
            Node lit = null;
            for (Node t : c.topics.getChildren()) if (t instanceof Label l && p.name().equals(l.getText())) lit = t;
            boolean on = lit != null && lit.getStyle().contains("-fx-border-color: " + Palette.ACCENT + ";");
            return new String[] {keysOf(c), String.join(",", c.picks()), String.valueOf(on)};
        });
    }

    /**
     * For every preset: the chart filled with it, then a series from every group not in it added from the
     * picker's row, then a month landing - the series added that are not drawn after it, "preset: key"
     * each (none, when a line from any group stays on any topic's chart). The first element counts the
     * lines added.
     */
    public static List<String> anyGroupOnAnyTopic() throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            int added = 0;
            Map<String, List<String>> groups = groups();
            for (int i = 0; i < HistoryScreen.PRESETS.length; i++) {
                HistoryScreen.Preset p = HistoryScreen.PRESETS[i];
                TimeChart c = new TimeChart("chartbench:topic" + i, new Stub(), true);
                c.setData(months(36), List.of(), null, null, false, false, null, List.of(), List.of(), List.of(), "");
                c.fillWith(List.of(p.keys()));
                c.openPicker(true);
                List<String> put = new ArrayList<>();
                for (List<String> g : groups.values()) {
                    String key = null;
                    for (String k : g) if (!List.of(p.keys()).contains(k)) { key = k; break; }
                    if (key == null) continue;
                    // as its row in the picker puts it: typed for, then pressed
                    c.filterBox.setText(trace(key).label());
                    Node row = c.pickerRow(key);
                    if (row == null) { out.add(p.name() + ": " + key + " has no row"); continue; }
                    fire(row, MouseEvent.MOUSE_CLICKED, 5, 5);
                    put.add(key);
                    added++;
                }
                c.setData(months(37), List.of(), null, null, false, false, null, List.of(), List.of(), List.of(), "");
                List<String> drawn = List.of(keysOf(c).split(","));
                for (String k : put) if (!drawn.contains(k)) out.add(p.name() + ": " + k);
                for (String k : p.keys()) if (!drawn.contains(k)) out.add(p.name() + ": its own " + k);
            }
            out.add(0, String.valueOf(added));
            return out;
        });
    }
}
