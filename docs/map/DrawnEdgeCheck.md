# DrawnEdgeCheck.java - 369 lines · 20 methods · 5 constants · harnesses

`ham/citybuildersim/DrawnEdgeCheck.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> No word at or past a drawn edge (UXE1): every word a chart draws on its plot - a flag's, a mark's, a band's name - lies whole
> inside the plot, and a toast never covers the bottom console.
> 
> WHY (UXE1, 2026-12-04). Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and
> sometimes outside, which is unprofessional". UX22's pictures found two more, outside its own pages: ui.TimeChart's flag words
> cut at the chart's right edge (the fund's WHAT IT IS WORTH "Bough...", Bank History's ITS RATES "Bought $3.22B..." and a "$"
> past the plot, the basket mark's word as "ba"), on every chart, for the last flag's room ran on into the right axis's gutter
> and past the canvas where no axis stands; and the toast "The bank failed, and the city took it over" over the console's
> figures, for the toasts stood lifted over the borrow ticket alone, never over the console under it.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE PLACEMENT (TimeChart.placeFlagWords, pure, at the chart's own dials): a flag's words to its right where they fit,
>      to the pixel; turned to its left at the plot's edge, and taking their room from the flag before; bare where neither side
>      holds them whole; and over many lanes, no drawn word past the plot, over another or over a flag's stem.
>   2. THE CHARTS IN THE WINDOW: the young town and a city of millions, at 1920 x 1080 and 1536 x 864, a decision of the fund's
>      and one of the bank's in the latest months, so a flag stands at the right edge of the fund's WHAT IT IS WORTH and Bank
>      History's ITS RATES with words that would pass it: those words drawn whole and turned to its left where the room there
>      holds them, the flag bare where it does not, and the turned case caused on both charts; and every word every chart on
>      show drew inside its plot and its canvas, and whole.
>   3. THE TOAST: the same cities and windows, the bank-failed toast up, on the plain map and beside the panel, the console
>      unfolded, folded, and with its card open by the zoom: no toast meets the console's shell or card, each stands in the
>      window, and the toasts are lifted only where the console reaches their corner.
>   4. THE SHARED FRAME, in the same cities, windows and places: no word of the strip, the rail, the needs bar, the alerts' row,
>      the console or the toasts drawn cut (a control's own ellipsis) or past the window.

**Uses:** [EdgeBench](EdgeBench.md) (43), [PanelPagesCheck](PanelPagesCheck.md) (5), [FollowBench](FollowBench.md) (5), [DecisionLog](DecisionLog.md) (3), [PanelBench](PanelBench.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [BuildingType](BuildingType.md) (2), [PopulationCohorts](PopulationCohorts.md) (2), [Notice](Notice.md) (2), [FrameBench](FrameBench.md) (1), [Game](Game.md) (1), [LongPlaytest](LongPlaytest.md) (1), [Money](Money.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [CareType](CareType.md) (1), [EducationType](EducationType.md) (1), [SafetyType](SafetyType.md) (1)

## Sections

| line | section |
|---:|---|
| 83 | 1. the placement, pure |
| 147 | 2 and 3: in the window |
| 220 | · 2. the charts |
| 307 | · 3. the toast |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 45 | `DrawnEdgeCheck.out` | `System.out` |  |
| 56 | `DrawnEdgeCheck.PX` | `.5` | Two drawn edges are the same to this (px): a text box's rounding against the canvas's. |
| 59 | `DrawnEdgeCheck.BANK_FAILED` | `"The bank failed, and the city took it over"` | The bank-failed toast's words (Inbox's "resolved" notice), the one UX22's pictures found over the console. |
| 153 | `DrawnEdgeCheck.WINDOWS` | `PanelPagesCheck.WINDOWS` | The two windows: the study's and the laptop's (PanelPagesCheck's). |
| 223 | `DrawnEdgeCheck.SPACE` | `4` | Months played before each of the fixture's decisions, so the latest flag stands clear of the one before where the plot is wide enough. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 46 | `static int fails` |  |
| 149 | `static Game g` |  |
| 150 | `static PanelBench b` |  |
| 226 | `static int turnedFund, turnedBank` | How many charts, the fund's and the bank's, showed their edge flag's words whole and turned to its left: the case the fixture must cause. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 42 | 328 | **type** `public final class DrawnEdgeCheck` | No word at or past a drawn edge (UXE1): every word a chart draws on its plot - a flag's, a mark's, a band's name - lies whole inside the plot, and a toast never covers the bottom console. |
| 43 | 1 | `private DrawnEdgeCheck()` |  |
| 48 | 1 | `static void check(String label, boolean ok)` |  |
| 50 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 61 | 21 | `public static void main(String[] args) throws Exception` |  |

### 1. the placement, pure (lines 83-146)

| line | len | member | says |
|---:|---:|---|---|
| 85 | 59 | `static void placement()` |  |
| 145 | 1 | `static String row(double[] p)` |  |

### 2 and 3: in the window (lines 147-219)

| line | len | member | says |
|---:|---:|---|---|
| 155 | 10 | `static void window(String city) throws Exception` |  |
| 167 | 17 | `static void fresh() throws Exception` | The playtest's young town in a window of its own. |
| 186 | 18 | `static void millions() throws Exception` | The young town's buildings and people PanelPagesCheck.TIMES over, and EACH of the city's own buildings besides: the long figures of a city of millions (PanelPagesCheck's). |
| 205 | 1 | **type** `interface Step` |  |
| 205 | 1 | `void run() throws Exception` _(in DrawnEdgeCheck.Step)_ |  |
| 208 | 9 | `static void quiet(Step s) throws Exception` | A step whose report to the console is kept out of the check's. |
| 218 | 1 | `static void month() throws Exception` |  |

### 2. the charts (lines 220-306)

| line | len | member | says |
|---:|---:|---|---|
| 228 | 23 | `static void charts(String at) throws Exception` |  |
| 257 | 49 | `static void page(String where, String key) throws Exception` | The page on show: a chart keyed `key` has a decision's flag at its right edge whose words would pass it drawn to its right; they are drawn whole and turned to its left where the room there holds them, else the flag st... |

### 3. the toast (lines 307-369)

| line | len | member | says |
|---:|---:|---|---|
| 309 | 24 | `static void toast(String at) throws Exception` |  |
| 335 | 4 | `static void frameWords(String where) throws Exception` | 4. |
| 341 | 1 | `static Notice bankFailed()` | The bank-failed notice as Inbox raises it this month ("resolved"). |
| 344 | 19 | `static void clear(String where, boolean reaches) throws Exception` | The toasts up against the console as it stands: none meets its shell or its card, each in the window; `reaches` asserts the console reaches their corner. |
| 364 | 3 | `static boolean overlap(double[] a, double[] z)` |  |
| 368 | 1 | `static String box(double[] r)` |  |

