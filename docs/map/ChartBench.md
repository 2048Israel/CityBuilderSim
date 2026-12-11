# ChartBench.java - 646 lines · 46 methods · 1 constants · interface

`ham/citybuildersim/ui/ChartBench.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The time chart as ChartCheck and HistoryCheck drive it (UX23-C): a TimeChart made and handed its
> lines on the FX thread, then done to as the player does - a window typed or dragged as a span on
> the strip, a line added from the picker, a topic pressed, the index switched, a line put in a pane
> of its own, a month landing, the chart made again by its key - and read back: its panes and their
> titles, each line's lay, the cursor's card, the picker's rows.
> 
> WHY. Every chart in the game is one class, TimeChart, and the ui package's own; the harnesses are
> the model's package. What a chart does with what it is handed is checked on the chart itself, here,
> and not on a copy of its arithmetic - the arithmetic alone (ChartModel.lay(), setExact(),
> indexed()) ChartCheck holds without a toolkit.

**Uses:** [TimeChart](TimeChart.md) (70), [HistoryScreen](HistoryScreen.md) (38), [Palette](Palette.md) (22), [ChartModel](ChartModel.md) (15), [CityCalendar](CityCalendar.md) (4), [Kept](Kept.md) (3), [FollowBench](FollowBench.md) (1)

**Used by (3):** [ChartCheck](ChartCheck.md), [EdgeBench](EdgeBench.md), [HistoryCheck](HistoryCheck.md)

## Sections

| line | section |
|---:|---|
| 75 | · a source over made-up series |
| 114 | · what a chart drew |
| 155 | · a screen's own lines (UX23-C's review, P1) |
| 335 | · the window |
| 380 | · the index and the cursor |
| 418 | · kept for the session |
| 514 | · the picker (HistoryCheck) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 158 | `ChartBench.SCREEN_MONEY` | `new TimeChart.Axis((v, step, top) -> "$" + Math.round(v), true)` | A screen's money axis, as the central bank hands one: every gridline in dollars. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 88 | `final Map<String, double[]> made` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 613 | **type** `public final class ChartBench` | The time chart as ChartCheck and HistoryCheck drive it (UX23-C): a TimeChart made and handed its lines on the FX thread, then done to as the player does - a window typed or dragged as a span on the strip, a line added... |
| 36 | 1 | `private ChartBench()` |  |
| 39 | 1 | `public static String start()` | Why JavaFX cannot start here, or null when it is up (FollowBench's one start). |
| 41 | 6 | `static<T> T fx(Callable<T> c) throws Exception` |  |
| 49 | 5 | `static List<Integer> months(int n)` | The months every fixture chart is handed: 1 to n, January of the calendar's first year onwards. |
| 56 | 4 | `static TimeChart.Line ruled(String key, String unit, String colour, double[] values)` | A line of City History's in its own unit (Line.ruled()), as the picker puts one on a chart. |
| 62 | 5 | `static double[] ramp(int n, double from, double move)` | A straight rise from `from`, by `move` across the n months. |
| 69 | 5 | `static TimeChart drawn(List<TimeChart.Line> lines, int n)` | A main chart with no key, handed these lines over months 1..n, drawn at its default size. |

### a source over made-up series (lines 75-113)

| line | len | member | says |
|---:|---:|---|---|
| 78 | 4 | `static HistoryScreen.Trace trace(String key)` | City History's series by key. |
| 87 | 26 | **type** `static final class Stub implements TimeChart.Source` | A source as City History is one, without a city: its catalogue and topics are City History's own, and each series a made-up rise in its unit - a different one for each key, the same every time. |
| 90 | 1 | `public List<TimeChart.Pick> catalogue()` _(in ChartBench.Stub)_ |  |
| 91 | 1 | `public List<TimeChart.Topic> topics()` _(in ChartBench.Stub)_ |  |
| 94 | 9 | `public TimeChart.Line line(String key, String colour, List<Integer> months)` _(in ChartBench.Stub)_ |  |
| 105 | 4 | `public String area(String key)` _(in ChartBench.Stub)_ |  |
| 110 | 1 | `public void openFull(Region pane, Label clock, java.util.function.Consumer<Boolean> leave)` _(in ChartBench.Stub)_ |  |
| 111 | 1 | `public void closeFull(boolean redraw)` _(in ChartBench.Stub)_ |  |

### what a chart drew (lines 114-154)

| line | len | member | says |
|---:|---:|---|---|
| 117 | 1 | **type** `public record Drawn(int panes, List<String> titles, List<String> lays)` | What a chart drew: how many panes, each pane under the first's title, and each line's lay as "pane/side/under" ("-" for a hidden one). |
| 119 | 9 | `static Drawn drawnOf(TimeChart c)` |  |
| 133 | 9 | `public static Drawn twoOfOneUnit(double first, double second) throws Exception` | Two lines of one unit (per cent) on a chart: the first rises `first` across the window, the second `second` - the own-pane rule's fixture, from either side of its third and in either order. |
| 144 | 10 | `public static Drawn threeUnits() throws Exception` | ...and three lines of three units, each moving alike: the third unit's pane. |

### a screen's own lines (UX23-C's review, P1) (lines 155-334)

| line | len | member | says |
|---:|---:|---|---|
| 161 | 3 | `static TimeChart.Line screens(String key, int side, double[] values)` | A screen's own line, on the side it hands it: no unit of City History's, so the rule reads the screen's side. |
| 166 | 6 | `static TimeChart screenChart(List<TimeChart.Line> lines, int n)` | A main chart handed a screen's own lines over months 1..n with the screen's money axis on its left, the window all of it. |
| 174 | 1 | **type** `public record ScreenDrawn(Drawn drawn, boolean secondInScreenWords)` | What a screen's own lines drew, and whether the chart's second pane reads in the screen's own words for the side. |
| 180 | 8 | `public static ScreenDrawn screenMoneyShapes() throws Exception` | The central bank's case: M2 rising from 1,000 billion to 10,000 billion and M0 from 30 billion to 32.5, both on the screen's left money axis, as CentralBankScreen hands them. |
| 193 | 11 | `public static Drawn screenValueAndSteps() throws Exception` | A screen's value and what it is read against: the value rising from 50 to 80; two steps held at 60 and 70, dashed, as Alerts draws its thresholds; and a floor held at 40, drawn solid. |
| 206 | 6 | `public static Drawn screenTwoSides() throws Exception` | A screen's two sides: money rising on its left, a rate barely moving on its right - its two axes, as it handed them. |
| 217 | 14 | `public static int[] screenShareAsMonthsLand(double...shares) throws Exception` | One chart handed two of a screen's lines on one side again and again, as months land: the second moving each of these shares as far as the first. |
| 237 | 17 | `public static int[] screenShareMadeNew(double first, double then) throws Exception` | KFS1: a keyed chart handed two of a screen's lines, the second moving `first` as far as the first; then a chart made new for the same key (the page built new, the screen come back to) handed them with the second movin... |
| 259 | 13 | `public static Object[] smallWithManyPanes() throws Exception` | A small chart 110 pixels tall handed eight per cents, each moving a quarter as far as the one before: eight panes. |
| 277 | 12 | `public static String[] chipsIndexed() throws Exception` | What the chips of two lines say after their names, with the index off and then on: one rising from 5, and one starting at 0, which no index can start from. |
| 294 | 17 | `public static boolean[] indexTipAcrossFrames() throws Exception` | The index switch's tooltip across frames, as a hover, a drag or the wheel paints them, and across the switch pressed. |
| 313 | 5 | `static String chipName(TimeChart c, int k)` | The name a legend chip shows, as drawn: its line's name and what it says of its unit. |
| 320 | 14 | `public static Drawn[] placedByHand() throws Exception` | Two lines that share an axis, the second put in a pane of its own by its chip - and then handed back to the rule. |

### the window (lines 335-379)

| line | len | member | says |
|---:|---:|---|---|
| 341 | 13 | `public static int[] typedWindow(int n, String from, String to) throws Exception` | The window typed into its two boxes on a chart of n months, as Enter commits it: {first shown, last shown}; then a month lands: {first shown, last shown} again. |
| 360 | 13 | `public static int[] spanOnTheStrip(int n, double fromAt, double toAt) throws Exception` | A span dragged on the overview strip of a chart of n months, from the month at x = `fromAt` of the strip's width to the one at `toAt` (fractions), outside the window: {first shown, last shown, the month pressed, the m... |
| 374 | 5 | `static void fire(Node target, javafx.event.EventType<MouseEvent> type, double x, double y)` |  |

### the index and the cursor (lines 380-417)

| line | len | member | says |
|---:|---:|---|---|
| 388 | 1 | **type** `public record Read(int panes, List<String> readings, double[] values, List<String> ownWords, List<String> c...` | What the cursor reads on a chart of three lines in three units (money, per cent, people - one of them in a pane of its own), at month `at` of n, the index on or off over the window from..to: each line's reading, its s... |
| 390 | 27 | `public static Read readAt(int n, int from, int to, int at, boolean index) throws Exception` |  |

### kept for the session (lines 418-513)

| line | len | member | says |
|---:|---:|---|---|
| 421 | 14 | `static Map<String, String> state(TimeChart c)` | What a chart shows of its setup, as words to compare: its window, its lines, the picker's lines, the places, the index, the picker. |
| 442 | 36 | `public static List<String[]> keptAcross(String key) throws Exception` | A chart keyed `key` with a source, done to as a player would - a series added from the picker, a second, one put in its own pane, the index on, the picker left open with a word in its box, the window typed - read; the... |
| 483 | 24 | `public static String[] smallFromItsTwin(String key) throws Exception` | A small chart keyed `key` opened full size, a series added and the index switched there: the small chart's lines and index before and after, and whether the twin is gone once closed. |
| 508 | 5 | `static String keysOf(TimeChart c)` |  |

### the picker (HistoryCheck) (lines 514-646)

| line | len | member | says |
|---:|---:|---|---|
| 517 | 5 | `public static List<String> traceKeys()` | Every TRACES series' key, in order. |
| 524 | 5 | `public static List<String> traceLabels()` | Every TRACES series' label, in order. |
| 531 | 5 | `public static List<String> catalogueKeys()` | The picker's catalogue, by key. |
| 538 | 10 | `public static List<List<String>> presets()` | City History's presets, each {name, keys...}. |
| 550 | 5 | `public static Map<String, List<String>> groups()` | The series each group holds, by group, in TRACES' order. |
| 561 | 17 | `public static List<String> unreachedByTheirLabels() throws Exception` | The open picker on a chart with City History's catalogue, each label in turn typed into its box: the keys whose label, typed, shows no row for them - none, when the search finds every series. |
| 580 | 5 | `public static List<String> found(String typed)` | What the picker's box finds for a text, by key (TimeChart.find(), the search the box runs). |
| 590 | 16 | `public static String[] presetPressed(String key, int i) throws Exception` | Preset i pressed in the open picker of a chart of `own` lines: {the lines drawn, the lines the picker holds, whether its chip is lit after}. |
| 613 | 33 | `public static List<String> anyGroupOnAnyTopic() throws Exception` | For every preset: the chart filled with it, then a series from every group not in it added from the picker's row, then a month landing - the series added that are not drawn after it, "preset: key" each (none, when a l... |

