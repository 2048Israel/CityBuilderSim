# TimeChart.java - 2,718 lines · 167 methods · 26 constants · interface

`ham/citybuildersim/ui/TimeChart.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (173), [ChartModel](ChartModel.md) (118), [Kept](Kept.md) (77), [YearBook](YearBook.md) (39), [CityCalendar](CityCalendar.md) (21), [HistoryScreen](HistoryScreen.md) (16), [DecisionLog](DecisionLog.md) (6), [Pieces](Pieces.md) (3), [Formats](Formats.md) (2), [ResearchView](ResearchView.md) (2), [UserInterface](UserInterface.md) (1), [GameLog](GameLog.md) (1)

**Used by (19):** [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [ChartBench](ChartBench.md), [ChartFitBench](ChartFitBench.md), [FinancesBench](FinancesBench.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [KeptBench](KeptBench.md), [PanelBench](PanelBench.md), [Pieces](Pieces.md), [PlaceGhost](PlaceGhost.md), [PolicyScreen](PolicyScreen.md), [ResearchScreen](ResearchScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md)

## Sections

| line | section |
|---:|---|
| 64 | · the dials |
| 126 | · what it is handed |
| 272 | · how it is laid (UX23-C) |
| 293 | · its nodes |
| 318 | · geometry |
| 323 | · interaction |
| 474 | WHAT IT DRAWS, HANDED OVER ON EVERY REBUILD |
| 719 | THE CHART FOR EVERY CHART (UX23-C) |
| 1226 | THE LEGEND AND THE RANGES |
| 1344 | THE GEOMETRY |
| 1404 | THE SCALES, FIT TO WHAT IS SHOWN |
| 1596 | DRAWING |
| 2200 | · the overview |
| 2299 | WHAT IS UNDER THE POINTER, AND THE CARD |
| 2548 | LISTENING: THE DRAG, THE WHEEL, THE CLICK, THE OVERVIEW |
| 2691 | · small helpers |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `TimeChart.AXIS_W` | `64` | How wide a y-axis's labels are held. |
| 70 | `TimeChart.NO_AXIS_W` | `14` | The margin on a side with no axis. |
| 73 | `TimeChart.BAND_ROW` | `20` | The row above the plot that recessions' names sit in. |
| 76 | `TimeChart.TIME_ROW` | `20` | The row under the plot that the years sit in. |
| 79 | `TimeChart.EPISODE_ROW` | `18` | One row of the episode lane. |
| 82 | `TimeChart.FLAG_ROW` | `24` | The decision lane. |
| 85 | `TimeChart.SMALL_FLAG_ROW` | `18` | ...on a small chart handed decisions (0.7.38): the same lane, smaller. |
| 88 | `TimeChart.OVERVIEW` | `52` | The overview strip under the lanes. |
| 91 | `TimeChart.HANDLE` | `7` | How close, in pixels, the pointer must be to the overview window's edge to take it. |
| 94 | `TimeChart.FLAG_GAP` | `16` | A flag closer than this many pixels to the first of the group before it is drawn in that group, as one flag with the count. |
| 97 | `TimeChart.RECESSION_SHADE` | `.10` | How strongly a recession is shaded: enough to see, not enough to read as a colour. |
| 100 | `TimeChart.DRAG_SLOP` | `3` | How far a press may wander and still be a click rather than a drag. |
| 103 | `TimeChart.SETTLE_MS` | `280` | How long the window must rest before the page under the chart is redrawn for it, in milliseconds. |
| 106 | `TimeChart.CARD_W` | `300` | The card's widest. |
| 109 | `TimeChart.NOTCH` | `40` | A wheel notch, in the pixels JavaFX reports it as. |
| 112 | `TimeChart.WHEEL_OWNER` | `"TimeChart.wheel"` | Which node owns the wheel: the window's page-scroll filter leaves a wheel over this alone (UserInterface). |
| 115 | `TimeChart.OVERHANG` | `2000` | How far above and below its own box the chart's clip reaches (0.7.40): it cuts the sides only. |
| 118 | `TimeChart.PANE_GAP` | `30` | The gap between two panes on a big chart (UX23-C): the lower pane's title stands in it, clear of both panes' end figures. |
| 121 | `TimeChart.SMALL_PANE_GAP` | `6` | The gap between two panes on a small chart, which titles none. |
| 124 | `TimeChart.FIRST_PANE_WEIGHT` | `2` | The first pane's height against each other pane's: it carries both axes and, on City History, the layers. |
| 662 | `TimeChart.FRAMED` | `30` | What a main chart's frame takes of its width beside the plot: its padding and its border, both sides. |
| 1463 | `TimeChart.INDEXED` | `"100 at the start"` | The unit every indexed line shares. |
| 1776 | `TimeChart.MARK_REACH` | `5` | How near a mark the pointer must be, in pixels, for the card to say it (0.7.45). |
| 2010 | `TimeChart.TICK_CHARS` | `9` | The most characters a gridline's words have beside the plot: AXIS_W less its gap, at the axis's face. |
| 2498 | `TimeChart.CARD_DECISIONS` | `10` | At most this many decisions are listed on a flag's card; the rest are counted. |
| 2694 | `TimeChart.MEASURE` | `new javafx.scene.text.Text()` | One Text node, reused to measure a string's width in a font (textWidth()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 224 | `private final ChartModel window` |  |
| 225 | `private final Set<String> hidden` |  |
| 226 | `private final boolean main` |  |
| 232 | `private final ChartModel.Setup setup` | What the player has made of this chart (UX23-C; ChartModel.Setup): the lines added, where each goes, the index, the picker - by the chart's key for the session, or this chart's own for one made without. |
| 234 | `private final String key` | The chart's key, or null for one made without (its setup lives and goes with it). |
| 236 | `private Source source` | Where the picker finds its series, or null: no "+ a series", no full-size view. |
| 242 | `private java.util.function.Supplier<java.util.Collection<String>> picked` | What the picker reads and toggles: the setup's added lines, or (City History's, picks()) the screen's own picks, which are every line it draws. |
| 243 | `private java.util.function.Consumer<String> toggle` |  |
| 244 | `private java.util.function.Consumer<List<String>> fill` |  |
| 247 | `private List<Line> handed` | The lines as the screen handed them, before the picker's are added: what a full-size twin is handed in turn. |
| 249 | `private Object[] handedRest` | Everything setData() was last handed but the lines, for the twin: {left, right, log, stack, bands, episodes, flags, marks, empty}. |
| 251 | `private List<Integer> months` |  |
| 259 | `private int yearly` | How many of the months, from the first, are folded years (0.7.55; HistorySave.yearlyPoints()): each drawn at its year's last month, as the history keeps it, and read in the crosshair as its year. |
| 260 | `private List<Line> lines` |  |
| 261 | `private Axis left, right` |  |
| 262 | `private boolean log` |  |
| 263 | `private Stack stack` |  |
| 264 | `private List<YearBook.Band> bands` |  |
| 265 | `private List<YearBook.Episode> episodes` |  |
| 266 | `private int[] lanes` |  |
| 267 | `private List<ChartModel.Flag> flags` |  |
| 269 | `private List<ChartModel.Mark> marks` | What the model did on its own that a line answers to (0.7.45: the basket's links), drawn over the plot on the big chart. |
| 270 | `private String emptySays` |  |
| 279 | `private ChartModel.Lay[] lays` | Where each line is drawn, the own-pane rule's answer (ChartModel.lay()): its pane and its side; null for a hidden line, and null as a whole until first laid. |
| 281 | `private double[][] idx` | Each line rebased to 100 at the window's start while the index is on (ChartModel.indexed()); null for a line that cannot be, and all null with the index off. |
| 283 | `private double[] moves` | How far each line moved in the window when last laid, in its axis's units (NaN for none): what lay() was handed. |
| 291 | `private PaneAt[] panes` | The panes of the last frame, the first at the top. |
| 296 | `final Canvas plot` | Not private: KeptBench fires the pointer's moves on it (KeptCheck's crosshair). |
| 298 | `final Canvas strip` | Not private: ChartBench drags a span on it. |
| 299 | `private final Pane over` |  |
| 301 | `final VBox card` | Not private: ChartBench reads the cursor's card. |
| 303 | `final FlowPane legend` | Not private: KeptBench puts the kept chips back after a page is built new. |
| 304 | `final HBox ranges` |  |
| 305 | `private final HBox lead` |  |
| 306 | `private final Label fullButton` |  |
| 307 | `private final Label spanSays` |  |
| 308 | `private final Label hint` |  |
| 309 | `private final HBox toolbar` |  |
| 316 | `Kept.Pool chipPool` | The legend's chips and the range buttons, kept from one setData() to the next (study UP4, KP1): a chip under the pointer is not made again every month, so it keeps its hover and its tooltip. |
| 320 | `private double width` |  |
| 321 | `private double plotLeft, plotRight, top` |  |
| 325 | `private double hoverX` |  |
| 326 | `private Object pinned` |  |
| 327 | `private double pinnedX` |  |
| 328 | `private double pressX` |  |
| 329 | `private double pressLo, pressHi, pressMonth` |  |
| 330 | `private boolean dragging` |  |
| 332 | `private int stripMode` | What a press on the overview holds: 0 nothing, 1 the window, 2 its left handle, 3 its right, 4 a span from outside it (UX23-C). |
| 334 | `private double stripPressX` | Where a span's press was, and whether it has become a drag yet (a click without one centres). |
| 335 | `private boolean spanned` |  |
| 336 | `private boolean full` |  |
| 337 | `private final List<Runnable> followers` |  |
| 338 | `private Runnable onSettled, onFullScreen` |  |
| 339 | `private final javafx.animation.PauseTransition settle` |  |
| 745 | `final javafx.scene.control.TextField fromBox` | The window's two boxes, typed to the month. |
| 748 | `private String fromShown` | What the boxes last showed, so leaving one untouched does not take the window off its range. |
| 749 | `private final Label spanWords` |  |
| 751 | `final Label indexChip` | The index switch. |
| 754 | `private final VBox pickerBox` | The picker, open under the toolbar: its box over every series, the topics that fill it, the groups. |
| 756 | `final javafx.scene.control.TextField filterBox` | Not private: a harness types into it. |
| 757 | `private final Label found` |  |
| 759 | `final FlowPane topics` | The picker's topics and its groups, kept (the chart's pool). |
| 760 | `final VBox groups` |  |
| 763 | `final Label openButton` | A small chart's way to itself full size. |
| 765 | `private Runnable onRefit` | What re-fits the chart to the space it is laid in when what stands beside the plot changes (a full screen's). |
| 767 | `private TimeChart twin, owner` | The small chart's twin while it is open full size, and the pane it is laid in; the twin's small chart. |
| 768 | `private VBox twinPane` |  |
| 770 | `private String title` | What the small chart's page calls it, for its twin's toolbar. |
| 1623 | `private boolean faultLogged` | Whether this chart has written a fault to the log: once a chart, so a fault on every frame is one entry (0.7.50). |
| 1669 | `int paints` | How many frames this chart has painted (KeptCheck counts them: a chart on a kept page is told its data at every draw). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 2657 | **type** `final class TimeChart extends VBox` | A chart of months (0.7.23): lines over a window the player drags, wheels and ranges through, years on its axis, recessions named on their bands, the episodes on a lane under it, the player's decisions as flags, a cros... |

### the dials (lines 64-125)

### what it is handed (lines 126-271)

| line | len | member | says |
|---:|---:|---|---|
| 134 | 35 | **type** `record Line(String key, String label, String colour, int side, double[] values, DoubleUnaryOperator toPlot,...` | One line: its key and name, its colour, the axis it reads against (0 left, 1 right), its values in their stored units aligned to the months, what turns a stored value into the axis's units, how a stored value is read ... |
| 138 | 4 | `Line(String key, String label, String colour, int side, double[] values, DoubleUnaryOperator toPlot, DoubleFunction<String> rea...` _(in TimeChart.Line)_ | ...as every line was until UX23-C: on the side the screen gave it, read against that side's axis. |
| 144 | 4 | `Line(String key, String label, String colour, int side, double[] values, DoubleUnaryOperator toPlot, DoubleFunction<String> rea...` _(in TimeChart.Line)_ | ...drawn solid, as every line was until 0.7.45. |
| 150 | 1 | `Line asDashed()` _(in TimeChart.Line)_ | The same line drawn dashed (0.7.45): what people expect beside what happened. |
| 157 | 3 | `Line ruled(String unit, Axis axis)` _(in TimeChart.Line)_ | The same line laid by the own-pane rule (UX23-C; ChartModel.lay()): in this unit, read against this axis wherever the rule puts it - City History's lines and every line the picker adds. |
| 162 | 3 | `Line alignedTo(int n)` _(in TimeChart.Line)_ | The same line with its own copy of its values, exactly n months long (0.7.50; ChartModel.aligned()). |
| 167 | 1 | `String unitKey()` _(in TimeChart.Line)_ | What the own-pane rule compares: its unit, or for a screen's own line the side it was given. |
| 171 | 1 | **type** `record Pick(String key, String label, String group, String unit)` | One series the picker offers (HistoryScreen.TRACES): its key, its name, the group it is listed in, and its unit. |
| 174 | 1 | **type** `record Topic(String name, String blurb, List<String> keys)` | A topic, a preset that fills a chart's picker (HistoryScreen.PRESETS): its name, its line, and its lines' keys. |
| 181 | 19 | **type** `interface Source` | Where a chart's picker finds its series (UX23-C): every series the history keeps, City History's topics, a series as a line on a chart drawn over some months, and the full-size view a small chart opens. |
| 183 | 1 | `List<Pick> catalogue()` _(in TimeChart.Source)_ | Every series the picker offers, in its groups' order. |
| 186 | 1 | `List<Topic> topics()` _(in TimeChart.Source)_ | The topics, each a preset that fills the picker. |
| 189 | 1 | `Line line(String key, String colour, List<Integer> months)` _(in TimeChart.Source)_ | The series with this key as a line laid by the own-pane rule, aligned to these months, in this colour; null for none. |
| 192 | 1 | `String area(String key)` _(in TimeChart.Source)_ | A series' area, the colour it is drawn in first (Palette.lineColours()). |
| 195 | 1 | `void openFull(Region pane, Label clock, java.util.function.Consumer<Boolean> leave)` _(in TimeChart.Source)_ | Lays this pane over the window under its header, its clock line kept on the clock; `leave` is called with true on Esc. |
| 198 | 1 | `void closeFull(boolean redraw)` _(in TimeChart.Source)_ | Takes the pane off the window, and redraws the page under it when asked. |
| 202 | 1 | **type** `interface Tick` | What a gridline says: from its value, the step between two of them, and the largest on its axis, whose unit every one of them takes (UX8). |
| 202 | 1 | `String says(double v, double step, double top)` _(in TimeChart.Tick)_ |  |
| 205 | 1 | **type** `record Axis(Tick tick, boolean fromZero)` | One value axis: what a gridline says; and whether it starts at zero. |
| 208 | 15 | **type** `record Stack(double[][] layers, String[] names, String[] colours, DoubleUnaryOperator toPlot, DoubleFunctio...` | Layers stacked from zero under the first line (GDP in layers, 0.7.6): their values, names and colours. |
| 211 | 5 | `Stack alignedTo(int n)` _(in TimeChart.Stack)_ | The same stack with its own copy of every layer, exactly n months long (0.7.50; ChartModel.aligned()). |
| 218 | 1 | `String name(int p)` _(in TimeChart.Stack)_ | Layer p's name, or nothing for a layer handed no name. |
| 221 | 1 | `String colour(int p)` _(in TimeChart.Stack)_ | Layer p's colour, or the muted ink for a layer handed none. |

### how it is laid (UX23-C) (lines 272-292)

| line | len | member | says |
|---:|---:|---|---|
| 286 | 3 | **type** `private record PaneAt(double y, double h, ChartModel.Scale[] scale)` | One pane as drawn: its top, its height, and its two scales (null for a side with nothing on it). |
| 287 | 1 | `double bottom()` _(in TimeChart.PaneAt)_ |  |

### its nodes (lines 293-317)

### geometry (lines 318-322)

### interaction (lines 323-473)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 3 | `TimeChart(ChartModel window, Set<String> hidden, boolean main)` | one draws the decision lane alone, and only when it is handed flags) |
| 357 | 3 | `static TimeChart kept(String key, Source source, ChartModel window, Set<String> hidden, boolean main)` | A keyed chart as a page's draw keeps it (UX23-C): in a scope of its own key, so a chart made for one key is never handed to another's place when the charts on a page change; made once there and found again at every dr... |
| 362 | 5 | `static String keyOf(String screen, List<Line> lines)` | A chart's key from its screen and its lines' keys: for a screen whose one way of drawing a chart draws several. |
| 373 | 3 | `TimeChart(String key, Source source, boolean main)` | A chart kept for the session by its key (UX23-C): its window, its hidden lines and what the player made of it are the key's ChartModel.Setup, so a page built new, a screen come back to, or the chart opened full size i... |
| 381 | 92 | `TimeChart(String key, Source source, ChartModel window, Set<String> hidden, boolean main)` | ...over a window and hidden lines the screen keeps itself (City History's, which its small charts follow; a fund's): the rest of the setup is still the key's. |

### WHAT IT DRAWS, HANDED OVER ON EVERY REBUILD (lines 474-718)

| line | len | member | says |
|---:|---:|---|---|
| 490 | 5 | `void setData(List<Integer> months, List<Line> lines, Axis left, Axis right, boolean squashed, boolean log, Stack stack, List<Ye...` | Everything the chart draws. |
| 502 | 43 | `void setData(List<Integer> months, List<Line> lines, Axis left, Axis right, boolean squashed, boolean log, Stack stack, List<Ye...` | ...and the marks over the plot (0.7.45): the basket's links, which City History hands the big chart while it draws an index line. |
| 551 | 19 | `private List<Line> added(List<Line> own)` | The lines the picker put on this chart, each its series aligned to the months and in a colour no line already on the chart has (UX23-C): none without a source, or where the screen's lines are the picks (City History's... |
| 572 | 3 | `private static<T> List<T> fixed(List<T> list)` | A list as the chart keeps it: its own copy, so the caller's can change afterwards. |
| 576 | 4 | `private Object sameBand(YearBook.Band b)` |  |
| 582 | 5 | `void setSize(double width, double plotHeight)` | The width the chart is drawn at, and the plot's height; the lanes and the overview take what they need. |
| 602 | 5 | `double heightBesidePlot()` | The height everything but the plot takes, for a caller fitting the chart to a space (full screen): the chart's own preferred height at the width it is drawn at - the toolbar as its legend wraps there, the lanes, the o... |
| 613 | 8 | `void fitTo(double width, double height)` | The chart drawn this wide and, all of it, this high (FW10): the width first, which sets how the legend wraps; then what stands beside the plot, measured at that wrap; then the plot whatever the height leaves - and one... |
| 623 | 1 | `double plotHeight()` | The plot's height as the chart was last given it (setSize), for the harness that checks a fit. |
| 626 | 1 | `boolean hovering()` | Whether the pointer's crosshair is on the plot (what KeptCheck reads after a month is redrawn over the chart). |
| 629 | 5 | `int legendRows()` | How many rows the laid-out legend holds: the distinct layoutY of its visible chips (0 with none). |
| 636 | 1 | `void follow(TimeChart leader)` | Called with nothing when the window moves - a chart that shows the same window redraws. |
| 639 | 1 | `void onSettled(Runnable r)` | What runs once the window has rested: the screen's redraw, for the readings that follow the window. |
| 642 | 1 | `void onFullScreen(Runnable r)` | What the full-screen button does. |
| 645 | 1 | `void withoutFullScreen()` | A big chart on another tab (0.7.35: Trade's rate over time) has no full-screen button: only City History lays a chart out full screen. |
| 653 | 7 | `void stackToolbar(double wrap)` | The toolbar as three lines - the title, the span chips, the legend wrapped to `wrap` - for a big chart in a narrow panel (Trade's rate over time, UX12). |
| 665 | 1 | `void inPanel()` | In the panel (UX11): the words under the plot are what fits there. |
| 668 | 5 | `List<String> shownLines()` | The keys of the lines it draws: those it has, less those its legend has hidden. |
| 675 | 1 | `boolean isDragging()` | True while a drag is in hand on a chart that is on screen: a month's redraw waits for the release. |
| 685 | 7 | `void letGo()` | Leaves the chart at rest (after the docs pass): no drag in hand, no overview edge held, no redraw waiting. |
| 694 | 1 | `HBox lead()` | The slot at the left of the toolbar: the title and the date, in full screen. |
| 697 | 21 | `void setFull(boolean full)` | Full screen or not: the button's words and icon. |

### THE CHART FOR EVERY CHART (UX23-C) (lines 719-1225)

| line | len | member | says |
|---:|---:|---|---|
| 773 | 1 | `String key()` | The chart's key (null for one made without), for a harness. |
| 776 | 1 | `ChartModel.Setup setup()` | The setup this chart draws from (UX23-C). |
| 779 | 1 | `ChartModel window()` | The window it shows (ChartBench). |
| 782 | 1 | `List<Line> lines()` | The lines it draws now - the screen's, then the picker's (ChartBench). |
| 785 | 1 | `boolean pickerShown()` | Whether the picker is drawn open (ChartBench). |
| 792 | 3 | `boolean typing()` | Whether the player is typing in one of the chart's boxes - From, To or the picker's search - so a page's redraw leaves the focus where it is (City History's hands it to the page otherwise, which would end the typing a... |
| 797 | 7 | `List<String> pickerRows()` | The series the open picker shows a row for, in its order (ChartBench). |
| 806 | 10 | `List<javafx.scene.Node> pickerNodes()` | The open picker's nodes - its box, its topics, its groups and every row - for KeptCheck to see they stay the same. |
| 818 | 6 | `javafx.scene.Node pickerRow(String key)` | The open picker's row for a series, or null where it shows none (ChartBench presses it). |
| 826 | 1 | `void from(Source source)` | Where the picker finds its series: what the screen hands, for a chart made before it had one. |
| 829 | 1 | `void titled(String title)` | What the small chart is called on its page: its twin's title. |
| 832 | 1 | `void onRefit(Runnable r)` | What re-fits the chart when what stands beside its plot changes - the picker opened, say (a full screen's fit). |
| 838 | 6 | `void picks(java.util.function.Supplier<java.util.Collection<String>> picked, java.util.function.Consumer<String> toggle, java.u...` | What the picker reads and toggles, when the screen's own lines ARE the picks (City History's): the picks, one toggled, and a topic's keys filling them. |
| 846 | 1 | `java.util.Collection<String> picks()` | The keys the picker shows as on this chart. |
| 849 | 8 | `void toggleLine(String key)` | A series put on the chart or taken off, as its row in the picker or its chip's cross would. |
| 859 | 9 | `void fillWith(List<String> keys)` | A topic's lines on the chart in place of what the picker had put there, as its chip would. |
| 870 | 5 | `void openPicker(boolean open)` | The picker opened or closed, as "+ a series" and its cross would. |
| 877 | 4 | `void index(boolean on)` | The index switched, as its chip would. |
| 883 | 4 | `void place(String key, ChartModel.Place p)` | A line put on the left axis, the right or a pane of its own, or handed back to the rule (AUTO), as its chip would. |
| 892 | 9 | `private void relay()` | The lines laid again and drawn - the chips too, where where they are drawn changed - and the small chart of a twin, which shares the setup. |
| 906 | 4 | `void refresh()` | The chart drawn again from what it was last handed, the picker's lines as they are now. |
| 912 | 14 | `private void reload()` | setData() again with what it was last handed. |
| 927 | 1 | `private void refit()` |  |
| 930 | 8 | `private void chipsAgain()` | The legend, the ranges and the picker drawn again from the chart's own pool. |
| 940 | 23 | `private HBox windowRow()` | The window's row: from and to, typed; how long that is; and the index switch. |
| 965 | 11 | `private void commitWindow()` | The boxes' months as the player left them: the window set to them, or - a month that is not one - the boxes put back. |
| 978 | 19 | `private void paintWindowRow()` | The boxes, the span's words and the index switch as the window and the setup stand (not while the player types). |
| 999 | 34 | `private VBox picker()` | The picker's frame, made once: its head, its box and what it found; the topics and the groups are drawn into it. |
| 1035 | 7 | `static List<Pick> find(List<Pick> catalogue, String typed)` | The series whose names hold what is typed (any case), in the catalogue's order; all of them for nothing typed. |
| 1044 | 55 | `private void buildPicker()` | The picker's topics and groups, drawn in the chart's pool (KP1's way): a group a scope, a series a scope. |
| 1101 | 11 | `private Label groupHead(String group, int size, int on, boolean open, boolean finding)` | A group's head: its name, how many of its series are on the chart; a click opens or closes it (open while something is typed). |
| 1114 | 22 | `private FlowPane groupRows(List<Pick> picks, java.util.Collection<String> on)` | A group's series, a chip each: on the chart, ticked and edged in its line's colour; a click puts it on or takes it off. |
| 1137 | 6 | `private static String pickStyle(boolean on, String edge)` |  |
| 1145 | 19 | `private void openButton()` | A small chart's button to itself full size: drawn when it has a source to give the full-size chart its picker. |
| 1166 | 1 | `boolean isOpenFull()` | Whether this small chart is open full size (for a harness). |
| 1169 | 1 | `TimeChart twin()` | The small chart's twin while it is open full size (for a harness), or null. |
| 1177 | 30 | `void openFull()` | The small chart full size: a main twin over the same window, hidden lines and setup, handed what this chart was handed and every month after while it is open, laid over the window as City History's full screen is (its... |
| 1209 | 5 | `private void fitTwin()` | The twin fitted to the window it is laid over. |
| 1216 | 9 | `void closeFull(boolean redraw)` | The twin taken off the window; the small chart draws what was set there, and the page is drawn again when asked. |

### THE LEGEND AND THE RANGES (lines 1226-1343)

| line | len | member | says |
|---:|---:|---|---|
| 1234 | 85 | `private void buildLegend()` | The legend, a chip a line (KP1: kept). |
| 1320 | 12 | `private void buildRanges()` |  |
| 1334 | 9 | `private void paintRanges()` | The range button lit is the one the window still shows exactly; a pan or a wheel lights none. |

### THE GEOMETRY (lines 1344-1403)

| line | len | member | says |
|---:|---:|---|---|
| 1348 | 1 | `private int laneRows()` |  |
| 1351 | 9 | `private boolean anyOnRight()` | Whether the first pane draws a right axis: a shown line laid there (before the first lay, one handed for it). |
| 1361 | 1 | `private double plotBottom()` |  |
| 1362 | 1 | `private double episodesTop()` |  |
| 1363 | 1 | `private double flagsTop()` |  |
| 1364 | 1 | `private double canvasHeight()` |  |
| 1371 | 1 | `private boolean flagLane()` | Whether the decision lane is drawn: always on the big chart, and on a small one handed a decision to show (0.7.38: the Bank's rates and Finances' debt and rate were handed theirs and drew none). |
| 1374 | 1 | `private double flagRow()` | The lane's height: the big chart's, or a small chart's. |
| 1376 | 4 | `private void layoutCanvases()` |  |
| 1382 | 15 | `private void geometry()` | The canvases' sizes and the legend's wrap length for the width and the plot's height, without the draw (fitTo() measures between the two). |
| 1398 | 1 | `private double plotW()` |  |
| 1400 | 1 | `private double xOf(double month)` |  |
| 1402 | 1 | `private double monthAt(double x)` |  |

### THE SCALES, FIT TO WHAT IS SHOWN (lines 1404-1595)

| line | len | member | says |
|---:|---:|---|---|
| 1408 | 1 | `private boolean shown(Line l)` |  |
| 1414 | 8 | `private double plotted(int k, int i)` | Line k's value at index i in its axis's units, or NaN: its index while the index is on and it has one (ChartModel.indexed()), else through toPlot; then the log, on a log scale. |
| 1424 | 1 | `private boolean stackDrawn()` | Whether the stack is drawn: handed one, and the index off (an index of layers stacked from zero means nothing). |
| 1427 | 4 | `private ChartModel.Lay layOf(int k)` | Line k's lay, or - before the first, or for a line laid since - its pane's first, on the side it was handed. |
| 1433 | 5 | `private void indexFrame()` | Each line rebased to 100 at the window's start, while the index is on. |
| 1440 | 13 | `private double move(int k)` | How far line k moves inside the window - its high less its low, in its axis's units - or NaN for nothing recorded there. |
| 1458 | 3 | `private String unitOf(int k)` | What a line is measured in, for the rule: "100 at the start" for a line the index rebases, the unit a picked or City History line carries, else the screen's axis it was handed (its side). |
| 1471 | 35 | `private boolean layFrame()` | The own-pane rule run on the shown lines as the window stands (UX23-C, ChartModel.lay()): true when where they are drawn changed. |
| 1508 | 1 | `ChartModel.Lay[] lays()` | The lays as last drawn (ChartCheck); null before the first. |
| 1511 | 1 | `int paneCount()` | How many panes the last frame drew (ChartCheck). |
| 1518 | 15 | `private PaneAt[] paneFrame()` | The panes for the plot's height: each line's pane from its lay, the first FIRST_PANE_WEIGHT times the height of each other, a gap between two for the lower one's title - the plot as tall as it was, divided, so the pag... |
| 1535 | 32 | `private ChartModel.Scale[] scales(int pane, double h)` | A pane's two scales for the window: {left, right}; null for a side with nothing on it. |
| 1573 | 17 | `private Axis axisAt(int pane, int side)` | The words a pane's side is read in: the axis its lines share - a picked line's own, or the one the screen handed for the side a screen's line came on - or null, for bare figures, where its lines' units differ (the pla... |
| 1592 | 3 | `private double[] stackReach()` | What the stack's first three layers reach in the window, summed from zero (ChartModel.stackReach()). |

### DRAWING (lines 1596-2199)

| line | len | member | says |
|---:|---:|---|---|
| 1614 | 7 | `void draw()` | Draws the chart, its overview and its card, and lights the range button the window still matches. |
| 1626 | 5 | `private void fault(String what, RuntimeException e)` | A fault in this chart, written to the log with its stack trace the first time only. |
| 1637 | 15 | `private void skipFrame(RuntimeException e)` | A frame that failed, skipped: the state a drawing step saved put back (each saves one at a time, and a restore with nothing saved does nothing), the canvases cleared, the card hidden, and the fault logged. |
| 1658 | 9 | `private<T extends javafx.event.Event> javafx.event.EventHandler<T> guarded(javafx.event.EventHandler<T> h)` | A handler that cannot throw into JavaFX's event dispatch (0.7.50): what it throws is the chart's fault, logged once, and the event is dropped. |
| 1672 | 74 | `private void paint()` | One frame: draw()'s, which catches what it throws. |
| 1747 | 27 | `private void drawBands(GraphicsContext g, double bottom)` |  |
| 1779 | 17 | `private void drawMarks(GraphicsContext g, double bottom)` | The marks in view: a dashed hairline in the muted ink through the plot, and its word at the plot's top (0.7.45). |
| 1798 | 8 | `private ChartModel.Mark markAt(double x)` | The mark within MARK_REACH of the pointer, or null. |
| 1807 | 19 | `private void drawStack(GraphicsContext g, ChartModel.Scale s, PaneAt pane)` |  |
| 1827 | 12 | `private void fillRun(GraphicsContext g, List<double[]> run)` |  |
| 1840 | 5 | `private void clipToPlot(GraphicsContext g)` |  |
| 1847 | 5 | `private void clipTo(GraphicsContext g, PaneAt p)` | ...or to one pane: a line drawn in its pane never strays into the next one's. |
| 1854 | 4 | `private PaneAt paneOf(int k)` | The pane a line is drawn in, or null for a line not drawn. |
| 1860 | 4 | `private ChartModel.Scale scaleOf(int k)` | The scale a line reads against in its pane, or null for a line not drawn. |
| 1866 | 46 | `private boolean drawLines(GraphicsContext g)` | The lines, each month a point, or each bucket of months one where they outnumber the pixels; each in its pane. |
| 1914 | 31 | `private void drawAxes(GraphicsContext g)` | Each pane's axes: in the words its lines share (axisAt()), or bare figures where they share none. |
| 1947 | 9 | `private void drawPaneTitles(GraphicsContext g)` | Each pane under the first titled in its gap: its lines, and why it is a pane of its own (paneTitle()). |
| 1962 | 22 | `String paneTitle(int pane)` | A pane's title (UX23-C): the lines in it, and why they are not in the first pane - moved under a third as far as another of their unit (the two moves said in the unit), put there by the player, or both the first pane'... |
| 1986 | 13 | `private String moveWords(int k)` | How far line k moved in the window, in its own unit (its index's points while indexed). |
| 2001 | 7 | `static List<String> ticks(Tick says, List<Double> ticks, double step)` | An axis's gridlines as it says them, each in the unit its largest takes (UX8). |
| 2019 | 19 | `static List<String> logTicks(Tick says, List<Double> powers)` | ...a log axis's, given the powers of ten its gridlines are: all in one unit too, the largest's ("$0.001T · $0.01T · $0.1T · $1T"), or where a city's whole rise is on the axis and the smallest would not fit beside the ... |
| 2039 | 20 | `private void drawTime(GraphicsContext g, List<ChartModel.Tick> ticks, double bottom)` |  |
| 2066 | 3 | `public static String episodeColour(String kind)` | An episode's colour: a crisis or a depression is bad news, the rest are a watch - verdicts, which is what these are. |
| 2070 | 33 | `private void drawEpisodes(GraphicsContext g)` |  |
| 2112 | 9 | `static String flagColour(String kind)` | A flag's colour: the area its decision is about - money blue, people teal, building pink - and since 0.7.109 (batch Z2) zoning's in the ground's sand (Palette.ORE, the land office's colour for what the ground holds), ... |
| 2122 | 3 | `private List<ChartModel.Cluster> clusters()` |  |
| 2126 | 47 | `private void drawFlags(GraphicsContext g)` |  |
| 2175 | 24 | `private void drawCrosshair(GraphicsContext g, double bottom)` | The month under the pointer through every pane, and a dot where each line crosses it, in its own pane. |

### the overview (lines 2200-2298)

| line | len | member | says |
|---:|---:|---|---|
| 2202 | 3 | `private double stripX(double month)` |  |
| 2206 | 3 | `private double stripMonth(double x)` |  |
| 2210 | 88 | `private void drawStrip()` |  |

### WHAT IS UNDER THE POINTER, AND THE CARD (lines 2299-2547)

| line | len | member | says |
|---:|---:|---|---|
| 2303 | 3 | `private boolean inPlot(double x, double y)` |  |
| 2308 | 1 | `private Object hovered()` | The band, the episode or the flag under the pointer, or null. |
| 2310 | 33 | `private Object itemAt(double x, double y)` |  |
| 2345 | 34 | `private void fillCard()` | Fills the card for what is pinned, or else what is under the pointer; hides it when there is nothing. |
| 2380 | 7 | `private static Label caption(String text, String colour)` |  |
| 2388 | 7 | `private static Label head(String text)` |  |
| 2396 | 19 | `private static HBox row(String colour, String name, String value)` |  |
| 2417 | 1 | `void setYearly(int years)` | The folded years at the front of the months this chart is handed (0.7.55; HistorySave.yearlyPoints()). |
| 2424 | 13 | `List<String[]> readings(int i)` | What the card reads at month index i (UX23-C): each shown line in its own unit, as the line reads itself - never another line's axis, nor a pane's - and, while the index is on, its index beside it. |
| 2438 | 29 | `private void crosshairCard(YearBook.Band in)` |  |
| 2468 | 17 | `private void bandCard(YearBook.Band b)` |  |
| 2486 | 10 | `private void episodeCard(YearBook.Episode e)` |  |
| 2501 | 6 | `static String flagCounts(int decisions, int discoveries)` | A flag's head counts, the two kinds apart (pure): "2 decisions", "1 discovery", "2 decisions · 1 discovery"; none of either reads "0 decisions". |
| 2508 | 37 | `private void flagCard(ChartModel.Cluster c)` |  |
| 2546 | 1 | `private static String months(int n)` |  |

### LISTENING: THE DRAG, THE WHEEL, THE CLICK, THE OVERVIEW (lines 2548-2690)

| line | len | member | says |
|---:|---:|---|---|
| 2552 | 56 | `private void listen()` |  |
| 2609 | 13 | `private void wheel(ScrollEvent e)` |  |
| 2623 | 51 | `private void listenToStrip()` |  |
| 2676 | 8 | `private void moved(boolean settled)` | The window moved: this chart, the charts that follow it, and - once it rests - the page. |
| 2686 | 4 | `void unpin()` | Drops a pinned card: going into full screen and coming out of it, Esc's way out included (HistoryScreen.setChartFull()). |

### small helpers (lines 2691-2718)

| line | len | member | says |
|---:|---:|---|---|
| 2696 | 5 | `static double textWidth(String s, Font f)` |  |
| 2703 | 9 | `static String fit(String text, double room, Font f)` | The text, cut with an ellipsis to fit `room` pixels; empty when not even a few letters fit. |
| 2713 | 5 | `private static String trim(double v)` |  |

