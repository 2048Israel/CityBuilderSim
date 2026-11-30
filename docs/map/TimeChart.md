# TimeChart.java - 1,652 lines · 92 methods · 20 constants · interface

`ham/citybuildersim/ui/TimeChart.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> A chart of months (0.7.23): lines over a window the player drags, wheels
> and ranges through, years on its axis, recessions named on their bands,
> the episodes on a lane under it, the player's decisions as flags, a
> crosshair that reads every line, and an overview of the whole history
> with the window on it - or, small, the same lines and years without the
> controls, and since 0.7.38 the decisions it is handed on a smaller lane.
> 
> WHY. Jerus: "in teh graphs you should be able to pan the chart just like
> yahoo finance does if you get what i mean, and it actually have interactive
> graph, and like also the crisis labels and all". City History drew a
> JavaFX LineChart - a node per point, three chips for the window, a month
> number on the axis that nobody could read as a date, grey bands nothing
> named - and a LineChart has no pan, no wheel and one y-axis. This draws on
> a canvas: one pass a frame, every month of a four-thousand-month city
> without thinning it to keep the node count down, two axes of its own, and
> the bands, lanes and flags in the same coordinates as the lines.
> 
> NOTHING HERE IS ARITHMETIC ABOUT THE CITY. The window, the ticks, the
> scales, the lanes and the flags are ChartModel's, which ChartCheck holds
> to, and since 0.7.50 so are the copy of what it is handed that it draws
> from and the stack's runs and reach (setData(); ChartModel, WHAT A CHART
> DRAWS FROM); the bands and episodes YearBook's; the decisions the
> DecisionLog's; each line's values the screen's, in its stored units, with
> the screen's own formatter to read them. This draws and listens.

**Uses:** [Palette](Palette.md) (95), [ChartModel](ChartModel.md) (72), [Kept](Kept.md) (38), [YearBook](YearBook.md) (35), [CityCalendar](CityCalendar.md) (18), [DecisionLog](DecisionLog.md) (6), [Pieces](Pieces.md) (3), [HistoryScreen](HistoryScreen.md) (2), [ResearchView](ResearchView.md) (2), [UserInterface](UserInterface.md) (1), [GameLog](GameLog.md) (1)

**Used by (14):** [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [ChartFitBench](ChartFitBench.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [KeptBench](KeptBench.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [ResearchScreen](ResearchScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md)

## Sections

| line | section |
|---:|---|
| 63 | · the dials |
| 116 | · what it is handed |
| 189 | · its nodes |
| 212 | · geometry |
| 217 | · interaction |
| 318 | WHAT IT DRAWS, HANDED OVER ON EVERY REBUILD |
| 497 | THE LEGEND AND THE RANGES |
| 560 | THE GEOMETRY |
| 615 | THE SCALES, FIT TO WHAT IS SHOWN |
| 684 | DRAWING |
| 1160 | · the overview |
| 1259 | WHAT IS UNDER THE POINTER, AND THE CARD |
| 1493 | LISTENING: THE DRAG, THE WHEEL, THE CLICK, THE OVERVIEW |
| 1625 | · small helpers |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 66 | `TimeChart.AXIS_W` | `64` | How wide a y-axis's labels are held. |
| 69 | `TimeChart.NO_AXIS_W` | `14` | The margin on a side with no axis. |
| 72 | `TimeChart.BAND_ROW` | `20` | The row above the plot that recessions' names sit in. |
| 75 | `TimeChart.TIME_ROW` | `20` | The row under the plot that the years sit in. |
| 78 | `TimeChart.EPISODE_ROW` | `18` | One row of the episode lane. |
| 81 | `TimeChart.FLAG_ROW` | `24` | The decision lane. |
| 84 | `TimeChart.SMALL_FLAG_ROW` | `18` | ...on a small chart handed decisions (0.7.38): the same lane, smaller. |
| 87 | `TimeChart.OVERVIEW` | `52` | The overview strip under the lanes. |
| 90 | `TimeChart.HANDLE` | `7` | How close, in pixels, the pointer must be to the overview window's edge to take it. |
| 93 | `TimeChart.FLAG_GAP` | `16` | A flag closer than this many pixels to the first of the group before it is drawn in that group, as one flag with the count. |
| 96 | `TimeChart.RECESSION_SHADE` | `.10` | How strongly a recession is shaded: enough to see, not enough to read as a colour. |
| 99 | `TimeChart.DRAG_SLOP` | `3` | How far a press may wander and still be a click rather than a drag. |
| 102 | `TimeChart.SETTLE_MS` | `280` | How long the window must rest before the page under the chart is redrawn for it, in milliseconds. |
| 105 | `TimeChart.CARD_W` | `300` | The card's widest. |
| 108 | `TimeChart.NOTCH` | `40` | A wheel notch, in the pixels JavaFX reports it as. |
| 111 | `TimeChart.WHEEL_OWNER` | `"TimeChart.wheel"` | Which node owns the wheel: the window's page-scroll filter leaves a wheel over this alone (UserInterface). |
| 114 | `TimeChart.OVERHANG` | `2000` | How far above and below its own box the chart's clip reaches (0.7.40): it cuts the sides only. |
| 856 | `TimeChart.MARK_REACH` | `5` | How near a mark the pointer must be, in pixels, for the card to say it (0.7.45). |
| 1443 | `TimeChart.CARD_DECISIONS` | `10` | At most this many decisions are listed on a flag's card; the rest are counted. |
| 1628 | `TimeChart.MEASURE` | `new javafx.scene.text.Text()` | One Text node, reused to measure a string's width in a font (textWidth()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 164 | `private final ChartModel window` |  |
| 165 | `private final Set<String> hidden` |  |
| 166 | `private final boolean main` |  |
| 168 | `private List<Integer> months` |  |
| 176 | `private int yearly` | How many of the months, from the first, are folded years (0.7.55; HistorySave.yearlyPoints()): each drawn at its year's last month, as the history keeps it, and read in the crosshair as its year. |
| 177 | `private List<Line> lines` |  |
| 178 | `private Axis left, right` |  |
| 179 | `private boolean squashed, log` |  |
| 180 | `private Stack stack` |  |
| 181 | `private List<YearBook.Band> bands` |  |
| 182 | `private List<YearBook.Episode> episodes` |  |
| 183 | `private int[] lanes` |  |
| 184 | `private List<ChartModel.Flag> flags` |  |
| 186 | `private List<ChartModel.Mark> marks` | What the model did on its own that a line answers to (0.7.45: the basket's links), drawn over the plot on the big chart. |
| 187 | `private String emptySays` |  |
| 192 | `final Canvas plot` | Not private: KeptBench fires the pointer's moves on it (KeptCheck's crosshair). |
| 193 | `private final Canvas strip` |  |
| 194 | `private final Pane over` |  |
| 195 | `private final VBox card` |  |
| 197 | `final FlowPane legend` | Not private: KeptBench puts the kept chips back after a page is built new. |
| 198 | `final HBox ranges` |  |
| 199 | `private final HBox lead` |  |
| 200 | `private final Label fullButton` |  |
| 201 | `private final Label spanSays` |  |
| 202 | `private final Label hint` |  |
| 203 | `private final HBox toolbar` |  |
| 210 | `Kept.Pool chipPool` | The legend's chips and the range buttons, kept from one setData() to the next (study UP4, KP1): a chip under the pointer is not made again every month, so it keeps its hover and its tooltip. |
| 214 | `private double width` |  |
| 215 | `private double plotLeft, plotRight, top` |  |
| 219 | `private double hoverX` |  |
| 220 | `private Object pinned` |  |
| 221 | `private double pinnedX` |  |
| 222 | `private double pressX` |  |
| 223 | `private double pressLo, pressHi, pressMonth` |  |
| 224 | `private boolean dragging` |  |
| 225 | `private int stripMode` |  |
| 226 | `private boolean full` |  |
| 227 | `private final List<Runnable> followers` |  |
| 228 | `private Runnable onSettled, onFullScreen` |  |
| 229 | `private final javafx.animation.PauseTransition settle` |  |
| 711 | `private boolean faultLogged` | Whether this chart has written a fault to the log: once a chart, so a fault on every frame is one entry (0.7.50). |
| 757 | `int paints` | How many frames this chart has painted (KeptCheck counts them: a chart on a kept page is told its data at every draw). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 1592 | **type** `final class TimeChart extends VBox` | A chart of months (0.7.23): lines over a window the player drags, wheels and ranges through, years on its axis, recessions named on their bands, the episodes on a lane under it, the player's decisions as flags, a cros... |

### the dials (lines 63-115)

### what it is handed (lines 116-188)

| line | len | member | says |
|---:|---:|---|---|
| 124 | 16 | **type** `record Line(String key, String label, String colour, int side, double[] values, DoubleUnaryOperator toPlot,...` | One line: its key and name, its colour, the axis it reads against (0 left, 1 right), its values in their stored units aligned to the months, what turns a stored value into the axis's units, how a stored value is read ... |
| 127 | 4 | `Line(String key, String label, String colour, int side, double[] values, DoubleUnaryOperator toPlot, DoubleFunction<String> rea...` _(in TimeChart.Line)_ | ...drawn solid, as every line was until 0.7.45. |
| 133 | 1 | `Line asDashed()` _(in TimeChart.Line)_ | The same line drawn dashed (0.7.45): what people expect beside what happened. |
| 136 | 3 | `Line alignedTo(int n)` _(in TimeChart.Line)_ | The same line with its own copy of its values, exactly n months long (0.7.50; ChartModel.aligned()). |
| 142 | 1 | **type** `interface Tick` | What a gridline says: from its value, the step between two of them, and the largest on its axis, whose unit every one of them takes (UX8). |
| 142 | 1 | `String says(double v, double step, double top)` _(in TimeChart.Tick)_ |  |
| 145 | 1 | **type** `record Axis(Tick tick, boolean fromZero)` | One value axis: what a gridline says; and whether it starts at zero. |
| 148 | 15 | **type** `record Stack(double[][] layers, String[] names, String[] colours, DoubleUnaryOperator toPlot, DoubleFunctio...` | Layers stacked from zero under the first line (GDP in layers, 0.7.6): their values, names and colours. |
| 151 | 5 | `Stack alignedTo(int n)` _(in TimeChart.Stack)_ | The same stack with its own copy of every layer, exactly n months long (0.7.50; ChartModel.aligned()). |
| 158 | 1 | `String name(int p)` _(in TimeChart.Stack)_ | Layer p's name, or nothing for a layer handed no name. |
| 161 | 1 | `String colour(int p)` _(in TimeChart.Stack)_ | Layer p's colour, or the muted ink for a layer handed none. |

### its nodes (lines 189-211)

### geometry (lines 212-216)

### interaction (lines 217-317)

| line | len | member | says |
|---:|---:|---|---|
| 238 | 79 | `TimeChart(ChartModel window, Set<String> hidden, boolean main)` | one draws the decision lane alone, and only when it is handed flags) |

### WHAT IT DRAWS, HANDED OVER ON EVERY REBUILD (lines 318-496)

| line | len | member | says |
|---:|---:|---|---|
| 334 | 5 | `void setData(List<Integer> months, List<Line> lines, Axis left, Axis right, boolean squashed, boolean log, Stack stack, List<Ye...` | Everything the chart draws. |
| 346 | 29 | `void setData(List<Integer> months, List<Line> lines, Axis left, Axis right, boolean squashed, boolean log, Stack stack, List<Ye...` | ...and the marks over the plot (0.7.45): the basket's links, which City History hands the big chart while it draws an index line. |
| 377 | 3 | `private static<T> List<T> fixed(List<T> list)` | A list as the chart keeps it: its own copy, so the caller's can change afterwards. |
| 381 | 4 | `private Object sameBand(YearBook.Band b)` |  |
| 387 | 5 | `void setSize(double width, double plotHeight)` | The width the chart is drawn at, and the plot's height; the lanes and the overview take what they need. |
| 407 | 5 | `double heightBesidePlot()` | The height everything but the plot takes, for a caller fitting the chart to a space (full screen): the chart's own preferred height at the width it is drawn at - the toolbar as its legend wraps there, the lanes, the o... |
| 418 | 8 | `void fitTo(double width, double height)` | The chart drawn this wide and, all of it, this high (FW10): the width first, which sets how the legend wraps; then what stands beside the plot, measured at that wrap; then the plot whatever the height leaves - and one... |
| 428 | 1 | `double plotHeight()` | The plot's height as the chart was last given it (setSize), for the harness that checks a fit. |
| 431 | 1 | `boolean hovering()` | Whether the pointer's crosshair is on the plot (what KeptCheck reads after a month is redrawn over the chart). |
| 434 | 5 | `int legendRows()` | How many rows the laid-out legend holds: the distinct layoutY of its visible chips (0 with none). |
| 441 | 1 | `void follow(TimeChart leader)` | Called with nothing when the window moves - a chart that shows the same window redraws. |
| 444 | 1 | `void onSettled(Runnable r)` | What runs once the window has rested: the screen's redraw, for the readings that follow the window. |
| 447 | 1 | `void onFullScreen(Runnable r)` | What the full-screen button does. |
| 450 | 1 | `void withoutFullScreen()` | A big chart on another tab (0.7.35: Trade's rate over time) has no full-screen button: only City History lays a chart out full screen. |
| 453 | 1 | `boolean isDragging()` | True while a drag is in hand on a chart that is on screen: a month's redraw waits for the release. |
| 463 | 7 | `void letGo()` | Leaves the chart at rest (after the docs pass): no drag in hand, no overview edge held, no redraw waiting. |
| 472 | 1 | `HBox lead()` | The slot at the left of the toolbar: the title and the date, in full screen. |
| 475 | 21 | `void setFull(boolean full)` | Full screen or not: the button's words and icon. |

### THE LEGEND AND THE RANGES (lines 497-559)

| line | len | member | says |
|---:|---:|---|---|
| 505 | 30 | `private void buildLegend()` | The legend, a chip a line (KP1: kept). |
| 536 | 12 | `private void buildRanges()` |  |
| 550 | 9 | `private void paintRanges()` | The range button lit is the one the window still shows exactly; a pan or a wheel lights none. |

### THE GEOMETRY (lines 560-614)

| line | len | member | says |
|---:|---:|---|---|
| 564 | 1 | `private int laneRows()` |  |
| 566 | 5 | `private boolean anyOnRight()` |  |
| 572 | 1 | `private double plotBottom()` |  |
| 573 | 1 | `private double episodesTop()` |  |
| 574 | 1 | `private double flagsTop()` |  |
| 575 | 1 | `private double canvasHeight()` |  |
| 582 | 1 | `private boolean flagLane()` | Whether the decision lane is drawn: always on the big chart, and on a small one handed a decision to show (0.7.38: the Bank's rates and Finances' debt and rate were handed theirs and drew none). |
| 585 | 1 | `private double flagRow()` | The lane's height: the big chart's, or a small chart's. |
| 587 | 4 | `private void layoutCanvases()` |  |
| 593 | 15 | `private void geometry()` | The canvases' sizes and the legend's wrap length for the width and the plot's height, without the draw (fitTo() measures between the two). |
| 609 | 1 | `private double plotW()` |  |
| 611 | 1 | `private double xOf(double month)` |  |
| 613 | 1 | `private double monthAt(double x)` |  |

### THE SCALES, FIT TO WHAT IS SHOWN (lines 615-683)

| line | len | member | says |
|---:|---:|---|---|
| 619 | 1 | `private boolean shown(Line l)` |  |
| 622 | 11 | `private double plotted(Line l, int i, double[] own)` | A line's value at index i in the axis's units, or NaN: through toPlot, the log, or its own low-to-high. |
| 635 | 5 | `private double[][] ownRanges()` | Each shown line's low and high in the window, for the squashed chart. |
| 642 | 36 | `private ChartModel.Scale[] scales(double[][] own)` | The two axes' scales for the window: {left, right}; null for a side with nothing on it. |
| 680 | 3 | `private double[] stackReach()` | What the stack's first three layers reach in the window, summed from zero (ChartModel.stackReach()). |

### DRAWING (lines 684-1159)

| line | len | member | says |
|---:|---:|---|---|
| 702 | 7 | `void draw()` | Draws the chart, its overview and its card, and lights the range button the window still matches. |
| 714 | 5 | `private void fault(String what, RuntimeException e)` | A fault in this chart, written to the log with its stack trace the first time only. |
| 725 | 15 | `private void skipFrame(RuntimeException e)` | A frame that failed, skipped: the state a drawing step saved put back (each saves one at a time, and a restore with nothing saved does nothing), the canvases cleared, the card hidden, and the fault logged. |
| 746 | 9 | `private<T extends javafx.event.Event> javafx.event.EventHandler<T> guarded(javafx.event.EventHandler<T> h)` | A handler that cannot throw into JavaFX's event dispatch (0.7.50): what it throws is the chart's fault, logged once, and the event is dropped. |
| 760 | 66 | `private void paint()` | One frame: draw()'s, which catches what it throws. |
| 827 | 27 | `private void drawBands(GraphicsContext g, double bottom)` |  |
| 859 | 17 | `private void drawMarks(GraphicsContext g, double bottom)` | The marks in view: a dashed hairline in the muted ink through the plot, and its word at the plot's top (0.7.45). |
| 878 | 8 | `private ChartModel.Mark markAt(double x)` | The mark within MARK_REACH of the pointer, or null. |
| 887 | 19 | `private void drawStack(GraphicsContext g, ChartModel.Scale s, double bottom)` |  |
| 907 | 12 | `private void fillRun(GraphicsContext g, List<double[]> run)` |  |
| 920 | 5 | `private void clipToPlot(GraphicsContext g)` |  |
| 927 | 45 | `private boolean drawLines(GraphicsContext g, ChartModel.Scale[] scale, double[][] own, double bottom)` | The lines, each month a point, or each bucket of months one where they outnumber the pixels. |
| 973 | 27 | `private void drawAxes(GraphicsContext g, ChartModel.Scale[] scale, double bottom)` |  |
| 1001 | 20 | `private void drawTime(GraphicsContext g, List<ChartModel.Tick> ticks, double bottom)` |  |
| 1028 | 3 | `public static String episodeColour(String kind)` | An episode's colour: a crisis or a depression is bad news, the rest are a watch - verdicts, which is what these are. |
| 1032 | 33 | `private void drawEpisodes(GraphicsContext g)` |  |
| 1074 | 9 | `static String flagColour(String kind)` | A flag's colour: the area its decision is about - money blue, people teal, building pink - and since 0.7.109 (batch Z2) zoning's in the ground's sand (Palette.ORE, the land office's colour for what the ground holds), ... |
| 1084 | 3 | `private List<ChartModel.Cluster> clusters()` |  |
| 1088 | 47 | `private void drawFlags(GraphicsContext g)` |  |
| 1136 | 23 | `private void drawCrosshair(GraphicsContext g, ChartModel.Scale[] scale, double[][] own, double bottom)` |  |

### the overview (lines 1160-1258)

| line | len | member | says |
|---:|---:|---|---|
| 1162 | 3 | `private double stripX(double month)` |  |
| 1166 | 3 | `private double stripMonth(double x)` |  |
| 1170 | 88 | `private void drawStrip()` |  |

### WHAT IS UNDER THE POINTER, AND THE CARD (lines 1259-1492)

| line | len | member | says |
|---:|---:|---|---|
| 1263 | 3 | `private boolean inPlot(double x, double y)` |  |
| 1268 | 1 | `private Object hovered()` | The band, the episode or the flag under the pointer, or null. |
| 1270 | 33 | `private Object itemAt(double x, double y)` |  |
| 1305 | 34 | `private void fillCard(ChartModel.Scale[] scale, double[][] own)` | Fills the card for what is pinned, or else what is under the pointer; hides it when there is nothing. |
| 1340 | 7 | `private static Label caption(String text, String colour)` |  |
| 1348 | 7 | `private static Label head(String text)` |  |
| 1356 | 19 | `private static HBox row(String colour, String name, String value)` |  |
| 1377 | 1 | `void setYearly(int years)` | The folded years at the front of the months this chart is handed (0.7.55; HistorySave.yearlyPoints()). |
| 1379 | 33 | `private void crosshairCard(YearBook.Band in)` |  |
| 1413 | 17 | `private void bandCard(YearBook.Band b)` |  |
| 1431 | 10 | `private void episodeCard(YearBook.Episode e)` |  |
| 1446 | 6 | `static String flagCounts(int decisions, int discoveries)` | A flag's head counts, the two kinds apart (pure): "2 decisions", "1 discovery", "2 decisions · 1 discovery"; none of either reads "0 decisions". |
| 1453 | 37 | `private void flagCard(ChartModel.Cluster c)` |  |
| 1491 | 1 | `private static String months(int n)` |  |

### LISTENING: THE DRAG, THE WHEEL, THE CLICK, THE OVERVIEW (lines 1493-1624)

| line | len | member | says |
|---:|---:|---|---|
| 1497 | 56 | `private void listen()` |  |
| 1554 | 13 | `private void wheel(ScrollEvent e)` |  |
| 1568 | 43 | `private void listenToStrip()` |  |
| 1613 | 5 | `private void moved(boolean settled)` | The window moved: this chart, the charts that follow it, and - once it rests - the page. |
| 1620 | 4 | `void unpin()` | Drops a pinned card: going into full screen and coming out of it, Esc's way out included (HistoryScreen.setChartFull()). |

### small helpers (lines 1625-1652)

| line | len | member | says |
|---:|---:|---|---|
| 1630 | 5 | `static double textWidth(String s, Font f)` |  |
| 1637 | 9 | `static String fit(String text, double room, Font f)` | The text, cut with an ellipsis to fit `room` pixels; empty when not even a few letters fit. |
| 1647 | 5 | `private static String trim(double v)` |  |

