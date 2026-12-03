# ChartBench.java - 479 lines · 35 methods · 0 constants · interface

`ham/citybuildersim/ui/ChartBench.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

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

**Uses:** [TimeChart](TimeChart.md) (51), [HistoryScreen](HistoryScreen.md) (38), [Palette](Palette.md) (17), [ChartModel](ChartModel.md) (12), [CityCalendar](CityCalendar.md) (4), [FollowBench](FollowBench.md) (1)

**Used by (2):** [ChartCheck](ChartCheck.md), [HistoryCheck](HistoryCheck.md)

## Sections

| line | section |
|---:|---|
| 75 | · a source over made-up series |
| 114 | · what a chart drew |
| 171 | · the window |
| 216 | · the index and the cursor |
| 254 | · kept for the session |
| 347 | · the picker (HistoryCheck) |

## Fields (state)

| line | field | says |
|---:|---|---|
| 88 | `final Map<String, double[]> made` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 446 | **type** `public final class ChartBench` | The time chart as ChartCheck and HistoryCheck drive it (UX23-C): a TimeChart made and handed its lines on the FX thread, then done to as the player does - a window typed or dragged as a span on the strip, a line added... |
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

### what a chart drew (lines 114-170)

| line | len | member | says |
|---:|---:|---|---|
| 117 | 1 | **type** `public record Drawn(int panes, List<String> titles, List<String> lays)` | What a chart drew: how many panes, each pane under the first's title, and each line's lay as "pane/side/under" ("-" for a hidden one). |
| 119 | 9 | `static Drawn drawnOf(TimeChart c)` |  |
| 133 | 9 | `public static Drawn twoOfOneUnit(double first, double second) throws Exception` | Two lines of one unit (per cent) on a chart: the first rises `first` across the window, the second `second` - the own-pane rule's fixture, from either side of its third and in either order. |
| 144 | 10 | `public static Drawn threeUnits() throws Exception` | ...and three lines of three units, each moving alike: the third unit's pane. |
| 156 | 14 | `public static Drawn[] placedByHand() throws Exception` | Two lines that share an axis, the second put in a pane of its own by its chip - and then handed back to the rule. |

### the window (lines 171-215)

| line | len | member | says |
|---:|---:|---|---|
| 177 | 13 | `public static int[] typedWindow(int n, String from, String to) throws Exception` | The window typed into its two boxes on a chart of n months, as Enter commits it: {first shown, last shown}; then a month lands: {first shown, last shown} again. |
| 196 | 13 | `public static int[] spanOnTheStrip(int n, double fromAt, double toAt) throws Exception` | A span dragged on the overview strip of a chart of n months, from the month at x = `fromAt` of the strip's width to the one at `toAt` (fractions), outside the window: {first shown, last shown, the month pressed, the m... |
| 210 | 5 | `static void fire(Node target, javafx.event.EventType<MouseEvent> type, double x, double y)` |  |

### the index and the cursor (lines 216-253)

| line | len | member | says |
|---:|---:|---|---|
| 224 | 1 | **type** `public record Read(int panes, List<String> readings, double[] values, List<String> ownWords, List<String> c...` | What the cursor reads on a chart of three lines in three units (money, per cent, people - one of them in a pane of its own), at month `at` of n, the index on or off over the window from..to: each line's reading, its s... |
| 226 | 27 | `public static Read readAt(int n, int from, int to, int at, boolean index) throws Exception` |  |

### kept for the session (lines 254-346)

| line | len | member | says |
|---:|---:|---|---|
| 257 | 14 | `static Map<String, String> state(TimeChart c)` | What a chart shows of its setup, as words to compare: its window, its lines, the picker's lines, the places, the index, the picker. |
| 278 | 36 | `public static List<String[]> keptAcross(String key) throws Exception` | A chart keyed `key` with a source, done to as a player would - a series added from the picker, a second, one put in its own pane, the index on, the picker left open with a word in its box, the window typed - read; the... |
| 319 | 21 | `public static String[] smallFromItsTwin(String key) throws Exception` | A small chart keyed `key` opened full size, a series added and the index switched there: the small chart's lines and index before and after, and whether the twin is gone once closed. |
| 341 | 5 | `static String keysOf(TimeChart c)` |  |

### the picker (HistoryCheck) (lines 347-479)

| line | len | member | says |
|---:|---:|---|---|
| 350 | 5 | `public static List<String> traceKeys()` | Every TRACES series' key, in order. |
| 357 | 5 | `public static List<String> traceLabels()` | Every TRACES series' label, in order. |
| 364 | 5 | `public static List<String> catalogueKeys()` | The picker's catalogue, by key. |
| 371 | 10 | `public static List<List<String>> presets()` | City History's presets, each {name, keys...}. |
| 383 | 5 | `public static Map<String, List<String>> groups()` | The series each group holds, by group, in TRACES' order. |
| 394 | 17 | `public static List<String> unreachedByTheirLabels() throws Exception` | The open picker on a chart with City History's catalogue, each label in turn typed into its box: the keys whose label, typed, shows no row for them - none, when the search finds every series. |
| 413 | 5 | `public static List<String> found(String typed)` | What the picker's box finds for a text, by key (TimeChart.find(), the search the box runs). |
| 423 | 16 | `public static String[] presetPressed(String key, int i) throws Exception` | Preset i pressed in the open picker of a chart of `own` lines: {the lines drawn, the lines the picker holds, whether its chip is lit after}. |
| 446 | 33 | `public static List<String> anyGroupOnAnyTopic() throws Exception` | For every preset: the chart filled with it, then a series from every group not in it added from the picker's row, then a month landing - the series added that are not drawn after it, "preset: key" each (none, when a l... |

