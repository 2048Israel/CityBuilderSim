# ChartModel.java - 1,111 lines · 82 methods · 14 constants · model

`ham/citybuildersim/ChartModel.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> What a time chart shows, as numbers: the window of months it looks at and
> how a drag, a wheel, a range button and the overview move it; the ticks on
> its two axes; and the bands, the episodes and the decisions it lays over
> the lines (0.7.23). Since 0.7.50 also what a chart draws from: the copy
> of the months and every series it keeps from the moment it is handed
> them, and the stack's runs and reach (WHAT A CHART DRAWS FROM).
> 
> WHY THIS EXISTS
> 
> Jerus, on the play-through: "in teh graphs you should be able to pan the
> chart just like yahoo finance does ... and like also the crisis labels and
> all, dont you think that it should be more clear". The chart he was looking
> at was a JavaFX LineChart on a window picked from three chips, with no year
> on its axis and grey bands nothing named. Pan and zoom are arithmetic on a
> window of months; year ticks are arithmetic on a calendar; which band is
> which and where a flag goes are lists. None of it needs a toolkit, and all
> of it can be wrong in a way a player only notices years into a city - a
> window that drifts past the newest month, an axis that loses its years at
> one zoom, a band named after the wrong recession. So it lives here, where
> ChartCheck can hold it to its arithmetic without a screen, and the
> interface (ui.TimeChart) draws what it says.
> 
> NOTHING HERE DECIDES WHAT HAPPENED. The bands are YearBook.recessions(),
> the spans YearBook.episodes() and the flags the DecisionLog's entries, as
> they are; this class only says where on the chart each one goes.

**Uses:** [DecisionLog](DecisionLog.md) (20), [CityCalendar](CityCalendar.md) (13), [PriceIndex](PriceIndex.md) (9), [YearBook](YearBook.md) (6), [HistorySave](HistorySave.md) (4)

**Used by (23):** [BankCheck](BankCheck.md), [BankScreen](BankScreen.md), [ChartBench](ChartBench.md), [ChartCheck](ChartCheck.md), [ChartFitBench](ChartFitBench.md), [EdgeBench](EdgeBench.md), [FinancesScreen](FinancesScreen.md), [ForeignDebtCheck](ForeignDebtCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [HistoryCheck](HistoryCheck.md), [HistoryScreen](HistoryScreen.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptTimingCheck](KeptTimingCheck.md), [OilView](OilView.md), [Pieces](Pieces.md), [PolicyBench](PolicyBench.md), [ReadPathCheck](ReadPathCheck.md), [ResearchViewCheck](ResearchViewCheck.md), [TimeChart](TimeChart.md), [TradeScreen](TradeScreen.md), [VaultTable](VaultTable.md)

## Sections

| line | section |
|---:|---|
| 78 | THE WINDOW |
| 249 | FROM MONTHS TO PIXELS, AND BACK |
| 294 | WHAT A CHART DRAWS FROM: ONE SNAPSHOT, FIXED WHEN IT IS HANDED OVER |
| 406 | THE TIME AXIS |
| 468 | A VALUE AXIS |
| 533 | WHAT IS LAID OVER THE LINES |
| 694 | · the basket's links (0.7.45) |
| 761 | THE CHART FOR EVERY CHART (UX23-C) |
| 817 | · the index |
| 849 | · the panes: the own-pane rule |
| 1021 | · kept for the session, never in the save |

## Enum constants

| line | constant | says |
|---:|---|---|
| 855 | `ChartModel.Place.AUTO` |  |
| 855 | `ChartModel.Place.LEFT` |  |
| 855 | `ChartModel.Place.RIGHT` |  |
| 855 | `ChartModel.Place.OWN` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `ChartModel.MIN_SPAN` | `6` | The fewest months the main chart can be zoomed down to: half a year, seven points. |
| 43 | `ChartModel.RANGES` | `{ 12, 60, 120, 600 }` | The range buttons, in months: one, five, ten and fifty years; "All" is the whole history. |
| 46 | `ChartModel.RANGE_NAMES` | `{ "1Y", "5Y", "10Y", "50Y", "All" }` | What the range buttons say, in RANGES' order, then the whole history's. |
| 49 | `ChartModel.ALL` | `Integer.MAX_VALUE` | The range that means the whole history. |
| 52 | `ChartModel.DEFAULT_RANGE` | `120` | The range a chart opens on: ten years, what City History drew before it had buttons. |
| 55 | `ChartModel.ZOOM_STEP` | `0.85` | What one notch of the wheel leaves in view, zooming in; zooming out is its inverse. |
| 58 | `ChartModel.YEAR_LABEL_PX` | `46` | The least room, in pixels, between two year labels: a "2141" and a gap. |
| 61 | `ChartModel.MONTH_LABEL_PX` | `36` | The least room between two month labels: a "Mar" and a gap. |
| 64 | `ChartModel.YEAR_STEPS` | `{ 1, 2, 5, 10, 20, 25, 50, 100, 200, 250, 500, 1000 }` | The year steps the axis may label, smallest first: every year, every second, every fifth... |
| 67 | `ChartModel.MONTH_STEPS` | `{ 1, 2, 3 }` | The month steps a zoomed-in axis may label between its years: monthly, two-monthly, quarterly - no coarser, or ten years across a wide screen would be half-years. |
| 70 | `ChartModel.AXIS_PAD` | `.06` | Headroom a value axis leaves above and below what is drawn, as a share of the range: a line at its extreme is not drawn along the frame. |
| 73 | `ChartModel.OWN_PANE_SHARE` | `1.0 / 3` | The own-pane rule's third (UX23-C): two lines of one unit share an axis only while the one that moves less in the window moves at least this share as far as the other; under it, it gets a pane of its own, so it is not... |
| 76 | `ChartModel.OWN_PANE_REJOIN` | `0.4` | The share a line already in a pane of its own must move again, as far as the line it left, before it rejoins that axis (UX23-C's review, P3): above OWN_PANE_SHARE, so a line near the third does not flip panes as month... |
| 1085 | `ChartModel.SESSION` | `new java.util.concurrent.ConcurrentHashMap<>()` | Every chart's setup this session, by its key. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 89 | `private double first, last` |  |
| 90 | `private double lo, hi` |  |
| 91 | `private int range` |  |
| 92 | `private boolean placed` |  |
| 102 | `private boolean touched` | Whether the player has moved the window by hand - a drag, a wheel, the overview - since the last range button or double-click. |
| 867 | `final String unit` |  |
| 868 | `final int first` |  |
| 869 | `double anchor` |  |
| 870 | `int anchorLine` |  |
| 871 | `int pane` |  |
| 872 | `final List<Integer> members` |  |
| 1032 | `private final ChartModel window` |  |
| 1033 | `private final java.util.Set<String> hidden` |  |
| 1034 | `private final java.util.LinkedHashSet<String> added` |  |
| 1035 | `private final Map<String, Place> places` |  |
| 1036 | `private final Map<String, Boolean> groupsOpen` |  |
| 1037 | `private boolean index, pickerOpen` |  |
| 1038 | `private String filter` |  |
| 1078 | `private final java.util.Set<String> apart` | KFS1: the own-pane rule's memory, here and not on the chart's node. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 1075 | **type** `public final class ChartModel` | What a time chart shows, as numbers: the window of months it looks at and how a drag, a wheel, a range button and the overview move it; the ticks on its two axes; and the bands, the episodes and the decisions it lays ... |

### THE WINDOW (lines 78-248)

| line | len | member | says |
|---:|---:|---|---|
| 112 | 24 | `public void setData(int firstMonth, int lastMonth)` | The months the data covers, first to last - every rebuild hands it the history's axis. |
| 138 | 12 | `public void showRange(int months)` | A range button: the last `months` months, ending at the newest; ALL is everything. |
| 152 | 1 | `public void reset()` | The double-click: back to the last range picked, ending at the newest month. |
| 155 | 7 | `public void pan(double months)` | A drag: the window moved by this many months, stopped at either end of the data. |
| 167 | 13 | `public void zoom(double factor, double anchorMonth)` | A wheel notch: the window `factor` times as wide, about the month under the pointer, which stays under it. |
| 182 | 7 | `public void setWindow(double from, double to)` | The overview's handles and its window: an explicit window, held to the data. |
| 198 | 13 | `public void setExact(int from, int to)` | An exact window, to the month (UX23-C): from and to, typed in the toolbar's two boxes or dragged as a span on the overview. |
| 213 | 15 | `private void clamp()` | Holds the window inside the data and at least MIN_SPAN wide (or the whole of a shorter history). |
| 229 | 1 | `public double lo()` |  |
| 230 | 1 | `public double hi()` |  |
| 231 | 1 | `public double span()` |  |
| 232 | 1 | `public double first()` |  |
| 233 | 1 | `public double last()` |  |
| 234 | 1 | `public int range()` |  |
| 237 | 1 | `public boolean onRange()` | Whether the window is its range - set by a range button or a double-click and not moved by hand since: the button the chart lights. |
| 240 | 1 | `public boolean showsAll()` | Whether the window shows the whole history. |
| 243 | 1 | `public int firstMonthShown()` | The first and last whole months inside the window. |
| 244 | 1 | `public int lastMonthShown()` |  |
| 247 | 1 | `public int monthsShown()` | How many months the window shows, its two ends included. |

### FROM MONTHS TO PIXELS, AND BACK (lines 249-293)

| line | len | member | says |
|---:|---:|---|---|
| 254 | 3 | `public static double x(double month, double lo, double hi, double left, double width)` | Where a month falls across a plot `width` wide starting at `left`, for a window lo..hi. |
| 259 | 3 | `public static double month(double x, double lo, double hi, double left, double width)` | ...and the month under a pixel. |
| 264 | 11 | `public static int nearest(List<Integer> months, double month)` | The index of the month on the axis nearest this one, or -1 for an empty axis. |
| 277 | 10 | `public static double[] reach(double[] values, List<Integer> months, double lo, double hi)` | The lowest and highest of a series inside the window, {low, high}; low above high when nothing is recorded there. |
| 289 | 4 | `public static int bucket(double months, double pixels)` | How many months one drawn point stands for, so a line has at most one point a pixel. |

### WHAT A CHART DRAWS FROM: ONE SNAPSHOT, FIXED WHEN IT IS HANDED OVER (lines 294-405)

| line | len | member | says |
|---:|---:|---|---|
| 317 | 3 | `public static List<Integer> fixedMonths(List<Integer> months)` | The months a chart draws on, copied: the caller's list can grow afterwards without moving them. |
| 322 | 7 | `public static double[] aligned(double[] values, int n)` | A series as a chart keeps it: a copy exactly n long, cut where it is longer and NaN (not recorded) where it is shorter. |
| 331 | 6 | `public static double[][] aligned(double[][] series, int n)` | ...each of several (a stack's layers), every one its own copy; null stays null. |
| 339 | 3 | `public static double at(double[] values, int i)` | A series' value at index i, or NaN off either end: what a readout says of a month the series does not reach. |
| 351 | 28 | `public static List<List<double[]>> stackRuns(List<Integer> months, double[][] layers, int p, double lo, double hi, DoubleUnaryO...` | Layer p of a stack as the chart fills it: one run for each unbroken stretch of months within a month of lo..hi (so the fill reaches the plot's edges), each point {month, top, bottom} in plotted units - the layers unde... |
| 386 | 19 | `public static double[] stackReach(List<Integer> months, double[][] layers, int count, double lo, double hi, DoubleUnaryOperator...` | The lowest and highest the first `count` layers of a stack reach, summed from zero, inside lo..hi: {low, high} in plotted units, zero always between them - what the stack's axis has to hold. |

### THE TIME AXIS (lines 406-467)

| line | len | member | says |
|---:|---:|---|---|
| 417 | 1 | **type** `public record Tick(double month, String label, boolean year)` | One tick on the time axis: the month it marks, its label, and whether it is a year's. |
| 420 | 47 | `public static List<Tick> timeTicks(double lo, double hi, double pixels)` | The ticks for a window lo..hi drawn `pixels` wide, in order. |

### A VALUE AXIS (lines 468-532)

| line | len | member | says |
|---:|---:|---|---|
| 482 | 14 | **type** `public record Scale(double low, double high, double step)` | A value axis: its bottom, its top and the step between its gridlines, in the axis's units. |
| 484 | 7 | `public List<Double> ticks()` _(in ChartModel.Scale)_ | The gridlines, bottom to top. |
| 492 | 3 | `public double y(double v, double bottom, double height)` _(in ChartModel.Scale)_ | Where a value falls on a plot `height` tall whose bottom is at `bottom` (pixels grow down). |
| 498 | 6 | `public static double niceStep(double raw)` | One, two or five times a power of ten, at least `raw`. |
| 512 | 12 | `public static Scale niceScale(double low, double high, int ticks, boolean fromZero)` | A nice scale over low..high, about `ticks` gridlines, from zero when asked and nothing is negative. |
| 526 | 6 | `public static Scale logScale(double lowLog, double highLog)` | A log axis over these LOGARITHMS: whole powers of ten, a gridline each. |

### WHAT IS LAID OVER THE LINES (lines 533-693)

| line | len | member | says |
|---:|---:|---|---|
| 538 | 1 | `public static List<YearBook.Band> bands(HistorySave h)` | The recession bands, exactly YearBook.recessions(), each with its depth and the episode whose name it carries. |
| 541 | 1 | `public static List<YearBook.Episode> episodes(HistorySave h)` | The spans on the episode lane, exactly YearBook.episodes(), oldest first. |
| 548 | 12 | `public static int[] lanes(List<YearBook.Episode> episodes)` | Which row of the episode lane each episode sits on: the first row whose last span ended before this one began, so two that overlap - a treasury crisis inside a recession - never share a row. |
| 562 | 5 | `public static int laneCount(int[] rows)` | How many rows lanes() used. |
| 569 | 3 | **type** `public record Flag(int month, List<DecisionLog.Entry> entries)` | One flag on the decision lane: a month and everything decided in it, in the order it was decided. |
| 570 | 1 | `public int count()` _(in ChartModel.Flag)_ |  |
| 574 | 10 | `public static List<Flag> flags(DecisionLog log)` | The log's entries as flags: one a month, many decisions in one month one flag with a count; oldest first. |
| 590 | 12 | `public static List<Flag> flags(DecisionLog log, List<DecisionLog.Entry> more)` | The log's entries and `more` as flags, one a month (R5): City History's lane carries the discoveries (ResearchView.flagEntries()) beside the decisions, which the log does not hold, so a month with both is ONE flag wit... |
| 609 | 12 | `public static List<Flag> flags(DecisionLog log, String kind)` | ...of one kind only (0.7.32): the Finances tab's chart of what the city owes and its rate carries the BORROWING decisions alone - an issue, a buyback, the rollover's setting, a default abroad. |
| 629 | 13 | `public static List<Flag> flagsOf(DecisionLog log, String...kinds)` | ...of several kinds, one flag a month (0.7.33): the Bank tab's rates carry the CENTRAL_BANK decisions that move the policy rate under them and the BANK ones - a rescue, the preferred offer - in one lane, so a month wi... |
| 651 | 10 | `public static List<Flag> onAxis(List<Flag> flags, int firstMonth)` | The flags as the lane can draw them (0.7.37): a flag from before the axis's first month - the founding month's, which the history does not record, so no window reaches it - is moved onto that first month and merged wi... |
| 663 | 7 | **type** `public record Cluster(int month, List<Flag> flags)` | Flags drawn as one: at the first one's month, so many months packed under one pixel read as one count. |
| 664 | 5 | `public int count()` _(in ChartModel.Cluster)_ |  |
| 677 | 16 | `public static List<Cluster> clusters(List<Flag> flags, double lo, double hi, double pixels, double gapPx)` | The flags inside the window, each month's one flag, and a flag that would sit within `gapPx` of the FIRST flag of the group before it drawn in that group, as one: the decision lane of a long city zoomed out is a row o... |

### the basket's links (0.7.45) (lines 694-760)

| line | len | member | says |
|---:|---:|---|---|
| 703 | 1 | **type** `public record Mark(int month, String words)` | One mark over the plot: its month and what it says. |
| 714 | 33 | `public static List<Mark> basketLinks(HistorySave h, PriceIndex px)` | The months the basket was linked, oldest first, each with what it says: every link the history's basketLinkedAt names (recorded since 0.7.45), at its own month while that month is on the axis, and the link in force (P... |
| 749 | 11 | `static String linkWords(double[] weights, double level, boolean first)` | What a link's mark says: the weights it struck and the level it opened at. |

### THE CHART FOR EVERY CHART (UX23-C) (lines 761-816)

| line | len | member | says |
|---:|---:|---|---|
| 786 | 24 | `public static int parseMonth(String text, boolean end)` | A month as the player types it into a window's box, or -1 when it is not one: "Mar 2093" or "March 2093" (any case), "3/2093", "2093-03", or a year alone - its January for a window's start, its December for its end (`... |
| 812 | 4 | `static int monthOf(int year, int monthOfYear)` | The game's month for a year and a month of it (1-12), or -1 for a month that is not one or a year before the calendar's. |

### the index (lines 817-848)

| line | len | member | says |
|---:|---:|---|---|
| 823 | 10 | `public static int indexBase(double[] values, List<Integer> months, double lo, double hi)` | The index of a line's first recorded value inside lo..hi - its index's base month - or -1 when it records nothing there. |
| 840 | 8 | `public static double[] indexed(double[] values, List<Integer> months, double lo, double hi)` | A line rebased to 100 at the window's start (the index switch): each value over the line's first recorded value inside lo..hi, times 100, so lines of any unit compare their shapes from one month. |

### the panes: the own-pane rule (lines 849-1020)

| line | len | member | says |
|---:|---:|---|---|
| 855 | 1 | **type** `public enum Place` | Where the player has put a line, from its chip: AUTO is the own-pane rule's choice; LEFT and RIGHT the first pane's two axes; OWN a pane of its own. |
| 863 | 1 | **type** `public record Lay(int pane, int side, int under)` | One line as laid: its pane (0 the first, the one with two axes; each other pane one axis, on its left), the side it reads against there (0 left, 1 right), and - for a line in a pane of its own because it moved under O... |
| 866 | 13 | **type** `private static final class Group` | A group of lines on one axis, as lay() builds them. |
| 873 | 1 | `Group(String unit, int first)` _(in ChartModel.Group)_ |  |
| 874 | 4 | `void add(int line, double move)` _(in ChartModel.Group)_ |  |
| 885 | 1 | `static boolean shares(double move, double anchor)` | Whether a line that moved `move` in the window shares an axis with a group whose largest mover moved `anchor`: the lesser of the two at least OWN_PANE_SHARE of the greater. |
| 892 | 5 | `public static boolean shares(double move, double anchor, boolean apart)` | ...and for a line that was in a pane of its own when last laid (`apart`), against OWN_PANE_REJOIN in place of the third: it stays apart until it is well back, so a window or a month moving it across the third and back... |
| 910 | 1 | `public static Lay[] lay(String[] units, double[] moves, Place[] places)` | The own-pane rule: where each line is drawn, given each line's unit, how far it moves inside the window (high less low, in its axis's units; NaN for none recorded there) and where the player put it. |
| 916 | 90 | `public static Lay[] lay(String[] units, double[] moves, Place[] places, boolean[] apart)` | ...where `apart` says, line by line, which were in a pane of their own by the rule when last laid (null: none, a chart laid the first time): such a line rejoins an axis only at OWN_PANE_REJOIN. |
| 1008 | 5 | `private static int firstOf(Group g)` | A group's first line, in the order the lines were handed. |
| 1015 | 5 | `public static int paneCount(Lay[] lays)` | How many panes a lay draws: one more than the highest pane any line is in (0 with no lines). |

### kept for the session, never in the save (lines 1021-1111)

| line | len | member | says |
|---:|---:|---|---|
| 1031 | 52 | **type** `public static final class Setup` | What the player has made of one chart, kept for the session by the chart's key and never written to the save (no format bump; DataSave reads nothing here): its window; the lines added from the picker, in the order add... |
| 1041 | 4 | `public Setup(ChartModel window, java.util.Set<String> hidden)` _(in ChartModel.Setup)_ | A setup over this window and this set of hidden lines - a screen's own, which it keeps itself. |
| 1046 | 1 | `public ChartModel window()` _(in ChartModel.Setup)_ |  |
| 1048 | 1 | `public java.util.Set<String> hidden()` _(in ChartModel.Setup)_ | The legend's hidden lines, by key: still drawn on the legend, not in the plot. |
| 1050 | 1 | `public java.util.LinkedHashSet<String> added()` _(in ChartModel.Setup)_ | The lines added from the picker, by key, in the order added (a screen's own lines are not here). |
| 1052 | 1 | `public Place place(String key)` _(in ChartModel.Setup)_ | Where the player has put a line; AUTO for one never moved. |
| 1054 | 3 | `public void place(String key, Place p)` _(in ChartModel.Setup)_ | Puts a line, or (AUTO) hands it back to the rule. |
| 1058 | 1 | `public Map<String, Place> places()` _(in ChartModel.Setup)_ | Every line the player has put by hand, by key. |
| 1059 | 1 | `public boolean index()` _(in ChartModel.Setup)_ |  |
| 1060 | 1 | `public void index(boolean on)` _(in ChartModel.Setup)_ |  |
| 1061 | 1 | `public boolean pickerOpen()` _(in ChartModel.Setup)_ |  |
| 1062 | 1 | `public void pickerOpen(boolean open)` _(in ChartModel.Setup)_ |  |
| 1064 | 1 | `public String filter()` _(in ChartModel.Setup)_ | What the picker's box holds. |
| 1065 | 1 | `public void filter(String text)` _(in ChartModel.Setup)_ |  |
| 1067 | 1 | `public boolean groupOpen(String group, boolean otherwise)` _(in ChartModel.Setup)_ | Whether a group of the picker is open; `otherwise` for one the player has not touched. |
| 1068 | 1 | `public void openGroup(String group, boolean open)` _(in ChartModel.Setup)_ |  |
| 1081 | 1 | `public java.util.Set<String> apart(boolean main)` _(in ChartModel.Setup)_ | The lines the own-pane rule last put in a pane of their own on this key's small chart, or (`main`) its big one (City History's, a full-size twin), by key. |
| 1088 | 3 | `public static Setup setup(String key)` | The setup of the chart with this key: made once, with a window and a hidden set of its own, then the same for the session. |
| 1093 | 1 | `public static boolean hasSetup(String key)` | Whether a chart with this key has a setup yet this session (ChartCheck: nothing made by merely looking). |
| 1101 | 7 | `public static void windowsBackOnRange()` | Another city opened (HistoryScreen.leaveCity()): every chart's window back on its range, as City History's own is - a window typed for one city's years means nothing in another's. |
| 1110 | 1 | `public ChartModel()` | A fresh window: no data yet; the first setData() opens it on DEFAULT_RANGE. |

